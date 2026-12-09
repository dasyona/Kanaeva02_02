package com.bignerdranch.android.criminalintent

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.Locale

class CrimeFragment : Fragment() {

    private lateinit var crime: Crime
    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var categorySpinner: Spinner
    private lateinit var suspectButton: Button
    private lateinit var callButton: Button
    private lateinit var reportButton: Button
    private lateinit var infoButton: Button

    private val categories by lazy {
        resources.getStringArray(R.array.crime_categories).toList()
    }

    private val pickContactLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.data?.let { contactUri -> readContact(contactUri) }
            }
        }

    private val contactsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                openContactPicker()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.permission_denied,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        crime = Crime()
        crime.category = categories.first()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.crime_title) as EditText
        dateButton = view.findViewById(R.id.crime_date) as Button
        solvedCheckBox = view.findViewById(R.id.crime_solved) as CheckBox
        categorySpinner = view.findViewById(R.id.crime_category) as Spinner
        suspectButton = view.findViewById(R.id.crime_suspect) as Button
        callButton = view.findViewById(R.id.crime_call) as Button
        reportButton = view.findViewById(R.id.crime_report) as Button
        infoButton = view.findViewById(R.id.crime_info) as Button

        dateButton.apply {
            text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(crime.date)
            isEnabled = false
        }

        titleField.setText(crime.title)
        solvedCheckBox.isChecked = crime.isSolved

        categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        categorySpinner.setSelection(categories.indexOf(crime.category).coerceAtLeast(0), false)

        updateUI()

        return view
    }

    override fun onStart() {
        super.onStart()

        val titleWatcher = object : TextWatcher {
            override fun beforeTextChanged(
                sequence: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                sequence: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                crime.title = sequence.toString()
            }

            override fun afterTextChanged(sequence: Editable?) {
            }
        }

        titleField.addTextChangedListener(titleWatcher)

        solvedCheckBox.setOnCheckedChangeListener { _, isChecked ->
            crime.isSolved = isChecked
        }

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                crime.category = categories[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        suspectButton.setOnClickListener {
            if (requireContext().checkSelfPermission(Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                openContactPicker()
            } else {
                contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
        }

        callButton.setOnClickListener {
            if (crime.suspectPhone.isBlank()) {
                Toast.makeText(requireContext(), R.string.no_phone, Toast.LENGTH_SHORT).show()
            } else {
                startActivity(
                    Intent(
                        Intent.ACTION_DIAL,
                        Uri.fromParts("tel", crime.suspectPhone, null)
                    )
                )
            }
        }

        reportButton.setOnClickListener {
            sendReport()
        }

        infoButton.setOnClickListener {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.fragment_container, InfoFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun openContactPicker() {
        pickContactLauncher.launch(
            Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        )
    }

    private fun readContact(contactUri: Uri) {
        val resolver = requireContext().contentResolver
        val contactCursor = resolver.query(
            contactUri,
            arrayOf(
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME
            ),
            null,
            null,
            null
        )

        contactCursor?.use { cursor ->
            if (!cursor.moveToFirst()) {
                return
            }

            val contactId = cursor.getLong(
                cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID)
            )
            val name = cursor.getString(
                cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME)
            ) ?: return

            val familyName = readFamilyName(contactId) ?: name
            if (!isAllowedByCategory(familyName)) {
                Toast.makeText(
                    requireContext(),
                    getString(
                        R.string.suspect_wrong_letter,
                        crime.category,
                        categoryRange(crime.category).let { "${it.first}–${it.last}" }
                    ),
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            var phone = ""
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + "=?",
                arrayOf(contactId.toString()),
                null
            )?.use { phoneCursor ->
                if (phoneCursor.moveToFirst()) {
                    phone = phoneCursor.getString(0) ?: ""
                }
            }

            crime.suspect = name
            crime.suspectSurname = familyName
            crime.suspectPhone = phone
            CrimeLog.add(requireContext(), getCrimeReport())
            updateUI()
        }
    }

    private fun readFamilyName(contactId: Long): String? {
        val cursor = requireContext().contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME),
            ContactsContract.Data.CONTACT_ID + "=? AND " + ContactsContract.Data.MIMETYPE + "=?",
            arrayOf(
                contactId.toString(),
                ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
            ),
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(0)
            }
        }
        return null
    }

    private fun isAllowedByCategory(name: String): Boolean {
        val firstChar = name.trim().firstOrNull()?.uppercaseChar() ?: return false
        val letter = if (firstChar == 'Ё') 'Е' else firstChar
        return letter in categoryRange(crime.category)
    }

    private fun categoryRange(category: String): CharRange {
        return when (categories.indexOf(category)) {
            0 -> 'А'..'Д'
            1 -> 'Е'..'К'
            else -> 'Л'..'Я'
        }
    }

    private fun updateUI() {
        suspectButton.text = if (crime.suspect.isBlank()) {
            getString(R.string.choose_suspect)
        } else {
            crime.suspect
        }
        callButton.isEnabled = crime.suspectPhone.isNotBlank()
    }

    private fun getCrimeReport(): String {
        val title = crime.title.ifBlank { getString(R.string.report_no_title) }
        val solved = getString(
            if (crime.isSolved) R.string.report_solved else R.string.report_unsolved
        )
        val suspect = crime.suspect.ifBlank { getString(R.string.report_no_suspect) }
        val phone = crime.suspectPhone.ifBlank { getString(R.string.report_no_phone) }

        return getString(
            R.string.crime_report,
            title,
            crime.category,
            suspect,
            phone,
            solved
        )
    }

    private fun sendReport() {
        if (crime.suspect.isBlank()) {
            Toast.makeText(requireContext(), R.string.no_suspect, Toast.LENGTH_SHORT).show()
            return
        }
        if (!isAllowedByCategory(crime.suspectSurname)) {
            Toast.makeText(
                requireContext(),
                getString(
                    R.string.suspect_wrong_letter,
                    crime.category,
                    categoryRange(crime.category).let { "${it.first}–${it.last}" }
                ),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getCrimeReport())
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.report_subject))
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.send_report)))
    }
}

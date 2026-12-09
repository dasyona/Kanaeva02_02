package com.example.kanaevad_02_02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Третий экран — результат конвертации с указанием единиц измерения.
 */
public class ThirdActivity extends AppCompatActivity {

    public static final String EXTRA_SOURCE_VALUE = "extra_source_value";
    public static final String EXTRA_SOURCE_UNIT = "extra_source_unit";
    public static final String EXTRA_RESULT_VALUE = "extra_result_value";
    public static final String EXTRA_RESULT_UNIT = "extra_result_unit";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_third);

        TextView tvSourceValue = findViewById(R.id.tvSourceValue);
        EditText etResult = findViewById(R.id.etResult);
        Button btnRegistration = findViewById(R.id.btnRegistration);

        Intent intent = getIntent();
        String sourceValue = valueOrDash(intent.getStringExtra(EXTRA_SOURCE_VALUE));
        String sourceUnit = valueOrDash(intent.getStringExtra(EXTRA_SOURCE_UNIT));
        String resultValue = valueOrDash(intent.getStringExtra(EXTRA_RESULT_VALUE));
        String resultUnit = valueOrDash(intent.getStringExtra(EXTRA_RESULT_UNIT));

        tvSourceValue.setText(sourceValue + " " + sourceUnit);
        etResult.setText(resultValue + " " + resultUnit);

        // Кнопка «Регистрация» возвращает на первый экран.
        btnRegistration.setOnClickListener(v -> {
            Intent loginIntent = new Intent(this, LoginActivity.class);
            loginIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(loginIntent);
            finish();
        });
    }

    private String valueOrDash(String value) {
        return value == null ? "—" : value;
    }
}

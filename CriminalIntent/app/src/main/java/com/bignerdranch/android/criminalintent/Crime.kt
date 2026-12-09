package com.bignerdranch.android.criminalintent

import java.util.Date
import java.util.UUID

class Crime {
    var id: UUID = UUID.randomUUID()
    var title: String = ""
    var date: Date = Date()
    var isSolved: Boolean = false
    var category: String = ""
    var suspect: String = ""
    var suspectSurname: String = ""
    var suspectPhone: String = ""
}
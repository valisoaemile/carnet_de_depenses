package com.example.carnetdedpenses.Util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatAriary(montant: Long): String {
    val symbols = DecimalFormatSymbols(Locale.FRANCE).apply {
        groupingSeparator = ' '
    }
    val formatter = DecimalFormat("#,###", symbols)
    return "${formatter.format(montant)} Ar"
}

fun formatTransactionDate(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val timeFormat = SimpleDateFormat("HH:mm", Locale.FRANCE)
    val timeStr = timeFormat.format(Date(timestamp))

    val isSameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)

    if (isSameDay) {
        return "Aujourd'hui · $timeStr"
    }

    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val isYesterday = yesterday.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)

    if (isYesterday) {
        return "Hier · $timeStr"
    }

    val dateFormat = SimpleDateFormat("dd MMM", Locale.FRANCE)
    val dateStr = dateFormat.format(Date(timestamp))
    return "$dateStr · $timeStr"
}
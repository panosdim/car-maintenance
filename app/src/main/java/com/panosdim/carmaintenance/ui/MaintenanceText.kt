package com.panosdim.carmaintenance.ui

import com.panosdim.carmaintenance.utils.getFormattedNumber

/** Formats "date • odometer" for the last time a maintenance was done. */
fun lastDoneText(date: String, odometer: String, notRecorded: String): String = when {
    date.isBlank() -> notRecorded
    odometer.isBlank() -> date
    else -> date + " \u2022 " + getFormattedNumber(odometer)
}

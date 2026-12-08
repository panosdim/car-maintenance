package com.panosdim.carmaintenance.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.panosdim.carmaintenance.R
import com.panosdim.carmaintenance.model.Car
import com.panosdim.carmaintenance.utils.getFormattedNumber
import com.panosdim.carmaintenance.utils.toFormattedString
import com.panosdim.carmaintenance.utils.toLocalDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimingBeltDetails(car: Car) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val nextTimingBeltService =
        try {
            (car.timingBelt.odometer.toInt() + 175000).toString()
        } catch (_: NumberFormatException) {
            "175000"
        }

    val nextTimingBeltDate = car.timingBelt.date
        .ifBlank { car.purchaseDate }
        .toLocalDate()
        .plusYears(10)
        .toFormattedString()

    MaintenanceCard(
        icon = Icons.Outlined.Cable,
        title = stringResource(R.string.timing_belt),
        rows = listOf(
            MaintenanceRow(
                label = stringResource(R.string.last_done),
                value = lastDoneText(
                    car.timingBelt.date,
                    car.timingBelt.odometer,
                    stringResource(R.string.not_recorded)
                )
            ),
            MaintenanceRow(
                label = stringResource(R.string.next_due),
                value = nextTimingBeltDate + " \u2022 " + getFormattedNumber(nextTimingBeltService),
                emphasize = true,
                status = dateStatus(nextTimingBeltDate)
            ),
        ),
        onClick = { scope.launch { sheetState.show() } }
    )

    UpdateCarTimingBeltDialog(bottomSheetState = sheetState, car = car)
}

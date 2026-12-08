package com.panosdim.carmaintenance.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.panosdim.carmaintenance.R
import com.panosdim.carmaintenance.model.Car
import com.panosdim.carmaintenance.utils.getFormattedNumber
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InjectorDetails(car: Car) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val nextInjectorService =
        try {
            (car.injector.odometer.toInt() + 160000).toString()
        } catch (_: NumberFormatException) {
            "160000"
        }

    MaintenanceCard(
        icon = Icons.Outlined.MonitorHeart,
        title = stringResource(R.string.injector),
        rows = listOf(
            MaintenanceRow(
                label = stringResource(R.string.last_done),
                value = lastDoneText(
                    car.injector.date,
                    car.injector.odometer,
                    stringResource(R.string.not_recorded)
                )
            ),
            MaintenanceRow(
                label = stringResource(R.string.next_due),
                value = getFormattedNumber(nextInjectorService),
                emphasize = true
            ),
        ),
        onClick = { scope.launch { sheetState.show() } }
    )

    UpdateCarInjectorDialog(bottomSheetState = sheetState, car = car)
}

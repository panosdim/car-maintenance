package com.panosdim.carmaintenance.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TireRepair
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
fun TiresDetails(car: Car) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    val nextTireSwap = car.tires.nextSwap.ifBlank {
        try {
            (car.tires.odometer.toInt() + 20000).toString()
        } catch (_: NumberFormatException) {
            "20000"
        }
    }

    val nextTireChange = car.tires.nextChange.ifBlank {
        try {
            (car.tires.odometer.toInt() + 40000).toString()
        } catch (_: NumberFormatException) {
            "40000"
        }
    }

    val swapLabel = if (car.tires.swapPerformed) {
        stringResource(R.string.swap_tires_performed)
    } else {
        stringResource(R.string.next_swap_tires)
    }

    MaintenanceCard(
        icon = Icons.Outlined.TireRepair,
        title = stringResource(R.string.tires),
        rows = listOf(
            MaintenanceRow(
                label = stringResource(R.string.last_done),
                value = lastDoneText(
                    car.tires.date,
                    car.tires.odometer,
                    stringResource(R.string.not_recorded)
                )
            ),
            MaintenanceRow(
                label = stringResource(R.string.next_change),
                value = getFormattedNumber(nextTireChange),
                emphasize = true
            ),
            MaintenanceRow(
                label = swapLabel,
                value = getFormattedNumber(nextTireSwap),
                emphasize = !car.tires.swapPerformed
            ),
        ),
        onClick = { scope.launch { sheetState.show() } }
    )

    UpdateCarTiresDialog(bottomSheetState = sheetState, car = car)
}

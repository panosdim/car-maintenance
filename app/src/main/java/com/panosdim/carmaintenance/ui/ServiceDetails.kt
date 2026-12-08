package com.panosdim.carmaintenance.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CarRepair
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
fun ServiceDetails(car: Car) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    MaintenanceCard(
        icon = Icons.Outlined.CarRepair,
        title = stringResource(R.string.service),
        rows = listOf(
            MaintenanceRow(
                label = stringResource(R.string.last_done),
                value = lastDoneText(
                    car.service.date,
                    car.service.odometer,
                    stringResource(R.string.not_recorded)
                )
            ),
            MaintenanceRow(
                label = stringResource(R.string.next_due),
                value = getFormattedNumber(car.service.nextService),
                emphasize = true
            ),
        ),
        onClick = { scope.launch { sheetState.show() } }
    )

    UpdateCarServiceDialog(bottomSheetState = sheetState, car = car)
}

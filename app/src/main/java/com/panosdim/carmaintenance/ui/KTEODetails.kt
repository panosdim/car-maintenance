package com.panosdim.carmaintenance.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NoCrash
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.panosdim.carmaintenance.R
import com.panosdim.carmaintenance.model.Car
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KTEODetails(car: Car) {
    val scope = rememberCoroutineScope()
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val notRecorded = stringResource(R.string.not_recorded)

    MaintenanceCard(
        icon = Icons.Outlined.NoCrash,
        title = stringResource(R.string.kteo),
        rows = listOf(
            MaintenanceRow(
                label = stringResource(R.string.kteo),
                value = car.kteo.date.ifBlank { notRecorded },
                emphasize = true,
                status = dateStatus(car.kteo.date)
            ),
            MaintenanceRow(
                label = stringResource(R.string.exhaust_card),
                value = car.kteo.exhaustCard.ifBlank { notRecorded },
                emphasize = true,
                status = dateStatus(car.kteo.exhaustCard)
            ),
        ),
        onClick = { scope.launch { sheetState.show() } }
    )

    UpdateCarKTEODialog(bottomSheetState = sheetState, car = car)
}

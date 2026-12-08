package com.panosdim.carmaintenance.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.panosdim.carmaintenance.LoginActivity
import com.panosdim.carmaintenance.MainViewModel
import com.panosdim.carmaintenance.R
import com.panosdim.carmaintenance.model.Car
import com.panosdim.carmaintenance.model.Response
import com.panosdim.carmaintenance.onComplete
import com.panosdim.carmaintenance.paddingLarge
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: MainViewModel = viewModel()
    val carsResponse =
        viewModel.cars.collectAsStateWithLifecycle(initialValue = Response.Loading)
    var cars by remember { mutableStateOf(emptyList<Car>()) }
    var isLoading by remember { mutableStateOf(false) }

    // ID of the car currently shown. Survives configuration changes.
    var selectedCarId by rememberSaveable { mutableStateOf<String?>(null) }
    // Ids known before the last update, used to jump to a newly added car.
    var knownCarIds by remember { mutableStateOf<Set<String>?>(null) }

    val pagerState = rememberPagerState(pageCount = { cars.size })
    var carMenuExpanded by remember { mutableStateOf(false) }
    var openDeleteDialog by remember { mutableStateOf(false) }

    val newCarSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val updateCarSheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    when (val response = carsResponse.value) {
        is Response.Success -> {
            isLoading = false
            cars = response.data
        }

        is Response.Error -> {
            LaunchedEffect(response) {
                Toast.makeText(context, response.errorMessage, Toast.LENGTH_SHORT).show()
            }
            isLoading = false
        }

        is Response.Loading -> {
            isLoading = true
        }
    }

    // Keep the selected car in sync when the list changes (add / update / delete).
    LaunchedEffect(cars, isLoading) {
        if (isLoading) return@LaunchedEffect
        if (cars.isEmpty()) {
            selectedCarId = null
            knownCarIds = emptySet()
            return@LaunchedEffect
        }
        val ids = cars.mapNotNull { it.id }.toSet()
        val previousIds = knownCarIds
        val newCarId = previousIds?.let { (ids - it).firstOrNull() }
        knownCarIds = ids

        val targetId = newCarId ?: selectedCarId?.takeIf { it in ids } ?: cars.first().id
        selectedCarId = targetId
        val index = cars.indexOfFirst { it.id == targetId }.coerceAtLeast(0)
        if (pagerState.currentPage != index) {
            if (newCarId != null) pagerState.animateScrollToPage(index)
            else pagerState.scrollToPage(index)
        }
    }

    // Update the selection when the user swipes.
    val currentCars by rememberUpdatedState(cars)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            currentCars.getOrNull(page)?.let { selectedCarId = it.id }
        }
    }

    val selectedCar = cars.getOrNull(pagerState.currentPage)

    if (isLoading) {
        ProgressBar()
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (selectedCar == null) {
                            Text(stringResource(id = R.string.app_name))
                        } else {
                            Box {
                                TextButton(onClick = { carMenuExpanded = true }) {
                                        Column {
                                            Text(
                                                text = selectedCar.name,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (selectedCar.purchaseDate.isNotBlank()) {
                                                Text(
                                                    text = selectedCar.purchaseDate,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Icon(
                                            Icons.Filled.ArrowDropDown,
                                            contentDescription = stringResource(id = R.string.car_selection),
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                }
                                DropdownMenu(
                                    expanded = carMenuExpanded,
                                    onDismissRequest = { carMenuExpanded = false }
                                ) {
                                    cars.forEachIndexed { index, car ->
                                        DropdownMenuItem(
                                            text = { Text(car.name) },
                                            leadingIcon = {
                                                Icon(Icons.Outlined.DirectionsCar, contentDescription = null)
                                            },
                                            trailingIcon = {
                                                if (index == pagerState.currentPage) {
                                                    Icon(Icons.Filled.Check, contentDescription = null)
                                                }
                                            },
                                            onClick = {
                                                carMenuExpanded = false
                                                scope.launch { pagerState.animateScrollToPage(index) }
                                            }
                                        )
                                    }
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text(stringResource(id = R.string.add_new_car)) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Add, contentDescription = null)
                                        },
                                        onClick = {
                                            carMenuExpanded = false
                                            scope.launch { newCarSheetState.show() }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (selectedCar != null) {
                            IconButton(onClick = { scope.launch { updateCarSheetState.show() } }) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = stringResource(id = R.string.edit_car)
                                )
                            }
                            IconButton(onClick = { openDeleteDialog = true }) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = stringResource(id = R.string.delete_car)
                                )
                            }
                        }
                        IconButton(onClick = {
                            context.unregisterReceiver(onComplete)
                            viewModel.signOut()
                            Firebase.auth.signOut()

                            val intent = Intent(context, LoginActivity::class.java)
                            intent.flags =
                                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            context.startActivity(intent)
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = stringResource(id = R.string.logout)
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (cars.isEmpty()) {
                    EmptyCars(onAddCar = { scope.launch { newCarSheetState.show() } })
                } else {
                    HorizontalPager(
                        state = pagerState,
                        key = { index -> cars.getOrNull(index)?.id ?: index },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalAlignment = Alignment.Top
                    ) { page ->
                        cars.getOrNull(page)?.let { CarDetails(it) }
                    }
                    if (cars.size > 1) {
                        PageIndicator(
                            pageCount = cars.size,
                            currentPage = pagerState.currentPage,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(paddingLarge)
                        )
                    }
                }
            }
        }

        AddNewCarDialog(bottomSheetState = newCarSheetState)

        selectedCar?.let { car ->
            UpdateCarDialog(bottomSheetState = updateCarSheetState, car = car)

            if (openDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { openDeleteDialog = false },
                    title = { Text(text = stringResource(id = R.string.delete_car_dialog_title)) },
                    text = {
                        Text(
                            stringResource(id = R.string.delete_car_dialog_description, car.name)
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            openDeleteDialog = false
                            viewModel.deleteCar(car)
                            Toast.makeText(context, R.string.delete_toast, Toast.LENGTH_LONG)
                                .show()
                        }) {
                            Text(stringResource(id = R.string.confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { openDeleteDialog = false }) {
                            Text(stringResource(id = R.string.dismiss))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyCars(onAddCar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Outlined.DirectionsCar,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(paddingLarge))
        Text(
            text = stringResource(id = R.string.no_items),
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(paddingLarge * 2))
        Button(
            onClick = onAddCar,
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(id = R.string.add_new_car))
        }
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(pageCount) { index ->
            val color by animateColorAsState(
                if (index == currentPage) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
                label = "pageIndicator"
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

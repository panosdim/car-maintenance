package com.panosdim.carmaintenance.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CarRepair
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.panosdim.carmaintenance.R
import com.panosdim.carmaintenance.ui.theme.CarMaintenanceTheme
import com.panosdim.carmaintenance.utils.toLocalDate
import java.time.LocalDate

enum class MaintenanceStatus { OK, DUE_SOON, OVERDUE }

/** A single "label ... value" line inside a [MaintenanceCard]. */
data class MaintenanceRow(
    val label: String,
    val value: String,
    val emphasize: Boolean = false,
    val status: MaintenanceStatus? = null,
)

/**
 * Status of a date-based deadline. Uses the same one-week warning window as
 * the expiry notification in ExpiredWorker.
 */
fun dateStatus(date: String): MaintenanceStatus? {
    if (date.isBlank()) return null
    val deadline = date.toLocalDate()
    val today = LocalDate.now()
    return when {
        deadline.isBefore(today) -> MaintenanceStatus.OVERDUE
        deadline.minusWeeks(1).isBefore(today) -> MaintenanceStatus.DUE_SOON
        else -> MaintenanceStatus.OK
    }
}

/** Returns the most severe status, or null if none are known. */
fun worstStatus(vararg statuses: MaintenanceStatus?): MaintenanceStatus? =
    statuses.filterNotNull().maxByOrNull { it.ordinal }

@Composable
private fun MaintenanceStatus.color(): Color = when (this) {
    MaintenanceStatus.OK -> MaterialTheme.colorScheme.primary
    MaintenanceStatus.DUE_SOON -> MaterialTheme.colorScheme.tertiary
    MaintenanceStatus.OVERDUE -> MaterialTheme.colorScheme.error
}

@Composable
fun MaintenanceCard(
    icon: ImageVector,
    title: String,
    rows: List<MaintenanceRow>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    status: MaintenanceStatus? = worstStatus(*rows.map { it.status }.toTypedArray()),
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: icon, title, status badge, edit hint
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                status?.let { StatusBadge(it) }
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(18.dp)
                )
            }

            Spacer(Modifier.size(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = row.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = row.value,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (row.emphasize) FontWeight.Bold else FontWeight.Normal,
                            color = row.status
                                ?.takeIf { it != MaintenanceStatus.OK }
                                ?.color()
                                ?: MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: MaintenanceStatus) {
    val color = status.color()
    val (icon, label) = when (status) {
        MaintenanceStatus.OK -> Icons.Filled.CheckCircle to stringResource(R.string.status_ok)
        MaintenanceStatus.DUE_SOON -> Icons.Filled.Warning to stringResource(R.string.status_due_soon)
        MaintenanceStatus.OVERDUE -> Icons.Filled.Error to stringResource(R.string.status_overdue)
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@Preview(name = "Maintenance cards")
@Composable
private fun MaintenanceCardPreview() {
    CarMaintenanceTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MaintenanceCard(
                icon = Icons.Outlined.CarRepair,
                title = "Service",
                rows = listOf(
                    MaintenanceRow("Last", "10-01-2024 • 85.000 km"),
                    MaintenanceRow("Next", "95.000 km", emphasize = true),
                ),
                onClick = {}
            )
            MaintenanceCard(
                icon = Icons.Outlined.CarRepair,
                title = "KTEO",
                rows = listOf(
                    MaintenanceRow("KTEO", "02-02-2026", status = MaintenanceStatus.OK),
                    MaintenanceRow("Exhaust", "01-01-2024", status = MaintenanceStatus.OVERDUE),
                ),
                onClick = {}
            )
        }
    }
}

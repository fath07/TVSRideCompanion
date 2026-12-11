package dev.tvsopen.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.tvsopen.nav.NavShortCodes
import dev.tvsopen.protocol.VehicleModel
import dev.tvsopen.session.ConnectionState1
import dev.tvsopen.session.HudState
import dev.tvsopen.session.Session
import dev.tvsopen.session.Telemetry
import dev.tvsopen.transport.ConnectionState
import dev.tvsopen.transport.label
import java.util.Locale

@Composable
internal fun SessionRideDashboard(connection: ConnectionState1, vehicleModel: VehicleModel) {
    val telemetry by Session.telemetry.collectAsStateWithLifecycle()
    val hud by Session.hud.collectAsStateWithLifecycle()
    RideDashboard(dashboardState(connection, vehicleModel, telemetry, hud))
}

internal fun dashboardState(
    connection: ConnectionState1,
    vehicleModel: VehicleModel,
    telemetry: Telemetry,
    hud: HudState,
): DashboardState = DashboardState(
    connected = connection.state == ConnectionState.CONNECTED,
    connectionLabel = connection.state.label,
    scooterName = vehicleModel.displayName,
    speedKmh = telemetry.speedKmh,
    fuelBars = telemetry.fuelBars,
    odometerKm = telemetry.odometerKm,
    tripKm = telemetry.connectedDistanceKm(),
    engineTempC = telemetry.engineTempC,
    engineRpm = telemetry.engineRpm,
    nav = if (hud.active) {
        NavPreview(
            arrow = dashboardArrow(hud.pictogramId),
            distance = formatDistance(hud.distanceMeters),
            line1 = hud.instructionTitle?.takeIf { it.isNotBlank() } ?: "—",
            line2 = hud.street?.takeIf { it.isNotBlank() } ?: "—",
        )
    } else {
        null
    },
)

internal fun dashboardArrow(pictogramId: Int?): NavArrow? =
    when (NavShortCodes.uiArrow(pictogramId)) {
        "\u2191" -> NavArrow.STRAIGHT
        "\u2190" -> NavArrow.LEFT
        "\u2192" -> NavArrow.RIGHT
        "\u2196" -> NavArrow.SLIGHT_LEFT
        "\u2197" -> NavArrow.SLIGHT_RIGHT
        "\u21A9" -> NavArrow.U_TURN
        else -> null
    }

private fun formatDistance(meters: Int): String = when {
    meters < 0 -> "—"
    meters >= 1000 -> String.format(Locale.US, "%.1f km", meters / 1000.0)
    else -> "$meters m"
}

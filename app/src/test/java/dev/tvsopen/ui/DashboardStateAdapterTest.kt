package dev.tvsopen.ui

import dev.tvsopen.protocol.VehicleModel
import dev.tvsopen.session.ConnectionState1
import dev.tvsopen.session.HudState
import dev.tvsopen.session.Telemetry
import dev.tvsopen.transport.ConnectionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardStateAdapterTest {
    @Test
    fun emptySessionDoesNotInventTelemetryOrNavigation() {
        val state = dashboardState(
            ConnectionState1(),
            VehicleModel.UNKNOWN,
            Telemetry(),
            HudState(),
        )

        assertFalse(state.connected)
        assertEquals("Unknown SmartXonnect vehicle", state.scooterName)
        assertNull(state.speedKmh)
        assertNull(state.fuelBars)
        assertNull(state.odometerKm)
        assertNull(state.tripKm)
        assertNull(state.engineTempC)
        assertNull(state.engineRpm)
        assertNull(state.nav)
    }

    @Test
    fun liveSessionValuesAndHudAreMappedWithoutFuelPercentOrGuessedArrow() {
        val state = dashboardState(
            ConnectionState1(ConnectionState.CONNECTED, VehicleModel.NTORQ_125_RACE),
            VehicleModel.NTORQ_125_RACE,
            Telemetry(
                speedKmh = 64,
                odometerKm = 1234.5,
                fuelBars = 4,
                engineTempC = 88,
                engineRpm = 4100,
                odometerAtConnectKm = 1230.0,
            ),
            HudState(
                active = true,
                instructionTitle = "Turn right",
                street = "Jalan Besar",
                distanceMeters = 550,
                pictogramId = 999,
            ),
        )

        assertTrue(state.connected)
        assertEquals(64, state.speedKmh)
        assertEquals(4, state.fuelBars)
        assertEquals(1234.5, state.odometerKm!!, 0.0)
        assertEquals(4.5, state.tripKm!!, 0.0)
        assertEquals(88, state.engineTempC)
        assertEquals(4100, state.engineRpm)
        assertEquals("550 m", state.nav?.distance)
        assertEquals("Turn right", state.nav?.line1)
        assertEquals("Jalan Besar", state.nav?.line2)
        assertNull(state.nav?.arrow)
    }

    @Test
    fun missingNavigationDistanceRemainsAnEmDashAndKnownArrowIsMapped() {
        val state = dashboardState(
            ConnectionState1(),
            VehicleModel.DEFAULT_MODEL,
            Telemetry(),
            HudState(active = true, pictogramId = 0),
        )

        assertEquals("—", state.nav?.distance)
        assertEquals(NavArrow.LEFT, state.nav?.arrow)
        assertEquals("—", state.nav?.line1)
        assertEquals("—", state.nav?.line2)
    }
}

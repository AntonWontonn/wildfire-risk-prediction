package com.wildfire.tracker.service;

import com.wildfire.tracker.model.RiskZone;
import com.wildfire.tracker.model.WeatherData;

import java.io.IOException;
import java.util.List;

public class RiskZoneServiceTest {

    public static void main(String[] args) {

        WeatherService fakeWeatherService = new WeatherService() {

            @Override
            public WeatherData getCurrentWeather(double lat, double lng)
                    throws IOException {

                if (lat == 34.2367) {
                    throw new IOException("Simulated weather API failure");
                }

                return new WeatherData(
                        95, 15, 25, 30, 0,
                        "2026-12-26T12:00");
            }
        };

        RiskZoneService service = new RiskZoneService(fakeWeatherService);

        List<RiskZone> zones = service.getAllRiskZones();

        assertTrue(zones.size() == 7,
                "All seven zones are returned");

        RiskZone failedZone = zones.get(0);

        assertTrue(failedZone.getRiskPct() == null,
                "Failed zone has no fabricated score");

        assertTrue("Unavailable".equals(failedZone.getRiskLevel()),
                "Failed zone is marked unavailable");

        assertTrue(failedZone.getTempF() == null,
                "Missing temperature remains null");

        assertTrue(failedZone.getHumidityPct() == null,
                "Missing humidity remains null");

        assertTrue(failedZone.getWindMph() == null,
                "Missing wind speed remains null");

        for (int i = 1; i < zones.size(); i++) {

            RiskZone zone = zones.get(i);

            assertTrue(
                    Integer.valueOf(67).equals(zone.getRiskPct()),
                    "Valid score calculated for " + zone.getName());
        }
    }

    private static void assertTrue(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }

        System.out.println("PASS: " + message);
    }
}

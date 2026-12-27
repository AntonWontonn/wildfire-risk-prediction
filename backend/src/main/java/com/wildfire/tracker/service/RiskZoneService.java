
package com.wildfire.tracker.service;

import com.wildfire.tracker.model.RiskZone;
import com.wildfire.tracker.model.WeatherData;
import com.wildfire.tracker.prediction.WildfireRiskModel;
import com.wildfire.tracker.prediction.FosbergModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RiskZoneService {

        private final WeatherService weatherService;
        private final WildfireRiskModel riskModel = new FosbergModel();

        public RiskZoneService() {
                this(new WeatherService());
        }

        public RiskZoneService(WeatherService weatherService) {
                this.weatherService = weatherService;
        }

        public List<RiskZone> getAllRiskZones() {

                List<RiskZone> zones = new ArrayList<>();

                zones.add(buildLiveZone(
                                "ca-001",
                                "Angeles Foothills",
                                "Los Angeles County",
                                34.2367,
                                -118.4319));

                zones.add(buildLiveZone(
                                "ca-002",
                                "Feather River Canyon",
                                "Butte County",
                                39.7285,
                                -121.6169));

                zones.add(buildLiveZone(
                                "ca-003",
                                "Cleveland National Forest",
                                "San Diego County",
                                33.0587,
                                -116.7739));

                zones.add(buildLiveZone(
                                "ca-004",
                                "Sequoia Foothills",
                                "Tulare County",
                                36.4864,
                                -118.5658));

                zones.add(buildLiveZone(
                                "ca-005",
                                "Sonoma Wine Country",
                                "Sonoma County",
                                38.5780,
                                -122.9888));

                zones.add(buildLiveZone(
                                "ca-006",
                                "Shasta Canyon",
                                "Shasta County",
                                40.7909,
                                -122.3928));

                zones.add(buildLiveZone(
                                "ca-007",
                                "Santa Ana Foothills",
                                "Riverside County",
                                33.7175,
                                -117.0242));

                return Collections.unmodifiableList(zones);
        }

        private RiskZone buildLiveZone(
                        String id,
                        String name,
                        String county,
                        double lat,
                        double lng) {

                try {
                        WeatherData weather = weatherService.getCurrentWeather(lat, lng);

                        double calculatedRisk = riskModel.calculateRisk(weather);

                        int riskScore = (int) Math.round(calculatedRisk);

                        return new RiskZone(
                                        id,
                                        name,
                                        county,
                                        lat,
                                        lng,
                                        riskScore,
                                        riskLevelFor(riskScore),
                                        (int) Math.round(weather.getTemperatureF()),
                                        weather.getHumidityPct(),
                                        (int) Math.round(weather.getWindMph()),
                                        null, // drySpellDays
                                        weather.getObservationTime(),
                                        "Fosberg Fire Weather Index calculated using Open-Meteo weather data.");

                } catch (Exception e) {

                        System.err.println(
                                        "Unable to calculate fire danger for "
                                                        + name
                                                        + ": "
                                                        + e.getMessage());

                        return new RiskZone(
                                        id,
                                        name,
                                        county,
                                        lat,
                                        lng,
                                        null,
                                        "Unavailable",
                                        null,
                                        null,
                                        null,
                                        null, // drySpellDays
                                        "",
                                        "Weather data temporarily unavailable.");
                }
        }

        private String riskLevelFor(int riskPct) {
                if (riskPct >= 75)
                        return "Extreme";
                if (riskPct >= 50)
                        return "High";
                if (riskPct >= 25)
                        return "Moderate";
                return "Low";
        }
}

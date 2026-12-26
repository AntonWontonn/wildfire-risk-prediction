
package com.wildfire.tracker.prediction;

import com.wildfire.tracker.model.WeatherData;

public class FosbergModelTest {
        private static void assertInvalidWeather(
                        WildfireRiskModel model,
                        WeatherData weather,
                        String message) {

                boolean exceptionThrown = false;

                try {
                        model.calculateRisk(weather);
                } catch (IllegalArgumentException e) {
                        exceptionThrown = true;
                }

                assertTrue(exceptionThrown, message);
        }

        public static void main(String[] args) {

                WildfireRiskModel model = new FosbergModel();

                WeatherData weather = new WeatherData(
                                95, 15, 25, 30, 0,
                                "2026-12-26T12:00");

                double risk = model.calculateRisk(weather);

                assertTrue(
                                Math.abs(risk - 66.8183) < 0.001,
                                "Baseline FFWI calculation");

                System.out.println("FFWI: " + risk);

                WeatherData humidWeather = new WeatherData(
                                95, 80, 25, 30, 0,
                                "2026-12-26T12:00");

                double humidRisk = model.calculateRisk(humidWeather);

                assertTrue(
                                humidRisk < risk,
                                "Higher humidity reduces fire danger");

                WeatherData windyWeather = new WeatherData(
                                95, 15, 40, 30, 0,
                                "2026-12-26T12:00");

                double windyRisk = model.calculateRisk(windyWeather);

                assertTrue(
                                windyRisk > risk,
                                "Stronger wind increases fire danger");

                WeatherData invalidWeather = new WeatherData(
                                95, 120, 25, 30, 0,
                                "2026-12-26T12:00");

                boolean exceptionThrown = false;

                try {
                        model.calculateRisk(invalidWeather);
                } catch (IllegalArgumentException e) {
                        exceptionThrown = true;
                }

                assertTrue(
                                exceptionThrown,
                                "Invalid humidity is rejected");

                assertTrue(
                                exceptionThrown,
                                "Invalid humidity is rejected");
                int[] humidityValues = { 0, 5, 9, 10, 11, 49, 50, 51, 80, 100 };

                for (int humidity : humidityValues) {

                        WeatherData boundaryWeather = new WeatherData(
                                        95, humidity, 25, 30, 0,
                                        "2026-12-26T12:00");

                        double score = model.calculateRisk(boundaryWeather);

                        assertTrue(
                                        Double.isFinite(score) && score >= 0 && score <= 100,
                                        "Valid FFWI at humidity " + humidity + "%");

                        System.out.println("FFWI: " + score);
                }
                WeatherData extremeWeather = new WeatherData(
                                110, 5, 100, 120, 0,
                                "2026-12-26T12:00");

                assertTrue(
                                model.calculateRisk(extremeWeather) == 100,
                                "Extreme FFWI is capped at 100");

                WeatherData calmWeather = new WeatherData(
                                95, 15, 0, 0, 0,
                                "2026-12-26T12:00");

                double calmRisk = model.calculateRisk(calmWeather);

                assertTrue(
                                calmRisk > 0 && calmRisk < risk,
                                "Zero wind produces a valid lower FFWI");
                assertInvalidWeather(
                                model,
                                new WeatherData(95, -5, 25, 30, 0, ""),
                                "Negative humidity is rejected");

                assertInvalidWeather(
                                model,
                                new WeatherData(95, 15, -10, 30, 0, ""),
                                "Negative wind is rejected");

                assertInvalidWeather(
                                model,
                                new WeatherData(Double.NaN, 15, 25, 30, 0, ""),
                                "Invalid temperature is rejected");

                assertInvalidWeather(
                                model,
                                null,
                                "Null weather is rejected");
        }


    private static void assertTrue(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }

        System.out.println("PASS: " + message);
    }
}

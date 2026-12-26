package com.wildfire.tracker.prediction;

import com.wildfire.tracker.model.WeatherData;

public class FosbergModel implements WildfireRiskModel {

    private double calculateMoisture(double t, double h) {

        if (h < 10) {
            return 0.03229 + 0.281073 * h
                    - 0.000578 * h * t;

        } else if (h <= 50) {
            return 2.22749 + 0.160107 * h
                    - 0.01478 * t;

        } else {
            return 21.0606 + 0.005565 * h * h
                    - 0.00035 * h * t
                    - 0.483199 * h;
        }
    }

    private double calculateDamping(double m) {

        m = Math.max(0, Math.min(30, m));

        double r = m / 30.0;

        return 1 - 2 * r
                + 1.5 * r * r
                - 0.5 * r * r * r;
    }

    private void validateWeather(WeatherData weather) {

        if (weather == null) {
            throw new IllegalArgumentException(
                    "Weather data cannot be null");
        }

        double t = weather.getTemperatureF();
        double h = weather.getHumidityPct();
        double u = weather.getWindMph();

        if (!Double.isFinite(t)) {
            throw new IllegalArgumentException(
                    "Invalid temperature");
        }

        if (h < 0 || h > 100) {
            throw new IllegalArgumentException(
                    "Invalid humidity");
        }

        if (!Double.isFinite(u) || u < 0) {
            throw new IllegalArgumentException(
                    "Invalid wind speed");
        }
    }

    @Override
    public double calculateRisk(WeatherData weather) {

        validateWeather(weather);

        double t = weather.getTemperatureF();
        double h = weather.getHumidityPct();
        double u = weather.getWindMph();

        double m = calculateMoisture(t, h);
        double eta = calculateDamping(m);

        double ffwi = eta * Math.sqrt(1 + u * u) / 0.3002;

        return Math.max(0, Math.min(100, ffwi));
    }

}

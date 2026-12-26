package com.wildfire.tracker.prediction;

import com.wildfire.tracker.model.WeatherData;

public interface WildfireRiskModel {

    double calculateRisk(WeatherData weather);

}

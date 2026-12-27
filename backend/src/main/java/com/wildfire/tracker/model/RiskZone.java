package com.wildfire.tracker.model;

/**
 * Represents a weather-based wildfire danger assessment
 * for a location in California.
 * Kept as a plain POJO so it can be hand-serialized to JSON
 * with no external dependencies (see ApiServer#toJson).
 */
public class RiskZone {
    private final String id;
    private final String name;
    private final String county;
    private final double lat;
    private final double lng;
    private final Integer riskPct; // FFWI score, 0-100, or null if unavailable
    private final String riskLevel; // "Low", "Moderate", "High", "Extreme", "Unavailable"
    private final Integer tempF;
    private final Integer humidityPct;
    private final Integer windMph;
    private final Integer drySpellDays;    // consecutive days without meaningful rain
    private final String lastUpdate;   // ISO-8601 timestamp
    private final String summary;

    public RiskZone(String id, String name, String county, double lat, double lng,
                     Integer riskPct, String riskLevel,Integer tempF,Integer humidityPct, Integer windMph,
                     Integer drySpellDays, String lastUpdate, String summary) {
        this.id = id;
        this.name = name;
        this.county = county;
        this.lat = lat;
        this.lng = lng;
        this.riskPct = riskPct;
        this.riskLevel = riskLevel;
        this.tempF = tempF;
        this.humidityPct = humidityPct;
        this.windMph = windMph;
        this.drySpellDays = drySpellDays;
        this.lastUpdate = lastUpdate;
        this.summary = summary;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCounty() { return county; }
    public double getLat() { return lat; }
    public double getLng() { return lng; }

    public Integer getRiskPct() {return riskPct; }
    public String getRiskLevel() { return riskLevel; }
    public Integer getTempF() {return tempF; }
    public Integer getHumidityPct() {return humidityPct; }
    public Integer getWindMph() {return windMph; }
    public Integer getDrySpellDays() { return drySpellDays; }
    public String getLastUpdate() { return lastUpdate; }
    public String getSummary() { return summary; }
}

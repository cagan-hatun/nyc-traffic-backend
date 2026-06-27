package com.trafficanalysis.backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RouteRequest {

    @JsonProperty("origin_name")
    private String originName;

    @JsonProperty("origin_lat")
    private double originLat;

    @JsonProperty("origin_lon")
    private double originLon;

    @JsonProperty("dest_name")
    private String destName;

    @JsonProperty("dest_lat")
    private double destLat;

    @JsonProperty("dest_lon")
    private double destLon;

    @JsonProperty("travel_date")
    private String travelDate;

    @JsonProperty("travel_hour")
    private int travelHour;

    public String getOriginName() { return originName; }
    public void setOriginName(String originName) { this.originName = originName; }

    public double getOriginLat() { return originLat; }
    public void setOriginLat(double originLat) { this.originLat = originLat; }

    public double getOriginLon() { return originLon; }
    public void setOriginLon(double originLon) { this.originLon = originLon; }

    public String getDestName() { return destName; }
    public void setDestName(String destName) { this.destName = destName; }

    public double getDestLat() { return destLat; }
    public void setDestLat(double destLat) { this.destLat = destLat; }

    public double getDestLon() { return destLon; }
    public void setDestLon(double destLon) { this.destLon = destLon; }

    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }

    public int getTravelHour() { return travelHour; }
    public void setTravelHour(int travelHour) { this.travelHour = travelHour; }
}

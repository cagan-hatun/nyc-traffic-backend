package com.trafficanalysis.backend.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "search_history")
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String originName;
    private Double originLat;
    private Double originLon;
    private String destName;
    private Double destLat;
    private Double destLon;
    private String travelDate;
    private Integer travelHour;
    private Double riskMultiplier;
    private Double overallScore;
    private String verdict;

    @CreationTimestamp
    private LocalDateTime searchedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOriginName() { return originName; }
    public void setOriginName(String originName) { this.originName = originName; }

    public Double getOriginLat() { return originLat; }
    public void setOriginLat(Double originLat) { this.originLat = originLat; }

    public Double getOriginLon() { return originLon; }
    public void setOriginLon(Double originLon) { this.originLon = originLon; }

    public String getDestName() { return destName; }
    public void setDestName(String destName) { this.destName = destName; }

    public Double getDestLat() { return destLat; }
    public void setDestLat(Double destLat) { this.destLat = destLat; }

    public Double getDestLon() { return destLon; }
    public void setDestLon(Double destLon) { this.destLon = destLon; }

    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }

    public Integer getTravelHour() { return travelHour; }
    public void setTravelHour(Integer travelHour) { this.travelHour = travelHour; }

    public Double getRiskMultiplier() { return riskMultiplier; }
    public void setRiskMultiplier(Double riskMultiplier) { this.riskMultiplier = riskMultiplier; }

    public Double getOverallScore() { return overallScore; }
    public void setOverallScore(Double overallScore) { this.overallScore = overallScore; }

    public String getVerdict() { return verdict; }
    public void setVerdict(String verdict) { this.verdict = verdict; }

    public LocalDateTime getSearchedAt() { return searchedAt; }
    public void setSearchedAt(LocalDateTime searchedAt) { this.searchedAt = searchedAt; }
}

package com.trafficanalysis.backend.controller;

import com.trafficanalysis.backend.model.RouteRequest;
import com.trafficanalysis.backend.model.SearchHistory;
import com.trafficanalysis.backend.service.FastApiService;
import com.trafficanalysis.backend.service.SearchHistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TrafficController {

    private final FastApiService fastApiService;
    private final SearchHistoryService searchHistoryService;
    private final DataSource dataSource;

    public TrafficController(FastApiService fastApiService, SearchHistoryService searchHistoryService,
                             DataSource dataSource) {
        this.fastApiService = fastApiService;
        this.searchHistoryService = searchHistoryService;
        this.dataSource = dataSource;
    }

    @PostMapping("/route-risk")
    public Map<String, Object> getRouteRisk(@RequestBody RouteRequest request) {
        Map<String, Object> result = fastApiService.getRouteRisk(request);

        SearchHistory history = new SearchHistory();
        history.setOriginName(request.getOriginName());
        history.setOriginLat(request.getOriginLat());
        history.setOriginLon(request.getOriginLon());
        history.setDestName(request.getDestName());
        history.setDestLat(request.getDestLat());
        history.setDestLon(request.getDestLon());
        history.setTravelDate(request.getTravelDate());
        history.setTravelHour(request.getTravelHour());

        if (result != null) {
            Object rm = result.get("risk_multiplier");
            if (rm instanceof Number n) history.setRiskMultiplier(n.doubleValue());

            Object os = result.get("overall_score");
            if (os instanceof Number n) history.setOverallScore(n.doubleValue());

            Object v = result.get("verdict");
            if (v instanceof String s) history.setVerdict(s);
        }

        searchHistoryService.save(history);
        return result;
    }

    @GetMapping("/search-history")
    public List<SearchHistory> getSearchHistory() {
        return searchHistoryService.getLast10();
    }

    @GetMapping("/forecast/next7")
    public List<Map<String, Object>> getNext7Forecast() {
        return fastApiService.getNext7Forecast();
    }

    @GetMapping("/forecast/next90")
    public List<Map<String, Object>> getNext90Forecast() {
        return fastApiService.getNext90Forecast();
    }

    @GetMapping("/grid-stats")
    public List<Map<String, Object>> getGridStats() {
        return fastApiService.getGridStats();
    }

    @GetMapping("/temporal-factors")
    public Map<String, Object> getTemporalFactors() {
        return fastApiService.getTemporalFactors();
    }

    @GetMapping("/hourly-risk")
    public List<Map<String, Object>> getHourlyRisk() {
        return fastApiService.getHourlyRisk();
    }

    @GetMapping("/season-crash-stats")
    public ResponseEntity<Map<String, Object>> seasonCrashStats() {
        return ResponseEntity.ok(fastApiService.getSeasonCrashStats());
    }

    @GetMapping("/hourly-grid-stats")
    public ResponseEntity<Map<String, Object>> hourlyGridStats() {
        return ResponseEntity.ok(fastApiService.getHourlyGridStats());
    }

    @GetMapping("/health-check")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> services = new HashMap<>();

        services.put("springboot", Map.of("ok", true, "latency_ms", 0));

        long t0 = System.currentTimeMillis();
        try (Connection conn = dataSource.getConnection();
             Statement st = conn.createStatement()) {
            st.executeQuery("SELECT 1");
            long latency = System.currentTimeMillis() - t0;
            services.put("postgres", Map.of("ok", true, "latency_ms", latency));
        } catch (Exception e) {
            String msg = e.getMessage() == null ? "DB hatası"
                    : e.getMessage().substring(0, Math.min(120, e.getMessage().length()));
            services.put("postgres", Map.of("ok", false, "latency_ms", -1, "message", msg));
        }

        Map<String, Object> fastApiData = fastApiService.getHealthCheck();
        boolean fastApiOk = Boolean.TRUE.equals(fastApiData.get("fastapi_ok"));
        Object fastApiLatency = fastApiData.getOrDefault("fastapi_latency_ms", -1);
        services.put("fastapi", Map.of("ok", fastApiOk, "latency_ms", fastApiOk ? fastApiLatency : -1));

        if (fastApiData.get("services") instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> externalServices = (Map<String, Object>) fastApiData.get("services");
            services.putAll(externalServices);
        } else {
            services.put("nominatim", Map.of("ok", false, "latency_ms", -1, "message", "FastAPI erişilemez"));
            services.put("tomtom",    Map.of("ok", false, "latency_ms", -1, "message", "FastAPI erişilemez"));
            services.put("openmeteo", Map.of("ok", false, "latency_ms", -1, "message", "FastAPI erişilemez"));
        }

        result.put("services", services);
        result.put("timestamp", System.currentTimeMillis() / 1000);
        return ResponseEntity.ok(result);
    }
}

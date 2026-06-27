package com.trafficanalysis.backend.service;

import com.trafficanalysis.backend.model.RouteRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FastApiService {

    private final RestClient restClient;

    public FastApiService(@Value("${fastapi.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public Map<String, Object> getRouteRisk(RouteRequest request) {
        return restClient.post()
                .uri("/route-risk")
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getNext90Forecast() {
        return restClient.get()
                .uri("/forecast/next90")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getNext7Forecast() {
        return restClient.get()
                .uri("/forecast/next7")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getGridStats() {
        return restClient.get()
                .uri("/grid-stats")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getTemporalFactors() {
        return restClient.get()
                .uri("/temporal-factors")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public List<Map<String, Object>> getHourlyRisk() {
        return restClient.get()
                .uri("/hourly-risk")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getSeasonCrashStats() {
        return restClient.get()
                .uri("/season-crash-stats")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getHourlyGridStats() {
        return restClient.get()
                .uri("/hourly-grid-stats")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getHealthCheck() {
        long t0 = System.currentTimeMillis();
        try {
            Map<String, Object> body = restClient.get()
                    .uri("/health-check")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            long latency = System.currentTimeMillis() - t0;
            if (body == null) body = new HashMap<>();
            body.put("fastapi_latency_ms", latency);
            body.put("fastapi_ok", true);
            return body;
        } catch (Exception e) {
            Map<String, Object> err = new HashMap<>();
            err.put("fastapi_ok", false);
            err.put("fastapi_error", e.getMessage());
            return err;
        }
    }
}

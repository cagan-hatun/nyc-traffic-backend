package com.trafficanalysis.backend.repository;

import com.trafficanalysis.backend.model.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findTop10ByOrderBySearchedAtDesc();

    List<SearchHistory> findByOriginNameContainingOrDestNameContaining(String origin, String dest);
}

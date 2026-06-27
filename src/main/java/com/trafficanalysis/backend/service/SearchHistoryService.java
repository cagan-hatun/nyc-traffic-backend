package com.trafficanalysis.backend.service;

import com.trafficanalysis.backend.model.SearchHistory;
import com.trafficanalysis.backend.repository.SearchHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchHistoryService {

    private final SearchHistoryRepository repository;

    public SearchHistoryService(SearchHistoryRepository repository) {
        this.repository = repository;
    }

    public SearchHistory save(SearchHistory history) {
        return repository.save(history);
    }

    public List<SearchHistory> getLast10() {
        return repository.findTop10ByOrderBySearchedAtDesc();
    }
}

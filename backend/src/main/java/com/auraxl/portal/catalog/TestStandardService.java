package com.auraxl.portal.catalog;

import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TestStandardService {

    private final TestStandardRepository repository;

    public TestStandardService(TestStandardRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TestStandardResponse> list(TestCategory category, String query) {
        String needle = (query == null || query.isBlank())
                ? null
                : query.trim().toLowerCase(Locale.ROOT);

        return repository.findByActiveTrueOrderByCodeAscTitleAsc().stream()
                .filter(s -> category == null || s.getCategory() == category)
                .filter(s -> needle == null
                        || s.getCode().toLowerCase(Locale.ROOT).contains(needle)
                        || s.getTitle().toLowerCase(Locale.ROOT).contains(needle))
                .map(TestStandardResponse::from)
                .toList();
    }
}
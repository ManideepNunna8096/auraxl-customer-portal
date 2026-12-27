package com.auraxl.portal.catalog;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/standards")
public class TestStandardController {

    private final TestStandardService service;

    public TestStandardController(TestStandardService service) {
        this.service = service;
    }

    @GetMapping
    public List<TestStandardResponse> list(
            @RequestParam(required = false) TestCategory category,
            @RequestParam(required = false) String q) {
        return service.list(category, q);
    }
}
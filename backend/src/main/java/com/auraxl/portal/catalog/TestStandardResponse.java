package com.auraxl.portal.catalog;

public record TestStandardResponse(Long id, String code, String title, TestCategory category) {

    public static TestStandardResponse from(TestStandard s) {
        return new TestStandardResponse(s.getId(), s.getCode(), s.getTitle(), s.getCategory());
    }
}
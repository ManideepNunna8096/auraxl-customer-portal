package com.auraxl.portal.request;

import com.auraxl.portal.catalog.TestCategory;

public record RequestFilter(RequestStatus status, Long engineerId, Priority priority,
                            TestCategory category, String q) {
}
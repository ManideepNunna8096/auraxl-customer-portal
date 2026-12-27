package com.auraxl.portal.query;

import java.util.List;

public record QueryThreadDetail(QueryThreadSummary thread, List<QueryMessageResponse> messages) {
}
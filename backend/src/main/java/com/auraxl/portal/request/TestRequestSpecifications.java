package com.auraxl.portal.request;

import com.auraxl.portal.catalog.TestCategory;
import com.auraxl.portal.catalog.TestStandard;
import com.auraxl.portal.security.CurrentUser;
import com.auraxl.portal.user.Role;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

public final class TestRequestSpecifications {

    private TestRequestSpecifications() {
    }

    public static Specification<TestRequest> build(RequestFilter f, CurrentUser current) {
        Specification<TestRequest> spec = (root, query, cb) -> cb.conjunction();

        if (current.role() == Role.CUSTOMER) {
            Long orgId = current.orgId();
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("organization").get("id"), orgId));
        }
        if (f.status() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), f.status()));
        }
        if (f.engineerId() != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("engineer").get("id"), f.engineerId()));
        }
        if (f.priority() != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), f.priority()));
        }
        if (f.category() != null) {
            spec = spec.and(hasStandardCategory(f.category()));
        }
        if (f.q() != null && !f.q().isBlank()) {
            spec = spec.and(textMatches(f.q().trim()));
        }
        return spec;
    }

    /** EXISTS subquery: no duplicate rows, and paging stays correct. */
    private static Specification<TestRequest> hasStandardCategory(TestCategory category) {
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<TestRequest> inner = sub.from(TestRequest.class);
            Join<TestRequest, TestStandard> standard = inner.join("standards");
            sub.select(inner.<Long>get("id")).where(
                    cb.equal(inner.get("id"), root.get("id")),
                    cb.equal(standard.get("category"), category));
            return cb.exists(sub);
        };
    }

    private static Specification<TestRequest> textMatches(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.<String>get("requestNo")), pattern, '\\'),
                cb.like(cb.lower(root.<String>get("title")), pattern, '\\'),
                cb.like(cb.lower(root.<String>get("eutName")), pattern, '\\'));
    }

    private static String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
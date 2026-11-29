package com.adwiiseagent.service;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Backs the single search box on admin listings ({@code ?search.contains=}).
 * Every word must appear, ignoring case, in at least one of the named fields, so "jane doe"
 * matches a first name and a last name. A field written as {@code relation.field} is left joined.
 */
public final class AnyFieldSearch {

    private AnyFieldSearch() {}

    public static <T> Specification<T> anyFieldContains(String text, String... fields) {
        return (root, query, builder) -> {
            List<Predicate> words = new ArrayList<>();
            for (String word : text.trim().split("\\s+")) {
                String pattern = "%" + word.toUpperCase() + "%";
                Predicate[] anyField = new Predicate[fields.length];
                for (int i = 0; i < fields.length; i++) {
                    anyField[i] = builder.like(builder.upper(stringPath(root, fields[i])), pattern);
                }
                words.add(builder.or(anyField));
            }
            return builder.and(words.toArray(new Predicate[0]));
        };
    }

    private static <T> Path<String> stringPath(Root<T> root, String field) {
        int dot = field.indexOf('.');
        if (dot < 0) {
            return root.get(field);
        }
        return root.join(field.substring(0, dot), JoinType.LEFT).get(field.substring(dot + 1));
    }
}

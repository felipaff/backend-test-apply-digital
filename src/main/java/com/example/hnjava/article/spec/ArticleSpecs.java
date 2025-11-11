package com.example.hnjava.article.spec;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.model.DeletedItem;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.Month;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Locale;
import java.util.Set;

public final class ArticleSpecs {

    private ArticleSpecs() {}

    public static Specification<Article> excludeDeleted() {
        return (root, query, cb) -> {
            Subquery<String> sub = query.subquery(String.class);
            Root<DeletedItem> d = sub.from(DeletedItem.class);
            sub.select(d.get("hnObjectId"))
                    .where(cb.equal(d.get("hnObjectId"), root.get("hnObjectId")));
            return cb.not(cb.exists(sub));
        };
    }

    public static Specification<Article> authorEq(String author) {
        return (root, q, cb) -> (author == null || author.isBlank())
                ? cb.conjunction()
                : cb.equal(cb.lower(root.get("author")), author.toLowerCase(Locale.ROOT));
    }

    public static Specification<Article> titleLike(String titleContains) {
        return (root, q, cb) -> (titleContains == null || titleContains.isBlank())
                ? cb.conjunction()
                : cb.like(cb.lower(root.get("title")), "%" + titleContains.toLowerCase(Locale.ROOT) + "%");
    }

    public static Specification<Article> tagsAny(Set<String> anyTag) {
        if (anyTag == null || anyTag.isEmpty()) return (r, q, cb) -> cb.conjunction();
        return (root, query, cb) -> {
            query.distinct(true);
            Join<Object, Object> tags = root.join("tags", JoinType.LEFT);
            CriteriaBuilder.In<String> in = cb.in(cb.lower(tags.as(String.class)));
            anyTag.forEach(t -> in.value(t.toLowerCase(Locale.ROOT)));
            return in;
        };
    }

    public static Specification<Article> monthName(String monthName) {
        if (monthName == null || monthName.isBlank()) return (r, q, cb) -> cb.conjunction();
        Month m;
        try { m = Month.valueOf(monthName.trim().toUpperCase(Locale.ENGLISH)); }
        catch (Exception e) { return (r, q, cb) -> cb.conjunction(); }

        // rango UTC: [start, end)
        ZonedDateTime startZdt = ZonedDateTime.of(ZonedDateTime.now(ZoneOffset.UTC).getYear(), m.getValue(), 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Instant start = startZdt.toInstant();
        Instant end = startZdt.plusMonths(1).toInstant();
        return (root, q, cb) -> cb.between(root.get("createdAt"), start, end);
    }
}

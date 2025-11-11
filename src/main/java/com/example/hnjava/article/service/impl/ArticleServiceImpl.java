package com.example.hnjava.article.service.impl;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.model.DeletedItem;
import com.example.hnjava.article.repository.ArticleRepository;
import com.example.hnjava.article.repository.DeletedItemRepository;
import com.example.hnjava.article.service.ArticleService;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.TextStyle;
import java.util.*;

@Service
@Transactional
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository articleRepo;
    private final DeletedItemRepository deletedRepo;

    public ArticleServiceImpl(ArticleRepository articleRepo, DeletedItemRepository deletedRepo) {
        this.articleRepo = articleRepo;
        this.deletedRepo = deletedRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Article> findArticles(String author, String titleContains, Set<String> anyTag, String monthName, Pageable pageable) {
        Specification<Article> spec = Specification.where(excludeDeleted())
                .and(authorEq(author))
                .and(titleLike(titleContains))
                .and(tagsIntersect(anyTag))
                .and(monthEquals(monthName));
        return articleRepo.findAll(spec, pageable);
    }

    @Override
    public void deleteByHnObjectId(String hnObjectId) {
        if (!deletedRepo.existsByHnObjectId(hnObjectId)) {
            deletedRepo.save(new DeletedItem(hnObjectId));
        }
        articleRepo.findByHnObjectId(hnObjectId).ifPresent(articleRepo::delete);
    }

    @Override
    public void upsertAll(List<Article> items) {
        for (Article in : items) {
            if (deletedRepo.existsByHnObjectId(in.getHnObjectId())) {
                continue;
            }
            articleRepo.findByHnObjectId(in.getHnObjectId())
                    .ifPresentOrElse(existing -> {
                        existing.setAuthor(in.getAuthor());
                        existing.setTitle(in.getTitle());
                        existing.setUrl(in.getUrl());
                        existing.setCreatedAt(in.getCreatedAt());
                        existing.setTags(in.getTags());
                        articleRepo.save(existing);
                    }, () -> articleRepo.save(in));
        }
    }

    private Specification<Article> excludeDeleted() {
        return (root, query, cb) -> {
            // Subquery: WHERE NOT EXISTS (SELECT 1 FROM deleted_items d WHERE d.hn_object_id = root.hnObjectId)
            Subquery<String> sub = query.subquery(String.class);
            Root<DeletedItem> d = sub.from(DeletedItem.class);
            sub.select(d.get("hnObjectId"))
                    .where(cb.equal(d.get("hnObjectId"), root.get("hnObjectId")));
            return cb.not(cb.exists(sub));
        };
    }

    private Specification<Article> authorEq(String author) {
        return (root, query, cb) ->
                (author == null || author.isBlank()) ? cb.conjunction()
                        : cb.equal(cb.lower(root.get("author")), author.toLowerCase(Locale.ROOT));
    }

    private Specification<Article> titleLike(String titleContains) {
        return (root, query, cb) ->
                (titleContains == null || titleContains.isBlank()) ? cb.conjunction()
                        : cb.like(cb.lower(root.get("title")), "%" + titleContains.toLowerCase(Locale.ROOT) + "%");
    }

    private Specification<Article> tagsIntersect(Set<String> anyTag) {
        if (anyTag == null || anyTag.isEmpty()) return (r, q, cb) -> cb.conjunction();
        return (root, query, cb) -> {
            query.distinct(true);
            Join<Object, Object> tags = root.join("tags", JoinType.LEFT);
            CriteriaBuilder.In<String> in = cb.in(cb.lower(tags.as(String.class)));
            anyTag.forEach(t -> in.value(t.toLowerCase(Locale.ROOT)));
            return in;
        };
    }

    private Specification<Article> monthEquals(String monthName) {
        return (root, query, cb) -> {
            if (monthName == null || monthName.isBlank()) return cb.conjunction();
            Integer m = parseMonth(monthName);
            if (m == null) return cb.conjunction();
            Expression<Integer> monthExpr = cb.function("EXTRACT", Integer.class,
                    cb.literal("MONTH FROM"), root.get("createdAt"));
            return cb.equal(monthExpr, m);
        };
    }

    private Integer parseMonth(String s) {
        try {
            return Month.valueOf(s.trim().toUpperCase(Locale.ENGLISH)).getValue();
        } catch (Exception ignored) {
            for (Month m : Month.values()) {
                if (m.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).equalsIgnoreCase(s.trim())) {
                    return m.getValue();
                }
            }
            return null;
        }
    }
}

package com.example.hnjava.article.controller;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.service.ArticleService;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {
    private static final int PAGE_SIZE = 5;

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @GetMapping
    public Page<Article> list(
            @RequestParam(required = false) String author,
            @RequestParam(required = false, name = "title") String titleContains,
            @RequestParam(required = false, name = "_tags") String tagsCsv,
            @RequestParam(required = false, name = "month") String monthName,
            @RequestParam(defaultValue = "0") int page
    ) {
        Set<String> tags = parseCsv(tagsCsv);
        Pageable pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt"));
        return service.findArticles(author, titleContains, tags, monthName, pageable);
    }

    @DeleteMapping("/{hnObjectId}")
    public ResponseEntity<Void> delete(@PathVariable String hnObjectId) {
        service.deleteByHnObjectId(hnObjectId);
        return ResponseEntity.noContent().build();
    }

    private Set<String> parseCsv(String csv) {
        if (csv == null || csv.isBlank()) return Collections.emptySet();
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}

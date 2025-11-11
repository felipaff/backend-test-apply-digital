package com.example.hnjava.article.service;

import com.example.hnjava.article.model.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

public interface ArticleService {

    Page<Article> findArticles(String author,
                               String titleContains,
                               Set<String> anyTag,
                               String monthName,
                               Pageable pageable);

    void deleteByHnObjectId(String hnObjectId);

    void upsertAll(List<Article> items);
}

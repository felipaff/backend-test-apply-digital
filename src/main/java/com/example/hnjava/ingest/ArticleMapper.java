package com.example.hnjava.ingest;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.ingest.dto.AlgoliaHit;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class ArticleMapper {

    public Article fromHit(AlgoliaHit hit) {
        Set<String> tagSet = new HashSet<>(Optional.ofNullable(hit.getTags()).orElseGet(java.util.List::of));
        return new Article(
                hit.getObjectId(),
                hit.getTitle(),
                hit.getUrl(),
                hit.getAuthor(),
                hit.getCreatedAt(),
                tagSet
        );
    }
}

package com.example.hnjava.article.dto;

import com.example.hnjava.article.model.Article;
import lombok.Data;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
public class ArticleDTO {
    private UUID id;
    private String hnObjectId;
    private String title;
    private String url;
    private String author;
    private Instant createdAt;
    private Set<String> tags;

    public ArticleDTO(UUID id, String hnObjectId, String title, String url, String author, Instant createdAt, Set<String> tags) {
        this.id = id;
        this.hnObjectId = hnObjectId;
        this.title = title;
        this.url = url;
        this.author = author;
        this.createdAt = createdAt;
        this.tags = tags;
    }

    public static ArticleDTO from(Article a) {
        return new ArticleDTO(a.getId(), a.getHnObjectId(), a.getTitle(), a.getUrl(), a.getAuthor(), a.getCreatedAt(), a.getTags());
    }
}

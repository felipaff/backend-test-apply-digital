package com.example.hnjava.article.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.*;

@Entity
@Data
@Table(name = "articles", indexes = {
        @Index(name = "idx_articles_created_at", columnList = "createdAt"),
        @Index(name = "idx_articles_author", columnList = "author")
})
public class Article {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String hnObjectId;

    private String title;
    private String url;
    private String author;

    @Column(nullable = false)
    private Instant createdAt;

    @ElementCollection
    @CollectionTable(name = "article_tags", joinColumns = @JoinColumn(name = "article_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    public Article() {}
    public Article(String hnObjectId, String title, String url, String author, Instant createdAt, Set<String> tags) {
        this.hnObjectId = hnObjectId;
        this.title = title;
        this.url = url;
        this.author = author;
        this.createdAt = createdAt;
        if (tags != null) this.tags.addAll(tags);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getHnObjectId() {
        return hnObjectId;
    }

    public void setHnObjectId(String hnObjectId) {
        this.hnObjectId = hnObjectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }
}

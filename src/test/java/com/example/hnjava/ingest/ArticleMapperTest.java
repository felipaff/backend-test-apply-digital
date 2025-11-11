package com.example.hnjava.ingest;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.ingest.dto.AlgoliaHit;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ArticleMapperTest {

    @Test
    void fromHit_mapsAllFields_andHandlesNullTags() {
        ArticleMapper mapper = new ArticleMapper();
        AlgoliaHit hit = new AlgoliaHit();
        hit.setObjectId("id-123");
        hit.setTitle("Hello");
        hit.setUrl("https://example.com");
        hit.setAuthor("alice");
        hit.setCreatedAt(Instant.parse("2024-01-02T03:04:05Z"));
        hit.setTags(null); // null tags

        Article art = mapper.fromHit(hit);
        assertEquals("id-123", art.getHnObjectId());
        assertEquals("Hello", art.getTitle());
        assertEquals("https://example.com", art.getUrl());
        assertEquals("alice", art.getAuthor());
        assertEquals(Instant.parse("2024-01-02T03:04:05Z"), art.getCreatedAt());
        assertNotNull(art.getTags());
        assertTrue(art.getTags().isEmpty());
    }

    @Test
    void fromHit_mapsTagsToSet() {
        ArticleMapper mapper = new ArticleMapper();
        AlgoliaHit hit = new AlgoliaHit();
        hit.setObjectId("id-456");
        hit.setTitle("World");
        hit.setUrl(null);
        hit.setAuthor(null);
        hit.setCreatedAt(Instant.parse("2024-05-10T00:00:00Z"));
        hit.setTags(List.of("tag1", "tag2", "tag1")); // duplicates

        Article art = mapper.fromHit(hit);
        assertEquals(2, art.getTags().size());
        assertTrue(art.getTags().contains("tag1"));
        assertTrue(art.getTags().contains("tag2"));
    }
}

package com.example.hnjava.article.service;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.model.DeletedItem;
import com.example.hnjava.article.repository.ArticleRepository;
import com.example.hnjava.article.repository.DeletedItemRepository;
import com.example.hnjava.article.service.impl.ArticleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class ArticleServiceImplTest {

    private ArticleRepository articleRepo;
    private DeletedItemRepository deletedRepo;
    private ArticleService service;

    @BeforeEach
    void setUp() {
        articleRepo = mock(ArticleRepository.class);
        deletedRepo = mock(DeletedItemRepository.class);
        service = new ArticleServiceImpl(articleRepo, deletedRepo);
    }

    @Test
    void deleteByHnObjectId_should_create_tombstone_and_delete_if_exists() {
        String hnId = "12345";
        Article existing = new Article(hnId, "t", "u", "a", Instant.now(), Set.of("tag1"));

        when(deletedRepo.existsByHnObjectId(hnId)).thenReturn(false);
        when(articleRepo.findByHnObjectId(hnId)).thenReturn(Optional.of(existing));

        service.deleteByHnObjectId(hnId);

        // tombstone saved
        ArgumentCaptor<DeletedItem> captor = ArgumentCaptor.forClass(DeletedItem.class);
        verify(deletedRepo).save(captor.capture());
        assertThat(captor.getValue().getHnObjectId()).isEqualTo(hnId);

        // physical delete
        verify(articleRepo).delete(existing);
    }

    @Test
    void upsertAll_should_skip_items_marked_deleted() {
        Article deleted = new Article("del-1", "t", "u", "a", Instant.now(), Set.of("x"));
        when(deletedRepo.existsByHnObjectId("del-1")).thenReturn(true);

        service.upsertAll(List.of(deleted));

        verify(articleRepo, never()).save(any(Article.class));
        verify(articleRepo, never()).findByHnObjectId(anyString());
    }

    @Test
    void upsertAll_should_insert_when_not_exists_and_not_deleted() {
        Article fresh = new Article("fresh-1", "t", "u", "a", Instant.now(), Set.of("x"));
        when(deletedRepo.existsByHnObjectId("fresh-1")).thenReturn(false);
        when(articleRepo.findByHnObjectId("fresh-1")).thenReturn(Optional.empty());

        service.upsertAll(List.of(fresh));

        verify(articleRepo).save(fresh);
    }

    @Test
    void upsertAll_should_update_when_exists() {
        Article incoming = new Article("same-1", "t2", "u2", "a2", Instant.now(), Set.of("y"));
        Article existing = new Article("same-1", "t", "u", "a", Instant.now().minusSeconds(100), Set.of("x"));

        when(deletedRepo.existsByHnObjectId("same-1")).thenReturn(false);
        when(articleRepo.findByHnObjectId("same-1")).thenReturn(Optional.of(existing));

        service.upsertAll(List.of(incoming));

        // verify updated values saved
        ArgumentCaptor<Article> captor = ArgumentCaptor.forClass(Article.class);
        verify(articleRepo).save(captor.capture());
        Article saved = captor.getValue();
        assertThat(saved.getTitle()).isEqualTo("t2");
        assertThat(saved.getUrl()).isEqualTo("u2");
        assertThat(saved.getAuthor()).isEqualTo("a2");
        assertThat(saved.getTags()).containsExactlyInAnyOrder("y");
    }
}

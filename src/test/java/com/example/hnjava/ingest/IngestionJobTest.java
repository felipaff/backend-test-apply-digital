package com.example.hnjava.ingest;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.service.ArticleService;
import com.example.hnjava.ingest.dto.AlgoliaHit;
import com.example.hnjava.ingest.dto.AlgoliaSearchResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class IngestionJobTest {

    private AlgoliaClient client;
    private ArticleService service;
    private ArticleMapper mapper;
    private IngestionJob job;

    @BeforeEach
    void setUp() {
        client = mock(AlgoliaClient.class);
        service = mock(ArticleService.class);
        mapper = spy(new ArticleMapper());
        job = new IngestionJob(client,mapper, service);
    }

    @Test
    void ingestFirstPages_doesNothing_whenNoHits() {
        AlgoliaSearchResponse page = new AlgoliaSearchResponse();
        page.setHits(new ArrayList<>());
        when(client.searchJavaByDate(1)).thenReturn(Mono.just(page));

        verify(service, never()).upsertAll(anyList());
    }
}

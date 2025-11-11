package com.example.hnjava.ingest;

import com.example.hnjava.article.model.Article;
import com.example.hnjava.article.service.ArticleService;
import com.example.hnjava.ingest.dto.AlgoliaSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Component
public class IngestionJob {

    private static final Logger log = LoggerFactory.getLogger(IngestionJob.class);

    private final AlgoliaClient client;
    private final ArticleMapper mapper;
    private final ArticleService service;

    public IngestionJob(AlgoliaClient client, ArticleMapper mapper, ArticleService service) {
        this.client = client;
        this.mapper = mapper;
        this.service = service;
    }

    /**
     * Corre cada hora en el minuto 0.
     */
    @Scheduled(cron = "0 0 * * * *")
    public void runHourly() {
        ingestFirstPages(1);
    }

    public void ingestFirstPages(int pages) {
        List<Article> buffer = new ArrayList<>();
        for (int page = 0; page < pages; page++) {
            Mono<AlgoliaSearchResponse> mono = client.searchJavaByDate(page);
            AlgoliaSearchResponse resp = mono.block(); // job síncrono en scheduler: OK
            if (resp == null || resp.getHits() == null) continue;

            resp.getHits().forEach(hit -> buffer.add(mapper.fromHit(hit)));
        }
        if (!buffer.isEmpty()) {
            service.upsertAll(buffer);
            log.info("IngestionJob: upserted {} articles", buffer.size());
        } else {
            log.info("IngestionJob: no articles found");
        }
    }
}

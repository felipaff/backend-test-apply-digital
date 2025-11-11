package com.example.hnjava.ingest;

import com.example.hnjava.ingest.dto.AlgoliaSearchResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class AlgoliaClient {

    private final WebClient webClient;

    public AlgoliaClient(@Qualifier("algoliaWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<AlgoliaSearchResponse> searchJavaByDate(int page) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search_by_date")
                        .queryParam("query", "java")
                        .queryParam("page", page)
                        .build())
                .retrieve()
                .bodyToMono(AlgoliaSearchResponse.class);
    }
}

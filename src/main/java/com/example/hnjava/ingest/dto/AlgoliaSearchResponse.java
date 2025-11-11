package com.example.hnjava.ingest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class AlgoliaSearchResponse {
    private List<AlgoliaHit> hits;
    private int page;
    @JsonProperty("nbPages")
    private int totalPages;

    public List<AlgoliaHit> getHits() { return hits; }
    public void setHits(List<AlgoliaHit> hits) { this.hits = hits; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}

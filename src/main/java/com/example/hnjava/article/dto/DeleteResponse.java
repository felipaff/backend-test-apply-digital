package com.example.hnjava.article.dto;

import java.time.Instant;

public class DeleteResponse {
    private final String hnObjectId;
    private final Instant deletedAt = Instant.now();

    public DeleteResponse(String hnObjectId) {
        this.hnObjectId = hnObjectId;
    }

    public String getHnObjectId() { return hnObjectId; }
    public Instant getDeletedAt() { return deletedAt; }
}

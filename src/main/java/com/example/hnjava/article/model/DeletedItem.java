package com.example.hnjava.article.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "deleted_items")
public class DeletedItem {

    @Id
    @Column(name = "hn_object_id", nullable = false, updatable = false)
    private String hnObjectId;

    @Column(nullable = false)
    private Instant deletedAt = Instant.now();

    public DeletedItem() {}
    public DeletedItem(String hnObjectId) { this.hnObjectId = hnObjectId; }

    public String getHnObjectId() { return hnObjectId; }
    public Instant getDeletedAt() { return deletedAt; }
}

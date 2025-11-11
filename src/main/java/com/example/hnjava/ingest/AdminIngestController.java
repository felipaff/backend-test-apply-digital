package com.example.hnjava.ingest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminIngestController {

    private final IngestionJob job;

    public AdminIngestController(IngestionJob job) {
        this.job = job;
    }

    @PostMapping("/ingest")
    public ResponseEntity<Void> trigger(@RequestParam(defaultValue = "1") int pages) {
        job.ingestFirstPages(Math.max(1, pages));
        return ResponseEntity.accepted().build();
    }
}

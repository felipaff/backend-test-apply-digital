package com.example.hnjava.ingest.dto;


import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ingest")
public
class BackfillProperties {
    private boolean backfillOnStart = false;
    private int pages = 1;

    public boolean isBackfillOnStart() { return backfillOnStart; }
    public void setBackfillOnStart(boolean backfillOnStart) { this.backfillOnStart = backfillOnStart; }
    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }
}
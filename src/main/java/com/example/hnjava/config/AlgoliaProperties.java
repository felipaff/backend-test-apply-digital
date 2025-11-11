package com.example.hnjava.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "algolia")
public class AlgoliaProperties {
    private String baseUrl = "https://hn.algolia.com/api/v1";
    private int connectTimeoutMillis = 3000;
    private int readTimeoutMillis = 5000;
    private int writeTimeoutMillis = 5000;
    private int responseTimeoutMillis = 8000;
    private int maxInMemorySizeBytes = 2 * 1024 * 1024; // 2 MB

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public int getConnectTimeoutMillis() { return connectTimeoutMillis; }
    public void setConnectTimeoutMillis(int connectTimeoutMillis) { this.connectTimeoutMillis = connectTimeoutMillis; }

    public int getReadTimeoutMillis() { return readTimeoutMillis; }
    public void setReadTimeoutMillis(int readTimeoutMillis) { this.readTimeoutMillis = readTimeoutMillis; }

    public int getWriteTimeoutMillis() { return writeTimeoutMillis; }
    public void setWriteTimeoutMillis(int writeTimeoutMillis) { this.writeTimeoutMillis = writeTimeoutMillis; }

    public int getResponseTimeoutMillis() { return responseTimeoutMillis; }
    public void setResponseTimeoutMillis(int responseTimeoutMillis) { this.responseTimeoutMillis = responseTimeoutMillis; }

    public int getMaxInMemorySizeBytes() { return maxInMemorySizeBytes; }
    public void setMaxInMemorySizeBytes(int maxInMemorySizeBytes) { this.maxInMemorySizeBytes = maxInMemorySizeBytes; }
}

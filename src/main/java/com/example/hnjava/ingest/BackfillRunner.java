package com.example.hnjava.ingest;

import com.example.hnjava.ingest.dto.BackfillProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(BackfillProperties.class)
public class BackfillRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BackfillRunner.class);

    private final BackfillProperties props;
    private final IngestionJob job;

    public BackfillRunner(BackfillProperties props, IngestionJob job) {
        this.props = props;
        this.job = job;
    }

    @Override
    public void run(String... args) {
        if (props.isBackfillOnStart()) {
            log.info("BackfillRunner: starting initial backfill with {} page(s)", props.getPages());
            job.ingestFirstPages(props.getPages());
        } else {
            log.info("BackfillRunner: disabled (app.ingest.backfill-on-start=false)");
        }
    }
}

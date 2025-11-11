package com.example.hnjava.ingest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class AdminIngestControllerTest {

    private IngestionJob ingestionJob;
    private AdminIngestController controller;

    @BeforeEach
    void setUp() {
        ingestionJob = Mockito.mock(IngestionJob.class);
        controller = new AdminIngestController(ingestionJob);
    }

    @Test
    void trigger_ShouldCallIngestWithGivenPages_WhenPagesGreaterThanZero() {
        // Arrange
        int pages = 5;

        // Act
        ResponseEntity<Void> response = controller.trigger(pages);

        // Assert
        verify(ingestionJob, times(1)).ingestFirstPages(pages);
        assertEquals(202, response.getStatusCodeValue());
    }

    @Test
    void trigger_ShouldCallIngestWithOne_WhenPagesIsZeroOrNegative() {
        // Arrange
        int pages = -3;

        // Act
        ResponseEntity<Void> response = controller.trigger(pages);

        // Assert
        verify(ingestionJob, times(1)).ingestFirstPages(1);
        assertEquals(202, response.getStatusCodeValue());
    }

    @Test
    void trigger_ShouldReturnAcceptedResponse() {
        // Act
        ResponseEntity<Void> response = controller.trigger(3);

        // Assert
        assertEquals(ResponseEntity.accepted().build(), response);
    }
}

package com.example.springapi.application.service;

import com.example.springapi.application.port.out.RebuildPort;
import com.example.springapi.domain.model.RebuildStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RebuildServiceTest {

    @Mock
    private RebuildPort rebuildPort;

    private RebuildService rebuildService;

    @BeforeEach
    void setUp() {
        rebuildService = new RebuildService(rebuildPort);
    }

    @Test
    void triggerRebuild_shouldReturnMessage() {
        when(rebuildPort.executeRebuild()).thenReturn("Rebuild triggered");

        String result = rebuildService.triggerRebuild();

        assertThat(result).isEqualTo("Rebuild triggered");
        verify(rebuildPort).executeRebuild();
    }

    @Test
    void triggerRebuild_shouldReturnQueuedMessage_whenAlreadyRunning() {
        when(rebuildPort.executeRebuild()).thenReturn("Rebuild is running, queued one follow-up rebuild");

        String result = rebuildService.triggerRebuild();

        assertThat(result).contains("queued");
    }

    @Test
    void getRebuildStatus_shouldReturnStatus() {
        RebuildStatus status = RebuildStatus.builder()
                .state("idle")
                .running(false)
                .queued(false)
                .lastResult("success")
                .lastFinishedAt(LocalDateTime.now())
                .lastDurationMs(5000L)
                .build();

        when(rebuildPort.getStatus()).thenReturn(status);

        RebuildStatus result = rebuildService.getRebuildStatus();

        assertThat(result.getState()).isEqualTo("idle");
        assertThat(result.isRunning()).isFalse();
        assertThat(result.getLastResult()).isEqualTo("success");
        assertThat(result.getLastDurationMs()).isEqualTo(5000L);
    }

    @Test
    void getRebuildStatus_shouldReturnRunning_whenActive() {
        RebuildStatus status = RebuildStatus.builder()
                .state("running")
                .running(true)
                .queued(false)
                .lastStartedAt(LocalDateTime.now())
                .build();

        when(rebuildPort.getStatus()).thenReturn(status);

        RebuildStatus result = rebuildService.getRebuildStatus();

        assertThat(result.getState()).isEqualTo("running");
        assertThat(result.isRunning()).isTrue();
    }
}

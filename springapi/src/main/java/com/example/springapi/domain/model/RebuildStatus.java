package com.example.springapi.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RebuildStatus {
    private String state;         // "idle", "running", "running_queued", "queued"
    private boolean running;
    private boolean queued;
    private LocalDateTime lastStartedAt;
    private LocalDateTime lastFinishedAt;
    private Long lastDurationMs;
    private String lastResult;    // "never", "success", "failed"
    private String lastError;
}

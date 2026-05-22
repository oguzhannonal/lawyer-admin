package com.example.springapi.infrastructure.system;

import com.example.springapi.application.port.out.RebuildPort;
import com.example.springapi.domain.model.RebuildStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.ReentrantLock;

@Slf4j
@Component
public class RebuildAdapter implements RebuildPort {

    @Value("${rebuild.script-path:/tmp/rebuild-frontend.sh}")
    private String scriptPath;

    private final ReentrantLock lock = new ReentrantLock();
    private volatile boolean running = false;
    private volatile boolean queued = false;

    private volatile LocalDateTime lastStartedAt;
    private volatile LocalDateTime lastFinishedAt;
    private volatile long lastDurationMs;
    private volatile String lastResult = "never";
    private volatile String lastError;

    @Override
    public String executeRebuild() {
        lock.lock();
        try {
            if (running) {
                queued = true;
                log.info("⏳ Rebuild already running, queued one follow-up rebuild");
                return "Rebuild is running, queued one follow-up rebuild";
            }

            running = true;
            lastError = null;
        } finally {
            lock.unlock();
        }

        // Run async — don't block the HTTP request
        CompletableFuture.runAsync(this::runRebuildLoop);

        return "Rebuild triggered";
    }

    private void runRebuildLoop() {
        while (true) {
            log.info("🔄 Frontend rebuild triggered");

            LocalDateTime startedAt = LocalDateTime.now();
            lock.lock();
            try {
                lastStartedAt = startedAt;
            } finally {
                lock.unlock();
            }

            boolean success = runScript();

            LocalDateTime finishedAt = LocalDateTime.now();
            long durationMs = Duration.between(startedAt, finishedAt).toMillis();

            lock.lock();
            try {
                lastFinishedAt = finishedAt;
                lastDurationMs = durationMs;
                lastResult = success ? "success" : "failed";
                if (!success) {
                    lastError = "Script exited with non-zero code";
                } else {
                    lastError = null;
                }

                if (queued) {
                    queued = false;
                    log.info("🔁 Running queued rebuild");
                    continue;   // loop again for queued rebuild
                }

                running = false;
            } finally {
                lock.unlock();
            }

            return; // done
        }
    }

    private boolean runScript() {
        try {
            ProcessBuilder pb = new ProcessBuilder("/bin/sh", scriptPath);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            String output = new String(process.getInputStream().readAllBytes());
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                log.error("❌ Rebuild failed (exit {})\n{}", exitCode, output);
                return false;
            }

            log.info("✅ Rebuild completed\n{}", output);
            return true;

        } catch (Exception e) {
            log.error("❌ Rebuild exception: {}", e.getMessage(), e);
            lock.lock();
            try {
                lastError = e.getMessage();
            } finally {
                lock.unlock();
            }
            return false;
        }
    }

    @Override
    public RebuildStatus getStatus() {
        lock.lock();
        try {
            String state;
            if (running && queued) {
                state = "running_queued";
            } else if (running) {
                state = "running";
            } else if (queued) {
                state = "queued";
            } else {
                state = "idle";
            }

            return RebuildStatus.builder()
                    .state(state)
                    .running(running)
                    .queued(queued)
                    .lastStartedAt(lastStartedAt)
                    .lastFinishedAt(lastFinishedAt)
                    .lastDurationMs(lastDurationMs)
                    .lastResult(lastResult)
                    .lastError(lastError)
                    .build();
        } finally {
            lock.unlock();
        }
    }
}

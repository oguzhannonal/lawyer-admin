package com.example.springapi.infrastructure.web;

import com.example.springapi.application.service.RebuildService;
import com.example.springapi.domain.model.RebuildStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/rebuild")
@RequiredArgsConstructor
public class RebuildController {

    private final RebuildService rebuildService;

    /**
     * POST /api/admin/rebuild
     * Frontend rebuild'i tetikler.
     * Zaten çalışıyorsa bir sonrakini queue'ya alır (Go implementasyonu ile birebir aynı).
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> triggerRebuild() {
        String message = rebuildService.triggerRebuild();
        return ResponseEntity.ok(Map.of("message", message));
    }

    /**
     * GET /api/admin/rebuild/status
     * Rebuild durumunu döner.
     */
    @GetMapping("/status")
    public ResponseEntity<RebuildStatus> getRebuildStatus() {
        return ResponseEntity.ok(rebuildService.getRebuildStatus());
    }
}

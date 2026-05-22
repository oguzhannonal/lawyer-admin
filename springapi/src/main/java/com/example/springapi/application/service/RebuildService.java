package com.example.springapi.application.service;

import com.example.springapi.application.port.out.RebuildPort;
import com.example.springapi.domain.model.RebuildStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RebuildService {

    private final RebuildPort rebuildPort;

    public String triggerRebuild() {
        return rebuildPort.executeRebuild();
    }

    public RebuildStatus getRebuildStatus() {
        return rebuildPort.getStatus();
    }
}

package com.example.springapi.application.port.out;

import com.example.springapi.domain.model.RebuildStatus;

public interface RebuildPort {
    String executeRebuild();
    RebuildStatus getStatus();
}

package com.example.springapi.domain.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum Status {
    DRAFT("Draft"),
    PUBLISHED("Published");

    private final String displayName;
}

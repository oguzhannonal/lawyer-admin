package com.example.springapi.domain.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContactStatus {
    UNREAD("unread"),
    READ("read");

    private final String displayName;
}

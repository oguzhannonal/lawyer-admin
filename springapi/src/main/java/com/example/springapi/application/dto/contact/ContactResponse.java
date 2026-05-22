package com.example.springapi.application.dto.contact;

import com.example.springapi.domain.model.enums.ContactStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String subject;
    private String message;
    private String ipAdress;
    private ContactStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

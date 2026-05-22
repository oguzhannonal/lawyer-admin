package com.example.springapi.domain.model;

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
public class Contact {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String subject;
    private String message;
    private String ipAddress;
    private ContactStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Mesajı okundu olarak işaretle.
     */
    public void markAsRead() {
        if (this.status == ContactStatus.READ) {
            throw new IllegalStateException("Contact is already read");
        }
        this.status = ContactStatus.READ;
    }

    /**
     * Mesajı okundu olarak işaretle.
     */
    public void markAsUnread() {
        if (this.status == ContactStatus.UNREAD) {
            throw new IllegalStateException("Contact is already unread");
        }
        this.status = ContactStatus.UNREAD;
    }

    /**
     * Okundu mu?
     */
    public boolean isRead() {
        return this.status == ContactStatus.READ;
    }
}

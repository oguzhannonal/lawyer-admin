package com.example.springapi.application.service;

import com.example.springapi.application.dto.contact.ContactResponse;
import com.example.springapi.application.dto.contact.ContactStatsResponse;
import com.example.springapi.application.dto.contact.SubmitContactRequest;
import com.example.springapi.application.port.out.ContactRepositoryPort;
import com.example.springapi.domain.model.Contact;
import com.example.springapi.domain.model.enums.ContactStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepositoryPort contactRepositoryPort;

    @Transactional
    public ContactResponse submitContact(SubmitContactRequest request, String ipAddress) {
        Contact contact = Contact.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .subject(request.getSubject())
                .message(request.getMessage())
                .ipAddress(ipAddress)
                .status(ContactStatus.UNREAD)
                .build();
        return toResponse(contactRepositoryPort.save(contact));
    }

    public Page<ContactResponse> getAllContacts(Pageable pageable) {
        return contactRepositoryPort.findAll(pageable)
                .map(this::toResponse);
    }

    public ContactResponse getContactById(Long id) {
        Contact contact = contactRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact message not found with id: " + id));
        return toResponse(contact);
    }

    @Transactional
    public ContactResponse markContactAsRead(Long id) {
        Contact contact = contactRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact message not found with id: " + id));
        contact.markAsRead();
        return toResponse(contactRepositoryPort.save(contact));
    }

    @Transactional
    public void deleteContact(Long id) {
        Contact contact = contactRepositoryPort.findById(id)
                .orElseThrow(() -> new RuntimeException("Contact message not found with id: " + id));
        contactRepositoryPort.delete(contact);
    }

    public ContactStatsResponse getContactStats() {
        long total = contactRepositoryPort.count();
        long unread = contactRepositoryPort.countByStatus(ContactStatus.UNREAD);
        long read = contactRepositoryPort.countByStatus(ContactStatus.READ);

        return ContactStatsResponse.builder()
                .total(total)
                .unread(unread)
                .read(read)
                .build();
    }

    private ContactResponse toResponse(Contact contact) {
        return ContactResponse.builder()
                .id(contact.getId())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .email(contact.getEmail())
                .phone(contact.getPhone())
                .subject(contact.getSubject())
                .message(contact.getMessage())
                .ipAdress(contact.getIpAddress())
                .status(contact.getStatus())
                .createdAt(contact.getCreatedAt())
                .updatedAt(contact.getUpdatedAt())
                .build();
    }
}

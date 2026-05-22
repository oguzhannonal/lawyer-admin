package com.example.springapi.application.port.out;

import com.example.springapi.domain.model.Contact;
import com.example.springapi.domain.model.enums.ContactStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ContactRepositoryPort {
    Contact save(Contact contact);
    Optional<Contact> findById(Long id);
    Page<Contact> findAll(Pageable pageable);
    void delete(Contact contact);
    long count();
    long countByStatus(ContactStatus status);
}

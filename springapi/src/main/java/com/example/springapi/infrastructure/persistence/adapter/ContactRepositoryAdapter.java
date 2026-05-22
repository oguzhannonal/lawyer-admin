package com.example.springapi.infrastructure.persistence.adapter;

import com.example.springapi.application.port.out.ContactRepositoryPort;
import com.example.springapi.domain.model.Contact;
import com.example.springapi.domain.model.enums.ContactStatus;
import com.example.springapi.infrastructure.persistence.entity.ContactEntity;
import com.example.springapi.infrastructure.persistence.mapper.ContactEntityMapper;
import com.example.springapi.infrastructure.persistence.repository.ContactJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContactRepositoryAdapter implements ContactRepositoryPort {

    private final ContactJpaRepository contactJpaRepository;
    private final ContactEntityMapper contactEntityMapper;

    @Override
    public Contact save(Contact contact) {
        ContactEntity entity = contactEntityMapper.toEntity(contact);
        entity = contactJpaRepository.save(entity);
        return contactEntityMapper.toDomain(entity);
    }

    @Override
    public Optional<Contact> findById(Long id) {
        return contactJpaRepository.findById(id)
                .map(contactEntityMapper::toDomain);
    }

    @Override
    public Page<Contact> findAll(Pageable pageable) {
        return contactJpaRepository.findAll(pageable)
                .map(contactEntityMapper::toDomain);
    }

    @Override
    public void delete(Contact contact) {
        contactJpaRepository.deleteById(contact.getId());
    }

    @Override
    public long count() {
        return contactJpaRepository.count();
    }

    @Override
    public long countByStatus(ContactStatus status) {
        return contactJpaRepository.countByStatus(status);
    }
}

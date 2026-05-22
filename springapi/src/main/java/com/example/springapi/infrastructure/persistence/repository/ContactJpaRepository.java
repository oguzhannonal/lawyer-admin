package com.example.springapi.infrastructure.persistence.repository;

import com.example.springapi.domain.model.enums.ContactStatus;
import com.example.springapi.infrastructure.persistence.entity.ContactEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactJpaRepository extends JpaRepository<ContactEntity, Long> {
    long countByStatus(ContactStatus status);
}

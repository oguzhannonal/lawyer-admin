package com.example.springapi.infrastructure.persistence.mapper;

import com.example.springapi.domain.model.Contact;
import com.example.springapi.infrastructure.persistence.entity.ContactEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContactEntityMapper {

    @Mapping(target = "ipAdress", source = "ipAddress")
    ContactEntity toEntity(Contact contact);

    @Mapping(target = "ipAddress", source = "ipAdress")
    Contact toDomain(ContactEntity entity);
}

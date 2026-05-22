package com.example.springapi.infrastructure.persistence.mapper;

import com.example.springapi.domain.model.Blog;
import com.example.springapi.infrastructure.persistence.entity.BlogEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BlogEntityMapper {

    @Mapping(target = "previousContent", ignore = true)
    BlogEntity toEntity(Blog blog);

    @Mapping(target = "author", source = "author")
    Blog toDomain(BlogEntity entity);
}

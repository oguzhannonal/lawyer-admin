package com.example.springapi.infrastructure.persistence.mapper;

import com.example.springapi.domain.model.Review;
import com.example.springapi.infrastructure.persistence.entity.ReviewEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReviewEntityMapper {

    ReviewEntity toEntity(Review review);

    Review toDomain(ReviewEntity entity);
}

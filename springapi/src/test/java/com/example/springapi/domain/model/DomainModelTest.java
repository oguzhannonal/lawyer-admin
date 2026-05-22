package com.example.springapi.domain.model;

import com.example.springapi.domain.model.enums.ContactStatus;
import com.example.springapi.domain.model.enums.ReviewStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainModelTest {

    @Test
    void contactFullName_shouldCombineFirstAndLastName() {
        Contact contact = Contact.builder()
                .firstName("Ahmet")
                .lastName("Yılmaz")
                .build();

        assertThat(contact.getFullName()).isEqualTo("Ahmet Yılmaz");
    }

    @Test
    void review_defaultStatusShouldBePending() {
        Review review = Review.builder()
                .name("Test")
                .comment("Great")
                .rating(5)
                .build();

        assertThat(review.getStatus()).isEqualTo(ReviewStatus.PENDING);
    }

    @Test
    void contact_defaultStatusShouldBeNull() {
        Contact contact = Contact.builder()
                .firstName("Test")
                .build();

        assertThat(contact.getStatus()).isNull();
    }

    @Test
    void blog_shouldBuildCorrectly() {
        Blog blog = Blog.builder()
                .title("Test Blog")
                .slug("test-blog")
                .build();

        assertThat(blog.getTitle()).isEqualTo("Test Blog");
        assertThat(blog.getSlug()).isEqualTo("test-blog");
    }

}

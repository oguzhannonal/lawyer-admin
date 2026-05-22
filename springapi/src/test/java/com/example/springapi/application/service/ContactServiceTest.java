package com.example.springapi.application.service;

import com.example.springapi.application.dto.contact.ContactResponse;
import com.example.springapi.application.dto.contact.ContactStatsResponse;
import com.example.springapi.application.dto.contact.SubmitContactRequest;
import com.example.springapi.application.port.out.ContactRepositoryPort;
import com.example.springapi.domain.model.Contact;
import com.example.springapi.domain.model.enums.ContactStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContactServiceTest {

    @Mock
    private ContactRepositoryPort contactRepositoryPort;

    private ContactService contactService;

    @BeforeEach
    void setUp() {
        contactService = new ContactService(contactRepositoryPort);
    }

    @Test
    void submitContact_shouldSaveWithUnreadStatus() {
        SubmitContactRequest request = SubmitContactRequest.builder()
                .firstName("Ayşe")
                .lastName("Kaya")
                .email("ayse@test.com")
                .subject("Danışmanlık")
                .message("Merhaba, bilgi almak istiyorum")
                .build();

        Contact saved = Contact.builder()
                .id(1L)
                .firstName("Ayşe")
                .lastName("Kaya")
                .email("ayse@test.com")
                .subject("Danışmanlık")
                .message("Merhaba, bilgi almak istiyorum")
                .ipAddress("192.168.1.1")
                .status(ContactStatus.UNREAD)
                .createdAt(LocalDateTime.now())
                .build();

        when(contactRepositoryPort.save(any(Contact.class))).thenReturn(saved);

        ContactResponse response = contactService.submitContact(request, "192.168.1.1");

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getStatus()).isEqualTo(ContactStatus.UNREAD);
        assertThat(response.getFirstName()).isEqualTo("Ayşe");
        verify(contactRepositoryPort).save(argThat(c ->
                c.getStatus() == ContactStatus.UNREAD &&
                c.getIpAddress().equals("192.168.1.1")
        ));
    }

    @Test
    void getAllContacts_shouldReturnPagedResults() {
        Contact c1 = Contact.builder().id(1L).firstName("A").lastName("B").status(ContactStatus.UNREAD).build();
        Contact c2 = Contact.builder().id(2L).firstName("C").lastName("D").status(ContactStatus.READ).build();

        Page<Contact> page = new PageImpl<>(List.of(c1, c2));
        when(contactRepositoryPort.findAll(any(PageRequest.class))).thenReturn(page);

        Page<ContactResponse> result = contactService.getAllContacts(PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getFirstName()).isEqualTo("A");
    }

    @Test
    void getContactById_shouldReturnContact_whenExists() {
        Contact contact = Contact.builder()
                .id(1L)
                .firstName("Ali")
                .lastName("Veli")
                .email("ali@test.com")
                .subject("Test")
                .status(ContactStatus.UNREAD)
                .build();

        when(contactRepositoryPort.findById(1L)).thenReturn(Optional.of(contact));

        ContactResponse response = contactService.getContactById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("Ali");
    }

    @Test
    void getContactById_shouldThrow_whenNotFound() {
        when(contactRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactService.getContactById(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Contact message not found");
    }

    @Test
    void markContactAsRead_shouldChangeStatus() {
        Contact unread = Contact.builder()
                .id(1L)
                .firstName("Test")
                .status(ContactStatus.UNREAD)
                .build();

        Contact read = Contact.builder()
                .id(1L)
                .firstName("Test")
                .status(ContactStatus.READ)
                .build();

        when(contactRepositoryPort.findById(1L)).thenReturn(Optional.of(unread));
        when(contactRepositoryPort.save(any(Contact.class))).thenReturn(read);

        ContactResponse response = contactService.markContactAsRead(1L);

        assertThat(response.getStatus()).isEqualTo(ContactStatus.READ);
        verify(contactRepositoryPort).save(argThat(c -> c.getStatus() == ContactStatus.READ));
    }

    @Test
    void deleteContact_shouldDelete_whenExists() {
        Contact contact = Contact.builder().id(1L).firstName("Test").build();
        when(contactRepositoryPort.findById(1L)).thenReturn(Optional.of(contact));

        contactService.deleteContact(1L);

        verify(contactRepositoryPort).delete(contact);
    }

    @Test
    void deleteContact_shouldThrow_whenNotFound() {
        when(contactRepositoryPort.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contactService.deleteContact(999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Contact message not found");
    }

    @Test
    void getContactStats_shouldReturnCorrectCounts() {
        when(contactRepositoryPort.count()).thenReturn(15L);
        when(contactRepositoryPort.countByStatus(ContactStatus.UNREAD)).thenReturn(10L);
        when(contactRepositoryPort.countByStatus(ContactStatus.READ)).thenReturn(5L);

        ContactStatsResponse stats = contactService.getContactStats();

        assertThat(stats.getTotal()).isEqualTo(15);
        assertThat(stats.getUnread()).isEqualTo(10);
        assertThat(stats.getRead()).isEqualTo(5);
    }
}

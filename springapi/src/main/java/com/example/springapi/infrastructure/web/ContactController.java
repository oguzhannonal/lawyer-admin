package com.example.springapi.infrastructure.web;

import com.example.springapi.application.dto.contact.ContactResponse;
import com.example.springapi.application.dto.contact.ContactStatsResponse;
import com.example.springapi.application.dto.contact.SubmitContactRequest;
import com.example.springapi.application.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @PostMapping
    public ResponseEntity<ContactResponse> submit(@Valid @RequestBody SubmitContactRequest request,
                                                  HttpServletRequest httpRequest) {
        return ResponseEntity.ok(contactService.submitContact(request, httpRequest.getRemoteAddr()));
    }

    @GetMapping
    public ResponseEntity<Page<ContactResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(contactService.getAllContacts(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.getContactById(id));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<ContactResponse> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.markContactAsRead(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        contactService.deleteContact(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<ContactStatsResponse> getStats() {
        return ResponseEntity.ok(contactService.getContactStats());
    }
}

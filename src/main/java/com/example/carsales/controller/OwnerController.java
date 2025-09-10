package com.example.carsales.controller;

import com.example.carsales.dto.OwnerCreateDTO;
import com.example.carsales.dto.OwnerDTO;
import com.example.carsales.service.OwnerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/owners")
@CrossOrigin(origins = "*")
public class OwnerController {

    private final OwnerService ownerService;

    @Autowired
    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerOwner(@Valid @RequestBody OwnerCreateDTO ownerCreateDTO) {
        ownerService.createOwner(ownerCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Registration successful. Please login to get access token.");
    }

    @GetMapping("/{id}")
    public ResponseEntity<OwnerDTO> getOwnerById(@PathVariable Long id, Authentication authentication) {
        if (!isOwnerOrAdmin(id, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        OwnerDTO owner = ownerService.getOwnerById(id);
        return ResponseEntity.ok(owner);
    }

    @GetMapping("/profile")
    public ResponseEntity<OwnerDTO> getCurrentUserProfile(Authentication authentication) {
        String username = authentication.getName();
        OwnerDTO owner = ownerService.getOwnerByUsername(username);
        return ResponseEntity.ok(owner);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OwnerDTO> updateOwner(@PathVariable Long id,
                                                @Valid @RequestBody OwnerDTO ownerDTO,
                                                Authentication authentication) {
        if (!isOwnerOrAdmin(id, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        OwnerDTO updatedOwner = ownerService.updateOwner(id, ownerDTO);
        return ResponseEntity.ok(updatedOwner);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOwner(@PathVariable Long id, Authentication authentication) {
        if (!isOwnerOrAdmin(id, authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        ownerService.deleteOwner(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OwnerDTO>> getAllOwners() {
        List<OwnerDTO> owners = ownerService.getAllOwners();
        return ResponseEntity.ok(owners);
    }

    @GetMapping("/paginated")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<OwnerDTO>> getAllOwners(@PageableDefault(size = 10) Pageable pageable) {
        Page<OwnerDTO> ownersPage = ownerService.getAllOwners(pageable);
        return ResponseEntity.ok(ownersPage);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OwnerDTO>> searchOwners(@RequestParam String searchTerm) {
        List<OwnerDTO> owners = ownerService.searchOwners(searchTerm);
        return ResponseEntity.ok(owners);
    }

    @GetMapping("/exists/username/{username}")
    public ResponseEntity<Boolean> existsByUsername(@PathVariable String username) {
        boolean exists = ownerService.existsByUsername(username);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Boolean> existsByEmail(@PathVariable String email) {
        boolean exists = ownerService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }

    private boolean isOwnerOrAdmin(Long ownerId, Authentication authentication) {
        String username = authentication.getName();
        try {
            OwnerDTO owner = ownerService.getOwnerByUsername(username);
            return owner.getId().equals(ownerId) || isAdmin(authentication);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }
}
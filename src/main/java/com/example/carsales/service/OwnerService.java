package com.example.carsales.service;

import com.example.carsales.dto.OwnerCreateDTO;
import com.example.carsales.dto.OwnerDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface OwnerService {

    OwnerDTO createOwner(OwnerCreateDTO ownerCreateDTO);

    OwnerDTO getOwnerById(Long id);

    OwnerDTO getOwnerByUsername(String username);

    OwnerDTO updateOwner(Long id, OwnerDTO ownerDTO);

    void deleteOwner(Long id);

    List<OwnerDTO> getAllOwners();

    Page<OwnerDTO> getAllOwners(Pageable pageable);

    List<OwnerDTO> searchOwners(String searchTerm);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Long getCarCountByOwner(Long ownerId);
}

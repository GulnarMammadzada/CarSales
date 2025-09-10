package com.example.carsales.service.impl;

import com.example.carsales.dto.OwnerCreateDTO;
import com.example.carsales.dto.OwnerDTO;
import com.example.carsales.entity.Owner;
import com.example.carsales.exception.ResourceNotFoundException;
import com.example.carsales.mapper.OwnerMapper;
import com.example.carsales.repository.OwnerRepository;
import com.example.carsales.service.OwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;
    private final OwnerMapper ownerMapper;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public OwnerServiceImpl(OwnerRepository ownerRepository, OwnerMapper ownerMapper,
                            PasswordEncoder passwordEncoder) {
        this.ownerRepository = ownerRepository;
        this.ownerMapper = ownerMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public OwnerDTO createOwner(OwnerCreateDTO ownerCreateDTO) {
        Owner ownerEntity = ownerMapper.toEntity(ownerCreateDTO);
        ownerEntity.setPassword(passwordEncoder.encode(ownerCreateDTO.getPassword()));

        Owner savedOwner = ownerRepository.save(ownerEntity);
        return ownerMapper.toDTO(savedOwner);
    }

    @Override
    @Transactional(readOnly = true)
    public OwnerDTO getOwnerById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + id));
        return ownerMapper.toDTO(owner);
    }

    @Override
    @Transactional(readOnly = true)
    public OwnerDTO getOwnerByUsername(String username) {
        Owner owner = ownerRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with username: " + username));
        return ownerMapper.toDTO(owner);
    }

    @Override
    public OwnerDTO updateOwner(Long id, OwnerDTO ownerDTO) {
        Owner existingOwner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + id));

        ownerMapper.updateEntityFromDTO(ownerDTO, existingOwner);
        Owner updatedOwner = ownerRepository.save(existingOwner);
        return ownerMapper.toDTO(updatedOwner);
    }

    @Override
    public void deleteOwner(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + id));
        ownerRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OwnerDTO> getAllOwners() {
        List<Owner> owners = ownerRepository.findAll();
        return ownerMapper.toDTOList(owners);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OwnerDTO> getAllOwners(Pageable pageable) {
        Page<Owner> ownersPage = ownerRepository.findAllByOrderByCreatedAtDesc(pageable);
        return ownersPage.map(ownerMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OwnerDTO> searchOwners(String searchTerm) {
        List<Owner> owners = ownerRepository.searchOwners(searchTerm);
        return ownerMapper.toDTOList(owners);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return ownerRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return ownerRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getCarCountByOwner(Long ownerId) {
        return ownerRepository.countCarsByOwnerId(ownerId);
    }
}

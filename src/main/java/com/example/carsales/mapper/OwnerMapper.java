package com.example.carsales.mapper;

import com.example.carsales.dto.OwnerCreateDTO;
import com.example.carsales.dto.OwnerDTO;
import com.example.carsales.entity.Owner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OwnerMapper {

    private final CarMapper carMapper;

    public OwnerMapper(CarMapper carMapper) {
        this.carMapper = carMapper;
    }

    public OwnerDTO toDTO(Owner entity) {
        if (entity == null) return null;

        OwnerDTO dto = new OwnerDTO();
        dto.setId(entity.getId());
        dto.setFirstName(entity.getFirstName());
        dto.setLastName(entity.getLastName());
        dto.setEmail(entity.getEmail());
        dto.setPhoneNumber(entity.getPhoneNumber());
        dto.setUsername(entity.getUsername());
        dto.setAddress(entity.getAddress());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getCars() != null) {
            dto.setCars(carMapper.toDTOList(entity.getCars()));
        }

        return dto;
    }

    public Owner toEntity(OwnerCreateDTO createDTO) {
        if (createDTO == null) return null;

        Owner entity = new Owner();
        entity.setFirstName(createDTO.getFirstName());
        entity.setLastName(createDTO.getLastName());
        entity.setEmail(createDTO.getEmail());
        entity.setPhoneNumber(createDTO.getPhoneNumber());
        entity.setUsername(createDTO.getUsername());
        entity.setAddress(createDTO.getAddress());
        // Set default role as USER
        entity.setRole(Owner.Role.USER);

        return entity;
    }

    public void updateEntityFromDTO(OwnerDTO dto, Owner entity) {
        if (dto == null || entity == null) return;

        // Only update fields that should be modifiable
        // Note: We don't update username, role, or password through regular updates
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setEmail(dto.getEmail());
        entity.setPhoneNumber(dto.getPhoneNumber());
        entity.setAddress(dto.getAddress());
    }

    public List<OwnerDTO> toDTOList(List<Owner> entities) {
        return entities.stream().map(this::toDTO).toList();
    }
}
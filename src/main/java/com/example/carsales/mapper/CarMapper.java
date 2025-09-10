package com.example.carsales.mapper;

import com.example.carsales.dto.CarCreateDTO;
import com.example.carsales.dto.CarDTO;
import com.example.carsales.entity.Car;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CarMapper {

    public CarDTO toDTO(Car entity) {
        if (entity == null) return null;

        CarDTO dto = new CarDTO();
        dto.setId(entity.getId());
        dto.setBrand(entity.getBrand());
        dto.setModel(entity.getModel());
        dto.setYear(entity.getYear());
        dto.setColor(entity.getColor());
        dto.setPrice(entity.getPrice());
        dto.setDescription(entity.getDescription());
        dto.setMileage(entity.getMileage());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getOwner() != null) {
            dto.setOwnerId(entity.getOwner().getId());
            dto.setOwnerFullName(entity.getOwner().getFirstName() + " " + entity.getOwner().getLastName());
        }

        return dto;
    }

    public Car toEntity(CarCreateDTO createDTO) {
        if (createDTO == null) return null;

        Car entity = new Car();
        entity.setBrand(createDTO.getBrand());
        entity.setModel(createDTO.getModel());
        entity.setYear(createDTO.getYear());
        entity.setColor(createDTO.getColor());
        entity.setPrice(createDTO.getPrice());
        entity.setDescription(createDTO.getDescription());
        entity.setMileage(createDTO.getMileage());

        return entity;
    }

    public void updateEntityFromDTO(CarDTO dto, Car entity) {
        if (dto == null || entity == null) return;

        entity.setBrand(dto.getBrand());
        entity.setModel(dto.getModel());
        entity.setYear(dto.getYear());
        entity.setColor(dto.getColor());
        entity.setPrice(dto.getPrice());
        entity.setDescription(dto.getDescription());
        entity.setMileage(dto.getMileage());
    }

    public List<CarDTO> toDTOList(List<Car> entities) {
        return entities.stream().map(this::toDTO).toList();
    }
}
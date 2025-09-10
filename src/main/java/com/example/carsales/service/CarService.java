package com.example.carsales.service;

import com.example.carsales.dto.CarCreateDTO;
import com.example.carsales.dto.CarDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CarService {

    CarDTO createCar(CarCreateDTO carCreateDTO, Long ownerId);

    CarDTO getCarById(Long id);

    CarDTO updateCar(Long id, CarDTO carDTO, Long ownerId);

    void deleteCar(Long id, Long ownerId);

    List<CarDTO> getAllCars();

    Page<CarDTO> getAllCars(Pageable pageable);

    List<CarDTO> getCarsByOwner(Long ownerId);

    Page<CarDTO> getCarsByOwner(Long ownerId, Pageable pageable);

    List<CarDTO> filterCars(BigDecimal minPrice, BigDecimal maxPrice, Integer year, String color);

    Page<CarDTO> filterCars(BigDecimal minPrice, BigDecimal maxPrice, Integer year, String color, Pageable pageable);

    List<CarDTO> searchCars(String keyword);

    Page<CarDTO> searchCars(String keyword, Pageable pageable);

    boolean isCarOwner(Long carId, Long ownerId);

    Long getCarCountByOwner(Long ownerId);
}
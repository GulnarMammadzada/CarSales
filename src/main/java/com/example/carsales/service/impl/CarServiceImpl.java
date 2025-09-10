package com.example.carsales.service.impl;


import com.example.carsales.dto.CarCreateDTO;
import com.example.carsales.dto.CarDTO;
import com.example.carsales.entity.Car;
import com.example.carsales.entity.Owner;
import com.example.carsales.exception.ResourceNotFoundException;
import com.example.carsales.mapper.CarMapper;
import com.example.carsales.repository.CarRepository;
import com.example.carsales.repository.OwnerRepository;
import com.example.carsales.service.CarService;
import com.example.carsales.specification.CarSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;


@Service
@Transactional
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final OwnerRepository ownerRepository;
    private final CarMapper carMapper;

    @Autowired
    public CarServiceImpl(CarRepository carRepository, OwnerRepository ownerRepository, CarMapper carMapper) {
        this.carRepository = carRepository;
        this.ownerRepository = ownerRepository;
        this.carMapper = carMapper;
    }

    @Override
    public CarDTO createCar(CarCreateDTO carCreateDTO, Long ownerId) {
        Owner owner = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with id: " + ownerId));

        Car carEntity = carMapper.toEntity(carCreateDTO);
        carEntity.setOwner(owner);

        Car savedCar = carRepository.save(carEntity);
        return carMapper.toDTO(savedCar);
    }

    @Override
    @Transactional(readOnly = true)
    public CarDTO getCarById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));
        return carMapper.toDTO(car);
    }

    @Override
    public CarDTO updateCar(Long id, CarDTO carDTO, Long ownerId) {
        Car existingCar = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));

        if (!existingCar.getOwner().getId().equals(ownerId)) {
            throw new ResourceNotFoundException("Car not found for this owner");
        }

        carMapper.updateEntityFromDTO(carDTO, existingCar);
        Car updatedCar = carRepository.save(existingCar);
        return carMapper.toDTO(updatedCar);
    }

    @Override
    public void deleteCar(Long id, Long ownerId) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car not found with id: " + id));

        if (!car.getOwner().getId().equals(ownerId)) {
            throw new ResourceNotFoundException("Car not found for this owner");
        }

        carRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDTO> getAllCars() {
        List<Car> cars = carRepository.findAll();
        return carMapper.toDTOList(cars);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarDTO> getAllCars(Pageable pageable) {
        Page<Car> carsPage = carRepository.findAll(pageable);
        return carsPage.map(carMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDTO> getCarsByOwner(Long ownerId) {
        List<Car> cars = carRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
        return carMapper.toDTOList(cars);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarDTO> getCarsByOwner(Long ownerId, Pageable pageable) {
        Page<Car> carsPage = carRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId, pageable);
        return carsPage.map(carMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDTO> filterCars(BigDecimal minPrice, BigDecimal maxPrice, Integer year, String color) {
        List<Car> cars = carRepository.findAll(CarSpecification.filterBy(minPrice, maxPrice, year, color));
        return carMapper.toDTOList(cars);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarDTO> filterCars(BigDecimal minPrice, BigDecimal maxPrice, Integer year, String color, Pageable pageable) {
        Page<Car> carsPage = carRepository.findAll(CarSpecification.filterBy(minPrice, maxPrice, year, color), pageable);
        return carsPage.map(carMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarDTO> searchCars(String keyword) {
        List<Car> cars = carRepository.searchCars(keyword);
        return carMapper.toDTOList(cars);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CarDTO> searchCars(String keyword, Pageable pageable) {
        Page<Car> carsPage = carRepository.searchCars(keyword, pageable);
        return carsPage.map(carMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isCarOwner(Long carId, Long ownerId) {
        return carRepository.existsByOwnerIdAndId(ownerId, carId);
    }

    @Override
    @Transactional(readOnly = true)
    public Long getCarCountByOwner(Long ownerId) {
        return carRepository.countByOwnerId(ownerId);
    }
}
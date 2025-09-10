package com.example.carsales.controller;

import com.example.carsales.dto.CarCreateDTO;
import com.example.carsales.dto.CarDTO;
import com.example.carsales.dto.OwnerDTO;
import com.example.carsales.service.CarService;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;
    private final OwnerService ownerService;

    @Autowired
    public CarController(CarService carService, OwnerService ownerService) {
        this.carService = carService;
        this.ownerService = ownerService;
    }

    @PostMapping
    public ResponseEntity<CarDTO> createCar(@Valid @RequestBody CarCreateDTO carCreateDTO,
                                            Authentication authentication) {
        String username = authentication.getName();
        OwnerDTO owner = ownerService.getOwnerByUsername(username);

        CarDTO createdCar = carService.createCar(carCreateDTO, owner.getId());
        return new ResponseEntity<>(createdCar, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarDTO> getCarById(@PathVariable Long id, Authentication authentication) {
        CarDTO car = carService.getCarById(id);

        if (!isCarOwnerOrAdmin(car.getOwnerId(), authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(car);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarDTO> updateCar(@PathVariable Long id,
                                            @Valid @RequestBody CarDTO carDTO,
                                            Authentication authentication) {
        String username = authentication.getName();
        OwnerDTO owner = ownerService.getOwnerByUsername(username);

        CarDTO existingCar = carService.getCarById(id);
        if (!isCarOwnerOrAdmin(existingCar.getOwnerId(), authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        CarDTO updatedCar = carService.updateCar(id, carDTO, owner.getId());
        return ResponseEntity.ok(updatedCar);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable Long id, Authentication authentication) {
        String username = authentication.getName();
        OwnerDTO owner = ownerService.getOwnerByUsername(username);

        CarDTO existingCar = carService.getCarById(id);
        if (!isCarOwnerOrAdmin(existingCar.getOwnerId(), authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        carService.deleteCar(id, owner.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my-cars")
    public ResponseEntity<List<CarDTO>> getMyCars(Authentication authentication) {
        String username = authentication.getName();
        OwnerDTO owner = ownerService.getOwnerByUsername(username);

        List<CarDTO> cars = carService.getCarsByOwner(owner.getId());
        return ResponseEntity.ok(cars);
    }

    @GetMapping("/my-cars/paginated")
    public ResponseEntity<Page<CarDTO>> getMyCarsPaginated(@PageableDefault(size = 10) Pageable pageable,
                                                           Authentication authentication) {
        String username = authentication.getName();
        OwnerDTO owner = ownerService.getOwnerByUsername(username);

        Page<CarDTO> carsPage = carService.getCarsByOwner(owner.getId(), pageable);
        return ResponseEntity.ok(carsPage);
    }

    @GetMapping("/owner/{ownerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CarDTO>> getCarsByOwner(@PathVariable Long ownerId) {
        List<CarDTO> cars = carService.getCarsByOwner(ownerId);
        return ResponseEntity.ok(cars);
    }

    @GetMapping("/public")
    public ResponseEntity<List<CarDTO>> getAllCars() {
        List<CarDTO> cars = carService.getAllCars();
        return ResponseEntity.ok(cars);
    }

    @GetMapping("/public/paginated")
    public ResponseEntity<Page<CarDTO>> getAllCarsPaginated(@PageableDefault(size = 10) Pageable pageable) {
        Page<CarDTO> carsPage = carService.getAllCars(pageable);
        return ResponseEntity.ok(carsPage);
    }

    @GetMapping("/public/filter")
    public ResponseEntity<List<CarDTO>> filterCars(
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String color) {
        List<CarDTO> cars = carService.filterCars(minPrice, maxPrice, year, color);
        return ResponseEntity.ok(cars);
    }

    @GetMapping("/public/search")
    public ResponseEntity<List<CarDTO>> searchCars(@RequestParam String keyword) {
        List<CarDTO> cars = carService.searchCars(keyword);
        return ResponseEntity.ok(cars);
    }


    private boolean isCarOwnerOrAdmin(Long carOwnerId, Authentication authentication) {
        if (authentication == null) {
            return false;
        }

        try {
            if (isAdmin(authentication)) {
                return true;
            }

            String username = authentication.getName();
            OwnerDTO owner = ownerService.getOwnerByUsername(username);

            return owner.getId().equals(carOwnerId);

        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }
}
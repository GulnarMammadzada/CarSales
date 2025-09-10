package com.example.carsales.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarDTO {

    private Long id;

    @NotBlank(message = "Brand cannot be blank")
    @Size(min = 2, max = 50, message = "Brand must be between 2 and 50 characters")
    private String brand;

    @NotBlank(message = "Model cannot be blank")
    @Size(min = 2, max = 50, message = "Model must be between 2 and 50 characters")
    private String model;

    @NotNull(message = "Year cannot be null")
    @Min(value = 1900, message = "Year must be greater than 1900")
    @Max(value = 2025, message = "Year cannot be greater than 2025")
    private Integer year;

    @NotBlank(message = "Color cannot be blank")
    @Size(min = 3, max = 30, message = "Color must be between 3 and 30 characters")
    private String color;

    @NotNull(message = "Price cannot be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotNull(message = "Mileage cannot be null")
    @Min(value = 0, message = "Mileage cannot be negative")
    private Long mileage;

    private Long ownerId;
    private String ownerFullName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
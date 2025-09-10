package com.example.carsales.repository;

import com.example.carsales.entity.Car;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarRepository extends JpaRepository<Car, Long>, JpaSpecificationExecutor<Car> {

    List<Car> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    Page<Car> findByOwnerIdOrderByCreatedAtDesc(Long ownerId, Pageable pageable);

    @Query("SELECT c FROM Car c WHERE " +
            "(LOWER(c.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.model) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.color) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY c.createdAt DESC")
    List<Car> searchCars(@Param("keyword") String keyword);

    @Query("SELECT c FROM Car c WHERE " +
            "(LOWER(c.brand) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.model) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.color) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY c.createdAt DESC")
    Page<Car> searchCars(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByOwnerIdAndId(Long ownerId, Long carId);

    long countByOwnerId(Long ownerId);
}

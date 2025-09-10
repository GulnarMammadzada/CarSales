package com.example.carsales.repository;

import com.example.carsales.entity.Owner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByUsername(String username);

    Optional<Owner> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Page<Owner> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT o FROM Owner o WHERE " +
            "LOWER(o.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(o.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(o.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Owner> searchOwners(@Param("searchTerm") String searchTerm);

    @Query("SELECT COUNT(c) FROM Owner o JOIN o.cars c WHERE o.id = :ownerId")
    Long countCarsByOwnerId(@Param("ownerId") Long ownerId);
}
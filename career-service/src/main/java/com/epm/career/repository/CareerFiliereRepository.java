package com.epm.career.repository;

import com.epm.career.entity.CareerFiliere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CareerFiliereRepository extends JpaRepository<CareerFiliere, UUID> {

    Optional<CareerFiliere> findByCode(String code);

    boolean existsByCode(String code);

    List<CareerFiliere> findByIsActiveTrueOrderByDisplayOrderAsc();

    @Query("SELECT f FROM CareerFiliere f LEFT JOIN FETCH f.ladders WHERE f.id = :id")
    Optional<CareerFiliere> findByIdWithLadders(@Param("id") UUID id);

    @Query("SELECT f FROM CareerFiliere f LEFT JOIN FETCH f.ladders l LEFT JOIN FETCH l.steps WHERE f.isActive = true ORDER BY f.displayOrder")
    List<CareerFiliere> findAllWithLaddersAndSteps();
}

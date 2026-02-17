package com.vaibhavpal.car_rental_service.repository;

import com.vaibhavpal.car_rental_service.entity.CarEntity;
import com.vaibhavpal.car_rental_service.enums.CarType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarRepository extends JpaRepository<CarEntity,Long> {

    Page<CarEntity> findByActiveTrue(Pageable pageable);

    Page<CarEntity> findByTypeAndActiveTrue(CarType type, Pageable pageable);
}

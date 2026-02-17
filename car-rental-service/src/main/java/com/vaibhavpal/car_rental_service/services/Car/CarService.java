package com.vaibhavpal.car_rental_service.services.Car;

import com.vaibhavpal.car_rental_service.dto.car.CarRequestDTO;
import com.vaibhavpal.car_rental_service.dto.car.CarResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CarService {

    // CREATE
    CarResponseDTO createCar(CarRequestDTO requestDTO);

    // READ
    Page<CarResponseDTO> getAllActiveCars(Pageable pageable);

    Page<CarResponseDTO> getCarsByType(String type, Pageable pageable);

    CarResponseDTO getCarById(Long id);

    // UPDATE
    CarResponseDTO updateCar(Long id, CarRequestDTO requestDTO);

    // SOFT DELETE
    void disableCar(Long id);
}

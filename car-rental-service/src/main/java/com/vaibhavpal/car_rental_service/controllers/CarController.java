package com.vaibhavpal.car_rental_service.controllers;

import com.vaibhavpal.car_rental_service.dto.car.CarRequestDTO;
import com.vaibhavpal.car_rental_service.dto.car.CarResponseDTO;
import com.vaibhavpal.car_rental_service.services.Car.CarServiceImpl;
//import com.vaibhavpal.car_rental_service.services.CarService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class CarController {

    private final CarServiceImpl carService;

    // Create Car
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarResponseDTO createCar(
            @Valid @RequestBody CarRequestDTO requestDTO) {

        log.info("Received request to create car: {} {}",
                requestDTO.getBrand(), requestDTO.getModel());

        CarResponseDTO response = carService.createCar(requestDTO);

        log.info("Car created successfully with ID: {}", response.getId());

        return response;
    }

    // Get Car by ID
    @GetMapping("/{id}")
    public CarResponseDTO getCarById(@PathVariable Long id) {

        log.info("Received request to fetch car with ID: {}", id);

        CarResponseDTO response = carService.getCarById(id);

        log.debug("Car details fetched: {}", response);

        return response;
    }

    // Get All Active Cars (Pagination)
    @GetMapping
    public Page<CarResponseDTO> getAllActiveCars(
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {

        log.info("Fetching active cars with page: {}, size: {}, sort: {}",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort());

        Page<CarResponseDTO> response =
                carService.getAllActiveCars(pageable);

        log.info("Total cars fetched: {}", response.getTotalElements());

        return response;
    }

    // Get Cars By Type (Pagination)
    @GetMapping("/type/{type}")
    public Page<CarResponseDTO> getCarsByType(
            @PathVariable String type,
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {

        log.info("Fetching cars by type: {}", type);

        return carService.getCarsByType(type, pageable);
    }

    // Update Car
    @PutMapping("/{id}")
    public CarResponseDTO updateCar(
            @PathVariable Long id,
            @Valid @RequestBody CarRequestDTO requestDTO) {

        log.info("Received request to update car with ID: {}", id);

        CarResponseDTO response =
                carService.updateCar(id, requestDTO);

        log.info("Car updated successfully with ID: {}", id);

        return response;
    }

    // Delete Car
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCar(@PathVariable Long id) {

        log.warn("Received request to delete car with ID: {}", id);

        carService.disableCar(id);

        log.info("Car deleted successfully with ID: {}", id);
    }
}

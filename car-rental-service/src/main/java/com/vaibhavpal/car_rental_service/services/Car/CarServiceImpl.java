package com.vaibhavpal.car_rental_service.services.Car;

import com.vaibhavpal.car_rental_service.dto.car.CarRequestDTO;
import com.vaibhavpal.car_rental_service.dto.car.CarResponseDTO;
import com.vaibhavpal.car_rental_service.entity.CarEntity;
import com.vaibhavpal.car_rental_service.enums.CarType;
import com.vaibhavpal.car_rental_service.exceptions.BadRequestException;
import com.vaibhavpal.car_rental_service.exceptions.ResourceNotFoundException;
import com.vaibhavpal.car_rental_service.repository.CarRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarServiceImpl implements CarService {

    private final CarRepository carRepository;
    private final ModelMapper modelMapper;

    @Override
    public CarResponseDTO createCar(CarRequestDTO requestDTO) {

        log.info("Creating car {} {}", requestDTO.getBrand(), requestDTO.getModel());

        CarEntity car = modelMapper.map(requestDTO, CarEntity.class);

        CarEntity savedCar = carRepository.save(car);

        return modelMapper.map(savedCar, CarResponseDTO.class);
    }

    @Override
    public Page<CarResponseDTO> getAllActiveCars(Pageable pageable) {

        return carRepository.findByActiveTrue(pageable)
                .map(car -> modelMapper.map(car, CarResponseDTO.class));
    }

    @Override
    public Page<CarResponseDTO> getCarsByType(String type, Pageable pageable) {

        CarType carType;
        try {
            carType = CarType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid car type: " + type);
        }

        return carRepository.findByTypeAndActiveTrue(carType, pageable)
                .map(car -> modelMapper.map(car, CarResponseDTO.class));
    }

    @Override
    public CarResponseDTO getCarById(Long id) {

        CarEntity car = carRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Car not found with id " + id));

        return modelMapper.map(car, CarResponseDTO.class);
    }

    @Override
    public CarResponseDTO updateCar(Long id, CarRequestDTO requestDTO) {

        CarEntity car = carRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Car not found with id " + id));

        car.setBrand(requestDTO.getBrand());
        car.setModel(requestDTO.getModel());
        car.setType(requestDTO.getType());
        car.setPricePerDay(requestDTO.getPricePerDay());
        car.setActive(requestDTO.getActive());

        return modelMapper.map(carRepository.save(car), CarResponseDTO.class);
    }

    @Override
    public void disableCar(Long id) {

        CarEntity car = carRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Car not found with id " + id));

        car.setActive(false);
        carRepository.save(car);
    }
}

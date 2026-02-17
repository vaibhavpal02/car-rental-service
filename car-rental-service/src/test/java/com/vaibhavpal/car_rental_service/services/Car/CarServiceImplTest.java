package com.vaibhavpal.car_rental_service.services.Car;

import com.vaibhavpal.car_rental_service.dto.car.CarRequestDTO;
import com.vaibhavpal.car_rental_service.dto.car.CarResponseDTO;
import com.vaibhavpal.car_rental_service.entity.CarEntity;
import com.vaibhavpal.car_rental_service.enums.CarType;
import com.vaibhavpal.car_rental_service.exceptions.BadRequestException;
import com.vaibhavpal.car_rental_service.exceptions.ResourceNotFoundException;
import com.vaibhavpal.car_rental_service.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarServiceImplTest {

    @Mock
    private CarRepository carRepository;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private CarServiceImpl carService;

    private CarEntity carEntity;
    private CarRequestDTO carRequestDTO;
    private CarResponseDTO carResponseDTO;

    @BeforeEach
    void setUp() {
        carEntity = new CarEntity();
        carEntity.setId(1L);
        carEntity.setBrand("Toyota");
        carEntity.setModel("Camry");
        carEntity.setType(CarType.SEDAN);
        carEntity.setPricePerDay(new BigDecimal("100.00"));
        carEntity.setActive(true);

        carRequestDTO = new CarRequestDTO();
        carRequestDTO.setBrand("Toyota");
        carRequestDTO.setModel("Camry");
        carRequestDTO.setType(CarType.SEDAN);
        carRequestDTO.setPricePerDay(new BigDecimal("100.00"));
        carRequestDTO.setActive(true);

        carResponseDTO = new CarResponseDTO();
        carResponseDTO.setId(1L);
        carResponseDTO.setBrand("Toyota");
        carResponseDTO.setModel("Camry");
        carResponseDTO.setType(CarType.SEDAN);
        carResponseDTO.setPricePerDay(new BigDecimal("100.00"));
        carResponseDTO.setActive(true);
    }

    // ─────────────────────────────────────────────
    // createCar
    // ─────────────────────────────────────────────

    @Test
    void createCar_successTestCase() {
        Long id = 1L;
        CarEntity savedCar = new CarEntity();
        savedCar.setId(id);
        // assign
        when(modelMapper.map(carRequestDTO, CarEntity.class)).thenReturn(carEntity);
        when(carRepository.save(carEntity)).thenReturn(savedCar);
        when(modelMapper.map(savedCar, CarResponseDTO.class)).thenReturn(carResponseDTO);
        // act
        CarResponseDTO result = carService.createCar(carRequestDTO);
        // assert
        assertThat(result).isNotNull();
        assertThat(result.getBrand()).isEqualTo("Toyota");
        assertThat(result.getId()).isEqualTo(id);
        // verify
        verify(carRepository, times(1)).save(carEntity);
        verify(modelMapper).map(savedCar, CarResponseDTO.class);
    }

    @Test
    void createCar_failureTestCase() {
        // assign
        when(modelMapper.map(carRequestDTO, CarEntity.class)).thenReturn(carEntity);
        when(carRepository.save(carEntity)).thenThrow(new RuntimeException("DB Error"));
        // act
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> carService.createCar(carRequestDTO));
        // assert
        assertThat(exception.getMessage()).isEqualTo("DB Error");
    }

    // ─────────────────────────────────────────────
    // getAllActiveCars
    // ─────────────────────────────────────────────

    @Test
    void getAllActiveCars_successTestCase() {
        PageRequest pageable = PageRequest.of(0, 2);
        List<CarEntity> entityList = List.of(carEntity);
        Page<CarEntity> entityPage = new PageImpl<>(entityList, pageable, entityList.size());
        // assign
        when(carRepository.findByActiveTrue(pageable)).thenReturn(entityPage);
        when(modelMapper.map(carEntity, CarResponseDTO.class)).thenReturn(carResponseDTO);
        // act
        Page<CarResponseDTO> result = carService.getAllActiveCars(pageable);
        // assert
        assertThat(result).isNotNull();
        assertThat(result.getContent().size()).isEqualTo(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(1L);
        // verify
        verify(carRepository).findByActiveTrue(pageable);
        verify(modelMapper).map(carEntity, CarResponseDTO.class);
    }

    @Test
    void getAllActiveCars_failureTestCase() {
        PageRequest pageable = PageRequest.of(0, 5);
        // assign
        when(carRepository.findByActiveTrue(pageable))
                .thenThrow(new RuntimeException("Database error"));
        // act
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> carService.getAllActiveCars(pageable));
        // assert
        assertThat(exception.getMessage()).isEqualTo("Database error");
        // verify
        verify(carRepository).findByActiveTrue(pageable);
    }

    // ─────────────────────────────────────────────
    // getCarsByType
    // ─────────────────────────────────────────────

    @Test
    void getCarsByType_successTestCase() {
        PageRequest pageable = PageRequest.of(0, 2);
        List<CarEntity> entityList = List.of(carEntity);
        Page<CarEntity> entityPage = new PageImpl<>(entityList, pageable, entityList.size());
        // assign
        when(carRepository.findByTypeAndActiveTrue(CarType.SEDAN, pageable)).thenReturn(entityPage);
        when(modelMapper.map(carEntity, CarResponseDTO.class)).thenReturn(carResponseDTO);
        // act
        Page<CarResponseDTO> result = carService.getCarsByType("SEDAN", pageable);
        // assert
        assertThat(result).isNotNull();
        assertThat(result.getContent().size()).isEqualTo(1);
        assertThat(result.getContent().get(0).getType()).isEqualTo(CarType.SEDAN);
        // verify
        verify(carRepository).findByTypeAndActiveTrue(CarType.SEDAN, pageable);
        verify(modelMapper).map(carEntity, CarResponseDTO.class);
    }

    @Test
    void getCarsByType_invalidType_failureTestCase() {
        PageRequest pageable = PageRequest.of(0, 2);
        // act
        RuntimeException exception = assertThrows(BadRequestException.class,
                () -> carService.getCarsByType("INVALID_TYPE", pageable));
        // assert
        assertThat(exception.getMessage()).isEqualTo("Invalid car type: INVALID_TYPE");
        // verify
        verifyNoInteractions(carRepository);
        verifyNoInteractions(modelMapper);
    }

    // ─────────────────────────────────────────────
    // getCarById
    // ─────────────────────────────────────────────

    @Test
    void getCarById_successTestCase() {
        Long id = 1L;
        // assign
        when(carRepository.findById(id)).thenReturn(Optional.of(carEntity));
        when(modelMapper.map(carEntity, CarResponseDTO.class)).thenReturn(carResponseDTO);
        // act
        CarResponseDTO result = carService.getCarById(id);
        // assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        // verify
        verify(carRepository, times(1)).findById(id);
        verify(modelMapper).map(carEntity, CarResponseDTO.class);
    }

    @Test
    void getCarById_failureTestCase() {
        Long id = 1L;
        // assign
        when(carRepository.findById(id)).thenReturn(Optional.empty());
        // act
        RuntimeException exception = assertThrows(ResourceNotFoundException.class,
                () -> carService.getCarById(id));
        // assert
        assertThat(exception.getMessage()).isEqualTo("Car not found with id " + id);
        // verify
        verify(carRepository).findById(id);
        verifyNoInteractions(modelMapper);
    }

    // ─────────────────────────────────────────────
    // updateCar
    // ─────────────────────────────────────────────

    @Test
    void updateCar_successTestCase() {
        Long id = 1L;
        // arrange
        when(carRepository.findById(id)).thenReturn(Optional.of(carEntity));
        when(carRepository.save(carEntity)).thenReturn(carEntity);
        when(modelMapper.map(carEntity, CarResponseDTO.class)).thenReturn(carResponseDTO);
        // act
        CarResponseDTO result = carService.updateCar(id, carRequestDTO);
        // assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        // verify
        verify(carRepository).findById(id);
        verify(carRepository).save(carEntity);
        verify(modelMapper).map(carEntity, CarResponseDTO.class);
    }

    @Test
    void updateCar_failureTestCase() {
        Long id = 1L;
        // arrange
        when(carRepository.findById(id)).thenReturn(Optional.empty());
        // act
        RuntimeException exception = assertThrows(ResourceNotFoundException.class,
                () -> carService.updateCar(id, carRequestDTO));
        // assert
        assertThat(exception.getMessage()).isEqualTo("Car not found with id " + id);
        // verify
        verify(carRepository).findById(id);
        verify(carRepository, never()).save(any());
        verifyNoInteractions(modelMapper);
    }

    // ─────────────────────────────────────────────
    // disableCar
    // ─────────────────────────────────────────────

    @Test
    void disableCar_successTestCase() {

        Long carId = 1L;

        CarEntity car = new CarEntity();
        car.setId(carId);
        car.setActive(true);

        when(carRepository.findById(carId))
                .thenReturn(Optional.of(car));

        when(carRepository.save(any(CarEntity.class)))
                .thenReturn(car);

        carService.disableCar(carId);

//        assertFalse(car.isActive());

        verify(carRepository).save(car);
    }


    @Test
    void disableCar_failureTestCase() {
        Long id = 1L;
        // assign
        when(carRepository.findById(id)).thenReturn(Optional.empty());
        // act
        RuntimeException exception = assertThrows(ResourceNotFoundException.class,
                () -> carService.disableCar(id));
        // assert
        assertThat(exception.getMessage()).isEqualTo("Car not found with id " + id);
        // verify
        verify(carRepository).findById(id);
        verify(carRepository, never()).save(any());
    }
}
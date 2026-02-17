package com.vaibhavpal.car_rental_service.services.Book;

import com.vaibhavpal.car_rental_service.dto.booking.BookingRequestDTO;
import com.vaibhavpal.car_rental_service.dto.booking.BookingResponseDTO;
import com.vaibhavpal.car_rental_service.entity.BookingEntity;
import com.vaibhavpal.car_rental_service.entity.CarEntity;
import com.vaibhavpal.car_rental_service.enums.BookingStatus;
import com.vaibhavpal.car_rental_service.exceptions.BadRequestException;
import com.vaibhavpal.car_rental_service.exceptions.ConflictException;
import com.vaibhavpal.car_rental_service.exceptions.ResourceNotFoundException;
import com.vaibhavpal.car_rental_service.repository.BookingRepository;
import com.vaibhavpal.car_rental_service.repository.CarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private CarRepository carRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private CarEntity car;
    private BookingRequestDTO requestDTO;
    private BookingEntity bookingEntity;
    private BookingResponseDTO responseDTO;

    @BeforeEach
    void setUp() {

        car = new CarEntity();
        car.setId(1L);
        car.setBrand("Toyota");
        car.setModel("Camry");
        car.setActive(true);
        car.setPricePerDay(new BigDecimal("100"));

        requestDTO = new BookingRequestDTO();
        requestDTO.setCarId(1L);
        requestDTO.setUserName("Vaibhav");
        requestDTO.setStartDate(LocalDate.now());
        requestDTO.setEndDate(LocalDate.now().plusDays(2));

        bookingEntity = BookingEntity.builder()
                .id(10L)
                .userName("Vaibhav")
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .totalAmount(new BigDecimal("200"))
                .status(BookingStatus.BOOKED)
                .car(car)
                .build();

        responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(10L);
        responseDTO.setCarBrand("Toyota");
        responseDTO.setCarModel("Camry");
        responseDTO.setStatus(BookingStatus.BOOKED);
    }

    // ─────────────────────────────────────────────
    // createBooking SUCCESS
    // ─────────────────────────────────────────────

    @Test
    void createBooking_successTestCase() {

        when(carRepository.findById(1L)).thenReturn(Optional.of(car));
        when(bookingRepository.existsOverlappingBooking(
                anyLong(), any(), any(), any()))
                .thenReturn(false);
        when(bookingRepository.save(any(BookingEntity.class)))
                .thenReturn(bookingEntity);
        when(modelMapper.map(bookingEntity, BookingResponseDTO.class))
                .thenReturn(responseDTO);

        BookingResponseDTO result = bookingService.createBooking(requestDTO);

        assertThat(result).isNotNull();
        assertThat(result.getBookingId()).isEqualTo(10L);

        verify(bookingRepository).save(any(BookingEntity.class));
    }

    // ─────────────────────────────────────────────
    // createBooking CAR NOT FOUND
    // ─────────────────────────────────────────────

    @Test
    void createBooking_carNotFound_failureTestCase() {

        when(carRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class,
                        () -> bookingService.createBooking(requestDTO));

        assertThat(exception.getMessage())
                .isEqualTo("Car not found with id 1");
    }

    // ─────────────────────────────────────────────
    // createBooking INACTIVE CAR
    // ─────────────────────────────────────────────

    @Test
    void createBooking_inactiveCar_failureTestCase() {

        car.setActive(false);

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        BadRequestException exception =
                assertThrows(BadRequestException.class,
                        () -> bookingService.createBooking(requestDTO));

        assertThat(exception.getMessage())
                .isEqualTo("Car is not available for booking");
    }

    // ─────────────────────────────────────────────
    // createBooking INVALID DATES
    // ─────────────────────────────────────────────

    @Test
    void createBooking_invalidDates_failureTestCase() {

        requestDTO.setEndDate(LocalDate.now()); // same day → 0 days

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        BadRequestException exception =
                assertThrows(BadRequestException.class,
                        () -> bookingService.createBooking(requestDTO));

        assertThat(exception.getMessage())
                .isEqualTo("Invalid booking dates");
    }

    // ─────────────────────────────────────────────
    // createBooking OVERLAPPING
    // ─────────────────────────────────────────────

    @Test
    void createBooking_conflict_failureTestCase() {

        when(carRepository.findById(1L))
                .thenReturn(Optional.of(car));

        when(bookingRepository.existsOverlappingBooking(
                anyLong(), any(), any(), eq(BookingStatus.BOOKED)))
                .thenReturn(true);

        ConflictException exception =
                assertThrows(ConflictException.class,
                        () -> bookingService.createBooking(requestDTO));

        assertThat(exception.getMessage())
                .isEqualTo("Car already booked for selected dates");
    }

    // ─────────────────────────────────────────────
    // cancelBooking SUCCESS
    // ─────────────────────────────────────────────

    @Test
    void cancelBooking_successTestCase() {

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(bookingEntity));
        when(bookingRepository.save(any()))
                .thenReturn(bookingEntity);
        when(modelMapper.map(bookingEntity, BookingResponseDTO.class))
                .thenReturn(responseDTO);

        BookingResponseDTO result =
                bookingService.cancelBooking(10L);

        assertThat(result).isNotNull();
        verify(bookingRepository).save(bookingEntity);
    }

    // ─────────────────────────────────────────────
    // cancelBooking ALREADY CANCELLED
    // ─────────────────────────────────────────────

    @Test
    void cancelBooking_alreadyCancelled_failureTestCase() {

        bookingEntity.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(bookingEntity));

        BadRequestException exception =
                assertThrows(BadRequestException.class,
                        () -> bookingService.cancelBooking(10L));

        assertThat(exception.getMessage())
                .isEqualTo("Booking already cancelled");
    }

    // ─────────────────────────────────────────────
    // getBookingById SUCCESS
    // ─────────────────────────────────────────────

    @Test
    void getBookingById_successTestCase() {

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.of(bookingEntity));
        when(modelMapper.map(bookingEntity, BookingResponseDTO.class))
                .thenReturn(responseDTO);

        BookingResponseDTO result =
                bookingService.getBookingById(10L);

        assertThat(result).isNotNull();
        assertThat(result.getBookingId()).isEqualTo(10L);
    }

    // ─────────────────────────────────────────────
    // getBookingById NOT FOUND
    // ─────────────────────────────────────────────

    @Test
    void getBookingById_failureTestCase() {

        when(bookingRepository.findById(10L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class,
                        () -> bookingService.getBookingById(10L));

        assertThat(exception.getMessage())
                .isEqualTo("Booking not found with id 10");
    }
}

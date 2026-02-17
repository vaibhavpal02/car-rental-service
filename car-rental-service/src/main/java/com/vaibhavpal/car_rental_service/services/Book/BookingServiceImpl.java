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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final CarRepository carRepository;
    private final ModelMapper modelMapper;

    @Override
    public BookingResponseDTO createBooking(BookingRequestDTO requestDTO) {

        log.info("Creating booking for carId={}", requestDTO.getCarId());

        CarEntity car = carRepository.findById(requestDTO.getCarId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Car not found with id " + requestDTO.getCarId()));

        if (!car.getActive()) {
            throw new BadRequestException("Car is not available for booking");
        }

        long days = ChronoUnit.DAYS.between(
                requestDTO.getStartDate(),
                requestDTO.getEndDate()
        );

        if (days <= 0) {
            throw new BadRequestException("Invalid booking dates");
        }

        //  DOUBLE BOOKING CHECK
        boolean bookingExists =
                bookingRepository.existsOverlappingBooking(
                        car.getId(),
                        requestDTO.getStartDate(),
                        requestDTO.getEndDate(),
                        BookingStatus.BOOKED
                );

        if (bookingExists) {
            throw new ConflictException("Car already booked for selected dates");
        }

        BigDecimal totalAmount =
                car.getPricePerDay().multiply(BigDecimal.valueOf(days));

        BookingEntity booking = BookingEntity.builder()
                .userName(requestDTO.getUserName())
                .startDate(requestDTO.getStartDate())
                .endDate(requestDTO.getEndDate())
                .totalAmount(totalAmount)
                .status(BookingStatus.BOOKED)
                .car(car)
                .build();

        BookingEntity savedBooking = bookingRepository.save(booking);

        log.info("Booking created successfully id={}", savedBooking.getId());

        return mapToResponse(savedBooking);
    }

    @Override
    public BookingResponseDTO cancelBooking(Long id) {

        log.info("Cancelling booking id={}", id);

        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id " + id));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Booking already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        log.info("Booking cancelled successfully id={}", id);

        return mapToResponse(booking);
    }

    @Override
    public BookingResponseDTO getBookingById(Long id) {

        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with id " + id));

        return mapToResponse(booking);
    }

    @Override
    public Page<BookingResponseDTO> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public Page<BookingResponseDTO> getBookingsByStatus(
            BookingStatus status, Pageable pageable) {

        return bookingRepository.findByStatus(status, pageable)
                .map(this::mapToResponse);
    }

    private BookingResponseDTO mapToResponse(BookingEntity booking) {

        BookingResponseDTO response =
                modelMapper.map(booking, BookingResponseDTO.class);

        response.setBookingId(booking.getId());
        response.setCarBrand(booking.getCar().getBrand());
        response.setCarModel(booking.getCar().getModel());

        return response;
    }
}

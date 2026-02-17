package com.vaibhavpal.car_rental_service.controllers;

import com.vaibhavpal.car_rental_service.dto.booking.BookingRequestDTO;
import com.vaibhavpal.car_rental_service.dto.booking.BookingResponseDTO;
import com.vaibhavpal.car_rental_service.services.Book.BookingServiceImpl;
//import com.vaibhavpal.car_rental_service.services.BookingService;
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
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingServiceImpl bookingService;

    // Create Booking
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponseDTO createBooking(
            @Valid @RequestBody BookingRequestDTO requestDTO) {

        log.info("Received request to create booking for car ID: {}",
                requestDTO.getCarId());

        BookingResponseDTO response =
                bookingService.createBooking(requestDTO);

        log.info("Booking created successfully with ID: {}",
                response.getBookingId());

        return response;
    }

    // Get Booking by ID
    @GetMapping("/{id}")
    public BookingResponseDTO getBookingById(@PathVariable Long id) {

        log.info("Received request to fetch booking with ID: {}", id);

        BookingResponseDTO response =
                bookingService.getBookingById(id);

        log.debug("Booking details fetched: {}", response);

        return response;
    }

    // Get All Bookings (Pagination)
    @GetMapping
    public Page<BookingResponseDTO> getAllBookings(
            @PageableDefault(size = 5, sort = "id") Pageable pageable) {

        log.info("Fetching bookings with page: {}, size: {}, sort: {}",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort());

        Page<BookingResponseDTO> response =
                bookingService.getAllBookings(pageable);

        log.info("Total bookings fetched: {}", response.getTotalElements());

        return response;
    }

    // Cancel Booking
    @PutMapping("/{id}/cancel")
    public BookingResponseDTO cancelBooking(@PathVariable Long id) {

        log.warn("Received request to cancel booking with ID: {}", id);

        BookingResponseDTO response =
                bookingService.cancelBooking(id);

        log.info("Booking cancelled successfully with ID: {}", id);

        return response;
    }
}

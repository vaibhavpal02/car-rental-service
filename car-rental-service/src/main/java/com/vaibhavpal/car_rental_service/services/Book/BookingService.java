package com.vaibhavpal.car_rental_service.services.Book;

import com.vaibhavpal.car_rental_service.dto.booking.BookingRequestDTO;
import com.vaibhavpal.car_rental_service.dto.booking.BookingResponseDTO;
import com.vaibhavpal.car_rental_service.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookingService {

    // CREATE
    BookingResponseDTO createBooking(BookingRequestDTO requestDTO);

    // READ
    BookingResponseDTO getBookingById(Long id);

    Page<BookingResponseDTO> getAllBookings(Pageable pageable);

    Page<BookingResponseDTO> getBookingsByStatus(BookingStatus status, Pageable pageable);

    // CANCEL (Soft update using status)
    BookingResponseDTO cancelBooking(Long id);
}

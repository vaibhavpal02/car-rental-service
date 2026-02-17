package com.vaibhavpal.car_rental_service.dto.booking;

import com.vaibhavpal.car_rental_service.enums.BookingStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDTO {

    private Long bookingId;
    private String carBrand;
    private String carModel;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalAmount;
    private BookingStatus status;
}

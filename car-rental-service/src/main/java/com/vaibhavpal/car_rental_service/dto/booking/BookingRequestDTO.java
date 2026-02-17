package com.vaibhavpal.car_rental_service.dto.booking;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequestDTO {

    @NotNull
    private Long carId;

    @NotBlank
    private String userName;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;
}

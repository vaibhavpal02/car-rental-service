package com.vaibhavpal.car_rental_service.dto.car;

import com.vaibhavpal.car_rental_service.enums.CarType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CarRequestDTO {

    @NotBlank
    private String brand;

    @NotBlank
    private String model;

    @NotNull
    private CarType type;

    @NotNull
    @Positive
    private BigDecimal pricePerDay;

    @NotNull
    private Boolean active;
}

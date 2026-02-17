package com.vaibhavpal.car_rental_service.dto.car;

import com.vaibhavpal.car_rental_service.enums.CarType;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarResponseDTO {

    private Long id;
    private String brand;
    private String model;
    private CarType type;
    private BigDecimal pricePerDay;
    private Boolean active;
}

package com.vaibhavpal.car_rental_service.repository;

import com.vaibhavpal.car_rental_service.entity.BookingEntity;
import com.vaibhavpal.car_rental_service.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    Page<BookingEntity> findByStatus(BookingStatus status, Pageable pageable);

    Page<BookingEntity> findByCar_Id(Long carId, Pageable pageable);
    @Query("""
    SELECT COUNT(b) > 0 FROM BookingEntity b
    WHERE b.car.id = :carId
      AND b.status = :status
      AND b.startDate < :endDate
      AND b.endDate > :startDate
""")
    boolean existsOverlappingBooking(
            Long carId,
            LocalDate startDate,
            LocalDate endDate,
            BookingStatus status
    );

}

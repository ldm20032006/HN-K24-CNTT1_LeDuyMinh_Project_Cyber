package com.cyber.dao;

import com.cyber.model.Booking;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingDAO {
    int insert(Booking booking);

    List<Booking> findAll();

    Booking findById(int id);

    List<Booking> findByUserId(int userId);

    void updateStatus(int bookingId, String status);

    boolean existsOverlappingBooking(int pcId, LocalDateTime startTime, LocalDateTime endTime);

    boolean existsOverlappingBookingForUser(int userId, LocalDateTime startTime, LocalDateTime endTime);
}

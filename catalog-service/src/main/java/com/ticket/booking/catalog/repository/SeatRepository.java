package com.ticket.booking.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket.booking.catalog.dom.Seat;

public interface SeatRepository extends JpaRepository<Seat, Long> {

}

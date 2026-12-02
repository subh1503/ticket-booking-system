package com.ticket.booking.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket.booking.catalog.dom.Show;

public interface ShowRepository extends JpaRepository<Show, Long> {

}

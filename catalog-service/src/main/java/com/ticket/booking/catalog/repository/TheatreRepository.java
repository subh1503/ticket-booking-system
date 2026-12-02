package com.ticket.booking.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket.booking.catalog.dom.Theatre;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {

}

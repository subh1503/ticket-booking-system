package com.ticket.booking.catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ticket.booking.catalog.dom.Movie;

public interface MovieRepository extends JpaRepository<Movie, Long> {

}

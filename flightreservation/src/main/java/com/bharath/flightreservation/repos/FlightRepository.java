package com.bharath.flightreservation.repos;

import com.bharath.flightreservation.entities.Flight;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    @Query("""
        FROM Flight f
        WHERE f.departureCity = :from
          AND f.arrivalCity = :to
          AND f.dateOfDeparture = :departureDate
        """)
    List<Flight> findFlights(
        @Param("from") String from,
        @Param("to") String to,
        @Param("departureDate") LocalDate departureDate);

}
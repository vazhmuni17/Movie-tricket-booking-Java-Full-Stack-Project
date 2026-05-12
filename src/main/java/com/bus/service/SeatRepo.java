package com.bus.service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bus.beans.Seat;
@Repository
public interface SeatRepo extends JpaRepository<Seat, Long> {
	
	@Query(value = "select * from seat where customer_b_id=?", nativeQuery = true)
	public List<Seat> getAllSeat(long id);
	
	@Query(value = "select s.* from seat s "
			+ "inner join current_date_operation cdo on s.operation_date_id = cdo.date_id "
			+ "where cdo.show_date = ?1 and cdo.show_time = ?2 and cdo.movie_name = ?3", nativeQuery = true)
	public List<Seat> getAllByDate(LocalDate date, String time, String movieName);

}

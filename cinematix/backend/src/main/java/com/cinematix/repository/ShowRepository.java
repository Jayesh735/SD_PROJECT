package com.cinematix.repository;

import com.cinematix.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    @Query("SELECT s FROM Show s WHERE s.movie.id = :movieId AND s.showDate = :date AND s.status = 'ACTIVE'")
    List<Show> findByMovieIdAndDate(@Param("movieId") Long movieId, @Param("date") LocalDate date);

    @Query("SELECT s FROM Show s JOIN s.screen sc JOIN sc.theatre t " +
           "WHERE s.movie.id = :movieId AND s.showDate = :date AND t.city = :city AND s.status = 'ACTIVE'")
    List<Show> findByMovieAndDateAndCity(@Param("movieId") Long movieId,
                                         @Param("date") LocalDate date,
                                         @Param("city") String city);

    List<Show> findByScreenId(Long screenId);
}

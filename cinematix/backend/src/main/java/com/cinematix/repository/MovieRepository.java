package com.cinematix.repository;

import com.cinematix.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByStatus(Movie.MovieStatus status);
    List<Movie> findByGenreContainingIgnoreCase(String genre);
    List<Movie> findByLanguageIgnoreCase(String language);

    @Query("SELECT m FROM Movie m WHERE m.title LIKE %:query% OR m.genre LIKE %:query%")
    List<Movie> searchMovies(String query);
}

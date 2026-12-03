package ek.dk.kronborgbrass.concert;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConcertRepo extends JpaRepository<Concert, Long> {

    List<Concert> findAllByConcertType(ConcertType concertType);

    List<Concert> findByConcertTypeAndDateGreaterThanEqualOrderByDateAscTimeAsc(
            ConcertType concertType,
            LocalDate date
    );
}
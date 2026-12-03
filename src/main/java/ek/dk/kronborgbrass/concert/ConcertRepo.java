package ek.dk.kronborgbrass.concert;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConcertRepo extends JpaRepository<Concert, Long> {

    List<Concert> findAllByConcertType(ConcertType concertType);
}

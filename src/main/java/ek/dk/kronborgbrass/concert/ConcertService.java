package ek.dk.kronborgbrass.concert;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ConcertService {
    
    private final ConcertRepo concertRepo;
//Constructor
    public ConcertService(ConcertRepo concertRepo) {
        this.concertRepo = concertRepo;
    }
//Opret koncert
    public Concert save(ConcertRequest request) {
        Concert concert = new Concert(
                request.title(),
                request.date(),
                request.time(),
                request.location(),
                request.description(),
                request.concertType(),
                request.facebookEventUrl(),
                request.memberInfo()
        );
        return concertRepo.save(concert);
    }

// Hent kommende offentlige koncerter
    public List<ConcertPublicDto> getUpcomingConcerts() {

        List<Concert> concerts =
                concertRepo.findByConcertTypeAndDateGreaterThanEqualOrderByDateAscTimeAsc(
                        ConcertType.CONCERT,
                        LocalDate.now()
                );

        return concerts.stream()
                .map(concert -> new ConcertPublicDto(
                        concert.getId(),
                        concert.getTitle(),
                        concert.getDate(),
                        concert.getTime(),
                        concert.getLocation(),
                        concert.getDescription(),
                        concert.getConcertType(),
                        concert.getFacebookEventUrl()
                ))
                .toList();
    }







}

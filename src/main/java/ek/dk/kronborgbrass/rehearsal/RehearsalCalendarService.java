package ek.dk.kronborgbrass.rehearsal;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import ek.dk.kronborgbrass.concert.Concert;
import ek.dk.kronborgbrass.concert.ConcertMemberDto;
import ek.dk.kronborgbrass.concert.ConcertRepo;
import ek.dk.kronborgbrass.concert.ConcertType;

@Service
public class RehearsalCalendarService {

    private final ConcertRepo concertRepo;

    public RehearsalCalendarService(ConcertRepo concertRepo) {
        this.concertRepo = concertRepo;
    }

    public List<ConcertMemberDto> getUpcomingRehearsals() {

        List<Concert> rehearsals =
                concertRepo.findByConcertTypeAndDateGreaterThanEqualOrderByDateAscTimeAsc(
                        ConcertType.REHEARSAL,
                        LocalDate.now()
                );

        return rehearsals.stream()
                .map(concert -> new ConcertMemberDto(
                        concert.getId(),
                        concert.getTitle(),
                        concert.getDate(),
                        concert.getTime(),
                        concert.getLocation(),
                        concert.getDescription(),
                        concert.getConcertType(),
                        concert.getFacebookEventUrl(),
                        concert.getMemberInfo()
                ))
                .toList();
    }
}
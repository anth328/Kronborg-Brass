package ek.dk.kronborgbrass.concert;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ConcertService {

        private final ConcertRepo concertRepo;

        // Constructor
        public ConcertService(ConcertRepo concertRepo) {
                this.concertRepo = concertRepo;
        }

        // Opret koncert
        public Concert save(ConcertRequest request) {
                Concert concert = new Concert(
                                request.title(),
                                request.date(),
                                request.time(),
                                request.location(),
                                request.description(),
                                request.concertType(),
                                request.facebookEventUrl(),
                                request.memberInfo());
                return concertRepo.save(concert);
        }

        // Hent kommende offentlige koncerter
        public List<ConcertPublicDto> getUpcomingConcerts() {

                List<Concert> concerts = concertRepo.findByConcertTypeAndDateGreaterThanEqualOrderByDateAscTimeAsc(
                                ConcertType.CONCERT,
                                LocalDate.now());

                return concerts.stream()
                                .map(concert -> new ConcertPublicDto(
                                                concert.getId(),
                                                concert.getTitle(),
                                                concert.getDate(),
                                                concert.getTime(),
                                                concert.getLocation(),
                                                concert.getDescription(),
                                                concert.getConcertType(),
                                                concert.getFacebookEventUrl()))
                                .toList();
        }

        // Hent alle begivenheder (admin)
        public List<ConcertMemberDto> getAllConcerts() {
                return concertRepo.findAll().stream()
                                .map(concert -> new ConcertMemberDto(
                                                concert.getId(),
                                                concert.getTitle(),
                                                concert.getDate(),
                                                concert.getTime(),
                                                concert.getLocation(),
                                                concert.getDescription(),
                                                concert.getConcertType(),
                                                concert.getFacebookEventUrl(),
                                                concert.getMemberInfo()))
                                .toList();
        }

        // Opdater en begivenhed
        public Concert update(Long id, ConcertRequest request) {
                Concert concert = concertRepo.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
                concert.setTitle(request.title());
                concert.setDate(request.date());
                concert.setTime(request.time());
                concert.setLocation(request.location());
                concert.setDescription(request.description());
                concert.setConcertType(request.concertType());
                concert.setFacebookEventUrl(request.facebookEventUrl());
                concert.setMemberInfo(request.memberInfo());
                return concertRepo.save(concert);
        }

        // Slet en begivenhed
        public void delete(Long id) {
                if (!concertRepo.existsById(id)) {
                        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                }
                concertRepo.deleteById(id);
        }
}

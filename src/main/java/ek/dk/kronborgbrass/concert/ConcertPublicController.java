package ek.dk.kronborgbrass.concert;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/concerts")
public class ConcertPublicController {

    private final ConcertService concertService;

    public ConcertPublicController(ConcertService concertService) {
        this.concertService = concertService;
    }

    // Hent kommende offentlige koncerter
    @GetMapping("/upcoming")
    public List<ConcertPublicDto> getUpcomingConcerts() {
        return concertService.getUpcomingConcerts();
    }
}

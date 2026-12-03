package ek.dk.kronborgbrass.concert;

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

}

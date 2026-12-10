package ek.dk.kronborgbrass.concert;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("api/concerts")
public class ConcertController {

    private final ConcertService concertService;

    public ConcertController(ConcertService concertService) {
        this.concertService = concertService;
    }

    @PostMapping
    public ResponseEntity<ConcertMemberDto> create(@Valid @RequestBody ConcertRequest request) {
        Concert saved = concertService.save(request);
        ConcertMemberDto response = new ConcertMemberDto(
                saved.getId(),
                saved.getTitle(),
                saved.getDate(),
                saved.getTime(),
                saved.getLocation(),
                saved.getDescription(),
                saved.getConcertType(),
                saved.getFacebookEventUrl(),
                saved.getMemberInfo());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<ConcertMemberDto> getAll() {
        return concertService.getAllConcerts();
    }

    @PutMapping("/{id}")
    public ConcertMemberDto update(@PathVariable Long id, @Valid @RequestBody ConcertRequest request) {
        Concert saved = concertService.update(id, request);
        return new ConcertMemberDto(
                saved.getId(),
                saved.getTitle(),
                saved.getDate(),
                saved.getTime(),
                saved.getLocation(),
                saved.getDescription(),
                saved.getConcertType(),
                saved.getFacebookEventUrl(),
                saved.getMemberInfo());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        concertService.delete(id);
        return ResponseEntity.noContent().build();
    }

}

package ek.dk.kronborgbrass.text;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("api/texts")
public class TextController {

    private final TextService textService;

    // When Daniel has finished the admin we can make these endpoints secure with session.
    // But this comment if only relevant, if it's somebody other than myself working on this 😅
    public TextController(TextService textService) {
        this.textService = textService;
    }

    // Get mappings for the following. All, by id & all for textType
    @GetMapping
    public ResponseEntity<List<Text>> getAll(
            @RequestParam(required = false) TextType textType) {

        // This is for all
        if (textType == null) {
            return ResponseEntity.ok(textService.findAll());
        }

        // This is for the textType when you need a specefik textType for the about us or smth.
        return ResponseEntity.ok(
                textService.findAllByTextType(textType));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Text> getById(@PathVariable AtomicLong id) {
        return ResponseEntity.of(textService.findById(id));
    }

    // Post Mapping
    @PostMapping
    public ResponseEntity<Text> save(@RequestBody Text text) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(textService.save(text));
    }

    // Put Mapping
    @PutMapping("/{id}")
    public ResponseEntity<Text> update(
            @PathVariable AtomicLong id,
            @RequestBody Text text) {

        return ResponseEntity.of(textService.update(text, id));
    }

    //Delete Mapping
    @DeleteMapping("/{id}")
    public ResponseEntity<Text> delete(@PathVariable AtomicLong id) {
        return ResponseEntity.of(textService.deleteById(id));
    }

}

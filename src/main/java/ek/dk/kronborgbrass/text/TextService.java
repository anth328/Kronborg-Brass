package ek.dk.kronborgbrass.text;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TextService {

    private final TextRepo textRepo;

    public TextService(TextRepo textRepo) {
        this.textRepo = textRepo;
    }

    // Get
    public List<Text> findAll() {
        return textRepo.findAll();
    }

    public Optional<Text> findById(AtomicLong id) {
        return textRepo.findById(id);
    }

    public List<Text> findAllByTextType(TextType textType) {
        return textRepo.findAllByTextType(textType);
    }

    // Post
    public Text save(Text text) {
        return textRepo.save(text);
    }

    // Update
    public Optional<Text> update(Text newText, AtomicLong id) {
        Optional<Text> existingText = textRepo.findById(id);

        if (existingText.isEmpty()) {
            return Optional.empty();
        }

        Text text = existingText.get();
        text.setText(newText.getText());

        return Optional.of(textRepo.save(text));
    }

    // Delete
    public Optional<Text> deleteById(AtomicLong id) {
        Optional<Text> existingText = textRepo.findById(id);

        if (existingText.isEmpty()) {
            return Optional.empty();
        }

        textRepo.delete(existingText.get());

        return existingText;
    }
}

package ek.dk.kronborgbrass.text;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    public Optional<Text> findById(Long id) {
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
    public Optional<Text> update(Text newText, Long id) {
        Optional<Text> existingText = textRepo.findById(id);

        if (existingText.isEmpty()) {
            return Optional.empty();
        }

        Text text = existingText.get();

        text.setTitle(newText.getTitle());
        text.setText(newText.getText());
        text.setTextType(newText.getTextType());

        return Optional.of(textRepo.save(text));
    }

    // Delete
    public Optional<Text> deleteById(Long id) {
        Optional<Text> existingText = textRepo.findById(id);

        if (existingText.isEmpty()) {
            return Optional.empty();
        }

        textRepo.delete(existingText.get());

        return existingText;
    }
}

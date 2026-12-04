package ek.dk.kronborgbrass.media;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class MediaService {

    private final MediaRepo mediaRepo;

    public MediaService(MediaRepo mediaRepo) {
        this.mediaRepo = mediaRepo;
    }

    public List<Media> getAllMedia() {
        return mediaRepo.findAllByOrderByIdDesc();
    }
}

package ek.dk.kronborgbrass.media;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MediaService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "jpeg",
            "png",
            "gif"
    );

    private final MediaRepo mediaRepo;
    private final Path uploadDir;

    public MediaService(
            MediaRepo mediaRepo,
            @Value("${APP_UPLOAD_DIR:/uploads}") String uploadDir) {
        this.mediaRepo = mediaRepo;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public List<Media> getAllMedia() {
        return mediaRepo.findAllByOrderByIdDesc();
    }

    public Media uploadImage(String title, MultipartFile file) {

        if (title == null || title.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Titel skal udfyldes");
        }

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Vælg et billede");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Billedet må maksimalt være 5 MB");
        }

        String detectedType;
        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Filen skal have en gyldig filendelse");
        }

        String originalExtension = originalFilename
                .substring(originalFilename.lastIndexOf(".") + 1)
                .toLowerCase();

        try (ImageInputStream input =
                ImageIO.createImageInputStream(file.getInputStream())) {

            if (input == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Filen er ikke et gyldigt billede");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Filen er ikke et gyldigt billede");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(input, true, true);

                detectedType = reader.getFormatName().toLowerCase();

                if (!ALLOWED_TYPES.contains(detectedType)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Kun JPG, PNG og GIF er tilladt");
                }

                // Kontroller at filendelsen passer til indholdet
                boolean validExtension = switch (detectedType) {
                    case "jpeg" -> originalExtension.equals("jpg")
                            || originalExtension.equals("jpeg");
                    case "png" -> originalExtension.equals("png");
                    case "gif" -> originalExtension.equals("gif");
                    default -> false;
                };

                if (!validExtension) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Filens endelse passer ikke til dens indhold");
                }

                BufferedImage image = reader.read(0);

                if (image == null) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Filen er ikke et gyldigt billede");
                }

            } finally {
                reader.dispose();
            }

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Kunne ikke læse billedfilen");
        }

        String extension = switch (detectedType) {
            case "jpeg" -> ".jpg";
            case "png" -> ".png";
            case "gif" -> ".gif";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };

        String filename = UUID.randomUUID() + extension;
        Path destination = uploadDir.resolve(filename).normalize();

        try {
            Files.createDirectories(uploadDir);
            Files.copy(file.getInputStream(), destination);

            Media media = new Media(title.trim(), filename, MediaType.IMAGE);
            return mediaRepo.save(media);

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Billedet kunne ikke gemmes");
        }
    }

    public void deleteMedia(Long id) {

    Media media = mediaRepo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Billedet blev ikke fundet"));

    String filename = media.getFilename();

    if (filename == null ||
            !filename.matches("[a-fA-F0-9-]+\\.(jpg|png|gif)")) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Ugyldigt filnavn");
    }

    Path file = uploadDir.resolve(filename).normalize();

    if (!file.startsWith(uploadDir)) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Ugyldig filsti");
    }

    try {
        Files.deleteIfExists(file);
    } catch (IOException e) {
        throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Billedfilen kunne ikke slettes");
    }

    mediaRepo.delete(media);
}

}
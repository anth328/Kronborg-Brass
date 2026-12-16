package ek.dk.kronborgbrass.media;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/media/files")
public class MediaFileController {

    private final Path uploadDir;

    public MediaFileController(
            @Value("${APP_UPLOAD_DIR:/uploads}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> getFile(
            @PathVariable String filename) throws IOException {

        // Accepter kun genererede filnavne
        if (!filename.matches("[a-fA-F0-9-]+\\.(jpg|png|gif|webp)")) {
            return ResponseEntity.badRequest().build();
        }

        Path file = uploadDir.resolve(filename).normalize();

        if (!file.startsWith(uploadDir) || !Files.isRegularFile(file)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(file.toUri());

        String contentType = Files.probeContentType(file);

        if (contentType == null ||
                !contentType.startsWith("image/")) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}

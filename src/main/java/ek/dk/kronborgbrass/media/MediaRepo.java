package ek.dk.kronborgbrass.media;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MediaRepo extends JpaRepository<Media, Long> {

    List<Media> findAllByOrderByIdDesc();
}
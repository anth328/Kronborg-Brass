package ek.dk.kronborgbrass.text;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TextRepo extends JpaRepository<Text, Long> {

    List<Text> findAllByTextType(TextType textType);
}

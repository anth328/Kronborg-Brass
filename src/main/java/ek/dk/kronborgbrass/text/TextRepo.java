package ek.dk.kronborgbrass.text;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public interface TextRepo extends JpaRepository<Text, AtomicLong> {

    List<Text> findAllByTextType(TextType textType);
}

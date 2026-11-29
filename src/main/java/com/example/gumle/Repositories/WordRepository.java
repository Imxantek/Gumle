package com.example.gumle.Repositories;

import com.example.gumle.Entities.Word;
import jakarta.transaction.Transactional;
import org.hibernate.sql.Update;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Optional;

public interface WordRepository extends JpaRepository<Word, String> {
    Optional<Word> findByLastPlayedIsNull();

    @Query(value = "SELECT * from Words where last_played is null order by RANDOM() limit 1", nativeQuery = true)
    Optional<Word> getRandomWord();

    @Query(value = "SELECT * from Words where last_played = CURRENT_DATE limit 1", nativeQuery = true)
    Word getTodayWord();

    boolean existsByWordIgnoreCase(String word);
    Optional<Word> findByLastPlayed(LocalDate date);

    @Modifying
    @Transactional
    @Query("Update Word w set w.lastPlayed=null")
    void clearWords();
}

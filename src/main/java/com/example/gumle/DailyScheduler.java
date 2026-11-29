package com.example.gumle;

import com.example.gumle.Entities.Word;
import com.example.gumle.Repositories.WordRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
@Service
@RequiredArgsConstructor
public class DailyScheduler {
    private final WordRepository wordRepository;
    @Scheduled(cron = "5 0 0 * * *", zone = "Europe/Warsaw")
    @Transactional
    public void selectRandomWord(){
        LocalDate today = LocalDate.now();
        if(wordRepository.findByLastPlayed(today).isPresent()){
            return;
        }


        Word word = wordRepository.getRandomWord().orElseGet(()->{
            wordRepository.clearWords();
            return wordRepository.getRandomWord().orElseThrow(IllegalStateException::new);
        }
        );

        word.setLastPlayed(today);
        wordRepository.save(word);

    }
}

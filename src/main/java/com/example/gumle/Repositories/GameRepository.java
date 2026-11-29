package com.example.gumle.Repositories;

import com.example.gumle.Entities.Game;
import com.example.gumle.Entities.GameID;
import com.example.gumle.Entities.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, String> {
    List<Game> findByGameID_Uuid(String uuid);
    Optional<Game> findByGameID_UuidAndDatePlayed(String uuid,LocalDate date);
    Optional<Game> findByGameID(GameID gameID);
    int countByGameID_Uuid(String uuid);
    int countByGameID_AndStatus(String uuid, StatusEnum status);

    List<Game> findByGameID_UuidAndStatusNotOrderByDatePlayedAsc(String uuid, StatusEnum status);

}

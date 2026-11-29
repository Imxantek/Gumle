package com.example.gumle.RestAPI;

import com.example.gumle.Entities.Game;
import com.example.gumle.Entities.StatusEnum;
import com.example.gumle.Game.GameService;
import com.example.gumle.Game.GameStateResponse;
import com.example.gumle.Game.GuessRequest;
import com.example.gumle.Repositories.GameRepository;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GameController {
    private final GameRepository gameRepository;
    private final GameService gameService;

    @GetMapping
    public ResponseEntity<GameStateResponse> getGame(@RequestParam String uuid) {
        return ResponseEntity.ok(gameService.getOrCreateTodayGame(uuid));
    }

    @PostMapping("/guess")
    public ResponseEntity<?> createGame(@RequestBody GuessRequest request) {
        try{
            GameStateResponse response = gameService.submitGuess(request.uuid(), request.guess());
            return ResponseEntity.ok(response);
        }catch (Exception e){
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


}

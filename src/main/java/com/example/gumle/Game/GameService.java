package com.example.gumle.Game;

import com.example.gumle.Entities.Game;
import com.example.gumle.Entities.GameID;
import com.example.gumle.Entities.StatusEnum;
import com.example.gumle.Entities.Word;
import com.example.gumle.Repositories.GameRepository;
import com.example.gumle.Repositories.WordRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class GameService {
    private final ZoneId zoneId = ZoneId.of("Europe/Warsaw");
    private final GameRepository gameRepository;
    private final WordRepository wordRepository;

    @Transactional
    public GameStateResponse getOrCreateTodayGame(String uuid) {
        Word todayWord=wordRepository.getTodayWord();
        GameID gameID=new GameID(uuid, todayWord.getWord());
        Game game = gameRepository.findByGameID(gameID).orElseGet(()-> {
            Game newGame = Game.builder()
                    .gameID(gameID)
                    .word(todayWord)
                    .datePlayed(LocalDate.now())
                    .status(StatusEnum.IN_PROGRESS)
                    .build();
            return gameRepository.save(newGame);
        });
        return mapToResponse(game, todayWord.getWord());
    }
    @Transactional
    public GameStateResponse submitGuess(String uuid, String guess){
        if (guess.length()!=5){
            throw new IllegalArgumentException("Word must be exactly 5 characters");
        }
        String guessClean=guess.trim().toLowerCase();
        Word todayWord=wordRepository.getTodayWord();
        String secret = todayWord.getWord().toLowerCase();

        Game game = gameRepository.findByGameID(new GameID(uuid, todayWord.getWord()))
                .orElseThrow(()->new IllegalStateException("Start a game first"));

        if(game.getStatus()!=StatusEnum.IN_PROGRESS){
            throw new IllegalStateException("This game is already finished");
        }

        if(!wordRepository.existsByWordIgnoreCase(guessClean)){
            throw new IllegalStateException("Guessed word does not exist");
        }

        saveNextGuess(game,guessClean);

        if(guess.equals(secret)){
            game.setStatus(StatusEnum.WON);
        }else if(game.getGuess6()!=null){
            game.setStatus(StatusEnum.LOST);
        }
        gameRepository.save(game);
        return mapToResponse(game,todayWord.getWord());
    }

    private void saveNextGuess(Game game, String guess){
        if(game.getGuess1()==null) game.setGuess1(guess);
        else if(game.getGuess2()==null) game.setGuess2(guess);
        else if(game.getGuess3()==null) game.setGuess3(guess);
        else if(game.getGuess4()==null) game.setGuess4(guess);
        else if(game.getGuess5()==null) game.setGuess5(guess);
        else if(game.getGuess6()==null) game.setGuess6(guess);
    }

    private GameStateResponse mapToResponse(Game game, String secret) {
        List<GuessResult> results = Stream.of(game.getGuess1(), game.getGuess2(), game.getGuess3(),
                game.getGuess4(), game.getGuess5(), game.getGuess6()).filter(Objects::nonNull)
                .map(g-> new GuessResult(g, evaluateGuess(g, secret))).toList();
        String revealedSolution=(game.getStatus()==StatusEnum.IN_PROGRESS)?null:secret;
        return new GameStateResponse(game.getStatus(), results, revealedSolution);
    }


    private List<LetterState> evaluateGuess(String guess, String secret) {
        LetterState[] letterStates=new LetterState[5];
        int[] letterCounts=new int[26];
        char[] guessArray=guess.toCharArray();
        char[] secretArray=secret.toCharArray();
        for (int i=0;i<5;i++){
            char gLetter=guessArray[i];
            char sLetter=secretArray[i];
//            System.out.println(gLetter+" "+sLetter);
            if (gLetter==sLetter) {
                letterStates[i] = LetterState.CORRECT;
            }else{
                letterCounts[secretArray[i]-'a']++;
            }
        }
        for (int i=0;i<5;i++){
            if (letterStates[i]!=LetterState.CORRECT) {
                int gIdx = (guessArray[i] - 'a');
                if (gIdx >= 0 && gIdx < 26 && letterCounts[gIdx] > 0) {
                    letterCounts[secretArray[i] - 'a']--;
                    letterStates[i] = LetterState.PRESENT;
                } else if (letterCounts[gIdx] == 0) {
                    letterStates[i] = LetterState.ABSENT;
                }
            }
        }

        return Arrays.stream(letterStates).toList();
    }
}

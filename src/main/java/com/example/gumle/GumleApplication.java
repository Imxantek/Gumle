package com.example.gumle;

import com.example.gumle.Entities.Word;
import com.example.gumle.Repositories.WordRepository;
import lombok.RequiredArgsConstructor;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

@SpringBootApplication
@RequiredArgsConstructor
public class GumleApplication {
    public static void main(String[] args) {
        SpringApplication.run(GumleApplication.class, args);
    }
    @Bean
    CommandLineRunner initApp(WordRepository wordRepository, DailyScheduler dailyScheduler){
        return args -> {
            if (wordRepository.count()==0) {
                prepopulate(wordRepository);
            }
            dailyScheduler.selectRandomWord();
        };
    }
    private void prepopulate(WordRepository wordRepository){
        if (wordRepository.count()>0){
            return;
        }
        HttpClient client = HttpClient.newHttpClient();
        String api = "https://api.datamuse.com/words?sp=";
        ArrayList<Word> words = new ArrayList<>();
        for (char i = 'a'; i <= 'z'; i++) {
            String template = "%c????&max=1000&md=fp";
            String search = String.format(template, i);
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(api + search)).build();
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                JSONTokener tokener = new JSONTokener(response.body());
                JSONArray array = new JSONArray(tokener);
                for (int j=0; j<array.length(); j++) {
                    JSONObject row = array.getJSONObject(j);
                    String word_json = row.get("word").toString();
                    String[] tags=row.get("tags").toString().replace("[","").replace("]","").replace("\"","").split(",");
                    double frequency=Double.parseDouble(tags[tags.length-1].split(":")[1]);
                    if(word_json.matches("[A-Za-z]+") && (Arrays.asList(tags).contains("v") || Arrays.asList(tags).contains("n") || Arrays.asList(tags).contains("adj")) && frequency>0.35) {
                        Word word = new Word(word_json, null);
                        words.add(word);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        Collections.shuffle(words);
        wordRepository.saveAll(words);
    }

}

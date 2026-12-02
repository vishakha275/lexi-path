package com.vishakha.Lexi;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;


@RestController 
@RequestMapping ("/words")

public class WordController {
    private final WordService wordService;

    WordController(WordService wordService){
        this.wordService=wordService;
    }

    @PostMapping
    public ResponseEntity<Word> createWord(@RequestParam @NotBlank(message = "Words must not be blank") @Size(max=50, message="Words cannot exceed 50 characters") @Pattern(regexp="\\p{L}+([-' ]\\p{L}+)*" , message="Words may only contain alphabets with a hyphen, an apostrophe, or a space in between") String word, @RequestParam @NotBlank(message = "Meanings must not be blank") @Size(max=350, message = "Meanings must be within 350 characters") String meaning) {
        Word createdWord=wordService.createWord(word, meaning);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdWord);
    }
    @PostMapping("/{id}/review")
    public ResponseEntity<Word> reviewWord(@PathVariable int id, @RequestParam boolean remembered){
        return wordService.reviewWord(id, remembered)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping
    public List<Word> getAllWords() {
        return wordService.getAllWords();
    }
    @GetMapping("/{word}")
    public ResponseEntity<Word> getWord(@PathVariable String word){
        return wordService.getWord(word)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/due-today")
    public List<Word> getDueWords(){
        return wordService.getDueWords();
    }
    @GetMapping("/next")
    public ResponseEntity<Word> getNextWord() {
        return wordService.getNextWord()
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
    }
}

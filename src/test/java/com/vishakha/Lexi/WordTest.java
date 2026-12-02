package com.vishakha.Lexi;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class WordTest{

    @Test
    void GapDouble() {
        Word word=new Word();
        word.setGap(4);
        word.applyReview(true);
        assertEquals(8, word.getGap());
        assertEquals(LocalDate.now().plusDays(8), word.getDueDate());
    }

    @Test
    void FirstSuccess(){
        Word word=new Word();
        word.setGap(0);
        word.applyReview(true);
        assertEquals(1,word.getGap());
        assertEquals(LocalDate.now().plusDays(1), word.getDueDate());
    }

    @Test 
    void notRemembered() {
        Word word=new Word();
        word.setGap(2);
        word.applyReview(false);
        assertEquals(1,word.getGap());
        assertEquals(LocalDate.now().plusDays(1),word.getDueDate());
    }
}

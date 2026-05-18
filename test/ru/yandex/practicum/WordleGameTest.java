package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.GameException;
import ru.yandex.practicum.exceptions.WordNotFoundInDictionaryException;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private static final PrintWriter QUIET_LOG =
            new PrintWriter(OutputStream.nullOutputStream(), true);

    //Словарь для тестов - всегда загадывает одно и то же слово.
    private static final class TestDictionaryWithKnownAnswer extends WordleDictionary {
        private final String answer;

        TestDictionaryWithKnownAnswer(List<String> allWords, String answer) {
            super(allWords);
            this.answer = answer;
        }

        @Override
        public String getRandomWord() {
            return answer;
        }
    }

    private WordleGame newGame(String answer, List<String> wordsInDictionary) {
        WordleDictionary dictionary = new TestDictionaryWithKnownAnswer(wordsInDictionary, answer);
        return new WordleGame(dictionary, QUIET_LOG);
    }

    @Test
    void correctGuessWinsTheGame() {
        WordleGame game = newGame("герой", List.of("герой"));

        String pattern = game.makeGuess("герой");

        assertEquals("+++++", pattern);
        assertTrue(game.isWon());
        assertTrue(game.isFinished());
    }

    @Test
    void wrongGuessUsesOneAttempt() {
        WordleGame game = newGame("герой", List.of("гонец", "герой"));

        String pattern = game.makeGuess("гонец");

        assertEquals("+^-^-", pattern);
        assertEquals(5, game.getSteps());
        assertFalse(game.isFinished());
    }

    @Test
    void guessNotInDictionaryThrowsException() {
        WordleGame game = newGame("герой", List.of("герой", "слава", "книга"));

        assertThrows(WordNotFoundInDictionaryException.class, () -> game.makeGuess("абвгд"));
    }

    @Test
    void guessWithWrongLengthThrowsException() {
        WordleGame game = newGame("герой", List.of("герой"));

        assertThrows(GameException.class, () -> game.makeGuess("го"));
    }

    @Test
    void guessAfterGameFinishedThrowsException() {
        WordleGame game = newGame("герой", List.of("герой"));
        game.makeGuess("герой");

        assertThrows(GameException.class, () -> game.makeGuess("гонец"));
    }

    @Test
    void hintFitsPreviousGuesses() {
        List<String> words = List.of("герой", "гонец", "книга");
        WordleGame game = newGame("герой", words);

        String patternAfterFirstGuess = game.makeGuess("гонец");
        String hintWord = game.getHint();

        assertNotNull(hintWord);
        assertNotEquals("гонец", hintWord);
        assertTrue(words.contains(hintWord));

        String patternIfHintWereSecret = WordleDictionary.compareWords(hintWord, "гонец");
        assertEquals(patternAfterFirstGuess, patternIfHintWereSecret);
    }

    @Test
    void hintIsNullWhenGameIsFinished() {
        WordleGame game = newGame("герой", List.of("герой"));
        game.makeGuess("герой");

        assertNull(game.getHint());
    }

    @Test
    void sixWrongGuessesMeansLoss() {
        List<String> words = List.of("герой", "гонец", "ветер", "слава", "книга", "арбуз", "банан");
        WordleGame game = newGame("герой", words);

        game.makeGuess("гонец");
        game.makeGuess("ветер");
        game.makeGuess("слава");
        game.makeGuess("книга");
        game.makeGuess("арбуз");
        game.makeGuess("банан");

        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(0, game.getSteps());
    }

    @Test
    void hintDecrementsRemainingCount() {
        List<String> words = List.of("герой", "гонец", "книга");
        WordleGame game = newGame("герой", words);
        assertEquals(3, game.getHintsRemaining());
        assertNotNull(game.getHint());
        assertEquals(2, game.getHintsRemaining());
    }

    @Test
    void hintReturnsNullWhenNoHintsLeft() {
        List<String> words = List.of("герой", "гонец", "книга");
        WordleGame game = newGame("герой", words);
        game.getHint();
        game.getHint();
        game.getHint();
        assertEquals(0, game.getHintsRemaining());
        assertNull(game.getHint());
        assertEquals(0, game.getHintsRemaining());
    }
}

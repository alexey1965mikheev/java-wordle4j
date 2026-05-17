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
    void correctGuessWinsTheGame() throws GameException {
        WordleGame game = newGame("герой", List.of("герой"));

        String pattern = game.makeGuess("герой");

        assertEquals("+++++", pattern);
        assertTrue(game.isWon());
        assertTrue(game.isFinished());
    }

    @Test
    void wrongGuessUsesOneAttempt() throws GameException {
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
    void guessAfterGameFinishedThrowsException() throws GameException {
        WordleGame game = newGame("герой", List.of("герой"));
        game.makeGuess("герой");

        assertThrows(GameException.class, () -> game.makeGuess("гонец"));
    }

    @Test
    void hintFitsPreviousGuesses() throws GameException {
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
    void hintIsNullWhenGameIsFinished() throws GameException {
        WordleGame game = newGame("герой", List.of("герой"));
        game.makeGuess("герой");

        assertNull(game.getHint());
    }

    @Test
    void sixWrongGuessesMeansLoss() throws GameException {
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
}

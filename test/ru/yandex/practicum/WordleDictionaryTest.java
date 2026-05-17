package ru.yandex.practicum;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    // Небольшой словарь, который используем в нескольких тестах.
    private static final List<String> SAMPLE_WORDS =
            List.of("герой", "гонец", "слава", "книга", "ветер");

    private WordleDictionary newSampleDictionary() {
        return new WordleDictionary(SAMPLE_WORDS);
    }

    @Test
    void dictionaryContainsWordFromList() {
        WordleDictionary dictionary = newSampleDictionary();

        assertTrue(dictionary.contains("герой"), "слово «герой» есть в словаре");
    }

    @Test
    void dictionaryDoesNotContainUnknownWord() {
        WordleDictionary dictionary = newSampleDictionary();

        assertFalse(dictionary.contains("огонь"), "слова «огонь» в словаре нет");
    }

    @Test
    void randomWordIsAlwaysFromDictionary() {
        WordleDictionary dictionary = newSampleDictionary();

        String randomWord = dictionary.getRandomWord();

        assertTrue(dictionary.contains(randomWord), "случайное слово должно быть из словаря");
    }

    @Test
    void compareWordsWhenGuessIsCorrect() {
        String pattern = WordleDictionary.compareWords("герой", "герой");

        // + значит: буква на своём месте
        assertEquals("+++++", pattern);
    }

    @Test
    void compareWordsWhenGuessIsPartiallyCorrect() {
        String pattern = WordleDictionary.compareWords("герой", "гонец");

        // + — на месте, ^ — есть в слове, но не здесь, - — буквы нет
        assertEquals("+^-^-", pattern);
    }

    @Test
    void compareWordsWhenGuessHasNoMatchingLetters() {
        String pattern = WordleDictionary.compareWords("герой", "слава");

        assertEquals("-----", pattern);
    }

    @Test
    void compareWordsHandlesRepeatedLetters() {
        // Проверяем сложный случай: в словах повторяются одни и те же буквы.
        String pattern = WordleDictionary.compareWords("кабан", "банан");

        assertEquals("^+-++", pattern);
    }

    @Test
    void compareWordsThrowsWhenWordLengthIsNotFive() {
        assertThrows(
                IllegalArgumentException.class,
                () -> WordleDictionary.compareWords("герой", "го"));
    }

    @Test
    void emptyDictionaryCannotGiveRandomWord() {
        WordleDictionary emptyDictionary = new WordleDictionary(Collections.emptyList());

        assertThrows(IllegalStateException.class, emptyDictionary::getRandomWord);
    }
}

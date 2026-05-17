package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.exceptions.SystemException;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    private void writeLinesToFile(File file, String[] lines) throws IOException {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.println(line);
            }
        }
    }

    private File createTempDictionaryFile(String prefix, String[] lines) throws IOException {
        File file = File.createTempFile(prefix, ".txt");
        file.deleteOnExit();
        writeLinesToFile(file, lines);
        return file;
    }

    @Test
    void loadKeepsOnlyFiveLetterRussianWords() throws Exception {
        File dictionaryFile = createTempDictionaryFile("words", new String[]{
                "абв",       // короткое — отбросится
                "герой",     // подойдёт
                "ёжики",     // станет «ежики»
                "привет"     // длинное — отбросится
        });

        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(System.out, true));
        WordleDictionary dictionary = loader.load(dictionaryFile.getAbsolutePath());

        assertTrue(dictionary.contains("герой"));
        assertTrue(dictionary.contains("ежики"));
        assertFalse(dictionary.contains("ёжики"));
        assertFalse(dictionary.contains("абв"));
        assertFalse(dictionary.contains("привет"));
    }

    @Test
    void loadMissingFileThrowsSystemException() {
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(System.out, true));

        assertThrows(SystemException.class,
                () -> loader.load("nonexistent.txt"));
    }

    @Test
    void loadEmptyFileThrowsSystemException() throws Exception {
        File emptyFile = File.createTempFile("empty", ".txt");
        emptyFile.deleteOnExit();
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(System.out, true));

        assertThrows(SystemException.class, () -> loader.load(emptyFile.getAbsolutePath()));
    }

    @Test
    void loadFileWithOnlyShortWordsThrowsSystemException() throws Exception {
        File file = createTempDictionaryFile("short", new String[]{"аб", "вгд"});
        WordleDictionaryLoader loader = new WordleDictionaryLoader(new PrintWriter(System.out, true));

        assertThrows(SystemException.class, () -> loader.load(file.getAbsolutePath()));
    }
}


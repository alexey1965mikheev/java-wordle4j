package ru.yandex.practicum;

import java.util.*;

/*
этот класс содержит в себе список слов List<String>
    его методы похожи на методы списка, но учитывают особенности игры
    также этот класс может содержать рутинные функции по сравнению слов, букв и т.д.
 */
public class WordleDictionary {
    private final List<String> words;           // Список всех слов для перебора по порядку
    private final Set<String> wordSet;          // HashSet для быстрой проверки наличия слова
    private final Random random = new Random();

    public WordleDictionary(List<String> words) {
        this.words = new ArrayList<>(words);    // Создаем копию переданного списка для защиты словаря от изменений
        this.wordSet = new HashSet<>(words);    // Создаем множество из тех же элементов для быстрого поиска
    }

    public boolean contains(String word) {
        return wordSet.contains(word);
    }

    public List<String> getWords() {
        return words;
    }

    public String getRandomWord() {
        if (words.isEmpty()) {
            throw new IllegalStateException("Словарь пуст.");
        }
        return words.get(random.nextInt(words.size()));
    }

    public static String compareWords(String answer, String guess) {
        if (answer.length() != 5 || guess.length() != 5) {
            throw new IllegalArgumentException("Длина слова должна быть равна 5.");
        }
        char[] result = new char[5];            // Массив из 5 символов для результата
        boolean[] answerUsed = new boolean[5];  // Массив для отслеживания использованных букв в ответе
        boolean[] guessUsed = new boolean[5];   // Массив для отслеживания использованных букв в слове-догадке

        // Первый проход - ищем точные совпадения ('+')
        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                result[i] = '+';
                answerUsed[i] = true;
                guessUsed[i] = true;
            }
        }

        // Второй проход - ищем буквы, которые есть, но находятся не на своих местах ('^')
        for (int i = 0; i < 5; i++) {
            if (guessUsed[i]) continue;
            char ch = guess.charAt(i);
            for (int j = 0; j < 5; j++) {
                if (!answerUsed[j] && ch == answer.charAt(j)) {
                    result[i] = '^';
                    answerUsed[j] = true;
                    guessUsed[i] = true;
                    break;
                }
            }

            // Если буква не обработана - её нет в загаданном слове
            if (!guessUsed[i]) {
                result[i] = '-';
            }
        }
        return new String(result);
    }
}

package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.GameException;
import ru.yandex.practicum.exceptions.WordNotFoundInDictionaryException;

import java.io.PrintWriter;
import java.util.*;

/*
в этом классе хранится словарь и состояние игры
    текущий шаг
    всё что пользователь вводил
    правильный ответ

в этом классе нужны методы, которые
    проанализируют совпадение слова с ответом
    предложат слово-подсказку с учётом всего, что вводил пользователь ранее

не забудьте про специальные типы исключений для игровых и неигровых ошибок
 */
public class WordleGame {
    private static final int MAX_HINTS = 3;
    private final String answer;            // Загаданное слово (правильный ответ)
    private int steps;                      // Оставшееся количество попыток (от 6 до 0)
    private int hintsRemaining = MAX_HINTS;
    private WordleDictionary dictionary;    // Словарь, содержащий все допустимые слова
    private PrintWriter log;                // Логгер для записи событий
    private List<String> history = new ArrayList<>();   // Список введенных игроком слов
    private List<String> hints = new ArrayList<>();     // Список подсказок для каждого хода
    private Set<String> usedHints = new HashSet<>();    // Слова, уже использованные как подсказки
    private Random random = new Random();
    private boolean finished;                           // true, если игра завершена
    private boolean won;                                // true, если игрок угадал слово

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this.dictionary = dictionary;
        this.log = log;
        this.answer = dictionary.getRandomWord();       // Получаем случайное слово из словаря
        this.steps = 6;                                 // Начальное количество попыток
        log.println("Загадано: " + answer);
    }

    public String makeGuess(String word) {
        if (finished) {
            throw new GameException("Игра уже завершена.");
        }
        String w = word.toLowerCase().replace('ё', 'е'); // Нормализация (нижний регистр, замена ё на е)
        if (w.length() != 5) {
            throw new GameException("Слово должно состоять из 5 букв.");
        }
        if (!dictionary.contains(w)) {
            throw new WordNotFoundInDictionaryException(word);
        }
        steps--;
        String hint = WordleDictionary.compareWords(answer, w);
        history.add(w);
        hints.add(hint);
        log.println("Ход: " + w + " -> " + hint + ", осталось попыток: " + steps);

        if (w.equals(answer)) {      // Проверка выигрыша
            finished = true;
            won = true;
        } else if (steps == 0) {      // Проверка проигрыша
            finished = true;
        }
        return hint;
    }

    public String getHint() {
        if (finished || hintsRemaining == 0) {
            return null;
        }
        List<String> candidates = new ArrayList<>();    // Список кандидатов для подсказки
        for (String w : dictionary.getWords()) {
            if (history.contains(w) || usedHints.contains(w)) {
                continue;
            }
            if (matchesHistory(w)) {    // Проверяем, согласуется ли кандидат с историей попыток
                candidates.add(w);
            }
        }
        if (candidates.isEmpty()) {     // Если ни одно слово не подходит
            return null;
        }
        String hint = candidates.get(random.nextInt(candidates.size())); // Получаем случайное слово из кандидатов
        usedHints.add(hint);    // Запоминаем, что это слово уже предлагалось
        hintsRemaining--;       // Уменьшаем количество подсказок на 1
        log.println("Подсказка: " + hint + ", осталось подсказок: " + hintsRemaining);
        return hint;
    }

    private boolean matchesHistory(String candidate) {
        for (int i = 0; i < history.size(); i++) {
            String realHint = hints.get(i);     // Реальная подсказка i-го хода
            String simulatedHint = WordleDictionary.compareWords(candidate, history.get(i));
            if (!simulatedHint.equals(realHint)) {  // Если подсказки не совпадают, кандидат отбрасывается
                return false;
            }
        }
        return true;    // Если все проверки пройдены - кандидат подходит
    }

    // Геттеры для получения информации о состоянии игры
    public boolean isFinished() {
        return finished;
    }

    public boolean isWon() {
        return won;
    }

    public String getAnswer() {
        return answer;
    }

    public int getSteps() {
        return steps;
    }

    public int getHintsRemaining() {
        return hintsRemaining;
    }
}

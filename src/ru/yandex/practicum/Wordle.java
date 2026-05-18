package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.GameException;
import ru.yandex.practicum.exceptions.SystemException;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/*
в главном классе нам нужно:
    создать лог-файл (он должен передаваться во все классы)
    создать загрузчик словарей WordleDictionaryLoader
    загрузить словарь WordleDictionary с помощью класса WordleDictionaryLoader
    затем создать игру WordleGame и передать ей словарь
    вызвать игровой метод в котором в цикле опрашивать пользователя и передавать информацию в игру
    вывести состояние игры и конечный результат
 */
public class Wordle {
    public static void main(String[] args) {
        PrintWriter log = null;
        try {
            log = new PrintWriter(new OutputStreamWriter(new FileOutputStream("game.log"),
                    StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            System.err.println("Не удалось создать лог-файл. Игра завершена.");
            return; // аварийное завершение
        }
        try {
            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.load("words_ru.txt");
            WordleGame game = new WordleGame(dictionary, log);

            Scanner scanner = new Scanner(System.in);
            System.out.println("Добро пожаловать в Wordle!");
            System.out.println("Загадано слово из 5 букв. У Вас 6 попыток и 3 подсказки.");
            System.out.println("Введите слово или нажмите Enter для подсказки.");

            while (!game.isFinished()) {    // Цикл продолжается, пока игра не завершится
                System.out.print("> ");
                String input = scanner.nextLine().trim();   // Читаем строку и убираем пробелы по краям

                // Случай 1: пустой ввод, запрос подсказки
                if (input.isEmpty()) {
                    if (game.getHintsRemaining() == 0) {
                        System.out.println("Подсказки закончились.");
                    } else {
                        String hint = game.getHint();
                        if (hint == null) {
                            System.out.println("Вариантов не найдено.");
                        } else {
                            System.out.println("Подсказка: " + hint
                                               + " (осталось подсказок: " + game.getHintsRemaining() + ")");
                        }
                    }
                    continue;   // Возвращаемся в начало цикла, ход не тратится
                }
                // Случай 2: проверяем формат ввода - слово состоит только из русских букв и длина равна 5
                if (!input.matches("[а-яёА-ЯЁ]+") || input.length() != 5) {
                    System.out.println("Нужно ввести слово из 5 русских букв.");
                    continue;   // В случае некорректного ввода попытка не засчитывается
                }
                // Случай 3: введено корректное слово
                try {
                    String result = game.makeGuess(input);
                    System.out.println(result);
                } catch (GameException e) {
                    System.out.println(e.getMessage());
                }
            }
            // Вывод результата
            if (game.isWon()) {
                System.out.println("Поздравляем! Вы отгадали слово: " + game.getAnswer());
            } else {
                System.out.println("Попытки закончились. Загаданное слово: " + game.getAnswer());
            }
        } catch (SystemException e) {
            // Системная ошибка при загрузке словаря
            log.println("Системная ошибка: " + e.getMessage());
            System.out.println("Ошибка загрузки словаря.");
        } catch (Throwable t) {
            log.println("Критическая ошибка: ");
            t.printStackTrace(log);
            System.out.println("Произошла неизвестная ошибка. Подробности в game.log");
        } finally {
            // закрываем лог-файл в любом случае
            if (log != null) {
                log.close();
            }
        }
    }
}


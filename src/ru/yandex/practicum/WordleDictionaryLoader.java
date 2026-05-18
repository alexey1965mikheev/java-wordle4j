package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.SystemException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/*
этот класс содержит в себе всю рутину по работе с файлами словарей и с кодировками
    ему нужны методы по загрузке списка слов из файла по имени файла
    на выходе должен быть класс WordleDictionary
 */
public class WordleDictionaryLoader {
    private final PrintWriter log;      // Переменная для записи логов

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary load(String filePath) throws SystemException {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists())     // Если файла нет, выбрасываем исключение
            throw new SystemException("Файл словаря не найден: " + filePath, null);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file),
                StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line.trim());
            }
        } catch (IOException e) {
            throw new SystemException("Ошибка чтения словаря: " + filePath, e);
        }
        // Список для слов, прошедших нормализацию
        List<String> suitable = new ArrayList<>();
        for (String w : lines) {
            String norm = w.toLowerCase().replace('ё', 'е').replaceAll("[^а-я]", "");
            if (norm.length() == 5) {
                suitable.add(norm);
            }
        }
        if (suitable.isEmpty()) {
            throw new SystemException("В словаре нет слов из 5 букв", null);
        }
        log.println("Загружено слов: " + suitable.size());
        // Создаем новый объект словаря с подходящими словами
        return new WordleDictionary(suitable);
    }
}

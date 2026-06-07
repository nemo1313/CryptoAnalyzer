package ru.javarush.zotov;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Runner {

    private static final Scanner scanner = new Scanner(System.in);
    private static final String ALPHABET = "абвгдежзийклмнопрстуфхцчшщъыьэюя.,\"\":-!? ";
    private static final int ALPHABET_SIZE = ALPHABET.length();

    public static void main(String[] args) {

        while (true) {
            printMainMenu();
            System.out.print("Выберите действие: ");
            int choice = scanner.nextInt();
            scanner.nextLine();
            switch (choice) {
                case 1 -> encryptFile();
                case 2 -> decryptFile();
                case 3 -> bruteForceMode();
                case 4 -> {
                    System.out.println("Exit");
                    return;
                }
                default -> System.out.println("Неверный ввод. Попробуйте снова.");
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("Меню:");
        System.out.println("1. Encrypt");
        System.out.println("2. Decrypt");
        System.out.println("3. Brute force");
        System.out.println("4. Exit");
    }

    private static void encryptFile() {
        processFile(true);
    }

    private static void decryptFile() {
        processFile(false);
    }

    private static void processFile(boolean encrypt) {
        System.out.print("Введите путь к файлу: ");
        String srcPath = scanner.nextLine();
        System.out.print("Введите путь для сохранения результата: ");
        String destPath = scanner.nextLine();
        int key = readInt();
        if (key <= 0) {
            System.out.println("Ключ должен быть > 0. Попробуйте снова.");
            return;
        }

        try {
            String content = readFile(srcPath);
            String result = encrypt ? processText(content, key, true) : processText(content, key, false);
            writeFile(destPath, result);
            System.out.println((encrypt ? "Шифрование" : "Расшифровка") + " завершено. Результат сохранён в " + destPath);
        } catch (IOException e) {
            System.out.println("Ошибка при работе с файлом: " + e.getMessage());
        }
    }

    private static void bruteForceMode() {
        System.out.print("Введите путь к зашифрованному файлу: ");
        String srcPath = scanner.nextLine();
        System.out.print("Введите путь для сохранения расшифрованного файла: ");
        String destPath = scanner.nextLine();

        try {
            String content = readFile(srcPath);
            String bestMatch = bruteForce(content);
            if (bestMatch == null) {
                System.out.println("Не удалось подобрать ключ автоматически.");
                return;
            }
            writeFile(destPath, bestMatch);
            System.out.println("Brute force выполнен. Результат сохранён в " + destPath);
        } catch (IOException e) {
            System.out.println("Ошибка при работе с файлом: " + e.getMessage());
        }
    }

    private static String bruteForce(String encryptedText) {
        String bestDecrypted = null;
        int bestScore = -1;

        for (int key = 1; key < ALPHABET_SIZE; key++) {
            String candidate = processText(encryptedText, key, false);
            int score = evaluateText(candidate);
            if (score > bestScore) {
                bestScore = score;
                bestDecrypted = candidate;
            }
        }

        return (bestScore > 10) ? bestDecrypted : null;
    }

    private static String readFile(String path) throws IOException {
        Path filePath = Paths.get(path);
        byte[] bytes = Files.readAllBytes(filePath);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static void writeFile(String path, String content) throws IOException {
        Path filePath = Paths.get(path);
        Files.writeString(filePath, content);
    }

    private static int readInt() {
        System.out.print("Введите ключ (целое положительное число): ");
        while (!scanner.hasNextInt()) {
            System.out.println("Ошибка: введите целое число.");
            scanner.next();
            System.out.print("Введите ключ (целое положительное число): ");
        }
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private static String processText(String text, int key, boolean encrypt) {
        StringBuilder result = new StringBuilder();
        int shift = encrypt ? key : -key;

        for (char ch : text.toCharArray()) {
            char lowerCh = toLowerCaseRussian(ch);
            int index = ALPHABET.indexOf(lowerCh);
            if (index >= 0) {
                int newIndex = (index + shift) % ALPHABET_SIZE;
                if (newIndex < 0) {
                    newIndex += ALPHABET_SIZE;
                }
                result.append(ALPHABET.charAt(newIndex));
            } else {
                result.append(ch);
            }
        }
        return result.toString();
    }

    private static char toLowerCaseRussian(char ch) {
        if (ch >= 'А' && ch <= 'Я') {
            return (char) (ch + 32);
        }
        if (ch == 'Ё') return 'ё';
        return ch;
    }

    private static int evaluateText(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        int totalChars = text.length();
        int spaceCount = 0;
        int russianLetterCount = 0;
        int punctuationCount = 0;
        boolean hasVowel = false;

        for (char ch : text.toCharArray()) {
            if (ch == ' ') {
                spaceCount++;
            }
            if (ALPHABET.indexOf(ch) >= 0) {
                if (ch >= 'а' && ch <= 'я') {
                    russianLetterCount++;
                }
                if (isPunctuation(ch)) {
                    punctuationCount++;
                }
            }
            if (isRussianVowel(ch)) {
                hasVowel = true;
            }
        }

        int score = 0;

        double spaceRatio = (double) spaceCount / totalChars;
        if (spaceRatio > 0.05 && spaceRatio < 0.3) {
            score += 10;
        }

        double letterRatio = (double) russianLetterCount / totalChars;
        if (letterRatio > 0.4) {
            score += 15;
        }

        if (hasVowel) {
            score += 8;
        }

        double punctRatio = (double) punctuationCount / totalChars;
        if (punctRatio < 0.15) {
            score += 5;
        }
        return score;
    }

    private static boolean isRussianVowel(char ch) {
        return "аеёиоуыэюя".indexOf(ch) >= 0;
    }

    private static boolean isPunctuation(char ch) {
        return ".,\"\":-!?".indexOf(ch) >= 0;
    }
}


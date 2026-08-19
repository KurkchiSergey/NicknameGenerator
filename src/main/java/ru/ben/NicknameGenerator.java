package ru.ben;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class NicknameGenerator {

    // Счётчики красивых слов по длине (3, 4, 5)
    private static final AtomicInteger countLen3 = new AtomicInteger(0);
    private static final AtomicInteger countLen4 = new AtomicInteger(0);
    private static final AtomicInteger countLen5 = new AtomicInteger(0);

    private static String[] texts;

    public static void main(String[] args) throws InterruptedException {
        // Генерация 100_000 текстов
        Random random = new Random();
        texts = new String[100_000];
        for (int i = 0; i < texts.length; i++) {
            int len = 3 + random.nextInt(3); // 3, 4 или 5
            texts[i] = generateText("abc", len);
        }

        // Три потока: каждый проверяет один критерий
        Thread t1 = new Thread(() -> checkPalindrome());
        Thread t2 = new Thread(() -> checkSameLetter());
        Thread t3 = new Thread(() -> checkAscending());

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("Красивых слов с длиной 3: " + countLen3.get() + " шт");
        System.out.println("Красивых слов с длиной 4: " + countLen4.get() + " шт");
        System.out.println("Красивых слов с длиной 5: " + countLen5.get() + " шт");
    }

    /**
     * Критерий 1: палиндром
     */
    private static void checkPalindrome() {
        for (String s : texts) {
            if (isPalindrome(s)) {
                incrementCounterForLength(s.length());
            }
        }
    }

    /**
     * Критерий 2: все буквы одинаковые
     */
    private static void checkSameLetter() {
        for (String s : texts) {
            if (isSameLetter(s)) {
                incrementCounterForLength(s.length());
            }
        }
    }

    /**
     * Критерий 3: буквы идут по возрастанию (все a, потом b, потом c)
     */
    private static void checkAscending() {
        for (String s : texts) {
            if (isAscending(s)) {
                incrementCounterForLength(s.length());
            }
        }
    }

    private static void incrementCounterForLength(int len) {
        switch (len) {
            case 3 -> countLen3.incrementAndGet();
            case 4 -> countLen4.incrementAndGet();
            case 5 -> countLen5.incrementAndGet();
            default -> {}
        }
    }

    private static boolean isPalindrome(String s) {
        int l = 0, r = s.length() - 1;
        while (l < r) {
            if (s.charAt(l) != s.charAt(r)) {
                return false;
            }
            l++;
            r--;
        }
        return true;
    }

    private static boolean isSameLetter(String s) {
        char first = s.charAt(0);
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) != first) {
                return false;
            }
        }
        return true;
    }

    private static boolean isAscending(String s) {
        for (int i = 1; i < s.length(); i++) {
            if (s.charAt(i) < s.charAt(i - 1)) {
                return false;
            }
        }
        return true;
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder(length);
        int n = letters.length();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(n)));
        }
        return text.toString();
    }
}

package com.orangehrm.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public final class TestDataGenerator {
    private static final AtomicInteger COUNTER = new AtomicInteger(10);
    private static final String BASE_STAMP = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));

    private TestDataGenerator() {}

    public static String uniqueSuffix() {
        return BASE_STAMP + COUNTER.getAndIncrement();
    }

    public static String shortSuffix() {
        int n = COUNTER.getAndIncrement();
        String s = String.valueOf(System.nanoTime());
        return s.substring(Math.max(0, s.length() - 4)) + (n % 100);
    }

    public static String firstName(String rid) {
        return "Auto" + rid;
    }

    public static String lastName(String rid) {
        return "Tester" + rid;
    }

    public static String username(String rid) {
        return "essu" + rid;
    }

    public static String validPassword() {
        return "QaPass!123";
    }

    public static String email(String rid) {
        return "cand" + rid + "@example.test";
    }

    public static String alphaOfLength(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        return sb.toString();
    }

    public static String passwordOfLength(int length) {
        if (length <= 0) return "";
        if (length == 1) return "A";
        if (length == 2) return "A1";
        StringBuilder sb = new StringBuilder("Aa1!");
        while (sb.length() < length) {
            sb.append('x');
        }
        return sb.substring(0, length);
    }
}

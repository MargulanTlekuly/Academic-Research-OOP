package util;

import enums.Language;

import java.util.HashMap;
import java.util.Map;

public class LanguageManager {
    private static Language currentLanguage = Language.EN;

    private static final Map<String, Map<Language, String>> translations = new HashMap<>();

    static {
        add("menu.main.title", "=== UNIVERSITY SYSTEM ===", "=== УНИВЕРСИТЕТ ЖҮЙЕСІ ===", "=== СИСТЕМА УНИВЕРСИТЕТА ===");
        add("menu.main.login", "1. Login", "1. Кіру", "1. Войти");
        add("menu.main.search", "2. Search", "2. Іздеу", "2. Поиск");
        add("menu.main.exit", "0. Exit", "0. Шығу", "0. Выход");
        add("menu.choose", "Choose an option: ", "Опцияны таңдаңыз: ", "Выберите опцию: ");
        add("menu.logout", "0. Logout", "0. Шығу", "0. Выйти");
        add("login.enter", "Enter login: ", "Логинді енгізіңіз: ", "Введите логин: ");
        add("login.password", "Enter password: ", "Құпия сөзді енгізіңіз: ", "Введите пароль: ");
        add("login.success", "Login successful.", "Сәтті кірдіңіз.", "Вход выполнен.");
        add("login.welcome", "Welcome, ", "Қош келдіңіз, ", "Добро пожаловать, ");
        add("login.invalid", "Invalid login or password.", "Қате логин немесе құпия сөз.", "Неверный логин или пароль.");
        add("menu.student.title", "=== STUDENT MENU ===", "=== СТУДЕНТ МӘЗІРІ ===", "=== МЕНЮ СТУДЕНТА ===");
        add("menu.teacher.title", "=== TEACHER MENU ===", "=== МҰҒАЛІМ МӘЗІРІ ===", "=== МЕНЮ ПРЕПОДАВАТЕЛЯ ===");
        add("menu.manager.title", "=== MANAGER MENU ===", "=== МЕНЕДЖЕР МӘЗІРІ ===", "=== МЕНЮ МЕНЕДЖЕРА ===");
        add("menu.admin.title", "=== ADMIN MENU ===", "=== ӘКІМШІ МӘЗІРІ ===", "=== МЕНЮ АДМИНИСТРАТОРА ===");
        add("menu.tech.title", "=== TECH SUPPORT MENU ===", "=== ТЕХНИКАЛЫҚ ҚОЛДАУ ===", "=== МЕНЮ ТЕХПОДДЕРЖКИ ===");
        add("msg.not.found", "Not found.", "Табылмады.", "Не найдено.");
        add("msg.success", "Success.", "Сәтті.", "Успешно.");
        add("msg.logged.out", "Logged out.", "Жүйеден шықтыңыз.", "Вы вышли из системы.");
        add("msg.invalid.option", "Invalid option. Try again.", "Қате опция. Қайта көріңіз.", "Неверная опция. Попробуйте снова.");
    }

    public static void setLanguage(Language lang) {
        currentLanguage = lang;
    }

    public static Language getLanguage() {
        return currentLanguage;
    }

    private static void add(String key, String en, String kz, String ru) {
        Map<Language, String> values = new HashMap<>();
        values.put(Language.EN, en);
        values.put(Language.KZ, kz);
        values.put(Language.RU, ru);
        translations.put(key, values);
    }

    public static String get(String key) {
        Map<Language, String> values = translations.get(key);

        if (values == null) {
            return key;
        }

        String value = values.get(currentLanguage);
        return value != null ? value : values.get(Language.EN);
    }
}

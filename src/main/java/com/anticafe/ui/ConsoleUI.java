package com.anticafe.ui;

import com.anticafe.model.Session;
import com.anticafe.model.Table;
import com.anticafe.service.AnticafeService;
import com.anticafe.service.StatisticsService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Консольный интерфейс пользователя для управления антикафе.
 * Обеспечивает взаимодействие с пользователем через командную строку.
 *
 * @version 1.0
 */
public class ConsoleUI {

    private static final Logger logger = LogManager.getLogger(ConsoleUI.class);

    /** Сервис антикафе */
    private final AnticafeService anticafeService;

    /** Сервис статистики */
    private final StatisticsService statisticsService;

    /** Сканер для чтения ввода */
    private final Scanner scanner;

    /** Флаг работы приложения */
    private boolean running;

    /**
     * Создает консольный интерфейс.
     *
     * @param anticafeService сервис антикафе
     * @param statisticsService сервис статистики
     */
    public ConsoleUI(AnticafeService anticafeService, StatisticsService statisticsService) {
        this.anticafeService = anticafeService;
        this.statisticsService = statisticsService;
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    /**
     * Запускает основной цикл приложения.
     */
    public void start() {
        logger.info("Запуск консольного интерфейса");
        printWelcome();
        
        while (running) {
            printMenu();
            processUserInput();
        }
        
        scanner.close();
        logger.info("Приложение завершено");
    }

    /**
     * Выводит приветственное сообщение.
     */
    private void printWelcome() {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║      СИСТЕМА УПРАВЛЕНИЯ АНТИКАФЕ     ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.printf("Текущая цена: %.2f руб./мин%n%n", anticafeService.getPricePerMinute());
    }

    /**
     * Выводит главное меню.
     */
    private void printMenu() {
        System.out.println("\n--- ГЛАВНОЕ МЕНЮ ---");
        System.out.println("1. Занять столик");
        System.out.println("2. Освободить столик");
        System.out.println("3. Текущая статистика");
        System.out.println("4. Архивная статистика");
        System.out.println("5. Установить цену за минуту");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    /**
     * Обрабатывает ввод пользователя.
     */
    private void processUserInput() {
        try {
            int choice = readInt();
            executeMenuAction(choice);
        } catch (InputMismatchException e) {
            System.out.println("Ошибка: введите число!");
            scanner.nextLine();
            logger.warn("Некорректный ввод пользователя");
        }
    }

    /**
     * Выполняет действие в зависимости от выбора пользователя.
     *
     * @param choice номер пункта меню
     */
    private void executeMenuAction(int choice) {
        switch (choice) {
            case 1 -> occupyTable();
            case 2 -> releaseTable();
            case 3 -> showCurrentStatistics();
            case 4 -> showArchiveStatistics();
            case 5 -> setPrice();
            case 0 -> exit();
            default -> System.out.println("Неверный выбор. Попробуйте снова.");
        }
    }

    /**
     * Обрабатывает занятие столика.
     */
    private void occupyTable() {
        showTableStatus();
        System.out.print("Введите номер столика (1-10): ");
        
        try {
            int tableNumber = readInt();
            Session session = anticafeService.occupyTable(tableNumber);
            System.out.printf("Столик %d успешно занят. Время начала: %s%n",
                    tableNumber, formatTime(session.getStartTime()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
            logger.warn("Ошибка при занятии столика: {}", e.getMessage());
        }
    }

    /**
     * Обрабатывает освобождение столика.
     */
    private void releaseTable() {
        List<Table> occupied = statisticsService.getOccupiedTables();
        
        if (occupied.isEmpty()) {
            System.out.println("Нет занятых столиков.");
            return;
        }
        
        System.out.println("Занятые столики: " + 
                occupied.stream().map(t -> String.valueOf(t.getNumber())).toList());
        System.out.print("Введите номер столика для освобождения: ");
        
        try {
            int tableNumber = readInt();
            Session session = anticafeService.releaseTable(tableNumber);
            printSessionResult(session);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
            logger.warn("Ошибка при освобождении столика: {}", e.getMessage());
        }
    }

    /**
     * Выводит результат завершенной сессии.
     *
     * @param session завершенная сессия
     */
    private void printSessionResult(Session session) {
        System.out.println("\n--- ЧЕК ---");
        System.out.printf("Столик: %d%n", session.getTableNumber());
        System.out.printf("Время посещения: %d мин.%n", session.getDurationMinutes());
        System.out.printf("К ОПЛАТЕ: %.2f руб.%n", session.getTotalCost());
        System.out.println("---------");
    }

    /**
     * Отображает текущую статистику.
     */
    private void showCurrentStatistics() {
        System.out.println("\n--- ТЕКУЩАЯ СТАТИСТИКА ---");
        
        List<Table> tables = anticafeService.getAllTables();
        System.out.println("\nСтатус столиков:");
        System.out.println("─────────────────────────────────────────────────");
        System.out.printf("%-10s %-10s %-15s %-15s%n", "Столик", "Статус", "Время (мин)", "Стоимость");
        System.out.println("─────────────────────────────────────────────────");
        
        for (Table table : tables) {
            printTableStatus(table);
        }
        
        System.out.println("─────────────────────────────────────────────────");
        System.out.printf("ИТОГО К ОПЛАТЕ (если все уйдут сейчас): %.2f руб.%n",
                anticafeService.calculateTotalCurrentCost());
    }

    /**
     * Выводит статус одного столика.
     *
     * @param table столик
     */
    private void printTableStatus(Table table) {
        String status = table.isOccupied() ? "ЗАНЯТ" : "свободен";
        long minutes = table.isOccupied() ? 
                table.getCurrentSession().getDurationMinutes() : 0;
        double cost = anticafeService.calculateCurrentCost(table.getNumber());
        
        System.out.printf("%-10d %-10s %-15d %-15.2f%n",
                table.getNumber(), status, minutes, cost);
    }

    /**
     * Отображает архивную статистику.
     */
    private void showArchiveStatistics() {
        System.out.println("\n---АРХИВНАЯ СТАТИСТИКА");
        
        double totalRevenue = statisticsService.getTotalRevenue();
        double avgDuration = statisticsService.getAverageSessionDuration();
        Optional<Integer> mostPopular = statisticsService.getMostPopularTable();
        Optional<Integer> mostProfitable = statisticsService.getMostProfitableTable();
        
        System.out.printf("Общий заработок: %.2f руб.%n", totalRevenue);
        System.out.printf("Среднее время посещения: %.1f мин.%n", avgDuration);
        
        mostPopular.ifPresentOrElse(
                num -> System.out.printf("Самый популярный столик: №%d (%d посещений)%n",
                        num, statisticsService.getTableVisitCount(num)),
                () -> System.out.println("Самый популярный столик: нет данных"));
        
        mostProfitable.ifPresentOrElse(
                num -> System.out.printf("Самый прибыльный столик: №%d (%.2f руб.)%n",
                        num, statisticsService.getTableRevenue(num)),
                () -> System.out.println("Самый прибыльный столик: нет данных"));
        
        printDetailedTableStats();
    }

    /**
     * Выводит детальную статистику по столикам.
     */
    private void printDetailedTableStats() {
        System.out.println("\nСтатистика по столикам:");
        System.out.println("────────────────────────────────────────");
        System.out.printf("%-10s %-15s %-15s%n", "Столик", "Посещений", "Доход (руб.)");
        System.out.println("────────────────────────────────────────");
        
        for (Table table : anticafeService.getAllTables()) {
            System.out.printf("%-10d %-15d %-15.2f%n",
                    table.getNumber(),
                    table.getSessionCount(),
                    table.getTotalRevenue());
        }
    }

    /**
     * Устанавливает новую цену за минуту.
     */
    private void setPrice() {
        System.out.printf("Текущая цена: %.2f руб./мин%n", anticafeService.getPricePerMinute());
        System.out.print("Введите новую цену за минуту: ");
        
        try {
            double price = readDouble();
            anticafeService.setPricePerMinute(price);
            System.out.printf("Цена установлена: %.2f руб./мин%n", price);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        } catch (InputMismatchException e) {
            System.out.println("Ошибка: введите корректное число!");
            scanner.nextLine();
        }
    }

    /**
     * Отображает статус всех столиков.
     */
    private void showTableStatus() {
        List<Table> free = statisticsService.getFreeTables();
        List<Table> occupied = statisticsService.getOccupiedTables();
        
        System.out.println("Свободные столики: " + 
                free.stream().map(t -> String.valueOf(t.getNumber())).toList());
        System.out.println("Занятые столики: " + 
                occupied.stream().map(t -> String.valueOf(t.getNumber())).toList());
    }

    /**
     * Завершает работу приложения.
     */
    private void exit() {
        System.out.println("До свидания!");
        running = false;
    }

    /**
     * Читает целое число из консоли.
     *
     * @return введенное число
     */
    private int readInt() {
        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    /**
     * Читает дробное число из консоли.
     *
     * @return введенное число
     */
    private double readDouble() {
        double value = scanner.nextDouble();
        scanner.nextLine();
        return value;
    }

    /**
     * Форматирует время для отображения.
     *
     * @param time время
     * @return отформатированная строка
     */
    private String formatTime(java.time.LocalDateTime time) {
        return time.format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}

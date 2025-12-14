package com.anticafe;

import com.anticafe.service.AnticafeService;
import com.anticafe.service.StatisticsService;
import com.anticafe.ui.ConsoleUI;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Главный класс приложения для управления антикафе.
 * Содержит точку входа и инициализирует все компоненты системы.
 *
 * @version 1.0
 */
public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        logger.info("Запуск приложения Антикафе");

        try {
            AnticafeService anticafeService = new AnticafeService();
            StatisticsService statisticsService = new StatisticsService(anticafeService);
            ConsoleUI consoleUI = new ConsoleUI(anticafeService, statisticsService);

            consoleUI.start();
        } catch (Exception e) {
            logger.error("Критическая ошибка приложения", e);
            System.err.println("Произошла ошибка: " + e.getMessage());
        }
    }
}

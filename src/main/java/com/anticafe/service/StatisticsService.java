package com.anticafe.service;

import com.anticafe.model.Table;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Сервис для формирования статистики антикафе.
 * Предоставляет методы для получения текущей и архивной статистики.
 *
 * @version 1.0
 */
public class StatisticsService {

    private static final Logger logger = LogManager.getLogger(StatisticsService.class);

    /** Ссылка на сервис антикафе */
    private final AnticafeService anticafeService;

    /**
     * Создает новый экземпляр сервиса статистики.
     *
     * @param anticafeService сервис антикафе для получения данных
     */
    public StatisticsService(AnticafeService anticafeService) {
        this.anticafeService = anticafeService;
    }

    /**
     * Возвращает список занятых столиков.
     *
     * @return список занятых столиков
     */
    public List<Table> getOccupiedTables() {
        return anticafeService.getAllTables().stream()
                .filter(Table::isOccupied)
                .toList();
    }

    /**
     * Возвращает список свободных столиков.
     *
     * @return список свободных столиков
     */
    public List<Table> getFreeTables() {
        return anticafeService.getAllTables().stream()
                .filter(t -> !t.isOccupied())
                .toList();
    }

    /**
     * Вычисляет общий заработок антикафе.
     *
     * @return суммарный доход от всех завершенных сессий
     */
    public double getTotalRevenue() {
        double revenue = anticafeService.getAllTables().stream()
                .mapToDouble(Table::getTotalRevenue)
                .sum();
        logger.debug("Общий заработок: {} руб.", revenue);
        return revenue;
    }

    /**
     * Вычисляет среднее время занятости столика.
     *
     * @return среднее время в минутах или 0, если нет данных
     */
    public double getAverageSessionDuration() {
        long totalMinutes = anticafeService.getAllTables().stream()
                .mapToLong(Table::getTotalMinutesUsed)
                .sum();
        
        int totalSessions = anticafeService.getAllTables().stream()
                .mapToInt(Table::getSessionCount)
                .sum();
        
        if (totalSessions == 0) {
            return 0;
        }
        
        return (double) totalMinutes / totalSessions;
    }

    /**
     * Определяет самый популярный столик (по количеству посещений).
     *
     * @return Optional с номером столика или empty, если нет данных
     */
    public Optional<Integer> getMostPopularTable() {
        return anticafeService.getAllTables().stream()
                .filter(t -> t.getSessionCount() > 0)
                .max(Comparator.comparingInt(Table::getSessionCount))
                .map(Table::getNumber);
    }

    /**
     * Определяет самый прибыльный столик.
     *
     * @return Optional с номером столика или empty, если нет данных
     */
    public Optional<Integer> getMostProfitableTable() {
        return anticafeService.getAllTables().stream()
                .filter(t -> t.getTotalRevenue() > 0)
                .max(Comparator.comparingDouble(Table::getTotalRevenue))
                .map(Table::getNumber);
    }

    /**
     * Возвращает количество посещений для указанного столика.
     *
     * @param tableNumber номер столика
     * @return количество посещений
     */
    public int getTableVisitCount(int tableNumber) {
        return anticafeService.getTable(tableNumber).getSessionCount();
    }

    /**
     * Возвращает общий доход от указанного столика.
     *
     * @param tableNumber номер столика
     * @return доход от столика
     */
    public double getTableRevenue(int tableNumber) {
        return anticafeService.getTable(tableNumber).getTotalRevenue();
    }
}

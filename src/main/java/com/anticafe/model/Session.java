package com.anticafe.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Класс, представляющий сессию посещения антикафе.
 * Хранит информацию о времени начала и окончания посещения,
 * а также о столике, за которым сидели гости.
 *
 * @version 1.0
 */
public class Session {

    /** Номер столика */
    private final int tableNumber;

    /** Время начала сессии */
    private final LocalDateTime startTime;

    /** Время окончания сессии */
    private LocalDateTime endTime;

    /** Итоговая стоимость сессии */
    private double totalCost;

    /**
     * Создает новую сессию для указанного столика.
     *
     * @param tableNumber номер столика
     */
    public Session(int tableNumber) {
        this.tableNumber = tableNumber;
        this.startTime = LocalDateTime.now();
    }

    /**
     * Возвращает номер столика.
     *
     * @return номер столика
     */
    public int getTableNumber() {
        return tableNumber;
    }

    /**
     * Возвращает время начала сессии.
     *
     * @return время начала
     */
    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * Возвращает время окончания сессии.
     *
     * @return время окончания или null, если сессия активна
     */
    public LocalDateTime getEndTime() {
        return endTime;
    }

    /**
     * Устанавливает время окончания сессии.
     *
     * @param endTime время окончания
     */
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    /**
     * Возвращает итоговую стоимость сессии.
     *
     * @return стоимость сессии
     */
    public double getTotalCost() {
        return totalCost;
    }

    /**
     * Устанавливает итоговую стоимость сессии.
     *
     * @param totalCost стоимость сессии
     */
    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    /**
     * Вычисляет продолжительность сессии в минутах.
     *
     * @return продолжительность в минутах
     */
    public long getDurationMinutes() {
        LocalDateTime end = (endTime != null) ? endTime : LocalDateTime.now();
        return Duration.between(startTime, end).toMinutes();
    }

    /**
     * Проверяет, активна ли сессия.
     *
     * @return true, если сессия активна
     */
    public boolean isActive() {
        return endTime == null;
    }
}

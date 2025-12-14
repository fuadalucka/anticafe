package com.anticafe.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Класс, представляющий столик в антикафе.
 * Хранит информацию о номере столика, его состоянии
 * и истории всех сессий.
 *
 * @version 1.0
 */
public class Table {

    /** Номер столика */
    private final int number;

    /** Текущая активная сессия */
    private Session currentSession;

    /** История всех завершенных сессий */
    private final List<Session> sessionHistory;

    /**
     * Создает новый столик с указанным номером.
     *
     * @param number номер столика (от 1 до 10)
     */
    public Table(int number) {
        this.number = number;
        this.sessionHistory = new ArrayList<>();
    }

    /**
     * Возвращает номер столика.
     *
     * @return номер столика
     */
    public int getNumber() {
        return number;
    }

    /**
     * Проверяет, занят ли столик.
     *
     * @return true, если столик занят
     */
    public boolean isOccupied() {
        return currentSession != null;
    }

    /**
     * Возвращает текущую сессию.
     *
     * @return текущая сессия или null
     */
    public Session getCurrentSession() {
        return currentSession;
    }

    /**
     * Занимает столик, создавая новую сессию.
     *
     * @return созданная сессия
     * @throws IllegalStateException если столик уже занят
     */
    public Session occupy() {
        if (isOccupied()) {
            throw new IllegalStateException("Столик " + number + " уже занят");
        }
        currentSession = new Session(number);
        return currentSession;
    }

    /**
     * Освобождает столик и завершает текущую сессию.
     *
     * @param pricePerMinute стоимость минуты
     * @return завершенная сессия
     * @throws IllegalStateException если столик не занят
     */
    public Session release(double pricePerMinute) {
        if (!isOccupied()) {
            throw new IllegalStateException("Столик " + number + " не занят");
        }
        
        currentSession.setEndTime(LocalDateTime.now());
        double cost = currentSession.getDurationMinutes() * pricePerMinute;
        currentSession.setTotalCost(cost);
        
        sessionHistory.add(currentSession);
        Session completedSession = currentSession;
        currentSession = null;
        
        return completedSession;
    }

    /**
     * Возвращает историю сессий для данного столика.
     *
     * @return список завершенных сессий
     */
    public List<Session> getSessionHistory() {
        return new ArrayList<>(sessionHistory);
    }

    /**
     * Вычисляет общий доход от столика.
     *
     * @return суммарный доход
     */
    public double getTotalRevenue() {
        return sessionHistory.stream()
                .mapToDouble(Session::getTotalCost)
                .sum();
    }

    /**
     * Возвращает количество завершенных сессий.
     *
     * @return количество сессий
     */
    public int getSessionCount() {
        return sessionHistory.size();
    }

    /**
     * Вычисляет общее время использования столика в минутах.
     *
     * @return общее время в минутах
     */
    public long getTotalMinutesUsed() {
        return sessionHistory.stream()
                .mapToLong(Session::getDurationMinutes)
                .sum();
    }
}

package com.anticafe.service;

import com.anticafe.model.Session;
import com.anticafe.model.Table;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для управления антикафе.
 * Предоставляет основные операции: занятие и освобождение столиков,
 * управление ценами.
 *
 * @version 1.0
 */
public class AnticafeService {

    private static final Logger logger = LogManager.getLogger(AnticafeService.class);

    /** Количество столиков в антикафе */
    public static final int TABLE_COUNT = 10;

    /** Список столиков */
    private final List<Table> tables;

    /** Стоимость минуты нахождения */
    private double pricePerMinute;

    /**
     * Создает новый экземпляр сервиса антикафе.
     * Инициализирует столики и устанавливает начальную цену.
     */
    public AnticafeService() {
        this.tables = new ArrayList<>();
        for (int i = 1; i <= TABLE_COUNT; i++) {
            tables.add(new Table(i));
        }
        this.pricePerMinute = 2.0; // Стоимость по умолчанию
        logger.info("Антикафе инициализировано с {} столиками", TABLE_COUNT);
    }

    /**
     * Устанавливает стоимость минуты нахождения.
     *
     * @param price новая стоимость за минуту
     * @throws IllegalArgumentException если цена отрицательная
     */
    public void setPricePerMinute(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        this.pricePerMinute = price;
        logger.info("Установлена новая цена: {} руб./мин", price);
    }

    /**
     * Возвращает текущую стоимость минуты.
     *
     * @return стоимость за минуту
     */
    public double getPricePerMinute() {
        return pricePerMinute;
    }

    /**
     * Возвращает столик по номеру.
     *
     * @param tableNumber номер столика (1-10)
     * @return объект столика
     * @throws IllegalArgumentException если номер некорректен
     */
    public Table getTable(int tableNumber) {
        validateTableNumber(tableNumber);
        return tables.get(tableNumber - 1);
    }

    /**
     * Возвращает список всех столиков.
     *
     * @return список столиков
     */
    public List<Table> getAllTables() {
        return new ArrayList<>(tables);
    }

    /**
     * Занимает указанный столик для гостей.
     *
     * @param tableNumber номер столика
     * @return созданная сессия
     * @throws IllegalArgumentException если номер некорректен
     * @throws IllegalStateException если столик занят
     */
    public Session occupyTable(int tableNumber) {
        validateTableNumber(tableNumber);
        Table table = tables.get(tableNumber - 1);
        Session session = table.occupy();
        logger.info("Столик {} занят. Время начала: {}", tableNumber, session.getStartTime());
        return session;
    }

    /**
     * Освобождает указанный столик.
     *
     * @param tableNumber номер столика
     * @return завершенная сессия с информацией о стоимости
     * @throws IllegalArgumentException если номер некорректен
     * @throws IllegalStateException если столик не занят
     */
    public Session releaseTable(int tableNumber) {
        validateTableNumber(tableNumber);
        Table table = tables.get(tableNumber - 1);
        Session session = table.release(pricePerMinute);
        logger.info("Столик {} освобожден. Время: {} мин, Стоимость: {} руб.",
                tableNumber, session.getDurationMinutes(), session.getTotalCost());
        return session;
    }

    /**
     * Вычисляет текущую стоимость для активной сессии столика.
     *
     * @param tableNumber номер столика
     * @return текущая стоимость или 0, если столик свободен
     */
    public double calculateCurrentCost(int tableNumber) {
        validateTableNumber(tableNumber);
        Table table = tables.get(tableNumber - 1);
        if (!table.isOccupied()) {
            return 0;
        }
        return table.getCurrentSession().getDurationMinutes() * pricePerMinute;
    }

    /**
     * Вычисляет общую текущую стоимость для всех занятых столиков.
     *
     * @return суммарная стоимость
     */
    public double calculateTotalCurrentCost() {
        return tables.stream()
                .filter(Table::isOccupied)
                .mapToDouble(t -> t.getCurrentSession().getDurationMinutes() * pricePerMinute)
                .sum();
    }

    /**
     * Проверяет корректность номера столика.
     *
     * @param tableNumber номер столика
     * @throws IllegalArgumentException если номер некорректен
     */
    private void validateTableNumber(int tableNumber) {
        if (tableNumber < 1 || tableNumber > TABLE_COUNT) {
            throw new IllegalArgumentException(
                    "Номер столика должен быть от 1 до " + TABLE_COUNT);
        }
    }
}

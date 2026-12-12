import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Одна трата: дата, категория и сумма. После создания объект не изменяется.
 */
public class Expense {

    /** День, в который совершена трата. */
    private final LocalDate date;
    /** Категория траты. */
    private final Category category;
    /** Сумма траты. */
    private final BigDecimal amount;

    /**
     * Создаёт трату.
     *
     * @param date     день, в который совершена трата
     * @param category категория траты
     * @param amount   сумма траты
     */
    public Expense(LocalDate date, Category category, BigDecimal amount) {
        this.date = date;
        this.category = category;
        this.amount = amount;
    }

    /**
     * Возвращает дату траты.
     *
     * @return дата траты
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Возвращает категорию траты.
     *
     * @return категория траты
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Возвращает сумму траты.
     *
     * @return сумма траты
     */
    public BigDecimal getAmount() {
        return amount;
    }
}

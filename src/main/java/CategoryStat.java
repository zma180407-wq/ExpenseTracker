import java.math.BigDecimal;

/**
 * Статистика по одной категории: сумма трат и доля от всех трат в процентах.
 */
public class CategoryStat {

    /** Категория. */
    private final Category category;
    /** Сумма трат по категории. */
    private final BigDecimal sum;
    /** Доля категории в общей сумме, в процентах. */
    private final BigDecimal percent;

    /**
     * Создаёт запись статистики.
     *
     * @param category категория
     * @param sum      сумма трат по категории
     * @param percent  доля категории в общей сумме, в процентах
     */
    public CategoryStat(Category category, BigDecimal sum, BigDecimal percent) {
        this.category = category;
        this.sum = sum;
        this.percent = percent;
    }

    /**
     * Возвращает категорию.
     *
     * @return категория
     */
    public Category getCategory() {
        return category;
    }

    /**
     * Возвращает сумму трат по категории.
     *
     * @return сумма трат
     */
    public BigDecimal getSum() {
        return sum;
    }

    /**
     * Возвращает долю категории в общей сумме.
     *
     * @return доля в процентах
     */
    public BigDecimal getPercent() {
        return percent;
    }
}

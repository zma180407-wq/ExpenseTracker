import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Подсчёт статистики по списку трат. Класс содержит только статические методы.
 */
public final class ExpenseStatistics {

    /** Число 100 для перевода доли в проценты. */
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    /** Число знаков после запятой в процентах. */
    private static final int PERCENT_SCALE = 2;

    /**
     * Закрытый конструктор: создавать объекты этого класса не нужно.
     */
    private ExpenseStatistics() {
    }

    /**
     * Считает общую сумму трат.
     *
     * @param expenses список трат
     * @return сумма всех трат (ноль, если список пуст)
     */
    public static BigDecimal total(List<Expense> expenses) {
        return expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Считает сумму по каждой категории: траты группируются по категории средствами Stream API.
     * Категории без трат тоже присутствуют, с нулём. LinkedHashMap хранит категории в порядке добавления,
     * поэтому вывод всегда идёт в одном порядке.
     *
     * @param expenses список трат
     * @return соответствие "категория - сумма"
     */
    public static Map<Category, BigDecimal> sumByCategory(List<Expense> expenses) {
        Map<Category, BigDecimal> grouped = expenses.stream()
                .collect(Collectors.groupingBy(Expense::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Expense::getAmount, BigDecimal::add)));
        Map<Category, BigDecimal> sums = new LinkedHashMap<>();
        for (Category category : Category.values()) {
            sums.put(category, grouped.getOrDefault(category, BigDecimal.ZERO));
        }
        return sums;
    }

    /**
     * Собирает статистику по всем категориям: сумму и долю каждой.
     * Записи идут в порядке констант {@link Category}, поэтому индекс записи равен порядковому номеру категории.
     *
     * @param expenses список трат
     * @return статистика по каждой из категорий (категории без трат имеют нулевые значения)
     */
    public static List<CategoryStat> categoryStats(List<Expense> expenses) {
        BigDecimal total = total(expenses);
        return sumByCategory(expenses).entrySet().stream()
                .map(entry -> new CategoryStat(entry.getKey(), entry.getValue(),
                        percent(entry.getValue(), total)))
                .collect(Collectors.toList());
    }

    /**
     * Считает долю части в общей сумме в процентах.
     *
     * @param part  часть суммы
     * @param total общая сумма
     * @return процент от 0 до 100 с двумя знаками после запятой; ноль, если общая сумма равна нулю
     */
    public static BigDecimal percent(BigDecimal part, BigDecimal total) {
        if (total.signum() == 0) {
            return BigDecimal.ZERO.setScale(PERCENT_SCALE);
        }
        return part.multiply(HUNDRED).divide(total, PERCENT_SCALE, RoundingMode.HALF_UP);
    }
}

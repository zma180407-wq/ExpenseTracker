import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Тесты класса {@link ExpenseStatistics}: общая сумма, суммы по категориям и проценты.
 */
public class ExpenseStatisticsTest {

    /** Дата, используемая во всех тестах. */
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    /**
     * Создаёт трату на заданную сумму.
     *
     * @param category категория траты
     * @param amount   сумма траты
     * @return новая трата
     */
    private static Expense expense(Category category, String amount) {
        return new Expense(DAY, category, new BigDecimal(amount));
    }

    /**
     * Создаёт тестовый набор: 500 на продукты, 300 на транспорт и 200 на развлечения.
     *
     * @return список из трёх трат общей суммой 1000
     */
    private static List<Expense> sample() {
        List<Expense> list = new ArrayList<>();
        list.add(expense(Category.FOOD, "500"));
        list.add(expense(Category.TRANSPORT, "300"));
        list.add(expense(Category.ENTERTAINMENT, "200"));
        return list;
    }

    /**
     * Сумма пустого списка равна нулю.
     */
    @Test
    @DisplayName("Общая сумма пустого списка равна нулю")
    void totalOfEmptyListIsZero() {
        assertEquals(0, ExpenseStatistics.total(new ArrayList<>()).signum());
    }

    /**
     * Общая сумма складывает все траты.
     */
    @Test
    @DisplayName("Общая сумма равна сумме всех трат")
    void totalSumsAllExpenses() {
        assertEquals(0, new BigDecimal("1000").compareTo(ExpenseStatistics.total(sample())));
    }

    /**
     * Копейки складываются точно, без погрешностей double.
     */
    @Test
    @DisplayName("Сумма 0,10 + 0,20 равна ровно 0,30")
    void totalIsExactForDecimals() {
        List<Expense> list = new ArrayList<>();
        list.add(expense(Category.FOOD, "0.10"));
        list.add(expense(Category.FOOD, "0.20"));

        assertEquals(0, new BigDecimal("0.30").compareTo(ExpenseStatistics.total(list)));
    }

    /**
     * Статистика содержит все категории, в том числе пустые, в порядке перечисления.
     */
    @Test
    @DisplayName("sumByCategory содержит все категории в порядке перечисления")
    void sumByCategoryContainsAllCategories() {
        Map<Category, BigDecimal> sums = ExpenseStatistics.sumByCategory(sample());

        assertEquals(Category.values().length, sums.size());
        assertEquals(Category.FOOD, sums.keySet().iterator().next());
    }

    /**
     * Суммы по категориям считаются верно, пустые категории равны нулю.
     */
    @Test
    @DisplayName("Суммы по категориям верны, пустые категории равны нулю")
    void sumByCategoryValues() {
        Map<Category, BigDecimal> sums = ExpenseStatistics.sumByCategory(sample());

        assertEquals(0, new BigDecimal("500").compareTo(sums.get(Category.FOOD)));
        assertEquals(0, new BigDecimal("300").compareTo(sums.get(Category.TRANSPORT)));
        assertEquals(0, sums.get(Category.HOUSING).signum());
    }

    /**
     * Несколько трат одной категории суммируются.
     */
    @Test
    @DisplayName("Траты одной категории суммируются")
    void sumByCategoryJoinsSameCategory() {
        List<Expense> list = new ArrayList<>();
        list.add(expense(Category.FOOD, "100"));
        list.add(expense(Category.FOOD, "50.50"));

        Map<Category, BigDecimal> sums = ExpenseStatistics.sumByCategory(list);

        assertEquals(0, new BigDecimal("150.50").compareTo(sums.get(Category.FOOD)));
    }

    /**
     * Половина общей суммы даёт 50 процентов.
     */
    @Test
    @DisplayName("500 из 1000 — это 50.00 %")
    void percentOfHalf() {
        BigDecimal result = ExpenseStatistics.percent(new BigDecimal("500"), new BigDecimal("1000"));

        assertEquals("50.00", result.toPlainString());
    }

    /**
     * Проценты округляются до двух знаков по правилу «половина вверх».
     */
    @Test
    @DisplayName("Проценты округляются до двух знаков")
    void percentRounding() {
        assertEquals("33.33", ExpenseStatistics.percent(BigDecimal.ONE, new BigDecimal("3")).toPlainString());
        assertEquals("66.67", ExpenseStatistics.percent(new BigDecimal("2"), new BigDecimal("3")).toPlainString());
    }

    /**
     * При нулевой общей сумме процент равен нулю, деления на ноль нет.
     */
    @Test
    @DisplayName("При нулевой общей сумме процент равен нулю")
    void percentWithZeroTotal() {
        BigDecimal result = ExpenseStatistics.percent(BigDecimal.ZERO, BigDecimal.ZERO);

        assertEquals("0.00", result.toPlainString());
    }

    /**
     * Статистика по категориям содержит по одной записи на категорию, порядок совпадает с порядком перечисления.
     */
    @Test
    @DisplayName("categoryStats: по одной записи на категорию, доли верны")
    void categoryStatsOneRowPerCategory() {
        List<CategoryStat> stats = ExpenseStatistics.categoryStats(sample());

        assertEquals(Category.values().length, stats.size());
        CategoryStat food = stats.get(Category.FOOD.ordinal());
        assertEquals(Category.FOOD, food.getCategory());
        assertEquals("50.00", food.getPercent().toPlainString());
        assertEquals("0.00", stats.get(Category.HOUSING.ordinal()).getPercent().toPlainString());
    }
}

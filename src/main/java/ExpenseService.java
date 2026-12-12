import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Хранение трат и проверка суммы при добавлении.
 */
public class ExpenseService {

    /** Логгер класса. */
    private static final Logger LOGGER = LogManager.getLogger(ExpenseService.class);
    /** Максимальное число знаков после запятой в сумме. */
    private static final int MAX_DECIMAL_PLACES = 2;
    /** Максимально допустимая сумма одной траты. */
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000000");

    /** Все записанные траты в порядке добавления. */
    private final List<Expense> expenses = new ArrayList<>();

    /**
     * Создаёт хранилище без трат.
     */
    public ExpenseService() {
    }

    /**
     * Проверяет сумму и записывает трату в категорию за указанный день.
     *
     * @param amount   сумма траты
     * @param category категория траты
     * @param date     день, в который совершена трата
     * @return созданная трата
     * @throws ExpenseException если сумма некорректна
     */
    public Expense add(BigDecimal amount, Category category, LocalDate date) throws ExpenseException {
        validateAmount(amount);
        Expense expense = new Expense(date, category, amount);
        expenses.add(expense);
        LOGGER.info("Добавлена трата: {}, {}, {}", date, category, amount.toPlainString());
        return expense;
    }

    /**
     * Возвращает копию списка всех трат.
     *
     * @return список всех трат
     */
    public List<Expense> getAll() {
        return new ArrayList<>(expenses);
    }

    /**
     * Возвращает траты только одной категории.
     *
     * @param category нужная категория
     * @return список трат этой категории (может быть пустым)
     */
    public List<Expense> getByCategory(Category category) {
        return expenses.stream()
                .filter(expense -> expense.getCategory() == category)
                .collect(Collectors.toList());
    }

    /**
     * Проверяет, что сумма положительная, не слишком большая и имеет не более двух знаков после запятой.
     *
     * @param amount проверяемая сумма
     * @throws ExpenseException если сумма не проходит проверку
     */
    private static void validateAmount(BigDecimal amount) throws ExpenseException {
        if (amount.scale() > MAX_DECIMAL_PLACES) {
            throw new ExpenseException("Допускается не более двух знаков после запятой.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ExpenseException("Сумма слишком большая (максимум "
                    + MAX_AMOUNT.toPlainString() + ").");
        }
        if (amount.signum() <= 0) {
            throw new ExpenseException("Сумма должна быть больше нуля.");
        }
    }
}

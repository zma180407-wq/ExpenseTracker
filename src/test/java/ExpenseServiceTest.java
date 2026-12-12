import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты класса {@link ExpenseService}: добавление трат, проверка суммы, выбор по категории.
 */
public class ExpenseServiceTest {

    /** Дата, используемая во всех тестах. */
    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);

    /** Сервис, создаваемый заново перед каждым тестом. */
    private ExpenseService service;

    /**
     * Создаёт пустой сервис перед каждым тестом.
     */
    @BeforeEach
    void setUp() {
        service = new ExpenseService();
    }

    /**
     * Корректная трата сохраняется со всеми полями.
     *
     * @throws ExpenseException если сумма неожиданно отклонена
     */
    @Test
    @DisplayName("Корректная трата сохраняется в списке")
    void addStoresExpense() throws ExpenseException {
        Expense expense = service.add(new BigDecimal("199.90"), Category.FOOD, DAY);

        assertEquals(1, service.getAll().size());
        assertEquals(Category.FOOD, expense.getCategory());
        assertEquals(DAY, expense.getDate());
        assertEquals(0, new BigDecimal("199.90").compareTo(expense.getAmount()));
    }

    /**
     * Нулевая сумма отклоняется.
     */
    @Test
    @DisplayName("Нулевая сумма отклоняется")
    void addRejectsZero() {
        assertThrows(ExpenseException.class, () -> service.add(BigDecimal.ZERO, Category.FOOD, DAY));
    }

    /**
     * Отрицательная сумма отклоняется, и трата не попадает в список.
     */
    @Test
    @DisplayName("Отрицательная сумма отклоняется и не сохраняется")
    void addRejectsNegative() {
        assertThrows(ExpenseException.class, () -> service.add(new BigDecimal("-5"), Category.FOOD, DAY));
        assertEquals(0, service.getAll().size());
    }

    /**
     * Сумма с тремя знаками после запятой отклоняется.
     */
    @Test
    @DisplayName("Более двух знаков после запятой отклоняется")
    void addRejectsTooManyDecimals() {
        assertThrows(ExpenseException.class, () -> service.add(new BigDecimal("12.345"), Category.FOOD, DAY));
    }

    /**
     * Сумма больше миллиарда отклоняется.
     */
    @Test
    @DisplayName("Сумма больше миллиарда отклоняется")
    void addRejectsTooLarge() {
        assertThrows(ExpenseException.class, () -> service.add(new BigDecimal("1000000001"), Category.FOOD, DAY));
    }

    /**
     * «Экзотические» числа с огромной степенью отклоняются быстро, без зависания.
     */
    @Test
    @DisplayName("Числа с огромной степенью отклоняются без зависания")
    void addRejectsHugeExponents() {
        assertThrows(ExpenseException.class, () -> service.add(new BigDecimal("1e999999999"), Category.FOOD, DAY));
        assertThrows(ExpenseException.class, () -> service.add(new BigDecimal("1e-999999999"), Category.FOOD, DAY));
    }

    /**
     * Граничные допустимые суммы принимаются: одна копейка и ровно миллиард.
     *
     * @throws ExpenseException если граничная сумма неожиданно отклонена
     */
    @Test
    @DisplayName("Граничные суммы 0,01 и 1 000 000 000 принимаются")
    void addAcceptsBoundaries() throws ExpenseException {
        service.add(new BigDecimal("0.01"), Category.FOOD, DAY);
        service.add(new BigDecimal("1000000000"), Category.FOOD, DAY);

        assertEquals(2, service.getAll().size());
    }

    /**
     * Выбор по категории возвращает только траты этой категории.
     *
     * @throws ExpenseException если сумма неожиданно отклонена
     */
    @Test
    @DisplayName("getByCategory возвращает только траты нужной категории")
    void getByCategoryFilters() throws ExpenseException {
        service.add(new BigDecimal("100"), Category.FOOD, DAY);
        service.add(new BigDecimal("200"), Category.TRANSPORT, DAY);
        service.add(new BigDecimal("300"), Category.FOOD, DAY);

        List<Expense> food = service.getByCategory(Category.FOOD);

        assertEquals(2, food.size());
        assertEquals(0, service.getByCategory(Category.HEALTH).size());
    }

    /**
     * Изменение списка, полученного от сервиса, не влияет на хранилище.
     *
     * @throws ExpenseException если сумма неожиданно отклонена
     */
    @Test
    @DisplayName("getAll возвращает копию списка")
    void getAllReturnsCopy() throws ExpenseException {
        service.add(new BigDecimal("100"), Category.FOOD, DAY);

        List<Expense> copy = service.getAll();
        copy.clear();

        assertEquals(1, service.getAll().size());
    }
}

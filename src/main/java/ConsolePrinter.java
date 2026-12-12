import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Вывод информации пользователю в консоль.
 */
public class ConsolePrinter {

    /** Поток, в который выводится текст. */
    private final PrintStream out = System.out;

    /**
     * Создаёт объект вывода в консоль.
     */
    public ConsolePrinter() {
    }

    /**
     * Выводит строку текста.
     *
     * @param text выводимый текст
     */
    public void println(String text) {
        out.println(text);
    }

    /**
     * Выводит главное меню.
     */
    public void printMenu() {
        out.println();
        out.println("===== Учёт личных трат =====");
        out.println("1. Добавить трату");
        out.println("2. Общая статистика (по всем категориям, в %)");
        out.println("3. Статистика по выбранной категории");
        out.println("4. Показать все траты");
        out.println("5. Экспорт всех трат в Excel");
        out.println("6. Экспорт категории в Excel");
        out.println("0. Выход");
    }

    /**
     * Сообщает, что трата записана.
     *
     * @param expense записанная трата
     */
    public void printAdded(Expense expense) {
        out.printf("Записано: %s, %s, %s%n", DateFormats.DATE_FORMAT.format(expense.getDate()),
                expense.getCategory(), expense.getAmount().toPlainString());
    }

    /**
     * Выводит список трат, по одной на строку.
     *
     * @param expenses список трат; если он пуст, выводится сообщение об этом
     */
    public void printExpenseList(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            out.println("Трат нет.");
            return;
        }
        for (Expense expense : expenses) {
            out.printf("%s | %-22s | %s%n", DateFormats.DATE_FORMAT.format(expense.getDate()),
                    expense.getCategory(), expense.getAmount().toPlainString());
        }
    }

    /**
     * Выводит общую сумму и сумму с долей в процентах по каждой категории.
     *
     * @param expenses список трат
     * @param title    заголовок блока статистики
     */
    public void printStatistics(List<Expense> expenses, String title) {
        BigDecimal total = ExpenseStatistics.total(expenses);
        out.println("--- " + title + " ---");
        out.println("Всего потрачено: " + total.toPlainString());
        if (total.signum() == 0) {
            return;
        }
        Map<Category, BigDecimal> sums = ExpenseStatistics.sumByCategory(expenses);
        for (Map.Entry<Category, BigDecimal> entry : sums.entrySet()) {
            printCategoryLine(entry.getKey(), entry.getValue(), total);
        }
    }

    /**
     * Выводит сумму по одной категории, её долю от всех трат и список её трат.
     *
     * @param category   выбранная категория
     * @param inCategory траты этой категории
     * @param grandTotal сумма всех трат
     */
    public void printCategoryStatistics(Category category, List<Expense> inCategory, BigDecimal grandTotal) {
        BigDecimal sum = ExpenseStatistics.total(inCategory);
        out.println("--- " + category + " ---");
        out.println("Потрачено: " + sum.toPlainString());
        out.println("Доля от всех трат: " + ExpenseStatistics.percent(sum, grandTotal).toPlainString() + "%");
        printExpenseList(inCategory);
    }

    /**
     * Выводит одну строку статистики: категория, сумма и доля.
     *
     * @param category категория
     * @param sum      сумма по категории
     * @param total    сумма всех трат
     */
    private void printCategoryLine(Category category, BigDecimal sum, BigDecimal total) {
        out.printf("%-22s %12s  %6s%%%n", category, sum.toPlainString(),
                ExpenseStatistics.percent(sum, total).toPlainString());
    }
}

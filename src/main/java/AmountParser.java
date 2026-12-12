import java.math.BigDecimal;

/**
 * Разбор суммы из текста. Используется и консольным, и графическим интерфейсом,
 * чтобы правила ввода суммы были одинаковыми.
 */
public final class AmountParser {

    /**
     * Закрытый конструктор: создавать объекты этого класса не нужно.
     */
    private AmountParser() {
    }

    /**
     * Преобразует текст в сумму. Запятая как разделитель допускается, пробелы игнорируются.
     *
     * @param text введённый текст, например {@code 199,90} или {@code 1 000}
     * @return введённая сумма
     * @throws ExpenseException если текст не является числом
     */
    public static BigDecimal parse(String text) throws ExpenseException {
        String cleaned = text.trim().replace(',', '.').replace(" ", "");
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new ExpenseException("Некорректная сумма.", e);
        }
    }
}

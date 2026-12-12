import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты класса {@link AmountParser}: разбор суммы из текста.
 */
public class AmountParserTest {

    /**
     * Запятая воспринимается как десятичный разделитель.
     *
     * @throws ExpenseException если сумма неожиданно отклонена
     */
    @Test
    @DisplayName("Запятая воспринимается как десятичный разделитель")
    void parsesComma() throws ExpenseException {
        assertEquals(0, new BigDecimal("199.90").compareTo(AmountParser.parse("199,90")));
    }

    /**
     * Точка тоже допускается.
     *
     * @throws ExpenseException если сумма неожиданно отклонена
     */
    @Test
    @DisplayName("Точка тоже допускается")
    void parsesDot() throws ExpenseException {
        assertEquals(0, new BigDecimal("199.90").compareTo(AmountParser.parse("199.90")));
    }

    /**
     * Пробелы внутри и по краям игнорируются.
     *
     * @throws ExpenseException если сумма неожиданно отклонена
     */
    @Test
    @DisplayName("Пробелы игнорируются")
    void ignoresSpaces() throws ExpenseException {
        assertEquals(0, new BigDecimal("1000").compareTo(AmountParser.parse("  1 000 ")));
    }

    /**
     * Текст, не являющийся числом, отклоняется с понятным сообщением.
     */
    @Test
    @DisplayName("Не число отклоняется с понятным сообщением")
    void rejectsNotNumber() {
        ExpenseException e = assertThrows(ExpenseException.class, () -> AmountParser.parse("abc"));

        assertEquals("Некорректная сумма.", e.getMessage());
    }

    /**
     * Пустая строка и неверная запись числа отклоняются.
     */
    @Test
    @DisplayName("Пустая строка и неверная запись числа отклоняются")
    void rejectsEmptyAndMalformed() {
        assertThrows(ExpenseException.class, () -> AmountParser.parse(""));
        assertThrows(ExpenseException.class, () -> AmountParser.parse("12.3.4"));
    }
}

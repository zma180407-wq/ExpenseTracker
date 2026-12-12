import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты формата даты {@link DateFormats}: строгий разбор формата дд.мм.гггг.
 */
public class DateFormatsTest {

    /**
     * Корректная дата разбирается верно.
     */
    @Test
    @DisplayName("Корректная дата разбирается верно")
    void parsesValidDate() {
        LocalDate date = LocalDate.parse("01.12.2026", DateFormats.DATE_FORMAT);

        assertEquals(LocalDate.of(2026, 12, 1), date);
    }

    /**
     * Форматирование и разбор взаимно обратны.
     */
    @Test
    @DisplayName("Форматирование выдаёт дд.мм.гггг")
    void formatsDate() {
        assertEquals("03.12.2026", DateFormats.DATE_FORMAT.format(LocalDate.of(2026, 12, 3)));
    }

    /**
     * Несуществующая дата отклоняется (без строгого режима 31.02 превратилось бы в 28.02).
     */
    @Test
    @DisplayName("Несуществующая дата 31.02.2026 отклоняется")
    void rejectsNonExistingDate() {
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("31.02.2026", DateFormats.DATE_FORMAT));
    }

    /**
     * Дата в другом формате отклоняется.
     */
    @Test
    @DisplayName("Дата в формате ГГГГ-ММ-ДД отклоняется")
    void rejectsWrongFormat() {
        assertThrows(DateTimeParseException.class, () -> LocalDate.parse("2026-12-01", DateFormats.DATE_FORMAT));
    }
}

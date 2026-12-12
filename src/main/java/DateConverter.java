import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Преобразует дату в текст и обратно для поля выбора даты: показывает дату в формате дд.мм.гггг.
 */
public class DateConverter extends StringConverter<LocalDate> {

    /**
     * Создаёт преобразователь дат.
     */
    public DateConverter() {
    }

    /**
     * Превращает дату в текст для показа в поле.
     *
     * @param date дата или null
     * @return дата в формате дд.мм.гггг; пустая строка, если даты нет
     */
    @Override
    public String toString(LocalDate date) {
        if (date == null) {
            return "";
        }
        return DateFormats.DATE_FORMAT.format(date);
    }

    /**
     * Разбирает текст, введённый в поле.
     *
     * @param text введённый текст
     * @return дата; null, если поле пустое или дата записана неверно
     */
    @Override
    public LocalDate fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DateFormats.DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}

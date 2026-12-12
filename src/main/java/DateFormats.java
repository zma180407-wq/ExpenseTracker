import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Общий формат даты приложения, одинаковый для консоли, графического интерфейса и разбора ввода.
 */
public final class DateFormats {

    /** Формат даты дд.мм.гггг. Разбор строгий: несуществующие даты вроде 31.02.2026 не принимаются. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    /**
     * Закрытый конструктор: создавать объекты этого класса не нужно.
     */
    private DateFormats() {
    }
}

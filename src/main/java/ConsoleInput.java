import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Чтение и проверка данных, введённых пользователем.
 * При неверном вводе методы выбрасывают {@link ExpenseException} с понятным сообщением.
 */
public class ConsoleInput {

    /** Все категории, по порядку их номеров в меню. */
    private static final Category[] CATEGORIES = Category.values();

    /** Источник ввода с клавиатуры. */
    private final Scanner scanner = new Scanner(System.in);
    /** Поток для вывода подсказок. */
    private final PrintStream out = System.out;

    /**
     * Создаёт объект чтения данных с клавиатуры.
     */
    public ConsoleInput() {
    }

    /**
     * Выводит подсказку и читает строку.
     *
     * @param prompt текст подсказки
     * @return введённая строка без пробелов по краям
     * @throws InputClosedException если ввод закрыт и читать больше нечего
     */
    public String readLine(String prompt) {
        out.print(prompt);
        out.flush();
        if (!scanner.hasNextLine()) {
            throw new InputClosedException();
        }
        return scanner.nextLine().trim();
    }

    /**
     * Читает сумму. Запятая как разделитель допускается.
     *
     * @return введённая сумма
     * @throws ExpenseException если введено не число
     */
    public BigDecimal readAmount() throws ExpenseException {
        return AmountParser.parse(readLine("Сумма: "));
    }

    /**
     * Показывает список категорий и читает номер выбранной.
     *
     * @return выбранная категория
     * @throws ExpenseException если введён не номер или номера нет в списке
     */
    public Category readCategory() throws ExpenseException {
        printCategories();
        String text = readLine("Номер категории: ");
        int index;
        try {
            index = Integer.parseInt(text) - 1;
        } catch (NumberFormatException e) {
            throw new ExpenseException("Некорректный номер категории.", e);
        }
        if (index < 0 || index >= CATEGORIES.length) {
            throw new ExpenseException("Некорректный номер категории.");
        }
        return CATEGORIES[index];
    }

    /**
     * Читает дату в формате дд.мм.гггг. Пустой ввод означает сегодняшний день.
     *
     * @return введённая дата
     * @throws ExpenseException если дата записана неверно или такой даты не существует
     */
    public LocalDate readDate() throws ExpenseException {
        String text = readLine("Дата (дд.мм.гггг), Enter — сегодня: ");
        if (text.isEmpty()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(text, DateFormats.DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ExpenseException("Некорректная дата.", e);
        }
    }

    /**
     * Читает имя файла. Пустой ввод означает имя по умолчанию; расширение .xlsx добавляется при необходимости.
     *
     * @param defaultName имя файла по умолчанию
     * @return имя файла с расширением .xlsx
     */
    public String readFileName(String defaultName) {
        String name = readLine("Имя файла (Enter — " + defaultName + "): ");
        if (name.isEmpty()) {
            return defaultName;
        }
        return ExcelExporter.withExcelExtension(name);
    }

    /**
     * Выводит пронумерованный список категорий.
     */
    private void printCategories() {
        out.println("Категории:");
        for (int i = 0; i < CATEGORIES.length; i++) {
            out.printf("  %2d. %s%n", i + 1, CATEGORIES[i]);
        }
    }
}

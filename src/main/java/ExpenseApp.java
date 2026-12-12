import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Главный цикл приложения: читает команды меню и вызывает нужные действия.
 */
public class ExpenseApp {

    /** Логгер класса. */
    private static final Logger LOGGER = LogManager.getLogger(ExpenseApp.class);

    /** Хранилище трат. */
    private final ExpenseService service = new ExpenseService();
    /** Чтение данных от пользователя. */
    private final ConsoleInput input = new ConsoleInput();
    /** Вывод данных пользователю. */
    private final ConsolePrinter printer = new ConsolePrinter();

    /**
     * Создаёт приложение с пустым списком трат.
     */
    public ExpenseApp() {
    }

    /**
     * Запускает приложение и работает, пока пользователь не выберет выход или не закроется ввод.
     */
    public void run() {
        LOGGER.info("Приложение запущено");
        try {
            boolean running = true;
            while (running) {
                printer.printMenu();
                running = processCommand(input.readLine("Ваш выбор: "));
            }
            printer.println("До свидания!");
        } catch (InputClosedException e) {
            LOGGER.info("Ввод закрыт, работа завершается");
            printer.println("Ввод завершён. До свидания!");
        }
        LOGGER.info("Приложение завершено");
    }

    /**
     * Выполняет команду, не давая ошибке прервать работу программы.
     *
     * @param command введённая команда меню
     * @return false, если пользователь выбрал выход; иначе true
     */
    private boolean processCommand(String command) {
        try {
            return execute(command);
        } catch (ExpenseException e) {
            LOGGER.warn("Ошибка ввода: {}", e.getMessage());
            printer.println(e.getMessage());
        } catch (IOException e) {
            LOGGER.error("Ошибка записи файла", e);
            printer.println("Ошибка записи файла: " + e.getMessage());
        } catch (InputClosedException e) {
            throw e;
        } catch (RuntimeException e) {
            LOGGER.error("Непредвиденная ошибка", e);
            printer.println("Непредвиденная ошибка: " + e);
        }
        return true;
    }

    /**
     * Вызывает действие, соответствующее команде меню.
     *
     * @param command введённая команда меню
     * @return false, если выбран выход; иначе true
     * @throws ExpenseException если пользователь ввёл неверные данные
     * @throws IOException      если не удалось записать файл Excel
     */
    private boolean execute(String command) throws ExpenseException, IOException {
        switch (command) {
            case "1":
                addExpense();
                break;
            case "2":
                printer.printStatistics(service.getAll(), "Все категории");
                break;
            case "3":
                showCategoryStatistics();
                break;
            case "4":
                printer.printExpenseList(service.getAll());
                break;
            case "5":
                exportToExcel(service.getAll(), ExcelExporter.defaultFileName(null));
                break;
            case "6":
                exportCategoryToExcel();
                break;
            case "0":
                return false;
            default:
                LOGGER.warn("Неизвестная команда: {}", command);
                printer.println("Неизвестная команда.");
        }
        return true;
    }

    /**
     * Запрашивает сумму, категорию и дату и записывает трату.
     *
     * @throws ExpenseException если введены неверные данные
     */
    private void addExpense() throws ExpenseException {
        BigDecimal amount = input.readAmount();
        Category category = input.readCategory();
        printer.printAdded(service.add(amount, category, input.readDate()));
    }

    /**
     * Запрашивает категорию и выводит статистику по ней.
     *
     * @throws ExpenseException если категория выбрана неверно
     */
    private void showCategoryStatistics() throws ExpenseException {
        Category category = input.readCategory();
        BigDecimal grandTotal = ExpenseStatistics.total(service.getAll());
        printer.printCategoryStatistics(category, service.getByCategory(category), grandTotal);
    }

    /**
     * Запрашивает категорию и выгружает её траты в файл Excel.
     *
     * @throws ExpenseException если категория выбрана неверно
     * @throws IOException      если не удалось записать файл
     */
    private void exportCategoryToExcel() throws ExpenseException, IOException {
        Category category = input.readCategory();
        exportToExcel(service.getByCategory(category), ExcelExporter.defaultFileName(category));
    }

    /**
     * Выгружает траты в файл Excel. Если трат нет, выгрузка не выполняется.
     *
     * @param expenses    траты для выгрузки
     * @param defaultName имя файла по умолчанию
     * @throws IOException если не удалось записать файл
     */
    private void exportToExcel(List<Expense> expenses, String defaultName) throws IOException {
        if (expenses.isEmpty()) {
            printer.println("Нечего экспортировать — трат нет.");
            return;
        }
        String fileName = input.readFileName(defaultName);
        ExcelExporter.export(expenses, fileName);
        printer.println("Файл сохранён: " + new File(fileName).getAbsolutePath());
    }
}

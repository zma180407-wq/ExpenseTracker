import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Выгрузка трат в файл Excel (.xlsx) с помощью Apache POI.
 */
public final class ExcelExporter {

    /** Логгер класса. */
    private static final Logger LOGGER = LogManager.getLogger(ExcelExporter.class);
    /** Расширение файлов Excel. */
    private static final String EXCEL_EXTENSION = ".xlsx";
    /** Имя файла по умолчанию при выгрузке всех трат. */
    private static final String DEFAULT_FILE_NAME = "expenses" + EXCEL_EXTENSION;
    /** Подпись итоговой строки. */
    private static final String TOTAL_LABEL = "ИТОГО";
    /** Заголовки листа с тратами. */
    private static final String[] EXPENSES_HEADER = {"Дата", "Категория", "Сумма"};
    /** Заголовки листа со статистикой. */
    private static final String[] STATISTICS_HEADER = {"Категория", "Сумма", "Доля"};

    /**
     * Закрытый конструктор: создавать объекты этого класса не нужно.
     */
    private ExcelExporter() {
    }

    /**
     * Создаёт файл с двумя листами: "Траты" (список и итог) и "Статистика" (сумма и доля по категориям).
     *
     * @param expenses траты для выгрузки
     * @param filePath путь к создаваемому файлу
     * @throws IOException если файл не удалось записать
     */
    public static void export(List<Expense> expenses, String filePath) throws IOException {
        BigDecimal total = ExpenseStatistics.total(expenses);
        try (Workbook workbook = new XSSFWorkbook()) {
            ExcelStyles styles = new ExcelStyles(workbook);
            writeExpensesSheet(workbook.createSheet("Траты"), expenses, total, styles);
            writeStatisticsSheet(workbook.createSheet("Статистика"), expenses, total, styles);
            save(workbook, filePath);
        }
        LOGGER.info("Выгружено трат: {}, файл: {}", expenses.size(), filePath);
    }

    /**
     * Добавляет к имени файла расширение .xlsx, если его там ещё нет.
     *
     * @param fileName имя файла, введённое пользователем
     * @return имя файла с расширением .xlsx
     */
    public static String withExcelExtension(String fileName) {
        if (fileName.toLowerCase(Locale.ROOT).endsWith(EXCEL_EXTENSION)) {
            return fileName;
        }
        return fileName + EXCEL_EXTENSION;
    }

    /**
     * Подбирает имя файла по умолчанию: для всех трат это expenses.xlsx,
     * для категории — expenses_имя-категории.xlsx.
     *
     * @param category категория или null, если выгружаются все траты
     * @return имя файла по умолчанию
     */
    public static String defaultFileName(Category category) {
        if (category == null) {
            return DEFAULT_FILE_NAME;
        }
        return "expenses_" + category.name().toLowerCase(Locale.ROOT) + EXCEL_EXTENSION;
    }

    // ---------- Листы ----------

    /**
     * Заполняет лист со списком трат и итоговой строкой.
     *
     * @param sheet    лист Excel
     * @param expenses траты
     * @param total    общая сумма
     * @param styles   стили ячеек
     */
    private static void writeExpensesSheet(Sheet sheet, List<Expense> expenses,
                                           BigDecimal total, ExcelStyles styles) {
        writeHeader(sheet.createRow(0), EXPENSES_HEADER, styles.getHeader());
        int rowIndex = 1;
        for (Expense expense : expenses) {
            writeExpenseRow(sheet.createRow(rowIndex++), expense, styles);
        }
        writeTotalRow(sheet.createRow(rowIndex), 1, total, styles);
        autoSizeColumns(sheet, EXPENSES_HEADER.length);
    }

    /**
     * Заполняет лист статистики: сумма и доля по каждой категории, в которой есть траты.
     *
     * @param sheet    лист Excel
     * @param expenses траты
     * @param total    общая сумма
     * @param styles   стили ячеек
     */
    private static void writeStatisticsSheet(Sheet sheet, List<Expense> expenses,
                                             BigDecimal total, ExcelStyles styles) {
        writeHeader(sheet.createRow(0), STATISTICS_HEADER, styles.getHeader());
        int rowIndex = 1;
        Map<Category, BigDecimal> sums = ExpenseStatistics.sumByCategory(expenses);
        for (Map.Entry<Category, BigDecimal> entry : sums.entrySet()) {
            if (entry.getValue().signum() != 0) {
                writeStatisticsRow(sheet.createRow(rowIndex++), entry, total, styles);
            }
        }
        writeTotalRow(sheet.createRow(rowIndex), 0, total, styles);
        autoSizeColumns(sheet, STATISTICS_HEADER.length);
    }

    // ---------- Строки ----------

    /**
     * Записывает строку заголовков.
     *
     * @param row    строка листа
     * @param titles названия колонок
     * @param style  стиль заголовка
     */
    private static void writeHeader(Row row, String[] titles, CellStyle style) {
        for (int column = 0; column < titles.length; column++) {
            setText(row, column, titles[column], style);
        }
    }

    /**
     * Записывает строку с одной тратой: дата, категория, сумма.
     *
     * @param row     строка листа
     * @param expense трата
     * @param styles  стили ячеек
     */
    private static void writeExpenseRow(Row row, Expense expense, ExcelStyles styles) {
        setDate(row, 0, expense.getDate(), styles.getDate());
        setText(row, 1, expense.getCategory().getTitle(), null);
        setNumber(row, 2, expense.getAmount().doubleValue(), styles.getMoney());
    }

    /**
     * Записывает строку статистики: категория, сумма, доля.
     *
     * @param row    строка листа
     * @param entry  категория и её сумма
     * @param total  общая сумма
     * @param styles стили ячеек
     */
    private static void writeStatisticsRow(Row row, Map.Entry<Category, BigDecimal> entry,
                                           BigDecimal total, ExcelStyles styles) {
        setText(row, 0, entry.getKey().getTitle(), null);
        setNumber(row, 1, entry.getValue().doubleValue(), styles.getMoney());
        setNumber(row, 2, fraction(entry.getValue(), total), styles.getPercent());
    }

    /**
     * Записывает итоговую строку: подпись в колонке labelColumn, сумма в следующей.
     *
     * @param row         строка листа
     * @param labelColumn номер колонки для подписи
     * @param total       общая сумма
     * @param styles      стили ячеек
     */
    private static void writeTotalRow(Row row, int labelColumn, BigDecimal total, ExcelStyles styles) {
        setText(row, labelColumn, TOTAL_LABEL, styles.getBold());
        setNumber(row, labelColumn + 1, total.doubleValue(), styles.getMoneyBold());
    }

    // ---------- Ячейки ----------

    /**
     * Записывает текст в ячейку.
     *
     * @param row    строка листа
     * @param column номер колонки
     * @param text   текст
     * @param style  стиль ячейки или null
     */
    private static void setText(Row row, int column, String text, CellStyle style) {
        createCell(row, column, style).setCellValue(text);
    }

    /**
     * Записывает число в ячейку.
     *
     * @param row    строка листа
     * @param column номер колонки
     * @param value  число
     * @param style  стиль ячейки или null
     */
    private static void setNumber(Row row, int column, double value, CellStyle style) {
        createCell(row, column, style).setCellValue(value);
    }

    /**
     * Записывает дату в ячейку.
     *
     * @param row    строка листа
     * @param column номер колонки
     * @param date   дата
     * @param style  стиль ячейки или null
     */
    private static void setDate(Row row, int column, LocalDate date, CellStyle style) {
        Date value = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
        createCell(row, column, style).setCellValue(value);
    }

    /**
     * Создаёт ячейку и применяет к ней стиль, если он задан.
     *
     * @param row    строка листа
     * @param column номер колонки
     * @param style  стиль ячейки или null
     * @return созданная ячейка
     */
    private static Cell createCell(Row row, int column, CellStyle style) {
        Cell cell = row.createCell(column);
        if (style != null) {
            cell.setCellStyle(style);
        }
        return cell;
    }

    /**
     * Считает долю как дробь (0.25). Формат ячейки сам покажет её как 25,00%.
     *
     * @param part  часть суммы
     * @param total общая сумма
     * @return доля от 0 до 1; ноль, если общая сумма равна нулю
     */
    private static double fraction(BigDecimal part, BigDecimal total) {
        if (total.signum() == 0) {
            return 0;
        }
        return part.doubleValue() / total.doubleValue();
    }

    /**
     * Подгоняет ширину колонок под содержимое.
     *
     * @param sheet       лист Excel
     * @param columnCount число колонок
     */
    private static void autoSizeColumns(Sheet sheet, int columnCount) {
        for (int column = 0; column < columnCount; column++) {
            sheet.autoSizeColumn(column);
        }
    }

    /**
     * Записывает книгу в файл.
     *
     * @param workbook книга Excel
     * @param filePath путь к файлу
     * @throws IOException если файл не удалось записать
     */
    private static void save(Workbook workbook, String filePath) throws IOException {
        try (OutputStream out = new FileOutputStream(filePath)) {
            workbook.write(out);
        }
    }
}

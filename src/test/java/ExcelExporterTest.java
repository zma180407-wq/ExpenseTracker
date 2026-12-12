import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты класса {@link ExcelExporter}: имена файлов и содержимое выгруженной книги Excel.
 */
public class ExcelExporterTest {

    /**
     * Расширение .xlsx добавляется, если его нет, и не дублируется, если оно есть.
     */
    @Test
    @DisplayName("Расширение .xlsx добавляется только при необходимости")
    void addsExtensionOnlyWhenNeeded() {
        assertEquals("report.xlsx", ExcelExporter.withExcelExtension("report"));
        assertEquals("report.xlsx", ExcelExporter.withExcelExtension("report.xlsx"));
        assertEquals("REPORT.XLSX", ExcelExporter.withExcelExtension("REPORT.XLSX"));
    }

    /**
     * Имя файла по умолчанию зависит от категории.
     */
    @Test
    @DisplayName("Имя файла по умолчанию: для всех трат и для категории")
    void defaultFileNames() {
        assertEquals("expenses.xlsx", ExcelExporter.defaultFileName(null));
        assertEquals("expenses_food.xlsx", ExcelExporter.defaultFileName(Category.FOOD));
    }

    /**
     * Выгрузка создаёт файл с двумя листами, правильными заголовками, тратами и итогами.
     *
     * @param dir временный каталог, который JUnit создаёт и удаляет сам
     * @throws IOException если файл не удалось записать или прочитать
     */
    @Test
    @DisplayName("Выгрузка создаёт книгу с листами «Траты» и «Статистика»")
    void exportWritesBothSheets(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("test.xlsx");
        ExcelExporter.export(sample(), file.toString());

        assertTrue(Files.exists(file));
        try (Workbook workbook = new XSSFWorkbook(new FileInputStream(file.toFile()))) {
            assertEquals(2, workbook.getNumberOfSheets());
            checkExpensesSheet(workbook.getSheet("Траты"));
            checkStatisticsSheet(workbook.getSheet("Статистика"));
        }
    }

    /**
     * Создаёт тестовый набор: 500 на продукты и 300 на транспорт.
     *
     * @return список из двух трат общей суммой 800
     */
    private static List<Expense> sample() {
        List<Expense> list = new ArrayList<>();
        list.add(new Expense(LocalDate.of(2026, 12, 1), Category.FOOD, new BigDecimal("500")));
        list.add(new Expense(LocalDate.of(2026, 12, 2), Category.TRANSPORT, new BigDecimal("300")));
        return list;
    }

    /**
     * Проверяет лист «Траты»: заголовок, первая трата и итоговая строка.
     *
     * @param sheet лист для проверки
     */
    private static void checkExpensesSheet(Sheet sheet) {
        assertNotNull(sheet);
        assertEquals("Дата", sheet.getRow(0).getCell(0).getStringCellValue());
        assertEquals("Продукты", sheet.getRow(1).getCell(1).getStringCellValue());
        assertEquals(500.0, sheet.getRow(1).getCell(2).getNumericCellValue(), 0.001);
        assertEquals("ИТОГО", sheet.getRow(3).getCell(1).getStringCellValue());
        assertEquals(800.0, sheet.getRow(3).getCell(2).getNumericCellValue(), 0.001);
    }

    /**
     * Проверяет лист «Статистика»: первая категория, её сумма и доля, итоговая строка.
     *
     * @param sheet лист для проверки
     */
    private static void checkStatisticsSheet(Sheet sheet) {
        assertNotNull(sheet);
        assertEquals("Продукты", sheet.getRow(1).getCell(0).getStringCellValue());
        assertEquals(500.0, sheet.getRow(1).getCell(1).getNumericCellValue(), 0.001);
        assertEquals(0.625, sheet.getRow(1).getCell(2).getNumericCellValue(), 0.0001);
        assertEquals("ИТОГО", sheet.getRow(3).getCell(0).getStringCellValue());
        assertEquals(800.0, sheet.getRow(3).getCell(1).getNumericCellValue(), 0.001);
    }
}

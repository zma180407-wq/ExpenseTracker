import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * Стили ячеек Excel. Создаются один раз на книгу и переиспользуются во всех ячейках.
 */
public class ExcelStyles {

    /** Стиль заголовка таблицы. */
    private final CellStyle header;
    /** Стиль даты. */
    private final CellStyle date;
    /** Стиль денежной суммы. */
    private final CellStyle money;
    /** Стиль денежной суммы жирным шрифтом. */
    private final CellStyle moneyBold;
    /** Стиль процента. */
    private final CellStyle percent;
    /** Стиль обычного текста жирным шрифтом. */
    private final CellStyle bold;

    /**
     * Создаёт все стили в указанной книге.
     *
     * @param workbook книга Excel, в которой создаются стили
     */
    public ExcelStyles(Workbook workbook) {
        header = createHeaderStyle(workbook);
        date = createStyle(workbook, "dd.mm.yyyy", false);
        money = createStyle(workbook, "#,##0.00", false);
        moneyBold = createStyle(workbook, "#,##0.00", true);
        percent = createStyle(workbook, "0.00%", false);
        bold = createStyle(workbook, null, true);
    }

    /**
     * Возвращает стиль заголовка.
     *
     * @return стиль заголовка таблицы
     */
    public CellStyle getHeader() {
        return header;
    }

    /**
     * Возвращает стиль даты.
     *
     * @return стиль ячейки с датой
     */
    public CellStyle getDate() {
        return date;
    }

    /**
     * Возвращает стиль денежной суммы.
     *
     * @return стиль ячейки с суммой
     */
    public CellStyle getMoney() {
        return money;
    }

    /**
     * Возвращает стиль денежной суммы жирным шрифтом.
     *
     * @return стиль ячейки с итоговой суммой
     */
    public CellStyle getMoneyBold() {
        return moneyBold;
    }

    /**
     * Возвращает стиль процента.
     *
     * @return стиль ячейки с долей
     */
    public CellStyle getPercent() {
        return percent;
    }

    /**
     * Возвращает стиль жирного текста.
     *
     * @return стиль ячейки с жирным текстом
     */
    public CellStyle getBold() {
        return bold;
    }

    /**
     * Создаёт стиль заголовка: жирный шрифт, серая заливка, выравнивание по центру.
     *
     * @param workbook книга Excel
     * @return стиль заголовка
     */
    private static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = createStyle(workbook, null, true);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    /**
     * Создаёт стиль с заданным числовым форматом и, при необходимости, жирным шрифтом.
     *
     * @param workbook книга Excel
     * @param format   числовой формат ячейки или null, если формат не нужен
     * @param bold     нужен ли жирный шрифт
     * @return созданный стиль
     */
    private static CellStyle createStyle(Workbook workbook, String format, boolean bold) {
        CellStyle style = workbook.createCellStyle();
        if (format != null) {
            style.setDataFormat(workbook.createDataFormat().getFormat(format));
        }
        if (bold) {
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
        }
        return style;
    }
}

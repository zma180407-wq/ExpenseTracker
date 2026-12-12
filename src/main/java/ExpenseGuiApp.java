import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

/**
 * Графический интерфейс приложения на JavaFX. Использует те же классы логики, что и консольная версия:
 * {@link ExpenseService}, {@link ExpenseStatistics} и {@link ExcelExporter}.
 */
public class ExpenseGuiApp extends Application {

    /** Логгер класса. */
    private static final Logger LOGGER = LogManager.getLogger(ExpenseGuiApp.class);
    /** Подпись пункта фильтра, который показывает все категории. */
    private static final String ALL_CATEGORIES = "Все категории";

    /** Хранилище трат. */
    private final ExpenseService service = new ExpenseService();
    /** Поле ввода суммы. */
    private final TextField amountField = new TextField();
    /** Выбор категории новой траты. */
    private final ComboBox<Category> categoryBox = new ComboBox<>();
    /** Выбор даты новой траты. */
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    /** Фильтр: все категории или одна. Влияет на таблицы и на выгрузку в Excel. */
    private final ComboBox<String> filterBox = new ComboBox<>();
    /** Таблица трат. */
    private final TableView<Expense> expenseTable = new TableView<>();
    /** Таблица статистики по категориям. */
    private final TableView<CategoryStat> statTable = new TableView<>();
    /** Подпись с общей суммой или итогом по категории. */
    private final Label totalLabel = new Label();
    /** Строка состояния внизу окна. */
    private final Label statusLabel = new Label();

    /**
     * Создаёт приложение с пустым списком трат. Вызывается самой библиотекой JavaFX при запуске.
     */
    public ExpenseGuiApp() {
    }

    /**
     * Собирает окно и показывает его.
     *
     * @param stage главное окно приложения
     */
    @Override
    public void start(Stage stage) {
        LOGGER.info("Графический интерфейс запущен");
        BorderPane root = new BorderPane();
        root.setTop(createTopPanel());
        root.setCenter(createTabs());
        root.setBottom(createStatusBar());
        refresh();
        stage.setTitle("Учёт личных трат");
        stage.setScene(new Scene(root, 800, 560));
        stage.show();
    }

    /**
     * Вызывается при закрытии приложения.
     */
    @Override
    public void stop() {
        LOGGER.info("Графический интерфейс закрыт");
    }

    // ---------- Построение окна ----------

    /**
     * Создаёт верхнюю панель: форма добавления траты и строка фильтра.
     *
     * @return верхняя панель
     */
    private VBox createTopPanel() {
        return new VBox(createForm(), createFilterBar());
    }

    /**
     * Создаёт форму добавления траты: сумма, категория, дата и кнопка.
     *
     * @return панель с формой
     */
    private HBox createForm() {
        amountField.setPromptText("Например, 199,90");
        categoryBox.setItems(FXCollections.observableArrayList(Category.values()));
        categoryBox.setPromptText("Выберите");
        datePicker.setConverter(new DateConverter());
        Button addButton = new Button("Добавить трату");
        addButton.setOnAction(event -> onAdd());
        return toolbar(new Label("Сумма:"), amountField, new Label("Категория:"), categoryBox,
                new Label("Дата:"), datePicker, addButton);
    }

    /**
     * Создаёт строку фильтра с кнопкой выгрузки в Excel.
     *
     * @return панель с фильтром
     */
    private HBox createFilterBar() {
        filterBox.getItems().add(ALL_CATEGORIES);
        for (Category category : Category.values()) {
            filterBox.getItems().add(category.getTitle());
        }
        filterBox.getSelectionModel().selectFirst();
        filterBox.setOnAction(event -> refresh());
        Button exportButton = new Button("Экспорт в Excel");
        exportButton.setOnAction(event -> onExport());
        return toolbar(new Label("Показать:"), filterBox, exportButton);
    }

    /**
     * Создаёт горизонтальную панель с отступами и выравниванием.
     *
     * @param nodes элементы панели
     * @return готовая панель
     */
    private static HBox toolbar(Node... nodes) {
        HBox box = new HBox(10, nodes);
        box.setPadding(new Insets(10));
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /**
     * Создаёт вкладки «Траты» и «Статистика».
     *
     * @return панель вкладок
     */
    private TabPane createTabs() {
        TabPane tabs = new TabPane(createExpensesTab(), createStatisticsTab());
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabs;
    }

    /**
     * Создаёт вкладку со списком трат.
     *
     * @return вкладка «Траты»
     */
    private Tab createExpensesTab() {
        TableColumn<Expense, String> dateColumn =
                textColumn("Дата", expense -> DateFormats.DATE_FORMAT.format(expense.getDate()));
        TableColumn<Expense, String> categoryColumn =
                textColumn("Категория", expense -> expense.getCategory().getTitle());
        TableColumn<Expense, String> amountColumn =
                textColumn("Сумма", expense -> expense.getAmount().toPlainString());
        expenseTable.getColumns().add(dateColumn);
        expenseTable.getColumns().add(categoryColumn);
        expenseTable.getColumns().add(amountColumn);
        expenseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return new Tab("Траты", expenseTable);
    }

    /**
     * Создаёт вкладку со статистикой по категориям.
     *
     * @return вкладка «Статистика»
     */
    private Tab createStatisticsTab() {
        TableColumn<CategoryStat, String> categoryColumn =
                textColumn("Категория", stat -> stat.getCategory().getTitle());
        TableColumn<CategoryStat, String> sumColumn =
                textColumn("Сумма", stat -> stat.getSum().toPlainString());
        TableColumn<CategoryStat, String> percentColumn =
                textColumn("Доля, %", stat -> stat.getPercent().toPlainString());
        statTable.getColumns().add(categoryColumn);
        statTable.getColumns().add(sumColumn);
        statTable.getColumns().add(percentColumn);
        statTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        totalLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        VBox box = new VBox(10, totalLabel, statTable);
        box.setPadding(new Insets(10));
        VBox.setVgrow(statTable, Priority.ALWAYS);
        return new Tab("Статистика", box);
    }

    /**
     * Создаёт строку состояния внизу окна.
     *
     * @return панель со строкой состояния
     */
    private HBox createStatusBar() {
        HBox bar = new HBox(statusLabel);
        bar.setPadding(new Insets(8, 10, 8, 10));
        return bar;
    }

    /**
     * Создаёт текстовую колонку таблицы. Одинаково используется для всех таблиц окна.
     *
     * @param title     заголовок колонки
     * @param extractor правило получения текста из строки таблицы
     * @param <R>       тип строки таблицы
     * @return колонка таблицы
     */
    private static <R> TableColumn<R, String> textColumn(String title, Function<R, String> extractor) {
        TableColumn<R, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(extractor.apply(cell.getValue())));
        return column;
    }

    // ---------- Данные на экране ----------

    /**
     * Возвращает категорию, выбранную в фильтре.
     *
     * @return категория или null, если выбран пункт «Все категории»
     */
    private Category selectedCategory() {
        int index = filterBox.getSelectionModel().getSelectedIndex();
        if (index <= 0) {
            return null;
        }
        return Category.values()[index - 1];
    }

    /**
     * Возвращает траты, которые нужно показать по текущему фильтру.
     *
     * @param category выбранная категория или null
     * @return траты выбранной категории или все траты
     */
    private List<Expense> visibleExpenses(Category category) {
        if (category == null) {
            return service.getAll();
        }
        return service.getByCategory(category);
    }

    /**
     * Обновляет обе таблицы и подпись с итогом по текущему фильтру.
     */
    private void refresh() {
        Category selected = selectedCategory();
        expenseTable.setItems(FXCollections.observableArrayList(visibleExpenses(selected)));
        List<CategoryStat> stats = ExpenseStatistics.categoryStats(service.getAll());
        if (selected == null) {
            totalLabel.setText("Всего потрачено: " + ExpenseStatistics.total(service.getAll()).toPlainString());
            statTable.setItems(FXCollections.observableArrayList(stats));
            return;
        }
        CategoryStat stat = stats.get(selected.ordinal());
        totalLabel.setText("Категория «" + selected + "»: потрачено " + stat.getSum().toPlainString()
                + ", доля от всех трат " + stat.getPercent().toPlainString() + "%");
        statTable.setItems(FXCollections.observableArrayList(stat));
    }

    /**
     * Показывает сообщение в строке состояния.
     *
     * @param text  текст сообщения
     * @param error true для ошибки (красный цвет), false для обычного сообщения (зелёный)
     */
    private void showStatus(String text, boolean error) {
        statusLabel.setText(text);
        statusLabel.setStyle(error ? "-fx-text-fill: #b00020;" : "-fx-text-fill: #1b5e20;");
    }

    // ---------- Действия пользователя ----------

    /**
     * Обработчик кнопки «Добавить трату»: выполняет добавление и показывает ошибку, если она возникла.
     */
    private void onAdd() {
        try {
            addExpense();
        } catch (ExpenseException e) {
            LOGGER.warn("Ошибка ввода: {}", e.getMessage());
            showStatus(e.getMessage(), true);
        } catch (RuntimeException e) {
            showUnexpected(e);
        }
    }

    /**
     * Читает данные формы, записывает трату и обновляет экран.
     *
     * @throws ExpenseException если введены неверные данные
     */
    private void addExpense() throws ExpenseException {
        BigDecimal amount = AmountParser.parse(amountField.getText());
        Category category = requireCategory();
        LocalDate date = requireDate();
        Expense expense = service.add(amount, category, date);
        amountField.clear();
        refresh();
        showStatus("Записано: " + DateFormats.DATE_FORMAT.format(expense.getDate()) + ", "
                + expense.getCategory() + ", " + expense.getAmount().toPlainString(), false);
    }

    /**
     * Возвращает категорию, выбранную в форме.
     *
     * @return выбранная категория
     * @throws ExpenseException если категория не выбрана
     */
    private Category requireCategory() throws ExpenseException {
        Category category = categoryBox.getValue();
        if (category == null) {
            throw new ExpenseException("Выберите категорию.");
        }
        return category;
    }

    /**
     * Возвращает дату, выбранную в форме.
     *
     * @return выбранная дата
     * @throws ExpenseException если дата не указана или записана неверно
     */
    private LocalDate requireDate() throws ExpenseException {
        LocalDate date = datePicker.getValue();
        if (date == null) {
            throw new ExpenseException("Укажите дату в формате дд.мм.гггг.");
        }
        return date;
    }

    /**
     * Обработчик кнопки «Экспорт в Excel»: показывает ошибку, если выгрузка не удалась.
     */
    private void onExport() {
        try {
            exportToExcel();
        } catch (IOException e) {
            LOGGER.error("Ошибка записи файла", e);
            showStatus("Ошибка записи файла: " + e.getMessage(), true);
        } catch (RuntimeException e) {
            showUnexpected(e);
        }
    }

    /**
     * Выгружает траты, показанные по текущему фильтру, в файл Excel, выбранный в окне сохранения.
     *
     * @throws IOException если файл не удалось записать
     */
    private void exportToExcel() throws IOException {
        Category selected = selectedCategory();
        List<Expense> expenses = visibleExpenses(selected);
        if (expenses.isEmpty()) {
            showStatus("Нечего экспортировать — трат нет.", true);
            return;
        }
        File file = chooseFile(ExcelExporter.defaultFileName(selected));
        if (file == null) {
            return;
        }
        String path = ExcelExporter.withExcelExtension(file.getPath());
        ExcelExporter.export(expenses, path);
        showStatus("Файл сохранён: " + new File(path).getAbsolutePath(), false);
    }

    /**
     * Показывает окно сохранения файла.
     *
     * @param defaultName имя файла по умолчанию
     * @return выбранный файл или null, если пользователь отменил выбор
     */
    private File chooseFile(String defaultName) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить файл Excel");
        chooser.setInitialFileName(defaultName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Файлы Excel (*.xlsx)", "*.xlsx"));
        return chooser.showSaveDialog(amountField.getScene().getWindow());
    }

    /**
     * Записывает непредвиденную ошибку в журнал и показывает её в строке состояния.
     *
     * @param e непредвиденная ошибка
     */
    private void showUnexpected(RuntimeException e) {
        LOGGER.error("Непредвиденная ошибка", e);
        showStatus("Непредвиденная ошибка: " + e, true);
    }
}

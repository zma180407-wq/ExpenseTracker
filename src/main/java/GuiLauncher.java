import javafx.application.Application;

/**
 * Запуск графического интерфейса. Этот класс не наследуется от {@link Application}:
 * из-за этого JavaFX можно запускать из единого jar-файла, где библиотеки лежат внутри архива.
 */
public final class GuiLauncher {

    /**
     * Закрытый конструктор: создавать объекты этого класса не нужно.
     */
    private GuiLauncher() {
    }

    /**
     * Открывает окно приложения и возвращает управление, когда окно закрыто.
     *
     * @param args аргументы командной строки
     */
    public static void start(String[] args) {
        Application.launch(ExpenseGuiApp.class, args);
    }
}

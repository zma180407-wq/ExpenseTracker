/**
 * Точка входа приложения учёта личных трат.
 * Без аргументов запускается консольная версия, с аргументом {@code --gui} — графическое окно.
 */
public class Main {

    /** Аргумент командной строки, включающий графический интерфейс. */
    private static final String GUI_FLAG = "--gui";

    /**
     * Закрытый конструктор: создавать объекты этого класса не нужно.
     */
    private Main() {
    }

    /**
     * Запускает приложение в консольном или графическом режиме.
     *
     * @param args аргументы командной строки; {@code --gui} включает графический интерфейс
     */
    public static void main(String[] args) {
        if (hasFlag(args, GUI_FLAG)) {
            GuiLauncher.start(args);
        } else {
            new ExpenseApp().run();
        }
    }

    /**
     * Проверяет, есть ли среди аргументов указанный флаг.
     *
     * @param args аргументы командной строки
     * @param flag искомый флаг
     * @return true, если флаг найден
     */
    private static boolean hasFlag(String[] args, String flag) {
        for (String arg : args) {
            if (arg.equals(flag)) {
                return true;
            }
        }
        return false;
    }
}

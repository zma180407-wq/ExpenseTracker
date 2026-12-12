/**
 * Ввод закрыт (например, нажато Ctrl+D или Ctrl+Z): читать больше нечего.
 */
public class InputClosedException extends RuntimeException {

    /** Версия сериализации класса. */
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с готовым сообщением.
     */
    public InputClosedException() {
        super("Ввод закрыт");
    }
}

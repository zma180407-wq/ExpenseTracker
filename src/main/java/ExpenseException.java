/**
 * Ошибка, текст которой можно показать пользователю: неверный ввод или недопустимая сумма.
 */
public class ExpenseException extends Exception {

    /** Версия сериализации класса. */
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message понятное пользователю описание ошибки
     */
    public ExpenseException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с сообщением и исходной причиной.
     *
     * @param message понятное пользователю описание ошибки
     * @param cause   исходная ошибка, из-за которой возникло это исключение
     */
    public ExpenseException(String message, Throwable cause) {
        super(message, cause);
    }
}

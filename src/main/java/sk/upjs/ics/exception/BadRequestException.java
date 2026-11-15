package sk.upjs.ics.exception;

/** Invalid input or a violated DB constraint. messageKey (optional) is an i18n key the UI can show. */
public class BadRequestException extends RuntimeException {

    private final String messageKey;

    public BadRequestException(String message) {
        this(message, null);
    }

    public BadRequestException(String message, String messageKey) {
        super(message);
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return messageKey;
    }
}

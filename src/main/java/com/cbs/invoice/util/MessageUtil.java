package com.cbs.invoice.util;

import com.cbs.invoice.exception.ErrorCode;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Utility component for retrieving internationalized messages.
 * Provides methods to get localized messages for error codes and message keys.
 */
@Component
public class MessageUtil {

    private final MessageSource messageSource;

    public MessageUtil(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    /**
     * Gets a localized message for the given error code using the current locale.
     * 
     * @param errorCode the error code
     * @param args optional arguments for message placeholders
     * @return the localized message
     */
    public String getMessage(ErrorCode errorCode, Object... args) {
        return getMessage(errorCode, LocaleContextHolder.getLocale(), args);
    }

    /**
     * Gets a localized message for the given error code and locale.
     * 
     * @param errorCode the error code
     * @param locale the locale
     * @param args optional arguments for message placeholders
     * @return the localized message
     */
    public String getMessage(ErrorCode errorCode, Locale locale, Object... args) {
        return messageSource.getMessage(
                errorCode.getMessageKey(),
                args,
                errorCode.getDefaultMessage(),
                locale
        );
    }

    /**
     * Gets a localized message for the given error code and locale string.
     * 
     * @param errorCode the error code
     * @param localeStr the locale string ("en" or "fr")
     * @param args optional arguments for message placeholders
     * @return the localized message
     */
    public String getMessage(ErrorCode errorCode, String localeStr, Object... args) {
        Locale locale = "fr".equalsIgnoreCase(localeStr) ? Locale.FRENCH : Locale.ENGLISH;
        return getMessage(errorCode, locale, args);
    }

    /**
     * Gets a localized message for the given message key using the current locale.
     * 
     * @param messageKey the message key
     * @param args optional arguments for message placeholders
     * @return the localized message
     */
    public String getMessage(String messageKey, Object... args) {
        return messageSource.getMessage(
                messageKey,
                args,
                messageKey,
                LocaleContextHolder.getLocale()
        );
    }

    /**
     * Gets a localized message for the given message key and locale.
     * 
     * @param messageKey the message key
     * @param locale the locale
     * @param args optional arguments for message placeholders
     * @return the localized message
     */
    public String getMessage(String messageKey, Locale locale, Object... args) {
        return messageSource.getMessage(
                messageKey,
                args,
                messageKey,
                locale
        );
    }
}

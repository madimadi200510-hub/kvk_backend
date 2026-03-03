package com.kvk.backend.util;

import com.kvk.backend.exception.InputException;
import com.kvk.backend.exception.MessageNotFoundException;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public class MessagesResource extends AbstractMessageResource {
    private static MessagesResource INSTANCE;

    public synchronized static MessagesResource getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new MessagesResource();
        }
        return INSTANCE;
    }

    public static String findByException(InputException e) throws MessageNotFoundException {
        return findByKeyAndArgs(e.getMessageKey(), e.getParams());
    }

    public static String message(InputException e) throws MessageNotFoundException {
        return message(e.getMessageKey(), e.getParams());
    }

    public static String message(String key, String... args) throws MessageNotFoundException {
        Locale locale = LocaleContextHolder.getLocale();
        return MessagesResource.getInstance().message(locale, key, args);
    }

    public static String findByKeyAndArgs(String key, String... args) throws MessageNotFoundException {
        Locale locale = LocaleContextHolder.getLocale();
        return MessagesResource.getInstance().message(locale, key, args);
    }

    @Override
    public ResourceBundle getMessagesBundle(Locale locale) throws MissingResourceException {
        return ResourceBundle.getBundle(BUNDLE_BASE_NAME, locale);
    }
}

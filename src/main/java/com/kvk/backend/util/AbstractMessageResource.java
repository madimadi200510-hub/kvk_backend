package com.kvk.backend.util;

import com.kvk.backend.exception.MessageNotFoundException;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public abstract class AbstractMessageResource {

    public static final String BUNDLE_BASE_NAME = "message";

    public String message(String acceptLanguageHeader, String messageKey, String... args)
            throws MessageNotFoundException {
        acceptLanguageHeader = acceptLanguageHeader == null ? Language.RU.name() : acceptLanguageHeader;
        Locale locale = Locale.forLanguageTag(acceptLanguageHeader);
        return message(locale, messageKey, args);
    }

    public String message(Language language, String messageKey, String... args) throws MessageNotFoundException {
        Locale locale = Locale.forLanguageTag(language.name());
        return message(locale, messageKey, args);
    }

    public String message(Locale locale, String messageKey, String... args) throws MessageNotFoundException {
        if (messageKey == null) {
            return null;
        }

        ResourceBundle messageSource;
        try {
            messageSource = getMessagesBundle(locale);
        } catch (MissingResourceException e) {
            Locale ruLocale = Locale.forLanguageTag("ru");
            messageSource = getMessagesBundle(ruLocale);
        }

        if (!messageSource.containsKey(messageKey)) {
            throw new MessageNotFoundException();
        }

        return MessageFormat.format(messageSource.getString(messageKey), (Object[]) args);
    }

    public abstract ResourceBundle getMessagesBundle(Locale locale) throws MissingResourceException;
}

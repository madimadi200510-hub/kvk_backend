package com.kvk.backend.exception;

import lombok.Getter;

/**
 * Кастомное исключение для бизнес-логики с ключом сообщения.
 */
@Getter
public class InputException extends Exception {

    private final String messageKey;
    private final String[] params;

    public InputException(String messageKey, String... params) {
        super(messageKey);
        this.messageKey = messageKey;
        this.params = params;
    }
}

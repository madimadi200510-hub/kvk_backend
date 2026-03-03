package com.kvk.backend.util;

import java.util.ArrayList;
import java.util.List;

public enum Language {
    KK(true),
    RU(true),
    EN(false);

    final boolean isAvailable;

    Language(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    public static List<Language> getAvailable() {
        List<Language> availableLanguages = new ArrayList<>();
        for (Language language : values()) {
            if (language.isAvailable) {
                availableLanguages.add(language);
            }
        }
        return availableLanguages;
    }
}

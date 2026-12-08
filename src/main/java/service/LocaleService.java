package service;

import java.util.Locale;
import java.util.ResourceBundle;

public final class LocaleService {

    private static Locale activeLocale;
    private static ResourceBundle activeLabels;
    private static final String DEFAULT_LANGUAGE = "English";
    private static final Locale DEFAULT_LOCALE = Locale.ENGLISH;

    static {
        setLocale(DEFAULT_LANGUAGE);
    }

    private LocaleService() {
        throw new UnsupportedOperationException("Utility class "
                + "cannot be instantiated");
    }

    public enum Language {
        ENGLISH("English", Locale.ENGLISH),
        RUSSIAN("Русский", new Locale("ru", "RU"));

        private final String languageName;
        private final Locale locale;

        Language(final String setLanguageName, final Locale setLocale) {
            this.languageName = setLanguageName;
            this.locale = setLocale;
        }

        public Locale getLocale() {
            return locale;
        }

        public String getLanguageName() {
            return languageName;
        }
    }

    public static Locale getActiveLocale() {
        return activeLocale;
    }

    public static void setLocale(final String language) {
        activeLocale = getLocale(language);
        activeLabels = ResourceBundle.getBundle("labels", activeLocale);
    }

    public static String getString(final String key) {
        return activeLabels.getString(key);
    }

    public static Locale getLocale(final String languageName) {
        for (Language lang : Language.values()) {
            if (lang.getLanguageName().equals(languageName)) {
                return lang.getLocale();
            }
        }
        throw new IllegalArgumentException(
                "No Locale loaded for "
                + languageName
                + ". Please ensure the required bundle is loaded"
                + " and that the Language enum is up to date."
        );
    }

    public static String getLanguage() {
        for (Language lang : Language.values()) {
            if (lang.getLocale().equals(activeLocale)) {
                return lang.getLanguageName();
            }
        }
        throw new IllegalStateException(
                "Locale state error. Active Locale unable"
                + " to map to a known language."
        );
    }

}


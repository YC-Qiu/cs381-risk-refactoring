package service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Field;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocaleServiceTest {

    @Test
    void TC1_defaultStateLocaleGet() {
        assertTrue(Locale.ENGLISH.equals(LocaleService.getActiveLocale())
                || new Locale("ru", "RU")
                        .equals(LocaleService.getActiveLocale()));
    }

    @Test
    void TC2_LocaleSetToEnglishLocaleGet() {
        LocaleService.setLocale("English");
        assertEquals(Locale.ENGLISH, LocaleService.getActiveLocale());
    }

    @Test
    void T3_LocaleSetToRussianLocaleGet() {
        LocaleService.setLocale("Русский");
        assertEquals(new Locale("ru", "RU"), LocaleService.getActiveLocale());
    }

    @Test
    void T4_LocaleSetToRussianThenEnglishLocaleGet() {
        LocaleService.setLocale("Русский");
        assertEquals(new Locale("ru", "RU"),
                LocaleService.getActiveLocale());
        LocaleService.setLocale("English");
        assertEquals(Locale.ENGLISH, LocaleService.getActiveLocale());
    }

    @Test
    void T5_GetEnglishStringFromKey() {
        LocaleService.setLocale("English");
        assertEquals("Back to Menu",
                LocaleService.getString("GameMainUI.BacktoMenu"));
    }

    @Test
    void T6_GetRussianStringFromKey() {
        LocaleService.setLocale("Русский");
        assertEquals("Вернуться в меню",
                LocaleService.getString("GameMainUI.BacktoMenu"));
    }


    @Test
    void T7_GetCurrentLangaugeName() {
        LocaleService.setLocale("Русский");
        assertEquals("Русский",
                LocaleService.getLanguage());
    }

    @Test
    void T8_SetInvalidLanguage() {
        assertThrows(IllegalArgumentException.class,
                () -> LocaleService.setLocale("French"));

    }

    @Test
    void T9_PrivateConstructorThrowsUnsupportedOperationException()
            throws NoSuchMethodException {
        Constructor<LocaleService> constructor =
                LocaleService.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        InvocationTargetException exception = assertThrows(
                InvocationTargetException.class,
                constructor::newInstance
        );

        assertTrue(exception.getCause()
                instanceof UnsupportedOperationException);
    }

    @Test
    void T10_GetLanguageThrowsWhenLocaleIsUnknown()
            throws NoSuchFieldException, IllegalAccessException {
        String previousLanguage = LocaleService.getLanguage();
        Field activeLocaleField = LocaleService.class
                .getDeclaredField("activeLocale");
        activeLocaleField.setAccessible(true);

        try {
            activeLocaleField.set(null, new Locale("fr", "FR"));

            assertThrows(IllegalStateException.class,
                    LocaleService::getLanguage);
        } finally {
            LocaleService.setLocale(previousLanguage);
        }
    }
}


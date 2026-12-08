# Locale BVA

### Method under test: constructors, setters and getters

|                               | State of the System                                                                     | Expected output                                                                  | Implemented?              |
|-------------------------------|-----------------------------------------------------------------------------------------|----------------------------------------------------------------------------------|---------------------------|
| TC1_defaultStateLocaleGet     | No locale has been manually set. Default state, Locale may be either English or Russian | English or Russian is the default Locale                                         | :white_check_mark: |
| TC2_LocaleSetToEnglishLocaleGet | The locale is manually set to English.                                                | English is the returned Locale                                                   | :white_check_mark: |
| T3_LocaleSetToRussianLocaleGet | The locale is manually set to Russian.                                                  | Russian is the returned Locale                                                   | :white_check_mark: |
| T4_LocaleSetToRussianThenEnglishLocaleGet | The locale is manually set to Russian then manually set to English.          | Russian is the returned Locale, then English is the returned Locale.             | :white_check_mark: |
| T5_GetEnglishStringFromKey    | English set as Locale.                                                                  | The expected string to match the key is expected in English.                     | :white_check_mark: |
| T6_GetRussianStringFromKey    | Russian set as Locale.                                                                  | The expected string to match the key is expected in Russian.                     | :white_check_mark: |
| T7_GetCurrentLangaugeName     | Russian set as Locale.                                                                  | The expected string should indicate Russian in use.                              | :white_check_mark: |
| T8_SetInvalidLanguage         | Attempt to set a non-loaded Locale as the language.                                     | The system should throw an error. It is not possible to use a non-loaded Locale. | :white_check_mark: |
| T9_PrivateConstructorThrowsUnsupportedOperationException | The utility class constructor is accessed reflectively. | The constructor should throw `UnsupportedOperationException`.                    | :white_check_mark: |
| T10_GetLanguageThrowsWhenLocaleIsUnknown | The active locale is forced to a value not mapped by the enum.                  | The system should throw `IllegalStateException`.                                 | :white_check_mark: |



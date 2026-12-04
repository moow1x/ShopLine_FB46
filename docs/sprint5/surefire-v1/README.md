# ShopLine - Sprint 5, task 2.1: Surefire v1

Збережений звіт для модулю `shopline-module` версії `1.0.0`, без змін до Java-коду.

Джерело: `sprint4.zip`, `docs/audit-evidence/audit-results.tar.gz`, папка `audit-results/unit-reports/`. Прогін виконаний аудитором спринту 4, а не повторно під час створення цієї копії.

Середовище і коміт збережені в `environment.txt`, `commit.txt`. За `audit-sprint4.md` аудит проведено 04.12.2026.

Команда відтворення з `reproduction-protocol.md`: `mvn clean test` з кореня Maven-проєкту. UI-тести виключаються тегом `ui` за замовчуванням.

| Клас | Tests run | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| `CartTest` | 26 | 20 | 6 | 0 | 0 |
| `DiscountCalculatorTest` | 15 | 13 | 2 | 0 | 0 |
| `PromoCodeValidatorTest` | 21 | 19 | 2 | 0 | 0 |
| `PromoCodeApplyTest` | 9 | 4 | 5 | 0 | 0 |
| **Усього** | **71** | **56** | **15** | **0** | **0** |

Підсумок: `BUILD FAILURE` через невдалі перевірки логіки v1. Це не помилка збереження звіту.

Важливо: `Tests run` - кількість запусків (включаючи параметризовані набори); за методичкою кількість окремих тест-методів рахується інакше (21 JUnit-метод).

Ці результати є базовою точкою «до» для порівняння з майбутнім прогоном на v2.

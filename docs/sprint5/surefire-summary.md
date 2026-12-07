# Протокол запуску автотестів ShopLine v1

Робочий каталог Maven-проєкту — `docs/sprint4`. Surefire зберігає XML/TXT у `target/surefire-reports/`. У колонці Tests run кожен набір аргументів параметризованого тесту рахується як окремий запуск. Для нормативу спринту одиницею підрахунку є тестовий метод.

## Підтверджені прогони Maven Surefire

**Дата аудиту:** 04.12.2026. **Ревізія прогонів:** [`befe883a0475d13b31c4a3808a5881721404d8ee`](https://github.com/moow1x/ShopLine_FB46/commit/befe883a0475d13b31c4a3808a5881721404d8ee). Джерела — [протокол відтворення](reproduction-protocol.md), [журнали та XML Codespaces](audit-evidence/audit-results.tar.gz), [журнали та XML Kali Linux](audit-evidence/audit-kali.tar.gz).

| Середовище | Набір | Команда | Tests run | Passed | Failures | Errors | Skipped |
|---|---|---|---:|---:|---:|---:|---:|
| Codespaces | Unit | `mvn clean test` | 71 | 56 | 15 | 0 | 0 |
| Codespaces | UI | `mvn test "-DexcludedGroups=none" "-Dgroups=ui"` | 8 | 0 | 0 | 8 | 0 |
| Codespaces | Unit + UI | `mvn test "-DexcludedGroups=none"` | 79 | 56 | 15 | 8 | 0 |
| Kali Linux | TC-024 | `mvn test "-DexcludedGroups=none" "-Dtest=ContactTest" "-Dheadless=false"` | 1 | 1 | 0 | 0 | 0 |
| Kali Linux | Unit + UI | `mvn clean test "-DexcludedGroups=none" "-Dheadless=false"` | 79 | 64 | 15 | 0 | 0 |

На Kali Linux результати спільного прогону розподілилися так: 71 Unit-запуск (56 пройшли, 15 падінь) і 8 UI-запусків (8 пройшли). У Codespaces браузерні тести завершилися вісьмома `TimeoutException`. Це помилки виконання в тому середовищі. Вони не повторилися на Kali Linux. Окремо на Kali запускали лише TC-024. Решта результатів UI наведені зі спільного прогону.

## Падіння на аудиторській ревізії

| Вимога | Тест і набір даних | Очікуваний і фактичний результат v1 | Невдалих запусків | Issue |
|---|---|---|---:|---|
| BL-10 / BL-40 | `CartTest.addItemRejectsInvalidArguments` і `CartTest.changeQtyOutOfRangeIsRejected`, кількість 100 | Очікувався `IllegalArgumentException`. Обидва методи прийняли 100. | 2 | [#2](https://github.com/moow1x/ShopLine_FB46/issues/2) |
| BL-20 | `CartTest.sameSkuIncreasesQuantity` (2 + 3) і `CartTest.sameSkuOverLimitIsRejected` (97 + 1, 98 + 1, 98 + 2) | Очікувалися 5, 98, 99 і виняток зі збереженням 98. Фактичні кількості — 3, 1, 1, 2. Для суми 100 винятку не було. | 4 | [#3](https://github.com/moow1x/ShopLine_FB46/issues/3) |
| BL-50 | `DiscountCalculatorTest.volumeDiscountPercentAtBoundaries`, `5000.00` | Очікувалося 10%, отримано 5%. | 1 | [#4](https://github.com/moow1x/ShopLine_FB46/issues/4) |
| BL-05 / BL-50 | `DiscountCalculatorTest.volumeDiscountUsesHighestTierAndHalfUp`, `2333.33` | Очікувалося 116.67, отримано 116.66. | 1 | [#5](https://github.com/moow1x/ShopLine_FB46/issues/5) |
| BL-70 | `PromoCodeValidatorTest.validateExpirationDateBoundaries`, дата перевірки дорівнює даті завершення | Код мав залишатися дійсним. Модуль його відхилив. | 1 | [#6](https://github.com/moow1x/ShopLine_FB46/issues/6) |
| BL-70 / BL-80 | `PromoCodeValidatorTest.validateSingleUseFlag` і `PromoCodeApplyTest.applyRejectsInvalidPromoWithReason`, використаний одноразовий код | Валідація мала відхилити код, а `apply` — кинути виняток. Валідація прийняла код, винятку не було. | 2 | [#7](https://github.com/moow1x/ShopLine_FB46/issues/7). У звіті названо тест `validate`, зв’язок із тестом `apply` зафіксовано в аудиті. |
| BL-80 | `PromoCodeApplyTest.applyRejectsInvalidArguments`, `subtotal = -0.01` | Очікувався `IllegalArgumentException`. Винятку не було. | 1 | [#10](https://github.com/moow1x/ShopLine_FB46/issues/10). Звіт додано в С5, він описує відтворення на v1 і v2. |
| BL-70 / BL-80, ED-29 | `PromoCodeApplyTest.applyRejectsInvalidArguments`, `promo`, `today` або `subtotal` дорівнює `null` | На аудиторській ревізії очікувався `IllegalArgumentException`, фактично отримано `NullPointerException` у трьох наборах. | 3 | Окремого Issue для `null` у перевіреному трекері немає. #10 стосується від’ємної суми. |
| | **Разом** | | **15** | |

## Підсумковий командний прогін

<!-- BEGIN SPRINT4 RUNS -->
Підсумковий прогін після інтеграції правок за рев’ю ще не зафіксовано. Наведені вище результати належать `befe883`. Після аудиту змінювалися очікування M20 і код браузерних перевірок каталогу. Для підсумкового протоколу необхідні фактична дата, SHA зібраного набору, команди запуску та звіти Surefire.
<!-- END SPRINT4 RUNS -->

## Ранні перевірки

- **23.11.2026, JUnit Console Launcher 1.10.2.** Стан коду — `b6c1198dfea12c821a7dc23a8077b7e33bda9819` із локальними тестами Петренка. OpenJDK 21.0.13, ціль байткоду Java 17. Запущено три юніт-класи без UI. Результат — 52 запуски, 43 успішні, 9 падінь, 0 пропущених або перерваних.
- **23.11.2026, ручна перевірка Toolshop у Chromium.** Для TC-012 на картці Combination Pliers відображалося `Quantity = 1`. Для TC-018 після зміни кількості з 1 на 5 ціна $14.15 дала суму рядка й загальний Total $70.75 на кроці Cart (`/checkout`).

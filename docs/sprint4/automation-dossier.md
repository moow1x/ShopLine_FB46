# Автоматизація · Досьє якості v4

**Продукт:** ШопЛайн, ФБ-46

**Спринт:** 4 · «Автоматизація: JUnit 5 і Selenium WebDriver»

**Керівник тестування:** Валентин Петренко

## Мета і матеріали

Модульні тести перевіряють Java-модуль v1 за [SRS 1.1, §5](../../sprint2/SRS-1_1.md#5-вимоги-до-бізнес-логіки-модуля). WebDriver перевіряє сценарії спринту 3 на навчальному стенді Toolshop. [README](../README.md) містить команди запуску. [Матриця BL](coverage-matrix.md) та [UI-сценарії](ui-scenarios.md) пов’язують вимоги й кейси з тестами. [Протокол Surefire](surefire-summary.md) містить результати з ревізіями й номерами дефектів. Розподіл обов’язків наведено в [дошці задач](../task-board.md), а перевірки класів — у [журналі code review](code-review.md).

## План і факт

<!-- BEGIN SPRINT4 DOSSIER -->
| Показник | Норматив | Факт і стан перевірки |
|---|---|---|
| Юніт-методи JUnit 5 | ≥20 | **21 у коді** на `c6d3e92`: `CartTest` — 9, `DiscountCalculatorTest` — 4, `PromoCodeValidatorTest` — 4, `PromoCodeApplyTest` — 4. |
| Юніт-методи на учасника | ≥3 | **Щонайменше 4** на кожного з п’яти учасників за [перевіркою авторства](audit-sprint4.md) та рев’ю. |
| UI-методи WebDriver за кейсами С3 | ≥8 | **8 реалізовано** на `c6d3e92`. Після рев’ю оновлено TC-005, TC-006, TC-009, TC-010 і TC-019. Потрібен звіт повного прогону цього набору. |
| Дефекти модуля v1 зі звітом і тестом | ≥5 | **6 дефектів спринту 4** підтверджено на аудиторській ревізії, звіти [#2–#7](https://github.com/moow1x/ShopLine_FB46/issues). |
| Записи Selenium IDE та Java-експорти | 1–2 | **2 сценарії й 2 експорти**, TC-005 і TC-010, у [selenium-ide](../selenium-ide). |
<!-- END SPRINT4 DOSSIER -->

## UI-сценарії

| TC | Сценарій | Виконавець | Тест-метод у коді |
|---|---|---|---|
| TC-005 | Вхід та вихід покупця | Єгор Якимчук | `LoginTest.successfulLoginAndLogout` |
| TC-006 | Вхід із неправильним паролем | Єгор Якимчук | `LoginTest.loginWithInvalidPasswordShowsError` |
| TC-009 | Фільтрація за категорією Hand Tools | Артем Марченко | `CatalogTest.filterProductsByHandToolsCategory` |
| TC-010 | Пошук без урахування регістру | Артем Марченко | `CatalogTest.searchProductsCaseInsensitively` |
| TC-012 | Картка Combination Pliers, Quantity = 1 | Валентин Петренко | `ProductTest.productDetailsShowDefaultQuantity` |
| TC-018 | Зміна кількості до 5 і перерахунок кошика | Валентин Петренко | `CartUiTest.changingCartQuantityUpdatesLineAndTotal` |
| TC-019 | Перехід від кошика через вхід до Billing Address | Єгор Якимчук | `CheckoutTest.loginDuringCheckoutRedirectsToBillingAddress` |
| TC-024 | Відхилення повідомлення з 49 символів | Євгеній Черватюк | `ContactTest.shortMessageIsRejected` |

У TC-005 і TC-006 уточнено перевірки входу та дані демоакаунта. У TC-009 і TC-010 додано перевірки контрольних товарів і відновлення каталогу після пошуку. TC-019 очікує автоматичного переходу на Billing Address одразу після Login. Невиконання цього очікування під час ручної перевірки задокументовано в [#11](https://github.com/moow1x/ShopLine_FB46/issues/11).

## Підсумок Surefire

Контрольний прогін Unit від 07.12.2026 на модулі v1 і тестах С4 з `c6d3e92` дав **71 запуск, 56 Passed, 15 Failures, 0 Errors, 0 Skipped**. У M20 очікування `IllegalArgumentException` для `null` відповідає SRS, а v1 фактично кидає `NullPointerException`. [Контрольний прогін і зв’язки з Issues](surefire-summary.md#контрольний-прогін-після-правок).

Аудиторський прогін на Kali Linux від 04.12.2026 охопив `befe883` і дав **79 запусків, 64 Passed, 15 Failures, 0 Errors, 0 Skipped**. Усі 8 UI-запусків на цій ревізії пройшли. Після правок каталогу, входу й checkout повний повторний UI-прогін ще не підтверджено. [Протокол відтворення аудитора](reproduction-protocol.md#7-повторне-відтворення-на-kali-linux).

## Дефекти модуля v1

| Issue | Вимога | Розбіжність v1 | Тест | Severity |
|---|---|---|---|---|
| [#2](https://github.com/moow1x/ShopLine_FB46/issues/2) | BL-10 / BL-40 | Модуль приймає кількість 100 за верхньої межі 99. | `CartTest.addItemRejectsInvalidArguments`, `CartTest.changeQtyOutOfRangeIsRejected` | Major |
| [#3](https://github.com/moow1x/ShopLine_FB46/issues/3) | BL-20 | Повторне додавання SKU замінює кількість і не перевіряє сумарний ліміт. | `CartTest.sameSkuIncreasesQuantity`, `CartTest.sameSkuOverLimitIsRejected` | Major |
| [#4](https://github.com/moow1x/ShopLine_FB46/issues/4) | BL-50 | Для 5000.00 грн нараховується 5% замість 10%. | `DiscountCalculatorTest.volumeDiscountPercentAtBoundaries` | Major |
| [#5](https://github.com/moow1x/ShopLine_FB46/issues/5) | BL-05 / BL-50 | Знижка округлюється вниз замість HALF_UP. | `DiscountCalculatorTest.volumeDiscountUsesHighestTierAndHalfUp` | Minor |
| [#6](https://github.com/moow1x/ShopLine_FB46/issues/6) | BL-70 | Промокод відхиляється в останній день дії. | `PromoCodeValidatorTest.validateExpirationDateBoundaries` | Major |
| [#7](https://github.com/moow1x/ShopLine_FB46/issues/7) | BL-70 / BL-80 | Використаний одноразовий промокод приймається. | `PromoCodeValidatorTest.validateSingleUseFlag`. Додатково відтворено в `PromoCodeApplyTest.applyRejectsInvalidPromoWithReason`. | Critical |

Окремий дефект BL-80 з від’ємним `subtotal` зареєстровано в С5 як [#10](https://github.com/moow1x/ShopLine_FB46/issues/10) із відтворенням на v1 і v2. Набори даних, кількість падінь і стан зв’язків із трекером наведено в [протоколі](surefire-summary.md#падіння-на-аудиторській-ревізії).

## Висновок

Норматив за кількістю тестових методів і звітів про дефекти виконано. У v1 повторно відтворюються розбіжності в кошику, знижках і промокодах. Ці перевірки використовуються для регресійного запуску на v2. Для завершення перевірки DoD залишаються докази повного прогону оновленого UI, підтвердження рецензентів за §5.3 і зв’язок трьох падінь M20 для `null` зі звітом ED-29. До комплекту здачі входять [дошка задач](../task-board.md), [протокол аудитора](reproduction-protocol.md) і протокол ретро.

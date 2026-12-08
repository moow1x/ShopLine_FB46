# Звірка фінального набору тестів і зв’язків v1/v2

Спринт 5, задача **1.4**. Валентин Петренко, тест-аналітик команди ФБ-46. Звірка станом на 08.12.2026 за [планом регресії](regression-plan.md), джерелами С3–С4 і доказами С5 у ревізії `1f6f57b`. Статуси відкритих дефектів звірено з GitHub Issues.

## Набір і джерела результатів

| Тип | Склад | Що підтверджено |
|---|---|---|
| Ручні | 25 кейсів `TC-001–TC-025` | ID та вимоги звірено з кейсами С3. У всіх 25 рядках статус v1 у журналі С5 збігається з «Run 1» С3. |
| JUnit | 4 класи, 21 тестовий метод, 71 виклик | Для кожної версії є чотири XML та чотири TXT. Ідентифікатори всіх 71 викликів збігаються між звітами v1 і v2. Статуси в журналі відповідають звітам обох версій. |
| WebDriver | 6 класів, 8 сценаріїв | У базовому прогоні С4 на Kali від 04.12.2026 усі 8 пройшли. У матриці заповнено v1 за первинними XML аудиту. У журналі С5 поля v1 порожні, а вісім результатів v2 записано як Passed. Для TC-005 у журналі враховано ретест зі С4. |

### WebDriver

З XML Kali зіставлено за класом, методом і TC-ID такі кейси: `TC-005`, `TC-006`, `TC-009`, `TC-010`, `TC-012`, `TC-018`, `TC-019`, `TC-024`. Окремий прогін С4 в іншому середовищі дав 8 Errors через таймаути. У С5 доступний лог повторного запуску двох сценаріїв LoginTest зі С4. Для решти шести результатів v2 джерело — командний журнал. Повних первинних звітів WebDriver С5 у ревізії `1f6f57b` не знайдено. [Архів XML бази](../sprint4/docs/audit-evidence/audit-kali.tar.gz) · [Протокол С4](../sprint4/docs/reproduction-protocol.md) · [Журнал С5](regression-log.xlsx) · [Лог ретесту](selenium-login-retest.log)

На перевіреному зрізі `cfb2685` 12 Java-файлів набору С4 і копії в С5 збігалися побайтово. На `1f6f57b` ті самі 12 шляхів є в обох деревах, але вміст шести файлів різниться після правок С4: CartTest, PromoCodeApplyTest, PromoCodeValidatorTest, CatalogTest, CheckoutTest і LoginTest. Результати С5 віднесено до набору, для якого їх опубліковано. [Кейси С3](../sprint3/test-cases.md) · [Журнал С3](../sprint3/execution-log.xlsx) · [Код тестів С4](../sprint4/src/test/java/) · [Код тестів С5](src/test/java/)

## Порівняння JUnit

Початковий командний прогін С5 дав **59 Passed / 12 Failed** на v1 і **67 / 4** на v2. Контрольний прогін КТ від 07.12.2026 на одному наборі С4 з ревізії `c6d3e92` дав **56 / 15** на v1 і **64 / 7** на v2. Зіставлено всі 71 виклик за класом, методом і номером набору аргументів. [Surefire v1](surefire-v1/) · [Surefire v2](surefire-v2/) · [Контрольний TSV](evidence-kt/junit-control.tsv) · [Опис прогону КТ](regression-results.md)

| Перехід v1 → v2 | Командний журнал | Контрольний JUnit |
|---|---:|---:|
| Passed → Passed | 58 | 55 |
| Failed → Passed | 9 | 9 |
| Failed → Failed | 3 | 6 |
| Passed → Failed | 1 | 1 |
| **Разом** | **71** | **71** |

Різницю складають M20 `[1–3]` з `promo=null`, `today=null` і `subtotal=null`. Початковий командний набір очікував `NullPointerException`, тому три виклики пройшли. Контрольний набір очікує `IllegalArgumentException` за BL-80. Фактичний `NullPointerException` дає **Failed → Failed** у всіх трьох випадках. Остаточне підтвердження поведінки для `null` за ED-29 і прив’язка цих падінь до дефекту очікуються. Випадок M20 `[4]` з від’ємним `subtotal` відтворюється в обох версіях і має окремий Issue #10. [SRS 1.1](../sprint2/SRS-1_1.md) · [Issue #10](https://github.com/moow1x/ShopLine_FB46/issues/10)

Регресійний дефект **#8, BL-60** підтверджено в обох зіставленнях на `DiscountCalculatorTest#shippingFeeAtThreshold[2]` для суми **1500,00 грн**. Результат переходить із Passed на Failed. [Опис BL-60](defects-regression.md)

### Дані для §8

У журналі С5 **92 Passed / 12 Failed**, PR **92/104 = 88,46%**. Контрольний перерахунок використовує 64 JUnit Passed, ті самі 17 ручних Passed та 8 WebDriver Passed із журналу. Підсумок — **89 Passed / 15 Failed**, PR **89/104 = 85,58%**. Додатковий набір R01–R30 дав 20/30 на v1 і 27/30 на v2 та обліковується окремо від 104 перевірок. Покриття за матрицею — **29/42 (69,0%)**, зокрема **21/25 (84,0%) High**. [Матриця, аркуш «Метрики»](traceability-matrix.xlsx) · [R01–R30](evidence-kt/r01-r30.tsv)

## Зв’язки тестів із вимогами

| Тест | Прив’язка в матриці | Підстава |
|---|---|---|
| `CartTest#addItemAcceptsValidValues` | `BL-10`, `BL-05` | Журнал вказує `BL-10`. Код додатково вказує `BL-05` в `@DisplayName` і перевіряє округлення `10.005 → 10.01`. Підставу додано до примітки на аркуші «Результати v2». |
| WebDriver `TC-005` (`LoginTest#successfulLoginAndLogout`) | `F-20` | Код і журнал вказують `F-20`. Первинний прогін завершився Timeout. Журнал враховує Passed за ретестом `LoginTest` зі С4 від 06.12.2026. Окремого ретесту в проєкті С5 не зафіксовано. |

Для `GUI-60` у матриці залишено ручні `TC-005–TC-007` і WebDriver `TC-006`. [Код CartTest](src/test/java/ua/kpi/tzyapz/shopline/CartTest.java) · [Код LoginTest](src/test/java/ua/kpi/tzyapz/shopline/ui/LoginTest.java) · [Лог ретесту](selenium-login-retest.log) · [Матриця С5](traceability-matrix.xlsx)

## Зв’язки з дефектами

| Issue | Основна вимога | Пов’язані тести | Статус за матеріалами С5 |
|---|---|---|---|
| [#2](https://github.com/moow1x/ShopLine_FB46/issues/2) | `BL-10` | `CartTest#addItemRejectsInvalidArguments`<br>`CartTest#changeQtyOutOfRangeIsRejected` | Closed (verified) |
| [#3](https://github.com/moow1x/ShopLine_FB46/issues/3) | `BL-20` | `CartTest#sameSkuIncreasesQuantity`<br>`CartTest#sameSkuOverLimitIsRejected` | Closed (verified) |
| [#4](https://github.com/moow1x/ShopLine_FB46/issues/4) | `BL-50` | `DiscountCalculatorTest#volumeDiscountPercentAtBoundaries` | Closed (verified) |
| [#5](https://github.com/moow1x/ShopLine_FB46/issues/5) | `BL-05` | `DiscountCalculatorTest#volumeDiscountUsesHighestTierAndHalfUp` | Reopened |
| [#6](https://github.com/moow1x/ShopLine_FB46/issues/6) | `BL-70` | `PromoCodeValidatorTest#validateExpirationDateBoundaries` | Reopened |
| [#7](https://github.com/moow1x/ShopLine_FB46/issues/7) | `BL-70` | `PromoCodeValidatorTest#validateSingleUseFlag`<br>`PromoCodeApplyTest#applyRejectsInvalidPromoWithReason` | Closed (verified) |
| [#8](https://github.com/moow1x/ShopLine_FB46/issues/8) | `BL-60` | `DiscountCalculatorTest#shippingFeeAtThreshold[2]` | Open |
| [#9](https://github.com/moow1x/ShopLine_FB46/issues/9) | `F-10` | Ручний `TC-001` | Open |
| [#10](https://github.com/moow1x/ShopLine_FB46/issues/10) | `BL-80` | `PromoCodeApplyTest#applyRejectsInvalidArguments[4]` | Open |
| [#11](https://github.com/moow1x/ShopLine_FB46/issues/11) | `F-20` | Ручний `TC-019` | Open |

Для ручного `TC-019` у журналі зафіксовано Passed → Failed, дефект **#11**. Код WebDriver С5 допускає додатковий клік Proceed to checkout, тому його Passed підтверджує досягнення Billing Address і залишає відкритою перевірку автоматичного переходу. Додаткові зв’язки #10 із `BL-70` та #11 із `F-110` наведено на аркуші «Дефекти».

Стани #10 і #11 підтверджено в GitHub як Open. КТ запропонував Major/P2 для обох карток. На дату звірки ці поля в Issues не підтверджено, тому в розподілі вони залишаються «Не уточнено». Для #2–#7 збережено пріоритет High із трекера. [Код CheckoutTest С5](src/test/java/ua/kpi/tzyapz/shopline/ui/CheckoutTest.java) · [Пропозиція тріажу КТ](regression-results.md#підсумок-і-дефекти)

| Дефект demo | TC-ID за таблицею статусів, реєстром С3 і журналом С5 |
|---|---|
| `BUG-002` | `TC-017` |
| `BUG-003` | `TC-020` |
| `BUG-004` | `TC-025` |
| `BUG-006` | `TC-015` |

[Таблиця статусів demo](bug-status.md) · [Реєстр С3](../sprint3/bug-reports.md) · [Журнал С5](regression-log.xlsx) · [Матриця С5](traceability-matrix.xlsx)

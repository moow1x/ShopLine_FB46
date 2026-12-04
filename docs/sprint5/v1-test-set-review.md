# Перевірка набору тестів v1 перед регресією

Спринт 5 «ШопЛайн», задача 1.4. Виконавець — Валентин Петренко, тест-аналітик.

Перевірено **склад тестів з архіву ревізії `8dde23dddc3e`**. Для історичних результатів використано журнал С3 і звіти Surefire С4 з ревізії `befe883a0475`. Новий прогін на цих кроках не виконувався. Після отримання плану цей перелік потрібно звірити з фінальним набором С5.

| Набір | Інвентаризація поточного дерева | Історичне виконання, підтверджене джерелами |
|---|---|---|
| Ручні кейси С3 | 25 кейсів `TC-001`–`TC-025` | 19 Passed, 6 Failed, 0 Blocked, 0 Skipped. Чотири дослідницькі перевірки EXP-001–EXP-004 мають окремий облік. |
| JUnit С4 | 21 метод у чотирьох класах | 71 виклик з урахуванням параметризації, 56 Passed і 15 Failures у звіті до зміни M20. |
| WebDriver С4 | 8 методів у шести класах | 8 Passed у спільному прогоні Kali. У попередньому Codespaces зафіксовано 8 помилок очікування. Для бази порівняння важливо вказати обране середовище й прогін. |

Тестові дерева `docs/sprint4/src/test/java` і `docs/sprint5/src/test/java` в наданому архіві збігаються за вмістом. Для ручних кейсів звірено поля «Вимога» і Coverage таблиці С3 з підсумковими результатами журналу. Повний перелік зв’язків вимог із тестами наведено в [матриці](traceability-matrix.xlsx).

## Зауваження до фінального набору в плані

| Що виявлено | Що звірити перед порівнянням v1/v2 |
|---|---|
| M20 (`PromoCodeApplyTest#applyRejectsInvalidArguments`). У поточному архіві для `promo=null`, `today=null` і `subtotal=null` тест очікує `NullPointerException`. У старому наборі очікувався `IllegalArgumentException` для всіх чотирьох рядків. Для від’ємного subtotal очікування лишилося `IllegalArgumentException`. | Вказати ревізію тестів у плані та використати зіставні звіти. Три історичні невдачі null не дають порівняння на однаковому очікуванні. У SRS 1.1 питання поведінки null позначене ED-29 і потребує підтвердження. |
| У Coverage С4 для M05–M08, M13–M16 є застарілі імена, для M17–M20 вказано клас модуля замість тест-класу. | Перенести в план і журнал фактичні `Клас#метод`. Для параметризованих методів зіставляти еквівалентні аргументи одного виклику. |
| У #7 наведено тест `PromoCodeValidatorTest#validateSingleUseFlag`. Історичний Surefire також показує невдалу перевірку повторного промокоду в `PromoCodeApplyTest#applyRejectsInvalidPromoWithReason`. | Звірити обидва тести з #7. Для M20 на від’ємному subtotal історичний зріз трекера не містить окремого Issue. Уточнити прив’язку за актуальним трекером перед заповненням журналу. |
| У С4 сценарії TC-005, TC-006, TC-009 і TC-010 відтворюють частину ручних очікувань. | Обліковувати ручне виконання і WebDriver окремо. Зокрема, TC-009 в WebDriver перевіряє вибір фільтра і непорожню видачу, а TC-010 пропускає очищення пошуку. |
| У реєстрі С3 для BUG-007–BUG-010 джерелом є дослідницькі перевірки. | Верифікувати відкриті дефекти як окремий обов’язок команди. Перелік 25 основних ручних кейсів зберігає вихідні TC-ID. |

## Зв’язки з вимогами і дефектами

### Ручні кейси з результатом Failed у С3

| Кейс | Вимоги кейса | Дефект |
|---|---|---|
| `TC-007` | F-30, GUI-60 | `BUG-005` |
| `TC-014` | GUI-30 | `BUG-001` |
| `TC-015` | GUI-30 | `BUG-006` |
| `TC-017` | F-90 | `BUG-002` |
| `TC-020` | F-110 | `BUG-003` |
| `TC-025` | F-140, GUI-50 | `BUG-004` |

### Модульні дефекти С4

| Issue | Вимоги, вказані в первинному звіті | Підтверджені тестові зв’язки |
|---|---|---|
| [#2](https://github.com/moow1x/ShopLine_FB46/issues/2) | BL-10 і BL-40 | `CartTest#addItemRejectsInvalidArguments`, `CartTest#changeQtyOutOfRangeIsRejected` |
| [#3](https://github.com/moow1x/ShopLine_FB46/issues/3) | BL-20 | `CartTest#sameSkuIncreasesQuantity`, `CartTest#sameSkuOverLimitIsRejected` |
| [#4](https://github.com/moow1x/ShopLine_FB46/issues/4) | BL-50 | `DiscountCalculatorTest#volumeDiscountPercentAtBoundaries` |
| [#5](https://github.com/moow1x/ShopLine_FB46/issues/5) | BL-05 і BL-50 | `DiscountCalculatorTest#volumeDiscountUsesHighestTierAndHalfUp` |
| [#6](https://github.com/moow1x/ShopLine_FB46/issues/6) | BL-70 | `PromoCodeValidatorTest#validateExpirationDateBoundaries` |
| [#7](https://github.com/moow1x/ShopLine_FB46/issues/7) | BL-70 | `PromoCodeValidatorTest#validateSingleUseFlag`, `PromoCodeApplyTest#applyRejectsInvalidPromoWithReason` (суміжна BL-80 за матрицею) |

### Історичні результати JUnit за методами

| Клас і метод | Вимоги | Успішних викликів | Невдалих викликів |
|---|---|---:|---:|
| `CartTest#addItemAcceptsValidValues` | BL-05, BL-10 | 4 | 0 |
| `CartTest#addItemRejectsInvalidArguments` | BL-10 | 7 | 1 |
| `CartTest#sameSkuIncreasesQuantity` | BL-20 | 0 | 1 |
| `CartTest#sameSkuOverLimitIsRejected` | BL-20 | 0 | 3 |
| `CartTest#changeQtyWithinRangeIsApplied` | BL-40 | 4 | 0 |
| `CartTest#changeQtyOutOfRangeIsRejected` | BL-40 | 2 | 1 |
| `CartTest#operationsOnMissingSkuThrowNoSuchElement` | BL-40 | 1 | 0 |
| `CartTest#removingLastItemLeavesEmptyCart` | BL-40 | 1 | 0 |
| `CartTest#subtotalAndItemCountSumAllLines` | BL-05, BL-40 | 1 | 0 |
| `DiscountCalculatorTest#volumeDiscountPercentAtBoundaries` | BL-50 | 8 | 1 |
| `DiscountCalculatorTest#volumeDiscountUsesHighestTierAndHalfUp` | BL-05, BL-50 | 1 | 1 |
| `DiscountCalculatorTest#shippingFeeAtThreshold` | BL-60 | 3 | 0 |
| `DiscountCalculatorTest#calculatorRejectsInvalidSubtotal` | BL-50, BL-60 | 1 | 0 |
| `PromoCodeValidatorTest#validateCodeFormatAndLength` | BL-70 | 6 | 0 |
| `PromoCodeValidatorTest#validateExpirationDateBoundaries` | BL-70 | 2 | 1 |
| `PromoCodeValidatorTest#validateSingleUseFlag` | BL-70 | 3 | 1 |
| `PromoCodeValidatorTest#validatePercentAndFixedBoundaries` | BL-70 | 8 | 0 |
| `PromoCodeApplyTest#applyPercentWithHalfUp` | BL-05, BL-80 | 2 | 0 |
| `PromoCodeApplyTest#applyFixedDiscount` | BL-80 | 1 | 0 |
| `PromoCodeApplyTest#applyRejectsInvalidPromoWithReason` | BL-70, BL-80 | 1 | 1 |
| `PromoCodeApplyTest#applyRejectsInvalidArguments` | BL-70, BL-80 | 0 | 4 |

### Фактичні сценарії WebDriver в коді

| Кейс С3 | Клас і метод | Вимоги |
|---|---|---|
| `TC-005` | `LoginTest#successfulLoginAndLogout` | F-20, GUI-60 |
| `TC-006` | `LoginTest#loginWithInvalidPasswordShowsError` | F-20, GUI-60 |
| `TC-009` | `CatalogTest#filterProductsByHandToolsCategory` | F-50 |
| `TC-010` | `CatalogTest#searchProductsCaseInsensitively` | F-60 |
| `TC-012` | `ProductTest#productDetailsShowDefaultQuantity` | F-80, GUI-30 |
| `TC-018` | `CartUiTest#changingCartQuantityUpdatesLineAndTotal` | F-100, GUI-70 |
| `TC-019` | `CheckoutTest#loginDuringCheckoutRedirectsToBillingAddress` | F-110, F-20 |
| `TC-024` | `ContactTest#shortMessageIsRejected` | F-140, GUI-50 |

Джерела: [SRS 1.1](../sprint2/SRS-1_1.md), [кейси С3](../sprint3/test-cases.md), [журнал С3](../sprint3/execution-log.xlsx), [дефекти С3](../sprint3/bug-reports.md), [матриця С4](../sprint4/docs/coverage-matrix.md), [UI-сценарії С4](../sprint4/docs/ui-scenarios.md), [аудит С4](../sprint4/docs/audit-sprint4.md), [протокол відтворення С4](../sprint4/docs/reproduction-protocol.md) і [звіти Kali](../sprint4/docs/audit-evidence/audit-kali.tar.gz).

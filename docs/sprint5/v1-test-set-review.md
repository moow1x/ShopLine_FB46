# Звірка фінального набору тестів і зв’язків v1/v2

Спринт 5, задача **1.4**. Валентин Петренко, тест-аналітик команди ФБ-46. Звірено [план регресії](regression-plan.md), джерела С3–С4 і надані командою докази прогону С5. Зріз репозиторію — `19159ea088bc`.

## Набір і джерела результатів

| Тип | Склад | Що підтверджено |
|---|---|---|
| Ручні | 25 кейсів `TC-001–TC-025` | ID та вимоги звірено з кейсами С3. У всіх 25 рядках статус v1 у журналі збігається з журналом С3. |
| JUnit | 4 класи, 21 тестовий метод, 71 виклик | Чотири XML і чотири TXT для кожної версії. Збігаються 71 із 71 ідентифікаторів викликів із сигнатурами. Усі статуси звірено з журналом для обох версій. |
| WebDriver | 6 класів, 8 сценаріїв | Усі вісім TC-ID звірено з кодом і аудитом С4. У журналі є вісім результатів v2. Поля v1 для WebDriver лишено у стані, зафіксованому в журналі. |

У наданій ревізії звірено **12 Java-файлів тестів і допоміжних класів** у `docs/sprint4/src/test/java` і `docs/sprint5/src/test/java`. Обидва дерева збігаються побайтово. Фактичні імена методів у матриці звірено з кодом і XML. [Кейси С3](../sprint3/test-cases.md) · [Журнал С3](../sprint3/execution-log.xlsx) · [Аудит С4](../sprint4/docs/audit-sprint4.md) · [Матриця С5](traceability-matrix.xlsx)

## Порівняння JUnit

Для порівняння використано повторний v1 із **59 Passed і 12 Failed** і v2 із **67 Passed і 4 Failed**. Архівний v1 С4 мав **56 Passed і 15 Failed**. У M20 три виклики з `null` змінили очікуваний виняток на `NullPointerException`. У повторних звітах ці три виклики проходять на обох версіях. Виклик `[4]` з від’ємним `subtotal` зберігає очікування `IllegalArgumentException` і падає на обох версіях.

| Перехід v1 → v2 | Викликів |
|---|---:|
| Passed → Passed | 58 |
| Failed → Passed | 9 |
| Failed → Failed | 3 |
| Passed → Failed | 1 |
| **Разом** | **71** |

Новий модульний дефект **#8, BL-60** підтверджено на `DiscountCalculatorTest#shippingFeeAtThreshold[2]` для суми **1500,00 грн**. Результат переходить з Passed на Failed. [Surefire v1](surefire-v1/) · [Surefire v2](surefire-v2/) · [Журнал](regression-log.md) · [Звіт BL-60](defects-regression.md)

## Зв’язки з дефектами

| Issue | Основна вимога | Пов’язані тести | Статус після С5 |
|---|---|---|---|
| [#2](https://github.com/moow1x/ShopLine_FB46/issues/2) | `BL-10` | `CartTest#addItemRejectsInvalidArguments`<br>`CartTest#changeQtyOutOfRangeIsRejected` | Closed (verified) |
| [#3](https://github.com/moow1x/ShopLine_FB46/issues/3) | `BL-20` | `CartTest#sameSkuIncreasesQuantity`<br>`CartTest#sameSkuOverLimitIsRejected` | Closed (verified) |
| [#4](https://github.com/moow1x/ShopLine_FB46/issues/4) | `BL-50` | `DiscountCalculatorTest#volumeDiscountPercentAtBoundaries` | Closed (verified) |
| [#5](https://github.com/moow1x/ShopLine_FB46/issues/5) | `BL-05` | `DiscountCalculatorTest#volumeDiscountUsesHighestTierAndHalfUp` | Reopened |
| [#6](https://github.com/moow1x/ShopLine_FB46/issues/6) | `BL-70` | `PromoCodeValidatorTest#validateExpirationDateBoundaries` | Reopened |
| [#7](https://github.com/moow1x/ShopLine_FB46/issues/7) | `BL-70` | `PromoCodeValidatorTest#validateSingleUseFlag`<br>`PromoCodeApplyTest#applyRejectsInvalidPromoWithReason` | Closed (verified) |
| [#8](https://github.com/moow1x/ShopLine_FB46/issues/8) | `BL-60` | `DiscountCalculatorTest#shippingFeeAtThreshold[2]` | Open |

У чотирьох рядках [таблиці статусів demo](bug-status.md) вказано інший TC-ID, ніж у реєстрі С3 та журналі С5. Для матриці використано узгоджені ID з двох джерел. Статуси дефектів узято з таблиці повторної перевірки.

| Дефект | Кейс у таблиці статусів | Кейс за первинним звітом і журналом |
|---|---|---|
| `BUG-002` | `TC-015` | `TC-017` |
| `BUG-003` | `TC-017` | `TC-020` |
| `BUG-004` | `TC-020` | `TC-025` |
| `BUG-006` | `TC-025` | `TC-015` |

Для ручного `TC-019` журнал показує Passed → Failed, а окремий сценарій WebDriver — Passed. Для WebDriver `TC-005` зафіксовано Timeout. У M20 `[4]` модуль знову прийняв від’ємний `subtotal` без винятку. Усі результати є в матриці. Для цих трьох Failed журнал ще не містить ID дефекту. [Реєстр С3](../sprint3/bug-reports.md) · [Журнал регресії](regression-log.md) · [Зіставлення на аркушах матриці](traceability-matrix.xlsx)

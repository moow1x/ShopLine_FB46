# Звірка фінального набору тестів і зв’язків v1/v2

Спринт 5, задача **1.4**. Валентин Петренко, тест-аналітик команди ФБ-46. Звірено [план регресії](regression-plan.md), джерела С3–С4 і докази прогону С5 у ревізії `cfb2685` від 06.12.2026.

## Набір і джерела результатів

| Тип | Склад | Що підтверджено |
|---|---|---|
| Ручні | 25 кейсів `TC-001–TC-025` | ID та вимоги звірено з кейсами С3. У всіх 25 рядках статус v1 у журналі С5 збігається з «Run 1» С3. |
| JUnit | 4 класи, 21 тестовий метод, 71 виклик | Для кожної версії є чотири XML та чотири TXT. Ідентифікатори всіх 71 викликів збігаються між звітами v1 і v2. Статуси в журналі відповідають звітам обох версій. |
| WebDriver | 6 класів, 8 сценаріїв | ID звірено з кодом і аудитом С4. У журналі є вісім результатів v2. Поля v1 порожні. У протоколі С4 зафіксовано прогін із 8 помилками `TimeoutException` і спільний прогін від 04.12.2026, у якому пройшли всі 8 UI-сценаріїв. |

У ревізії `cfb2685` 12 Java-файлів у `docs/sprint4/src/test/java` і відповідні файли у `docs/sprint5/src/test/java` збігаються побайтово. Ця звірка стосується стану двох дерев у зазначеній ревізії. Зміну очікувань після первинного прогону v1 описано нижче. [Кейси С3](../sprint3/test-cases.md) · [Журнал С3](../sprint3/execution-log.xlsx) · [Протокол С4](../sprint4/docs/reproduction-protocol.md) · [Аудит С4](../sprint4/docs/audit-sprint4.md) · [Журнал С5](regression-log.xlsx)

## Порівняння JUnit

Для порівняння використано повторний v1 із **59 Passed і 12 Failed** і v2 із **67 Passed і 4 Failed**. Архівний v1 С4 мав **56 Passed і 15 Failed**.

У трьох викликах M20 (`PromoCodeApplyTest#applyRejectsInvalidArguments`) із `null` замість `promo`, `today` або `subtotal` очікування змінено з `IllegalArgumentException` на `NullPointerException`. У повторних звітах ці виклики проходять на обох версіях. **BL-80 у SRS 1.1 вказує `IllegalArgumentException`**, а в історії змін ED-29 поведінку для `null` позначено як таку, що потребує підтвердження. Результат **59/12** стосується повторного прогону зі зміненими очікуваннями. Виклик M20 `[4]` з від’ємним `subtotal` зберігає очікування `IllegalArgumentException` і падає на обох версіях. [SRS 1.1](../sprint2/SRS-1_1.md) · [Зміна тесту M20](https://github.com/moow1x/ShopLine_FB46/commit/353a45395b08cdd6958ce65433f43fdb78ed6169)

| Перехід v1 → v2 | Викликів |
|---|---:|
| Passed → Passed | 58 |
| Failed → Passed | 9 |
| Failed → Failed | 3 |
| Passed → Failed | 1 |
| **Разом** | **71** |

Регресійний дефект **#8, BL-60** підтверджено на `DiscountCalculatorTest#shippingFeeAtThreshold[2]` для суми **1500,00 грн**. Результат переходить із Passed на Failed. [Surefire v1](surefire-v1/) · [Surefire v2](surefire-v2/) · [Опис BL-60](defects-regression.md)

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

Для ручного `TC-019` у журналі зафіксовано Passed → Failed, дефект **#11**. Для WebDriver `TC-019` журнал окремо фіксує Passed. Додаткові зв’язки #10 із `BL-70` та #11 із `F-110` наведено на аркуші «Дефекти».

| Дефект demo | TC-ID за таблицею статусів, реєстром С3 і журналом С5 |
|---|---|
| `BUG-002` | `TC-017` |
| `BUG-003` | `TC-020` |
| `BUG-004` | `TC-025` |
| `BUG-006` | `TC-015` |

[Таблиця статусів demo](bug-status.md) · [Реєстр С3](../sprint3/bug-reports.md) · [Журнал С5](regression-log.xlsx) · [Матриця С5](traceability-matrix.xlsx)

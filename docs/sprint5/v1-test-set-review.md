# Звірка фінального набору тестів і зв’язків v1/v2

Спринт 5, задача **1.4**. Валентин Петренко, тест-аналітик ФБ-46. Звірка доказів і GitHub Issues станом на **12.12.2026**, ревізія репозиторію `cb7d2d2`. Результати нижче отримано зі збережених звітів та журналів.

## Набір і джерела

| Тип | Склад | Основа звірки |
|---|---|---|
| Ручні | 25 кейсів `TC-001–TC-025` | База v1 звірена за TC-ID з аркушем «Run 1» С3. У ньому 17 записів із позначкою Run 1 та 8 із позначкою Run 2. Для v2 використано останній XLSX, доступний в історії Git. |
| JUnit | 4 класи, 21 метод, 71 виклик | Повторні XML v1/v2 із `evidence-it/junit-parity-v1` і `junit-parity-v2`. Зіставлено всі 71 виклик із початковими XML та TSV контрольного прогону КТ. |
| WebDriver | 6 класів, 8 сценаріїв | База v1 — XML із Kali 04.12.2026. Вісім результатів v2 взято з фінальних XML С5 від 12.12.2026. |

У поточних деревах тестів С4 і С5 збігаються всі 12 відносних шляхів. Чотири класи JUnit збігаються побайтово. `CheckoutTest.java` та `LoginTest.java` різняться між С4 і С5, тому UI зіставлено за сценаріями, класами й методами з урахуванням змін перевірок. [База ручних кейсів С3](../sprint3/execution-log.xlsx) · [Архів журналу С5 до видалення](https://github.com/moow1x/ShopLine_FB46/blob/466892f57c52d682ac82d0ee7a8eb964c0b3bd28/docs/sprint5/regression-log.xlsx) · [Поточне посилання на журнал С5](regression-log.md)

## JUnit — результати v1/v2

| Зріз | v1 Passed / Failed | v2 Passed / Failed |
|---|---:|---:|
| Початкові Surefire С5 від 05.12, зі зміненим очікуванням M20[1–3] | 59 / 12 | 67 / 4 |
| Повторні parity XML ІТ від 09.12 з очікуванням за BL-80 | **56 / 15** | **64 / 7** |

| Перехід | Початкові XML | Повторні parity XML |
|---|---:|---:|
| Passed → Passed | 58 | 55 |
| Failed → Passed | 9 | 9 |
| Failed → Failed | 3 | 6 |
| Passed → Failed | 1 | 1 |
| **Разом** | **71** | **71** |

У повторних XML помилок виконання й пропусків немає. Поіменні статуси збігаються з TSV КТ для всіх 71 викликів на обох версіях. Від початкових XML відрізняються лише M20[1–3]. Поточний тест очікує `IllegalArgumentException` для `promo=null`, `today=null` і `subtotal=null`. Обидві версії кидають `NullPointerException`, тому всі три виклики мають **Failed → Failed** і спільний ID **#13**. Випадок M20[4] із від’ємним subtotal має окремий ID **#10**. Остаточне погодження правила ED-29 для `null` у SRS залишається відкритим. **#8**, доставка на межі 1500 грн, має **Passed → Failed** в обох зіставленнях. [Parity v1](evidence-it/junit-parity-v1/) · [Parity v2](evidence-it/junit-parity-v2/) · [Початкові XML v1](surefire-v1/) · [Початкові XML v2](surefire-v2/) · [Поіменний TSV КТ](evidence-kt/junit-control.tsv) · [SRS 1.1](../sprint2/SRS-1_1.md)

## WebDriver — результати та межі перевірки

Зіставлено `TC-005, TC-006, TC-009, TC-010, TC-012, TC-018, TC-019, TC-024` за ID, класом і методом. На Kali v1 усі вісім мають Passed. Окремий прогін v1 у Codespaces завершився вісьмома помилками таймауту. Для бази використано документований прогін Kali. Початковий v2 має **7 Passed і 1 Error** (`TC-005`, `TimeoutException`). Фінальний headless-прогін С5 від 12.12 має **8 Passed**, без Failures, Errors чи Skipped. Ретест LoginTest зі С4 від 06.12 лишається проміжним доказом. [Архів Kali](../sprint4/docs/audit-evidence/audit-kali.tar.gz) · [Початкові XML v2](evidence-it/selenium-v2-initial/) · [Фінальні XML v2](evidence-it/selenium-v2-retest/surefire-reports-final/) · [Фінальний лог](evidence-it/selenium-v2-retest/selenium-retest-final.log)

Для ручного **TC-019** зафіксовано **Passed → Failed, #11**. Поточний `CheckoutTest` після Login явно чекає кнопку Proceed to checkout на кроці 2 і натискає її. Фінальний лог підтверджує це натискання. Успішний WebDriver-сценарій доводить, що можна продовжити оформлення з додатковою дією. Якщо продукт почне переходити автоматично й кнопка другого кроку зникне, цей тест може впасти на очікуванні кнопки. Для перевірки вимоги про автоматичний перехід потрібна окрема перевірка без кліку. #11 залишається Open. [Код CheckoutTest С5](src/test/java/ua/kpi/tzyapz/shopline/ui/CheckoutTest.java) · [Issue #11](https://github.com/moow1x/ShopLine_FB46/issues/11)

## Прив’язки в матриці

- WebDriver TC-005 (`LoginTest#successfulLoginAndLogout`) покриває F-20. Для GUI-60 залишено ручні TC-005–TC-007 та WebDriver TC-006.
- `CartTest#addItemAcceptsValidValues` пов’язано з BL-10 і BL-05. У коді `@DisplayName` вказує обидва ID, а набір `10.005 → 10.01` перевіряє округлення HALF_UP.
- У основній матриці #10 і #13 мають BL-80, #11 має F-20. Суміжні BL-70 та F-110 є контекстом на аркуші «Дефекти». Щільність рахується за основною вимогою. [Матриця С5](traceability-matrix.xlsx)

| Issue | Основна вимога | Пов’язані тести | Статус С5 |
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
| [#13](https://github.com/moow1x/ShopLine_FB46/issues/13) | `BL-80` | `PromoCodeApplyTest#applyRejectsInvalidArguments[1–3]` | Open |

У #10 і #11 підтверджено **Major/P2**. Для #13 **Major/P2 (Medium)** — попередня класифікація з картки. У розподілі її включено до Major/P2 з відповідною приміткою. У #2–#7 лишено явно вказаний у трекері пріоритет High. #12 — рецензія коду С4, тому до кількості дефектів продукту не входить. TC-ID для BUG-002, BUG-003, BUG-004 та BUG-006 звірено між С3, `bug-status.md` та архівом С5: TC-017, TC-020, TC-025 та TC-015 відповідно. [Статуси demo](bug-status.md) · [Дефекти С3](../sprint3/bug-reports.md)

## Дані для §8 звіту

| Набір | Усього | Passed | Failed |
|---|---:|---:|---:|
| Ручні, архів журналу С5 | 25 | 17 | 8 |
| JUnit v2, parity XML | 71 | 64 | 7 |
| WebDriver v2, фінальні XML | 8 | 8 | 0 |
| **Разом** | **104** | **89** | **15** |

- Покриття вимог — **29/42 = 69,05%**. Покриття High — **21/25 = 84,0%**. Покриття вимірює наявність зв’язку з тестом, тому три додаткові Failed не змінюють його.
- Частка Passed — **89/(89+15) = 85,58%**. У попередньому зрізі з раннім JUnit і зарахованим ретестом LoginTest було **92/104 = 88,46%**. Набір R01–R30 обліковується окремо від 104 перевірок.
- Виконання — **(89+15)/104 = 100%**, Blocked і Skipped — по 0. Автоматизація — **(71+8)/104 = 75,96%**.
- Унікальні дефекти — **21**. Відкрито **13**, зокрема **2 Reopened**, закрито **8**. Відкриті регресії — **#8, #9, #11**. Усі **15 Failed** прив’язані до ID, три виклики M20[1–3] рахуються як один дефект #13.
- Щільність на 10 вимог — **7/14 × 10 = 5,00** для F, **5/11 × 10 = 4,55** для GUI, **9/8 × 10 = 11,25** для BL, **0/9 × 10 = 0,00** для NFR. Для NFR нуль означає відсутність зареєстрованих дефектів за відсутності покриття.
- Severity, усі / відкриті — Blocker 0/0, Critical 1/0, Major 14/8, Normal 3/2, Minor 3/3, Trivial 0/0. Priority, усі / відкриті — P1 0/0, P2 5/5, P3 10/6, High 6/2. Major і P2 включають попередню оцінку #13.

[Розрахунки в матриці](traceability-matrix.xlsx) · [Докази додаткових R01–R30](evidence-kt/r01-r30.tsv)

## Що обмежує висновок

- `regression-log.xlsx` видалено з Git у `38d48a8`. Цей шлях і далі вказано в `regression-results.md`, `defects-regression.md` та окремих Issues. У `defects-regression.md` також немає цілі для посилання на `../sprint4/docs/module-defect-ed29.md`. Невідповідність ED-29 звірено за #13, SRS і parity XML. Актуальний зміст Google-таблиці не звірено. Тому **85,58%** — результат зведення перевірених XML і ручних даних з останнього XLSX, який можна відтворити з історії. Якщо ручні результати в Google-таблиці змінилися, частку Passed і розподіл статусів потрібно перерахувати.
- `regression-results.md` і PDF звіту відображають попередній стан доказів та дефектів. DOCX і PDF містять різні редакції. У цьому файлі наведено дані §8 для зведення звіту.
- План фіксує погодження первинних порогів після прогону. Публікація контрольних доказів не підтверджує погодження командою порогів до первинної регресії. За наведеним у плані порогом **95%** звірений PR нижчий за ціль. [План регресії](regression-plan.md)

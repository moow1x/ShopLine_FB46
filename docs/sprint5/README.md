# «ШопЛайн» - модуль бізнес-логіки, версія 2.0.0

Java-модуль продукту П1 «ШопЛайн» (інтернет-магазин інструментів і садового обладнання) для спринту 5 «Регресія і звіт про якість». Реалізує правила розділу 5 «Вимоги до бізнес-логіки модуля» специфікації `SRS_01_ШопЛайн.html`.

У спринті 5 виконується повторне тестування модуля v2, порівняння результатів із v1 та регресійне тестування demo-застосунку Toolshop.

## Як зібрати і запустити тести

Потрібні JDK 17 і Maven 3.9 (або новіший). Для UI-тестів Selenium WebDriver також необхідний Google Chrome.

### JUnit-тести модуля v1

Із кореня репозиторію:

```bash
cd docs/sprint4
mvn -B -Dtest=CartTest,DiscountCalculatorTest,PromoCodeValidatorTest,PromoCodeApplyTest clean test
```

### JUnit-тести модуля v2

Із кореня репозиторію:

```bash
cd docs/sprint5
mvn -B -Dtest=CartTest,DiscountCalculatorTest,PromoCodeValidatorTest,PromoCodeApplyTest clean test
```

Для фінального порівняння v1 та v2 використовується однаковий набір JUnit-тестів. Після рев'ю від 07.12.2026 відновлено очікуваний виняток `IllegalArgumentException` для M20[1–3] відповідно до BL-80 SRS 1.1.

Усі чотири класи JUnit-тестів у `docs/sprint4/src/test/` та `docs/sprint5/src/test/` збігаються побайтово. Результати попередніх прогонів зі зміненими очікуваннями збережено окремо для простежуваності історії тестування.

### Selenium WebDriver

Із папки `docs/sprint5`:

```bash
mvn -B clean \
  '-Dtest=CatalogTest,CartUiTest,ProductTest,LoginTest,CheckoutTest,ContactTest' \
  -DexcludedGroups=none \
  -Dheadless=true \
  test
```

Для запуску тестів із видимим вікном браузера необхідно встановити параметр `-Dheadless=false`.

UI-тести виконуються на https://practicesoftwaretesting.com/.

За замовчуванням UI-тести з тегом `ui` виключені через конфігурацію `pom.xml`, тому для їх окремого запуску використовується параметр `-DexcludedGroups=none`.

Звіти Maven Surefire створюються у папці `target/surefire-reports/`. Перед наступним прогоном їх необхідно зберегти, оскільки команда `mvn clean` видаляє каталог `target/`.

Наявність `BUILD FAILURE` через невдалі тестові перевірки не обов'язково означає помилку компіляції - причиною можуть бути виявлені дефекти.

Після рев'ю викладача додатково скориговано автотести `LoginTest` (TC-005) та `CheckoutTest` (TC-019). Для проблемних натискань елементів інтерфейсу використано `JavascriptExecutor`, додано явні очікування та перевірки фактичного переходу між сторінками і кроками оформлення замовлення.

12.12.2026 виконано повний повторний прогін усіх 8 Selenium WebDriver-тестів у проєкті спринту 5 у headless-режимі. Результат: 8 Passed, 0 Failures, 0 Errors, 0 Skipped (`BUILD SUCCESS`).

Докази: [фінальний лог Selenium](evidence-it/selenium-v2-retest/selenium-retest-final.log) та [звіти Maven Surefire](evidence-it/selenium-v2-retest/surefire-reports-final/).

## Що всередині

Пакет `ua.kpi.tzyapz.shopline`:

| Клас | Призначення | Правила SRS |
|---|---|---|
| `Cart` | Кошик покупця: `addItem(sku, name, unitPrice, qty)`, `removeItem(sku)`, `changeQty(sku, qty)`, `subtotal()`, `itemCount()`, `qtyOf(sku)`, `items()` | BL-10, BL-20, BL-40 |
| `DiscountCalculator` | Знижка за обсяг `volumeDiscountPercent(subtotal)`, `volumeDiscount(subtotal)`; вартість доставки `shippingFee(subtotalAfterDiscount)` | BL-50, BL-60 |
| `PromoCodeValidator` | Перевірка промокоду `validate(promo, today, subtotal)` і сума знижки `apply(promo, today, subtotal)` | BL-70, BL-80 |
| `PromoCode` (record) | Дані промокоду: код, тип (`PERCENT`/`FIXED`), значення, дата закінчення, ознаки одноразовості й використання | BL-70 |

Автоматизований набір містить 4 класи JUnit-тестів бізнес-логіки: `CartTest`, `DiscountCalculatorTest`, `PromoCodeValidatorTest`, `PromoCodeApplyTest`. Загалом виконується 71 тестова перевірка з урахуванням параметризованих тестів.

UI-тестування реалізоване за допомогою 6 класів Selenium WebDriver: `CatalogTest`, `CartUiTest`, `ProductTest`, `LoginTest`, `CheckoutTest`, `ContactTest`. Загалом набір містить 8 UI-тестів.

## Реалізовані правила (коротко)

- **BL-10.** Кількість в одному рядку 1..99; ціна > 0; артикул непорожній; інакше `IllegalArgumentException`, кошик не змінюється.
- **BL-20.** Повторне додавання того самого артикула збільшує кількість наявного рядка (сумарно не більше 99), а не створює новий рядок.
- **BL-40.** `removeItem` і `changeQty` працюють лише з наявними рядками (`NoSuchElementException`); `changeQty` приймає 1..99; `subtotal()` - сума ціна × кількість з округленням до копійок (HALF_UP); `itemCount()` - сума кількостей.
- **BL-50.** Знижка за обсяг: ≥ 2000 грн - 5 %, ≥ 5000 грн - 10 %, ≥ 10000 грн - 15 %; лише один, найвищий рівень; округлення до копійок HALF_UP.
- **BL-60.** Доставка: 0 грн, якщо сума після знижки ≥ 1500 грн, інакше 120 грн.
- **BL-70.** Промокод: 6–10 символів A–Z0–9; дата закінчення включно; одноразовий код не використаний; `PERCENT` 1..50; `FIXED` > 0 і ≤ проміжного підсумку.
- **BL-80.** `apply` повертає суму знижки: для `PERCENT` - підсумок × відсоток / 100 (HALF_UP до копійок), для `FIXED` - суму коду; для непридатного коду - `IllegalArgumentException` із причиною. Відповідно до SRS 1.1 такий самий виняток очікується для null-аргументів або від'ємного subtotal. Остаточне підтвердження поведінки для null передбачено в межах ED-29.

Усі суми - `BigDecimal` у гривнях, округлення до 2 знаків за правилом `RoundingMode.HALF_UP`.

Наведені правила описують очікувану поведінку за [SRS 1.1](../sprint2/SRS-1_1.md). Фактичні відхилення, виявлені під час тестування, документуються в журналі регресії та трекері дефектів.

## Результати регресійного тестування - спринт 5

Початкове регресійне тестування виконано 05.12.2026. Після рев'ю від 07.12.2026 проведено повторні контрольні прогони JUnit v1/v2 на однаковому наборі тестів та повний повторний прогін Selenium WebDriver у проєкті спринту 5.

### Середовище тестування

Для повторного прогону інженером з тестування використовувалося таке середовище:

- Ubuntu Linux;
- OpenJDK 17.0.21.1;
- Maven 3.9.12;
- Maven Surefire Plugin 3.2.5;
- Selenium WebDriver 4.21.0;
- Google Chrome 158.0.8127.107;
- ChromeDriver 158.0.8127.107;
- headless-режим для фінального прогону WebDriver.

Під час запуску Selenium спостерігалося попередження про відсутність відповідної реалізації Chrome DevTools Protocol (CDP). Воно не перешкодило успішному виконанню всіх 8 UI-тестів.

### Результати автоматизованих тестів

| Тип тестування | Усього | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| JUnit v1 | 71 | 56 | 15 | 0 | 0 |
| JUnit v2 | 71 | 64 | 7 | 0 | 0 |
| Selenium WebDriver v1 | 8 | 8 | 0 | 0 | 0 |
| Selenium WebDriver v2 (фінальний ретест) | 8 | 8 | 0 | 0 | 0 |

### Порівняння JUnit v1/v2

| Перехід | Кількість |
|---|---:|
| Passed → Passed | 55 |
| Failed → Passed | 9 |
| Failed → Failed | 6 |
| Passed → Failed | 1 |
| **Разом** | **71** |

За результатами порівняння встановлено:

- 55 тестових перевірок залишилися успішними.
- 9 перевірок підтвердили усунення раніше виявлених відхилень.
- 6 перевірок залишилися невдалими на обох версіях.
- 1 перевірка підтвердила появу регресійного дефекту у v2.

У модулі v2 підтверджено регресійний дефект BL-60: для суми після знижки рівно 1500.00 грн нараховується доставка 120.00 грн замість 0.00 грн.

Регресію зафіксовано в [Issue #8](https://github.com/moow1x/ShopLine_FB46/issues/8).

### Уточнення базового прогону JUnit

Початкові результати командного JUnit-прогону становили 59 Passed і 12 Failed для v1 та 67 Passed і 4 Failed для v2.

Під час рев'ю встановлено, що для трьох параметризованих викликів `PromoCodeApplyTest#applyRejectsInvalidArguments` (M20[1–3]) було змінено очікуваний тип винятку з `IllegalArgumentException` на `NullPointerException`.

Відповідно до BL-80 SRS 1.1 очікуваний результат для null-аргументів відновлено до `IllegalArgumentException`.

Для v1 та v2 виконано повторні прогони на однаковому наборі JUnit-тестів. Отримано 56 Passed і 15 Failed для v1 та 64 Passed і 7 Failed для v2.

| Перевірка | Аргумент | Очікуваний виняток | Фактичний виняток v1/v2 | Перехід |
|---|---|---|---|---|
| M20[1] | `promo = null` | `IllegalArgumentException` | `NullPointerException` | Failed → Failed |
| M20[2] | `today = null` | `IllegalArgumentException` | `NullPointerException` | Failed → Failed |
| M20[3] | `subtotal = null` | `IllegalArgumentException` | `NullPointerException` | Failed → Failed |

Три виклики M20[1–3] мають результат Failed на обох версіях і не є новою регресією v2. Остаточне підтвердження поведінки для null здійснюється в межах ED-29.

Випадок M20[4] з від'ємним subtotal також має результат Failed → Failed, але є окремим проявом дефекту BL-80, зафіксованим у [Issue #10](https://github.com/moow1x/ShopLine_FB46/issues/10).

Початкові звіти збережено для простежуваності історії тестування, а результати повторних прогонів на однаковому наборі використовуються для актуального регресійного порівняння.

| Прогін | Усього | Passed | Failed | Джерело |
|---|---:|---:|---:|---|
| Початковий командний JUnit v1 | 71 | 59 | 12 | [Surefire v1](surefire-v1/) |
| Початковий командний JUnit v2 | 71 | 67 | 4 | [Surefire v2](surefire-v2/) |
| Повторний JUnit v1 | 71 | 56 | 15 | [JUnit parity v1](evidence-it/junit-parity-v1/) |
| Повторний JUnit v2 | 71 | 64 | 7 | [JUnit parity v2](evidence-it/junit-parity-v2/) |

Додаткові матеріали:

- [Звірка тестового набору v1](v1-test-set-review.md)
- [Поіменне порівняння 71 JUnit-виклику](evidence-kt/junit-control.tsv)
- [Результати контрольних прогонів КТ](regression-results.md)

### Результати Selenium WebDriver

Базовий прогін WebDriver v1 підтверджено матеріалами спринту 4. Під час повторного відтворення на Kali Linux 04.12.2026 усі 8 UI-тестів успішно пройшли.

Окремий прогін у середовищі Codespaces завершився 8 Errors через таймаути. Для базового порівняння використовується підтверджений успішний прогін на Kali Linux.

Докази базового прогону:

- [Протокол відтворення спринту 4](../sprint4/docs/reproduction-protocol.md)
- [Аудит спринту 4](../sprint4/docs/audit-sprint4.md)
- [Архів звітів аудитора спринту 4](../sprint4/docs/audit-evidence/audit-kali.tar.gz)

| Прогін | Усього | Passed | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|---:|
| Базовий v1, 04.12.2026 | 8 | 8 | 0 | 0 | 0 |
| Початковий v2, 05.12.2026 | 8 | 7 | 0 | 1 | 0 |
| Фінальний ретест v2, 12.12.2026 | 8 | 8 | 0 | 0 | 0 |

Під час початкового прогону v2 тест TC-005 завершився помилкою `TimeoutException` під час очікування елемента Sign out.

Під час наступних перевірок виявлено проблеми автоматизованого натискання елементів Sign out у `LoginTest` та Proceed to checkout у `CheckoutTest`.

Для усунення цих проблем скориговано спосіб натискання елементів за допомогою `JavascriptExecutor`, додано явні очікування та діагностичні повідомлення.

У `LoginTest` успішний вихід перевіряється за фактичним перенаправленням на `/auth/login`, появою форми авторизації та зникненням меню авторизованого користувача.

У `CheckoutTest` після підтвердження успішної авторизації виконується натискання Proceed to checkout та перевіряється поява форми Billing Address і кнопки переходу з третього кроку.

12.12.2026 виконано повний повторний прогін у проєкті спринту 5. Усі 8 UI-тестів успішно пройшли (`BUILD SUCCESS`).

### Порівняння результатів WebDriver v1/v2

| Тест-кейс | Клас | v1 | v2 після ретесту | Перехід |
|---|---|---|---|---|
| TC-005 | `LoginTest` | Passed | Passed | Passed → Passed |
| TC-006 | `LoginTest` | Passed | Passed | Passed → Passed |
| TC-009 | `CatalogTest` | Passed | Passed | Passed → Passed |
| TC-010 | `CatalogTest` | Passed | Passed | Passed → Passed |
| TC-012 | `ProductTest` | Passed | Passed | Passed → Passed |
| TC-018 | `CartUiTest` | Passed | Passed | Passed → Passed |
| TC-019 | `CheckoutTest` | Passed | Passed | Passed → Passed |
| TC-024 | `ContactTest` | Passed | Passed | Passed → Passed |

Підсумок фінального прогону:

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Докази виконання WebDriver:

- [Початкові звіти Selenium v2](evidence-it/selenium-v2-initial/)
- [Початковий лог Selenium v2](evidence-it/selenium-v2-initial/selenium-v2.log)
- [Ретест LoginTest від 06.12.2026](selenium-login-retest.log)
- [Фінальні звіти Selenium v2](evidence-it/selenium-v2-retest/surefire-reports-final/)
- [Фінальний лог Selenium v2](evidence-it/selenium-v2-retest/selenium-retest-final.log)

Початкові та фінальні результати збережено окремо для підтвердження процесу виявлення проблем автоматизованого тестування, їх виправлення та повторної перевірки.

WebDriver-тести перевіряють зовнішній demo-застосунок Toolshop. Інтеграція Java-модуля v2 із цим застосунком не підтверджена.

Успішний результат автоматизованого TC-019 підтверджує можливість переходу на Billing Address після додаткового натискання Proceed to checkout, але не спростовує дефект автоматичного переходу після авторизації, зафіксований у ручному TC-019 ([Issue #11](https://github.com/moow1x/ShopLine_FB46/issues/11)).

### Результати ручного тестування

| Показник | Значення |
|---|---:|
| Усього тест-кейсів | 25 |
| Passed | 17 |
| Failed | 8 |
| Blocked / Skipped | 0 |

### Загальний підсумок регресійного тестування

Загальний підсумок перераховано з використанням результатів JUnit на однаковому наборі тестів, фінального прогону Selenium WebDriver та зафіксованих результатів ручного тестування.

| Тип тестування v2 | Усього | Passed | Failed |
|---|---:|---:|---:|
| Ручне тестування | 25 | 17 | 8 |
| JUnit | 71 | 64 | 7 |
| Selenium WebDriver | 8 | 8 | 0 |
| **Разом** | **104** | **89** | **15** |

Pass Rate = 89 / 104 × 100% = 85,58%.

Blocked, Errors та Skipped у підсумковому наборі - 0.

Початковий командний підсумок становив 92 Passed і 12 Failed із 104 перевірок (88,46%). Різниця з актуальним розрахунком пояснюється відновленням правильного очікуваного винятку для трьох викликів M20[1–3].

Актуальний підсумок становить 89 Passed і 15 Failed із 104 перевірок (85,58%). Остаточні показники підлягають звірці з командним журналом регресії та іншими артефактами спринту 5.

Додаткові контрольні бізнес-сценарії КТ R01–R30 обліковуються окремо від основних 104 перевірок:

- v1 - 20 Passed, 10 Failed;
- v2 - 27 Passed, 3 Failed.

Доказ: [результати R01–R30](evidence-kt/r01-r30.tsv).

### Регресійні дефекти

Підтверджена регресія Java-модуля:

- [Issue #8](https://github.com/moow1x/ShopLine_FB46/issues/8) - BL-60, неправильний розрахунок вартості доставки на граничному значенні 1500.00 грн.

Дефекти зовнішнього demo-застосунку, що мають перехід Passed → Failed:

- [Issue #9](https://github.com/moow1x/ShopLine_FB46/issues/9) - TC-001;
- [Issue #11](https://github.com/moow1x/ShopLine_FB46/issues/11) - TC-019.

Дефект [Issue #10](https://github.com/moow1x/ShopLine_FB46/issues/10) (BL-80, від'ємний subtotal) має результат Failed → Failed і не є новою регресією v2.

Три відхилення M20[1–3], пов'язані з обробкою null-аргументів, також мають результат Failed → Failed і розглядаються окремо в межах ED-29.

Детальні описи дефектів наведено у [defects-regression.md](defects-regression.md).

## Артефакти спринту 5

### Планування та результати регресії

- [План регресійного тестування](regression-plan.md)
- [Журнал регресії (Google Sheets)](regression-log.md)
- [Результати регресійного тестування](regression-results.md)
- [Матриця простежуваності](traceability-matrix.xlsx)
- [Перевірка набору тестів v1](v1-test-set-review.md)

### Звіти автоматизованого тестування

- [Актуальні звіти Maven Surefire v1](evidence-it/junit-parity-v1/)
- [Актуальні звіти Maven Surefire v2](evidence-it/junit-parity-v2/)
- [Початкові звіти Maven Surefire v1](surefire-v1/)
- [Початкові звіти Maven Surefire v2](surefire-v2/)
- [Початкові звіти Selenium v2](evidence-it/selenium-v2-initial/)
- [Фінальні звіти Selenium v2](evidence-it/selenium-v2-retest/surefire-reports-final/)
- [Фінальний лог Selenium v2](evidence-it/selenium-v2-retest/selenium-retest-final.log)

### Дефекти та звітність

- [Звіт про регресійні та нові дефекти](defects-regression.md)
- [Статуси дефектів demo-застосунку](bug-status.md)
- [GitHub Issues - трекер дефектів](https://github.com/moow1x/ShopLine_FB46/issues)
- [Звіт про якість продукту (DOCX)](quality-report.docx)
- [Звіт про якість продукту (PDF)](quality-report.pdf)
- [Презентація спринту 5](presentation.pdf)
- [Рецензія Скрам-майстра](review-checklist.md)
- [Висновок аудитора](auditor-opinion.md)
- [Таблиця розподілу задач](tasks.md)
- [Протокол ретроспективи семестру](retro-semester.md)

## Висновок

Після врахування зауважень рев'ю відновлено однаковий набір JUnit-тестів для порівняння версій v1 та v2 відповідно до вимог SRS 1.1, підтверджено базові результати WebDriver v1 та збережено повні звіти фінального повторного прогону WebDriver у спринті 5.

Контрольне JUnit-тестування підтвердило 9 переходів Failed → Passed, 6 переходів Failed → Failed та один регресійний дефект із переходом Passed → Failed.

Після коригування автотестів LoginTest і CheckoutTest усі 8 Selenium WebDriver-тестів успішно пройшли у headless-режимі.

Успішне проходження всіх UI-тестів не означає відсутності дефектів продукту. Зафіксовані відхилення бізнес-логіки, результати ручного тестування та неповне покриття вимог залишаються підставами для рішення NO-GO.

Статуси дефектів оновлюються в GitHub Issues на основі результатів повторної перевірки. Підсумкові показники якості та висновок про готовність продукту до випуску формуються на основі журналу регресії, матриці простежуваності та трекера дефектів.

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

Для порівняння v1 та v2 використовується однаковий набір JUnit-тестів без зміни очікуваних результатів.

### Selenium WebDriver

Із папки `docs/sprint5`:

```bash
mvn -B -Dtest=CatalogTest,CartUiTest,ProductTest,LoginTest,CheckoutTest,ContactTest -DexcludedGroups=none test
```

UI-тести виконуються на https://practicesoftwaretesting.com/.

За замовчуванням UI-тести з тегом `ui` виключені через конфігурацію `pom.xml`, тому для їх окремого запуску використовується параметр `-DexcludedGroups=none`.

Звіти Maven Surefire створюються у папці `target/surefire-reports/`. Перед наступним прогоном їх необхідно зберегти, оскільки результати можуть перезаписуватися.

Наявність `BUILD FAILURE` через невдалі тестові перевірки не обов'язково означає помилку компіляції - причиною можуть бути виявлені дефекти.

## Що всередині

Пакет `ua.kpi.tzyapz.shopline`:

| Клас | Призначення | Правила SRS |
|---|---|---|
| `Cart` | Кошик покупця: `addItem(sku, name, unitPrice, qty)`, `removeItem(sku)`, `changeQty(sku, qty)`, `subtotal()`, `itemCount()`, `qtyOf(sku)`, `items()` | BL-10, BL-20, BL-40 |
| `DiscountCalculator` | Знижка за обсяг `volumeDiscountPercent(subtotal)`, `volumeDiscount(subtotal)`; вартість доставки `shippingFee(subtotalAfterDiscount)` | BL-50, BL-60 |
| `PromoCodeValidator` | Перевірка промокоду `validate(promo, today, subtotal)` і сума знижки `apply(promo, today, subtotal)` | BL-70, BL-80 |
| `PromoCode` (record) | Дані промокоду: код, тип (`PERCENT`/`FIXED`), значення, дата закінчення, ознаки одноразовості й використання | BL-70 |

Автоматизований набір містить 4 класи JUnit-тестів бізнес-логіки: `CartTest`, `DiscountCalculatorTest`, `PromoCodeValidatorTest`, `PromoCodeApplyTest`.

UI-тестування реалізоване за допомогою 6 класів Selenium WebDriver: `CatalogTest`, `CartUiTest`, `ProductTest`, `LoginTest`, `CheckoutTest`, `ContactTest`. Загалом набір містить 8 UI-тестів.

## Реалізовані правила (коротко)

- **BL-10.** Кількість в одному рядку 1..99; ціна > 0; артикул непорожній; інакше `IllegalArgumentException`, кошик не змінюється.
- **BL-20.** Повторне додавання того самого артикула збільшує кількість наявного рядка (сумарно не більше 99), а не створює новий рядок.
- **BL-40.** `removeItem` і `changeQty` працюють лише з наявними рядками (`NoSuchElementException`); `changeQty` приймає 1..99; `subtotal()` - сума ціна × кількість з округленням до копійок (HALF_UP); `itemCount()` - сума кількостей.
- **BL-50.** Знижка за обсяг: ≥ 2000 грн - 5 %, ≥ 5000 грн - 10 %, ≥ 10000 грн - 15 %; лише один, найвищий рівень; округлення до копійок HALF_UP.
- **BL-60.** Доставка: 0 грн, якщо сума після знижки ≥ 1500 грн, інакше 120 грн.
- **BL-70.** Промокод: 6–10 символів A–Z0–9; дата закінчення включно; одноразовий код не використаний; `PERCENT` 1..50; `FIXED` > 0 і ≤ проміжного підсумку.
- **BL-80.** `apply` повертає суму знижки: для `PERCENT` - підсумок × відсоток / 100 (HALF_UP до копійок), для `FIXED` - суму коду; для непридатного коду - `IllegalArgumentException` із причиною.

Усі суми - `BigDecimal` у гривнях, округлення до 2 знаків за правилом `RoundingMode.HALF_UP`.

Наведені правила описують очікувану поведінку за SRS. Фактичні відхилення, виявлені під час тестування, зафіксовані у трекері дефектів.

## Результати регресійного тестування - спринт 5

Повторне тестування виконано 05.12.2026 на Ubuntu з використанням OpenJDK 17 та Maven 3.9.12.

### Результати автоматизованих тестів

| Тип тестування | Усього | Passed | Failed | Errors |
|---|---:|---:|---:|---:|
| JUnit v1 | 71 | 59 | 12 | 0 |
| JUnit v2 | 71 | 67 | 4 | 0 |
| Selenium WebDriver | 8 | 7 | 0 | 1 |

Порівняння JUnit v1/v2:

- 58 тестових перевірок залишилися Passed.
- 9 перевірок перейшли з Failed у Passed.
- 3 перевірки залишилися Failed.
- 1 перевірка перейшла з Passed у Failed.

У модулі v2 виявлено новий регресійний дефект BL-60: для суми після знижки рівно 1500.00 грн нараховується доставка 120.00 грн замість 0.00 грн.

Під час виконання Selenium-тестів зафіксовано один Error у TC-005, пов'язаний із таймаутом очікування кнопки виходу. Причина потребує додаткової перевірки.

### Результати ручного тестування

| Показник | Значення |
|---|---:|
| Усього тест-кейсів | 25 |
| Passed | 17 |
| Failed | 8 |
| Blocked / Skipped | 0 |

Усі результати ручного та автоматизованого регресійного тестування внесені до журналу регресії.

### Артефакти спринту 5

- [Звіти Maven Surefire v1](surefire-v1/)
- [Звіти Maven Surefire v2](surefire-v2/)
- [Журнал регресії](regression-log.xlsx)
- [Звіт про регресійний дефект v2](defects-regression.md)
- [GitHub Issues - трекер дефектів](https://github.com/moow1x/ShopLine_FB46/issues)

Статуси дефектів оновлюються в GitHub Issues на основі результатів повторної перевірки. Підсумкові показники якості та висновок про готовність продукту до випуску формуються на основі журналу регресії, матриці простежуваності та трекера дефектів.

# Регресійні дефекти - ShopLine, спринт 5

## [module] [регресія v2] BL-60: доставка для суми 1500.00 грн коштує 120.00 грн замість 0.00 грн

**Тип:** Regression defect (v2)  
**Вимога:** BL-60  
**Severity:** Major  
**Priority:** P2  
**Статус:** New / Open  
**Виконавець перевірки:** Марченко Артем  
**Дата перевірки:** 05.12.2026

### Опис

У ShopLine v2 метод `DiscountCalculator.shippingFee()` для значення `1500.00` повертає `120.00` грн замість безкоштовної доставки `0.00` грн. Відповідно до BL-60, безкоштовна доставка застосовується, коли сума після знижки **не менша** за 1500.00 грн.

### Середовище

- ShopLine v2 (2.0.0)
- Ubuntu Linux
- OpenJDK 17.0.21.1
- Maven 3.9.12
- Maven Surefire Plugin 3.2.5

### Кроки відтворення

1. Відкрити Maven-проєкт ShopLine v2 у `docs/sprint5/`.
2. Викликати `DiscountCalculator.shippingFee(new BigDecimal("1500.00"))`.
3. Перевірити повернену суму доставки.

### Очікуваний результат

`0.00` грн - безкоштовна доставка для суми рівно 1500.00 грн.

### Фактичний результат

`120.00` грн - доставка помилково платна.

### Підтвердження регресії

Тест `DiscountCalculatorTest.shippingFeeAtThreshold(String, String)[2]`, параметри `1500.00, 0.00`:

- **v1:** Passed
- **v2:** Failed
- **JUnit:** `expected: <0.00> but was: <120.00>`

Це перехід **Passed → Failed**, отже дефект з'явився саме у v2.

### Докази

- `docs/sprint5/surefire-v1/TEST-ua.kpi.tzyapz.shopline.DiscountCalculatorTest.xml`
- `docs/sprint5/surefire-v2/TEST-ua.kpi.tzyapz.shopline.DiscountCalculatorTest.xml`
- `docs/sprint5/regression-log.xlsx`

### Вплив

Покупцям із сумою після знижки рівно 1500.00 грн помилково нараховують додаткові 120.00 грн, що порушує BL-60.

### Рекомендація

Виправити граничну умову так, щоб застосовувалося порівняння `>= 1500.00`, та повторно виконати JUnit-тест.

**GitHub Issue:** https://github.com/moow1x/ShopLine_FB46/issues/8


## [demo] [регресія v2] F-10: відхилення реєстрації покупця віком рівно 18 років

**Issue:** [#9](https://github.com/moow1x/ShopLine_FB46/issues/9)  
**Вимога:** F-10 (суміжна GUI-65)  
**Severity / Priority:** Major / P2 за матрицею  
**Статус:** Open за матрицею  
**Перевірка:** Якимчук Єгор, 05.12.2026; TC-001, Passed → Failed.

- Середовище: зовнішній демостенд Toolshop, ручна перевірка.
- Кроки: відкрити форму реєстрації, ввести валідні дані покупця і дату народження 2008-12-05 (на дату прогону рівно 18 років), надіслати форму.
- Очікування: реєстрація покупця віком 18 років допускається за SRS 1.1.
- Факт: реєстрацію відхилено з повідомленням `Customer must be 18 years old.`
- Доказ: `regression-log.xlsx`, TC-001; `traceability-matrix.xlsx`, #9. Базовий результат ручного С3 — Passed.
- Рекомендація: звірити граничну умову перевірки віку з F-10 та повторити кейс після виправлення.

## [module] BL-80: від’ємний subtotal не відхиляється

**Issue:** [#10](https://github.com/moow1x/ShopLine_FB46/issues/10)  
**Вимога:** BL-80 (суміжна BL-70)  
**Severity / Priority:** Не уточнено  
**Статус:** Open за журналом  
**Перевірка:** Марченко Артем, 05.12.2026; M20[4], Failed → Failed.

- Середовище: ізольований Java-модуль v1/v2, JUnit.
- Кроки: виконати `PromoCodeApplyTest#applyRejectsInvalidArguments[4]` із subtotal = -0.01.
- Очікування: `IllegalArgumentException`.
- Факт: очікуваний виняток не виникає на обох версіях.
- Доказ: відповідні XML `surefire-v1/TEST-ua.kpi.tzyapz.shopline.PromoCodeApplyTest.xml` і `surefire-v2/TEST-ua.kpi.tzyapz.shopline.PromoCodeApplyTest.xml`; журнал регресії.
- Класифікація: невиправлений дефект, не нова регресія v2. Рекомендація: виправити перевірку аргументів та виконати тест повторно.

## [demo] [регресія v2] F-20: немає автоматичного переходу після Login під час Checkout

**Issue:** [#11](https://github.com/moow1x/ShopLine_FB46/issues/11)  
**Вимога:** F-20 (суміжна F-110)  
**Severity / Priority:** Major / P2   
**Статус:** Open, підтверджено в GitHub.
**Перевірка:** Черватюк Євгеній, 05.12.2026; TC-019, Passed → Failed.

- Середовище: зовнішній демостенд Toolshop, Windows 11, Microsoft Edge 158.0.4370.61 (64-bit), ручне тестування.
- Кроки: у гостьовій сесії додати товар, відкрити кошик, перейти до Checkout, увійти на кроці Sign in та дочекатися переходу без додаткових кліків.
- Очікування: успішний вхід автоматично переводить користувача на Billing Address.
- Факт: після входу система залишається на Sign in; потрібен додатковий клік Proceed to checkout. Повторно підтверджено.
- Доказ: `regression-log.xlsx`, TC-019; `traceability-matrix.xlsx`, #11. WebDriver TC-019 допускає додатковий клік, тому його Passed не спростовує ручного Failed.
- Рекомендація: привести поведінку до F-20 і узгодити очікування ручного та автоматизованого сценаріїв.

Статуси, Severity та Priority наведено за даними журналу регресії, матриці простежуваності та GitHub Issue #11. Актуальні поля й коментарі GitHub Issues #8–#10 окремо не перевірено.

Issue #11 перевірено в GitHub. Опис, кроки відтворення, середовище, Severity (Major) та Priority (P2) уточнено.

Регресії demo означають зміну результату відносно С3; інтеграція Java-модуля v2 з demo не підтверджена.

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

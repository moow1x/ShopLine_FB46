# Розподіл задач · Спринт 4

**Команда:** ФБ-46, «ШопЛайн»
**Координатор:** Олександр Сидоров, скрам-майстер С4

Розподіл відновлено за [README](README.md), історією Git і [аудитом](docs/audit-sprint4.md#71-внесок-за-історією-git). Позначки №7 і №11 збережено за попередніми матеріалами. Строки вказано відносно демонстрації за [статутом команди](../team/charter.md#13-домовленності-команди).

| № | Задача | Відповідальний | Термін | Артефакт і стан |
|---|---|---|---|---|
| 1 | Підготувати Maven-проєкт і базовий WebDriver | Єгор Якимчук (ІТ) | Демо − 3 дні | [pom.xml](pom.xml) і [BaseUiTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/BaseUiTest.java) |
| 2 | Покрити додавання позицій і повторний SKU, BL-10/20 | Валентин Петренко (КТ) | Демо − 3 дні | 4 методи [CartTest.java](src/test/java/ua/kpi/tzyapz/shopline/CartTest.java), коміт [cedbf7e](https://github.com/moow1x/ShopLine_FB46/commit/cedbf7e) |
| 3 | Покрити об’ємну знижку й доставку, BL-50/60 | Артем Марченко (ТА) | Демо − 3 дні | [DiscountCalculatorTest.java](src/test/java/ua/kpi/tzyapz/shopline/DiscountCalculatorTest.java) |
| 4 | Покрити валідацію промокодів, BL-70 | Єгор Якимчук (ІТ) | Демо − 3 дні | [PromoCodeValidatorTest.java](src/test/java/ua/kpi/tzyapz/shopline/PromoCodeValidatorTest.java) |
| 5 | Покрити застосування промокодів і TC-024 | Євгеній Черватюк (АО) | Демо − 3 дні | [PromoCodeApplyTest.java](src/test/java/ua/kpi/tzyapz/shopline/PromoCodeApplyTest.java), [ContactTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/ContactTest.java) |
| 6 | Автоматизувати картку товару й перерахунок кошика, TC-012/018 | Валентин Петренко (КТ) | Демо − 3 дні | [ProductTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/ProductTest.java), [CartUiTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/CartUiTest.java) |
| 7 | Покрити зміну кількості, видалення, subtotal та itemCount за BL-40 | **Олександр Сидоров (СМ)** | Демо − 3 дні | 5 методів [CartTest.java](src/test/java/ua/kpi/tzyapz/shopline/CartTest.java), коміт [718c68c](https://github.com/moow1x/ShopLine_FB46/commit/718c68c) |
| 8 | Автоматизувати фільтрацію та пошук, TC-009/010 | Артем Марченко (ТА) | Демо − 3 дні | [CatalogTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/CatalogTest.java) |
| 9 | Автоматизувати вхід, вихід і Checkout, TC-005/006/019 | Єгор Якимчук (ІТ) | Демо − 3 дні | [LoginTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/LoginTest.java), [CheckoutTest.java](src/test/java/ua/kpi/tzyapz/shopline/ui/CheckoutTest.java), [Selenium IDE](selenium-ide/shopline.side) |
| 10 | Оновити трасованість BL і сценаріїв С3 | Артем Марченко (ТА) | Демо − 1 день | [Матриця BL](docs/coverage-matrix.md), [UI-сценарії](docs/ui-scenarios.md) |
| 11 | Зареєструвати дефекти модуля й пов’язати їх із тестами | Артем Марченко (ТА) | Демо − 1 день | [Дефекти в досьє](docs/automation-dossier.md#дефекти-модуля-v1), [ED-29 (Issue #13)](https://github.com/moow1x/ShopLine_FB46/issues/13) зареєстровано; контракт для null потребує підтвердження |
| 12 | Координувати рецензування тестових класів колегами | **Олександр Сидоров (СМ)** | Демо − 2 дні | [Журнал code review](docs/code-review.md). Очікуються підтвердження рецензентів |
| 13 | Відтворити збірку й прогін з чистого клона | Євгеній Черватюк (АО) | Демо − 1 день | [Протокол відтворення](docs/reproduction-protocol.md), [аудит](docs/audit-sprint4.md) |
| 14 | Звести прогін, досьє та матеріали демонстрації | Валентин Петренко (КТ) | Демо − 1 день | [Surefire](docs/surefire-summary.md), [досьє](docs/automation-dossier.md) |
| 15 | Звести дошку задач і провести ретроспективу | **Олександр Сидоров (СМ)** | Дошка — під час планування, ретро — після демо | Дошку відновлено за артефактами. Протокол ретро С4 очікує підтвердження команди |

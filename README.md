# boardgame-store

Backend магазину настільних ігор на Spring Boot 3.4.13, Java 21 і Maven.

## Ендпоїнти

| Метод | Шлях | Призначення |
| --- | --- | --- |
| `GET` | `/api/board-games` | перелік карток ігор |
| `GET` | `/api/board-games?genre=Стратегія` | фільтр за жанром |
| `GET` | `/api/board-games/page` | пагінація, фільтр і сортування |
| `GET` | `/api/board-games/discounted` | знижки з представлення БД |
| `GET` | `/api/board-games/discounted/page` | пагінація знижок |
| `GET` | `/api/board-games/search?q=...` | повнотекстовий пошук PostgreSQL |
| `GET` | `/api/board-games/count?genre=...` | підрахунок через функцію БД |
| `GET` | `/api/board-games/{id}` | гра з повними деталями |
| `GET` | `/api/board-games/{id}/reviews` | відгуки гри з MongoDB |
| `POST` | `/api/board-games/{id}/reviews` | додати відгук, `201` або `404` |
| `POST` | `/api/reviews/{reviewId}/replies` | додати вкладену відповідь, `201` або `404` |
| `GET` | `/api/reviews/by-reply-author?author=...` | відгуки, що мають відповідь цього автора |
| `DELETE` | `/api/reviews/{reviewId}` | видалити відгук, `204` або `404` |
| `POST` | `/api/board-games` | створення гри, `201` |
| `PUT` | `/api/board-games/{id}` | оновлення гри, `200` або `404` |
| `DELETE` | `/api/board-games/{id}` | видалення гри, `204` або `404` |

## Тестування та обробка помилок

- `BoardGameServiceImplTest` ізолює сервіс через `mock(BoardGameRepository.class)` і перевіряє пошук, фільтр, створення, оновлення та видалення.
- `BoardGameControllerTest` використовує `@WebMvcTest` + `MockMvc` + `jsonPath`: перевіряє тіло відповіді, код `201`, структурований `404` і `400`.
- Вхідний `BoardGameRequest` валідується анотаціями Jakarta Validation; контролер позначає тіло `@Valid`.
- `GlobalExceptionHandler` повертає єдиний формат `ErrorResponse(status, error, message, details)` для `404` і помилок валідації.
- Приклади запитів — у `requests.md`.

### Звіт про покриття тестами (ПЗ 1.5)

Покрито модульними тестами сервісу (`BoardGameServiceImplTest`, Mockito): пошук за id,
`404` для неіснуючої гри, перелік з фільтром і без, створення з призначенням `id`,
оновлення наявної/неіснуючої гри, видалення наявної/неіснуючої гри.

Покрито інтеграційними тестами контролера (`BoardGameControllerTest`, `@WebMvcTest` +
`MockMvc`): `GET` переліку та фільтр за жанром, `GET /{id}` (`200`/структурований `404`),
`POST` (`201`), валідація (`400` з `details`), `PUT` (`200`/`404`), `DELETE` (`204`/`404`).

Не покрито навмисно: помилки `500` і некоректний JSON (Malformed JSON) — це загальні
механізми Spring MVC, а не бізнес-логіка застосунку; їх перевірка не входить до ПЗ 1.5.

## База даних (ПЗ 2.1–2.2)

- PostgreSQL 16 піднімається через `docker compose up -d postgres`.
- Hibernate працює з `ddl-auto: validate`: схему створює Liquibase, а не Hibernate.
- Міграції лежать у `src/main/resources/db/changelog/`:
  - `001-create-board-games.yaml` — таблиця `board_games`;
  - `002-seed-board-games.yaml` — перші 12 ігор;
  - `003-view-and-function.yaml` — представлення `board_games_discounted` і функція `count_board_games_by_genre(text)`;
  - `004-seed-more-board-games.yaml` — ще 12 ігор (усього 24) і `restart with 25` для identity;
  - `005-fts-search-vector.yaml` — колонка `search_vector tsvector`, GIN-індекс і тригер оновлення.
- Файли changeSet-ів не можна редагувати після застосування: Liquibase зберігає контрольні суми й падає з `checksum mismatch`. Зміни оформлюються новим changeSet-ом.
- Інтеграційні тести піднімають власні PostgreSQL і MongoDB через Testcontainers, тому локальні БД для `./mvnw test` не потрібні.

## Повнотекстовий пошук і MongoDB (ПЗ 2.4)

- FTS: `search_vector` заповнюється з `title` + `description` через `to_tsvector('simple', ...)`, оновлюється тригером; пошук іде нативним запитом із `plainto_tsquery` та `ts_rank`.
- Пошук шукає **за словами**, а не підрядком: `Catan` знаходиться, `Cat` — ні; кілька слів у запиті звужують результат (логічне «І»).
- Відгуки зберігаються в MongoDB (`reviews`), бо це гнучкі документи; ігри лишаються в PostgreSQL — polyglot persistence.
- Між сховищами немає зовнішнього ключа: сервіс відгуків сам перевіряє існування гри в PostgreSQL і повертає `404`.
- Векторний пошук `pgvector` — оглядово, у межах ПЗ 2.4 не реалізовувався.

### Чому відгуки в MongoDB, а не в PostgreSQL (ПЗ 2.6)

- Відгук — це **гнучкий документ**: текст, рейтинг, автор, час, а згодом можливі фото, реакції чи вкладені відповіді. У Mongo таку структуру можна розширювати без міграцій і без окремих таблиць/`JOIN`.
- Каталог ігор має стабільну схему й реляційні запити (фільтри, пагінація, FTS, VIEW, функції), тому він лишається в PostgreSQL.
- Відгуки мають **власний життєвий цикл** і пишуться/читаються незалежно від каталогу; для них не потрібні транзакції між багатьма сутностями.
- Це **polyglot persistence**: кожен тип даних зберігається там, де його зручніше обробляти.
- Зв'язок `Review.gameId` → `BoardGame.id` — **не зовнішній ключ БД**, а звичайне поле. Узгодженість забезпечує код: сервіс відгуків перевіряє існування гри в PostgreSQL перед створенням документа (`404`, якщо гри немає).
- CRUD: `GET`/`POST` під-ресурсу `/api/board-games/{id}/reviews` і `DELETE /api/reviews/{reviewId}`; видалення неіснуючого відгуку повертає `404`.
- **Вкладені документи (`replies`)**: відповіді на відгук лежать масивом усередині того самого документа `Review`, а не в окремій колекції чи таблиці. Це показує ключову перевагу документної моделі — вкладену структуру зберігають одним документом без `JOIN`. Додаються через `POST /api/reviews/{reviewId}/replies` (`201` або `404`).
- **Запит за вкладеним полем**: похідний метод `findByRepliesAuthorIgnoreCase` знаходить відгуки, у яких є відповідь певного автора; назовні — `GET /api/reviews/by-reply-author?author=...`. Spring Data MongoDB сам будує запит за шляхом `replies.author`.

## Тести репозиторію (ПЗ 2.5)

- `BoardGameJpaRepositoryDataJpaTest` — `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = NONE)` + Testcontainers PostgreSQL: перевіряє пагінацію (25 записів, `size=10`), фільтр за жанром і FTS (слово `Catan` знаходиться, підрядок `Cat` — ні). Окремий тест `search_ordersByRelevance_tsRank` перевіряє, що релевантніший запис (слово частіше) стоїть вище — тобто `ts_rank` справді впорядковує результати.
- Тести автономні: `@DataJpaTest` відкочує транзакцію, а `@BeforeEach` прибирає стартовий сід у межах транзакції, тож кожен тест бачить лише власні дані.
- N+1 у поточній моделі відсутній: `BoardGame` не має JPA-зв'язків, лише скалярні поля. Якби з'явився зв'язок (наприклад, `Publisher`), його слід було б підвантажувати через `@EntityGraph(attributePaths = ...)` або `fetch join`.

## Запуск

```bash
docker compose up -d postgres mongo
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

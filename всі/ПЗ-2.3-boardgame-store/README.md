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
| `GET` | `/api/board-games/count?genre=...` | підрахунок через функцію БД |
| `GET` | `/api/board-games/{id}` | гра з повними деталями |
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
  - `004-seed-more-board-games.yaml` — ще 12 ігор (усього 24) і `restart with 25` для identity.
- Файли changeSet-ів не можна редагувати після застосування: Liquibase зберігає контрольні суми й падає з `checksum mismatch`. Зміни оформлюються новим changeSet-ом.
- Інтеграційні тести піднімають власний PostgreSQL через Testcontainers, тому локальна БД для `./mvnw test` не потрібна.

## Запуск

```bash
docker compose up -d postgres
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

# boardgame-store

Backend магазину настільних ігор на Spring Boot 3.4.13, Java 21 і Maven.

## Ендпоїнти

| Метод | Шлях | Призначення |
| --- | --- | --- |
| `GET` | `/api/board-games` | перелік карток ігор |
| `GET` | `/api/board-games?genre=Стратегія` | фільтр за жанром |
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

## Запуск

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

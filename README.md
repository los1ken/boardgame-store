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

## Запуск

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test
```

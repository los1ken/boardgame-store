# Приклади запитів

## Перелік настільних ігор

```bash
curl http://localhost:8080/api/board-games
```

## Фільтр за жанром

```bash
curl "http://localhost:8080/api/board-games?genre=Стратегія"
```

## Одна гра з повними деталями

```bash
curl http://localhost:8080/api/board-games/1
```

## Створення гри — очікується статус `201`

```bash
curl -i -X POST http://localhost:8080/api/board-games \
  -H "Content-Type: application/json" \
  -d '{"publisher":"Мафа","price":999.00,"minPlayers":2,"maxPlayers":4,"playingMinutes":30,"complexity":1.50,"imageUrl":"/images/mafia.jpg","description":"Гра на дедукцію","title":"Мафія","genre":"Дедукція"}'
```

## Оновлення гри — очікується статус `200` або `404`

```bash
curl -i -X PUT http://localhost:8080/api/board-games/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Catan (оновлено)","publisher":"Kosmos","price":1999.00,"minPlayers":3,"maxPlayers":4,"playingMinutes":90,"complexity":2.50,"imageUrl":"/images/catan.jpg","description":"Оновлений опис","genre":"Стратегія"}'
```

## Видалення гри — очікується статус `204` або `404`

```bash
curl -i -X DELETE http://localhost:8080/api/board-games/2
```

## Неіснуюча гра — очікується статус `404`

```bash
curl -i http://localhost:8080/api/board-games/999
```

## Пагінація з фільтром і сортуванням — дві різні сторінки

```bash
curl "http://localhost:8080/api/board-games/page?page=0&size=5&sort=price&direction=asc&genre=Стратегія"
curl "http://localhost:8080/api/board-games/page?page=1&size=5&sort=price&direction=asc&genre=Стратегія"
```

Відповідь містить `content`, `page`, `size`, `totalElements`, `totalPages`.

## Знижки з представлення `board_games_discounted`

```bash
curl http://localhost:8080/api/board-games/discounted
curl "http://localhost:8080/api/board-games/discounted/page?page=0&size=5&sort=price&direction=asc"
```

## Кількість ігор жанру через функцію БД

```bash
curl "http://localhost:8080/api/board-games/count?genre=Стратегія"
```

## Повнотекстовий пошук (PostgreSQL FTS)

```bash
curl "http://localhost:8080/api/board-games/search?q=Catan"
curl "http://localhost:8080/api/board-games/search?q=стратегія"
```

## Відгуки в MongoDB

```bash
# перелік відгуків (найновіші спершу)
curl http://localhost:8080/api/board-games/1/reviews

# створення відгуку — очікується 201, або 404 якщо гри немає
curl -i -X POST http://localhost:8080/api/board-games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Олена","rating":5,"text":"Чудова гра для компанії!"}'

# некоректний рейтинг — очікується 400
curl -i -X POST http://localhost:8080/api/board-games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"author":"Олена","rating":9,"text":"Текст"}'

# видалення відгуку — очікується 204, повторне — 404
curl -i -X DELETE http://localhost:8080/api/reviews/<reviewId>
```

## Вкладені відповіді на відгук (MongoDB)

```bash
# додати відповідь усередину документа відгуку — очікується 201
# (у відповіді буде масив replies зі щойно доданим елементом)
curl -i -X POST http://localhost:8080/api/reviews/<reviewId>/replies \
  -H "Content-Type: application/json" \
  -d '{"author":"Іван","text":"Погоджуюсь, гра чудова!"}'

# неіснуючий відгук — очікується 404
curl -i -X POST http://localhost:8080/api/reviews/does-not-exist/replies \
  -H "Content-Type: application/json" \
  -d '{"author":"Іван","text":"Текст"}'

# порожній автор — очікується 400
curl -i -X POST http://localhost:8080/api/reviews/<reviewId>/replies \
  -H "Content-Type: application/json" \
  -d '{"author":" ","text":"Текст"}'

# перелік відгуків показує вкладені replies
curl http://localhost:8080/api/board-games/1/reviews

# запит за вкладеним полем: відгуки, де є відповідь автора (без урахування регістру)
curl "http://localhost:8080/api/reviews/by-reply-author?author=Іван"
```

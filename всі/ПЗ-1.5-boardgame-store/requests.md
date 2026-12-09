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

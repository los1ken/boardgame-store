# Приклади запитів

Перелік настільних ігор:

```bash
curl http://localhost:8080/api/board-games
```

Одна гра з повними деталями:

```bash
curl http://localhost:8080/api/board-games/1
```

Неіснуюча гра — очікується статус `404`:

```bash
curl -i http://localhost:8080/api/board-games/999
```

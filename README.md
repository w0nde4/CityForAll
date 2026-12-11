# AccessMap — бэкенд + инструменты для отладки

## Структура репозитория

```
accessmap/                  # Java-бэкенд (Spring Boot)
  Dockerfile
  pom.xml
  src/main/java/.../
    common/                 # общая инфраструктура (геометрия, базовые сущности, ошибки, CORS)
    dictionary/             # 5 справочников (curb_height, road_surface, entrance_type,
                             # crossing_type, tactile_tile_condition) — одним généric-механизмом
    ramp/                   # фича "съезд" — entity/dto/mapper/repository/service/controller
    road/                   # фича "дорога" — та же структура
    crossing/                # фича "переход" — та же структура
  src/main/resources/
    application.yml
    db/migration/V1__init.sql   # Flyway: схема + сиды справочников
    db/migration/V2..V7         # условные поля, тактильная плитка, рельсы,
                                # комментарий, updated_at, фото

postman/
  AccessMap API.postman_collection.json
  AccessMap Local.postman_environment.json

docker-compose.yml          # бэк, смотрит на БД по DB_URL (для серверной БД)
docker-compose.local.yml    # оверлей: + локальный Postgres/PostGIS
.env.example                # шаблон переменных для серверной БД
```

## Что нужно установить

- **JDK 21** — если планируешь запускать бэк без Docker, из IDE (`java -version`).
- **Docker Desktop** — для сборки и запуска через docker-compose (включает Docker Compose).
- **Postman** (десктоп-версия, не веб) — ручной клиент для проверки эндпоинтов.
- **DBeaver** — просмотр данных в БД (подключение к серверному Postgres).
- IDE с поддержкой Java/Maven (IntelliJ IDEA Community — самый безболезненный вариант).

## Запуск

### Вариант А — бэк локально из IDE, база на сервере

1. В `accessmap/src/main/resources/application.yml` ничего не трогать — значения по умолчанию перекрываются переменными окружения.
2. Задай переменные окружения `DB_URL`, `DB_USER`, `DB_PASSWORD` (в IDE — Run Configuration → Environment variables) под сервер.
3. Запусти `AccessMapApplication` или `./mvnw spring-boot:run`.
4. При старте Flyway сам накатит схему и справочники — руками ничего создавать не нужно.

### Вариант Б — всё в Docker, база на сервере

1. Скопируй `.env.example` → `.env`, заполни данными сервера.
2. `docker compose up --build`

### Вариант В — полностью локально (без сервера), для экспериментов

```
docker compose -f docker-compose.yml -f docker-compose.local.yml up --build
```
Поднимет и бэк, и локальный Postgres+PostGIS с чистой схемой.

## Проверка (Postman → DBeaver)

1. Импортируй `postman/AccessMap API.postman_collection.json` и `AccessMap Local.postman_environment.json` в Postman.
2. Выбери окружение "AccessMap Local", при необходимости поправь `baseUrl`.
3. Отправь `Ramp → Create ramp` — ожидай `201` и `id` в ответе (id сам сохранится в переменную `rampId` для следующих запросов).
4. В DBeaver: `SELECT id, ST_AsText(location), curb_height, road_access FROM ramp;` — убедись, что запись появилась.

## Как добавить новую фичу (например, "island" — островок безопасности)

Скопируй структуру `road/` (7 файлов: Entity, dto/Create*Request, dto/*Response, Mapper, Repository, Service+Impl, Controller), переименуй, впиши свои поля и таблицу в новую Flyway-миграцию `V2__island.sql`. Общий код (`common/`, `dictionary/`) трогать не нужно.

## Как добавить новый справочник

1. `@Entity @Table(name="...")` — класс-пустышка, `extends AbstractDictionaryEntity` (см. `CurbHeightVariant`).
2. Repository — одна строка, `extends DictionaryRepository<НоваяСущность>`.
3. Одна строка в `DictionaryTypeRegistry` — регистрируешь slug для URL.
4. Таблица + сиды — в Flyway-миграции.

Эндпоинт `/api/dictionaries/{slug}` появится сам — отдельный контроллер не нужен.

## Что добавлено в API (эпик «Точки на карте»)

- **PUT `/api/ramps/{id}`**, **`/api/roads/{id}`**, **`/api/crossings/{id}`** — полная замена
  (тело то же, что у POST). `created_at`/`created_by` не меняются, `updated_at`/`updated_by`
  проставляются автоматически.
- **`GET /api/ramps?bbox=minLon,minLat,maxLon,maxLat`** (и road/crossing) — только точки
  в видимой области карты. Без `bbox` — прежняя выдача.
- **Фото**: `POST /api/photos` (multipart: `file`, `object_type`, `object_id`),
  `GET /api/photos/{id}` (файл), `GET /api/photos?object_type=&object_id=` (метаданные),
  `DELETE /api/photos/{id}`. JPEG/PNG/WebP, до 10 МБ, до 5 фото на объект; при удалении
  объекта фото удаляются вместе с ним.
- **SSE**: `GET /api/events` — поток `{"type":"ramp","action":"created|updated|deleted","id":5}`.
  Событие уходит только после коммита транзакции, раз в 25 секунд — heartbeat.
- **Справочник** `GET /api/dictionaries/rail-crossing-quality`.
- **Комментарий**: поле `comment` (до 1000 символов) во всех трёх типах объектов;
  пустая строка сохраняется как `null`.

### Фото на диске

Каталог задаётся `APP_PHOTOS_DIR` (по умолчанию `./data/photos`). В Docker это volume
`photos:/data/photos` — иначе фото пропадут при пересоздании контейнера.
Файлы называются UUID.ext, оригинальное имя не используется; для JPEG/PNG EXIF вырезается
перекодированием.

### Проверка SSE

```bash
curl -N http://localhost:8080/api/events
# в другом терминале создайте/измените/удалите точку — в потоке появится событие
```

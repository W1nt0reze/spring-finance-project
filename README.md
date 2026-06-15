# Family Finance Platform

Backend-система для учета личных и семейных финансов на Spring Boot.

Проект позволяет регистрировать пользователей, входить по JWT, создавать финансовые группы, добавлять категории доходов/расходов, фиксировать операции и строить отчет за период.

## Архитектура

Проект сделан как микросервисная система из трех Spring Boot сервисов:

| Сервис | Порт | Назначение |
| --- | --- | --- |
| `auth-service` | `8081` | регистрация, вход, выдача JWT, информация о текущем пользователе |
| `finance-service` | `8082` | группы, категории, операции, проверка доступа к финансовым данным |
| `report-service` | `8083` | страница интерфейса, отчеты, CSV-выгрузка |

Базы данных:

| База | Порт на компьютере | Назначение |
| --- | --- | --- |
| `auth-db` | `5433` | пользователи |
| `finance-db` | `5434` | группы, категории, операции |

Межсервисное взаимодействие реализовано через REST. JWT-токен, полученный в `auth-service`, используется для доступа к `finance-service` и `report-service`.

## Технологии

- Java 17
- Spring Boot 3
- Spring MVC
- Spring Security
- JWT
- Spring Data JPA
- PostgreSQL
- Flyway
- Bean Validation
- Swagger/OpenAPI
- Docker Compose
- Maven

## Запуск через Docker

Из корня проекта:

```powershell
docker compose up --build
```

Если образы уже собраны:

```powershell
docker compose up
```

Если нужно пересобрать только сервисы, которые чаще меняются:

```powershell
docker compose build finance-service report-service --progress=plain
docker compose up -d --no-deps --force-recreate finance-service report-service
```

Остановить проект:

```powershell
docker compose down
```

Полностью удалить данные БД:

```powershell
docker compose down -v
```

## Адреса

UI:

```text
http://localhost:8083/
```

Swagger:

```text
http://localhost:8081/swagger-ui.html
http://localhost:8082/swagger-ui.html
http://localhost:8083/swagger-ui.html
```

## Как проверить работу через UI

1. Открыть `http://localhost:8083/`.
2. Зарегистрироваться или войти.
3. Создать категорию, например `Еда`, тип `Расход`.
4. Добавить операцию:
   - сумма: `500`;
   - дата: текущая;
   - категория: выбрать созданную категорию.
5. Нажать `Собрать отчет`.
6. При необходимости нажать `Скачать CSV`.

Для группового учета:

1. Создать группу.
2. Создать категорию и выбрать эту группу.
3. Добавить операцию с групповой категорией.
4. В отчете выбрать эту группу.

## Основные API

`auth-service`:

- `POST /api/auth/register` - регистрация
- `POST /api/auth/login` - вход
- `GET /api/auth/me` - текущий пользователь

`finance-service`:

- `GET /api/groups` - список групп пользователя
- `POST /api/groups` - создать группу
- `POST /api/groups/{groupId}/members` - добавить участника
- `GET /api/categories` - список категорий
- `POST /api/categories` - создать категорию
- `GET /api/transactions` - список операций
- `POST /api/transactions` - создать операцию

`report-service`:

- `GET /api/reports/summary` - отчет
- `GET /api/reports/export` - CSV-выгрузка

## Переменные окружения

| Переменная | Назначение |
| --- | --- |
| `SPRING_DATASOURCE_URL` | JDBC URL базы данных |
| `SPRING_DATASOURCE_USERNAME` | пользователь БД |
| `SPRING_DATASOURCE_PASSWORD` | пароль БД |
| `APP_JWT_SECRET` | секрет для подписи JWT |
| `APP_JWT_EXPIRATION_MINUTES` | время жизни токена |
| `FINANCE_SERVICE_URL` | адрес `finance-service` для `report-service` |

В `docker-compose.yml` уже указаны значения для локального запуска.

## Что реализовано по ТЗ

- регистрация и авторизация;
- JWT;
- разделение на микросервисы;
- роли и участники групп;
- личные и групповые категории;
- доходы и расходы;
- отчеты за период;
- CSV-выгрузка;
- проверка доступа к личным и групповым данным;
- Bean Validation;
- централизованная обработка ошибок;
- миграции Flyway;
- Swagger/OpenAPI;
- Docker Compose.

## Тесты

Запуск тестов:

```powershell
mvn test
```

В проекте есть тесты для JWT, проверки доступа к операциям, категорий и построения отчетов.

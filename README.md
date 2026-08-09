# Авторизация МДЛП (учебный пример)

Простой Spring Boot-пример двухэтапной авторизации в API МДЛП системы маркировки «Честный ЗНАК».

Проект не отправляет реальные HTTP-запросы. Вместо сети используется `FakeMdlpAuthClient`, который повторяет процесс из документации:

1. `POST /api/v1/auth` — получить одноразовый код.
2. `POST /api/v1/token` — обменять код на ключ сессии.
3. `GET /api/v1/auth/logout` — завершить сессию.
4. Для защищённых методов использовать заголовок `Authorization: token <token>`.

## Какие разделы документации использованы

- `3.1. Доступ к методам интерфейса` — формат заголовка `Authorization: token <token_id>`.
- `3.1.1. Ограничения по использованию методов аутентификации и авторизации` — `life_time` и жизненный цикл сессии.
- `4.5. Установка защищенного соединения к API по TLS` — адрес песочницы `https://api.sb.mdlp.crpt.ru`.
- `4.6. Формат электронной цифровой подписи` — откреплённая `PKCS7` в `BASE64` для `SIGNED_CODE`.
- `4.15. AuthType` — типы аутентификации `PASSWORD` и `SIGNED_CODE`.
- `6.2. Аутентификация и авторизация пользователей` — методы `/auth`, `/token`, `/auth/logout`.

## Контур

В конфигурации зафиксирована песочница:

```text
https://api.sb.mdlp.crpt.ru
```

Реальные запросы в неё не отправляются.

## Что реализовано

- `MdlpAuthorizationService` — сценарий authorize + logout.
- `FakeMdlpAuthClient` — учебный клиент без сети.
- `FakeCodeSigner` — учебная подпись для `SIGNED_CODE`.
- `AuthDemoRunner` — вывод результата в консоль при старте.
- `AuthController` — локальные demo-эндпоинты:
  - `POST /demo/mdlp/auth/token`
  - `POST /demo/mdlp/auth/logout`

## Пошаговый запуск

### 1. Требования

- Java 11
- Maven

Проверка Java:

```powershell
java -version
```

Если нужно явно указать Java 11:

```powershell с примером пути
$env:JAVA_HOME="C:\Users\smirn\.jdks\jbr_dcevm-11.0.16"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

### 2. Перейти в проект

```powershell с примером пути
cd C:\Users\smirn\test_mdlp
```

### 3. Запустить тесты

Если Maven пытается ходить в недоступный Nexus:

```powershell
mvn -s .\empty-settings.xml -gs .\empty-settings.xml test
```

Обычный вариант:

```powershell
mvn test
```

Ожидаемый результат: все тесты зелёные.

### 4. Запустить приложение

```powershell
mvn -s .\empty-settings.xml -gs .\empty-settings.xml spring-boot:run
```

Или после сборки:

```powershell
mvn -s .\empty-settings.xml -gs .\empty-settings.xml clean package
java -jar target\test_mdlp-1.0-SNAPSHOT.jar
```

В логах должны появиться:

- endpoints `/auth`, `/token`, `/auth/logout`
- полученный fake session token
- `life_time`
- пример `Authorization: token ...`
- сообщение о закрытии сессии через logout

### 5. Проверить REST-эндпоинты

В отдельном терминале:

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/demo/mdlp/auth/token

Invoke-RestMethod `
  -Method Post `
  -Uri http://localhost:8080/demo/mdlp/auth/logout `
  -Headers @{ Authorization = "token <token_from_previous_response>" }
```

Для logout нужен уже полученный токен в заголовке `Authorization: token <token>`.

### 6. Отключить demo-runner

Если нужно просто поднять сервис без автоматической авторизации при старте:

```powershell
java -jar target\test_mdlp-1.0-SNAPSHOT.jar --mdlp.demo.enabled=false
```

## Postman
В корень проекта добавлена папка postman, содержащая коллекцию запросов (2 шт.) и файл c environment для удобства ручных вызовов (например, если выключен demo-runner).
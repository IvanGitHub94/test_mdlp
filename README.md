# MDLP Auth Example

Учебный Spring Boot-пример двухэтапной авторизации для API МДЛП системы маркировки `"Честный ЗНАК"`.

По умолчанию проект не отправляет реальные HTTP-запросы. Вместо этого используются заменяемые fake-реализации, которые повторяют процесс из документации:

1. `POST /api/v1/auth` — получение одноразового кода авторизации.
2. `POST /api/v1/token` — обмен кода на ключ сессии.
3. `Authorization: token <token>` — формат заголовка для последующих защищённых вызовов.

## Использованные Разделы Документации

- `3.1. Доступ к методам интерфейса` — заголовок `Authorization: token <token_id>`.
- `3.1.1. Ограничения по использованию методов аутентификации и авторизации` — `life_time`, простой сессии и ограничения повторных вызовов.
- `4.5. Установка защищенного соединения к API по TLS` — адреса продуктового и тестового контуров.
- `4.6. Формат электронной цифровой подписи` — требования к откреплённой `PKCS7`-подписи в `BASE64`.
- `4.15. AuthType` — варианты `PASSWORD` и `SIGNED_CODE`.
- `6.2. Аутентификация и авторизация пользователей` — методы `/auth`, `/token`, `/auth/logout`.

## Контуры API

Тестовый контур `"Песочница"`:

- резиденты: `https://api.sb.mdlp.crpt.ru`
- нерезиденты: `https://nrz.api.sb.mdlp.crpt.ru`

Промышленный контур:

- резиденты: `https://api.mdlp.crpt.ru`
- нерезиденты: `https://nrz.api.mdlp.crpt.ru`

В проекте по умолчанию активен профиль `sandbox`.

Переключение на промышленный контур:

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## Архитектура

Основная логика находится в `MdlpAuthorizationService`.

Заменяемые контракты:

- `MdlpAuthClient` — клиент методов МДЛП.
- `CodeSigner` — подпись одноразового кода для `SIGNED_CODE`.

Текущие реализации:

- `FakeMdlpAuthClient` — не ходит в сеть, возвращает коды и токены из примеров документации.
- `FakeCodeSigner` — возвращает учебную `BASE64`-строку вместо реальной КриптоПро-подписи.

Точки будущего расширения:

- `HttpMdlpAuthClient` уже добавлен как реализация `MdlpAuthClient` для реальной отправки запросов.
- `CryptoProCodeSigner` уже выделен как место для настоящей откреплённой `PKCS7`-подписи в `BASE64`.

## Режимы Клиента

По умолчанию используется безопасный режим без сети:

```yaml
mdlp:
  api:
    client-mode: fake
```

В этом режиме активен `FakeMdlpAuthClient`.

Для реальной отправки запросов включаем HTTP-режим:

```yaml
mdlp:
  api:
    client-mode: http
```

Или через командную строку:

```shell
mvn spring-boot:run -Dspring-boot.run.arguments=--mdlp.api.client-mode=http
```

При активном профиле `sandbox` реальные запросы будут уходить в песочницу:

```text
https://api.sb.mdlp.crpt.ru/api/v1/auth
https://api.sb.mdlp.crpt.ru/api/v1/token
```

Для промышленного контура:

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=prod -Dspring-boot.run.arguments=--mdlp.api.client-mode=http
```

Тогда endpoints будут строиться от:

```text
https://api.mdlp.crpt.ru
```

Реальный HTTP-режим требует корректных учетных данных, доступности контура МДЛП и выполнения требований к TLS/сертификатам из документации.

### TLS Для Песочницы

При проверке реального подключения к `https://api.sb.mdlp.crpt.ru` обычный JDK 11 может завершить handshake ошибками:

```text
PKIX path building failed
NoSuchAlgorithmException: 1.2.643.7.1.1.3.2 Signature not available
Unknown authType: GR3410_2012_256
```

Для песочницы недостаточно только переключить `client-mode=http`. Нужно в совокупности:

- запустить приложение на Java 11;
- подключить CryptoPro JCP/JTLS jar-файлы во внешний classpath;
- использовать truststore с тестовыми сертификатами CryptoPro и сертификатами цепочки `api.sb.mdlp.crpt.ru`;
- включить JTLS, `GostTLS`, `GostX509`, `RevCheck` и CRLDP.

В проекте уже подготовлен truststore:

```text
certs\mdlp-sandbox-truststore.jks
```

## Запуск На Другой Машине

### Что Нужно Скопировать

Минимальный набор для запуска без пересборки:

- `target\test_mdlp-1.0-SNAPSHOT.jar`;
- папку `certs`;
- папку с установленным или распакованным CryptoPro JCP/JTLS, где находятся `*.jar`.

Если проект нужно собирать на другой машине, дополнительно нужны исходники, Maven и Java 11.

### Проверить Java 11

PowerShell:

```powershell с примером пути
$env:JAVA_HOME="C:\Users\smirn\.jdks\jbr_dcevm-11.0.16"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
java -version
```

### Собрать Проект

Если Maven настроен на недоступный Nexus, использовать `empty-settings.xml`:

```powershell
mvn -s .\empty-settings.xml -gs .\empty-settings.xml clean package
```

Ожидаемый результат:

```text
BUILD SUCCESS
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
```

### Запустить Fake-Режим Без Сети

Этот режим не требует CryptoPro и не отправляет запросы в МДЛП:

```powershell
java -jar target\test_mdlp-1.0-SNAPSHOT.jar
```

### Запустить Реальную Песочницу

В переменной `$jcpDir` указать путь к папке CryptoPro JCP/JTLS на конкретной машине:

```powershell с примерами путей
$env:JAVA_HOME="C:\Users\smirn\.jdks\jbr_dcevm-11.0.16"
$env:Path="$env:JAVA_HOME\bin;$env:Path"

$jcpDir="C:\Users\smirn\Desktop\TEST_SOLOPHARM\jcp-2.0.47159-A-6045c6d4\jcp-2.0.47159-A-6045c6d4"
$jcpCp=(Get-ChildItem $jcpDir -Recurse -Filter "*.jar" | ForEach-Object { $_.FullName }) -join ";"
$cp="target\test_mdlp-1.0-SNAPSHOT.jar;$jcpCp"

java "-Djavax.net.ssl.trustStore=certs\mdlp-sandbox-truststore.jks" "-Djavax.net.ssl.trustStorePassword=changeit" "-Djavax.net.ssl.trustStoreType=JKS" "-Dmdlp.ssl.provider=JTLS" "-Dmdlp.ssl.protocol=GostTLS" "-Dmdlp.ssl.trust-manager-algorithm=GostX509" "-Dmdlp.ssl.trust-manager-provider=JTLS" "-Dhttps.default.protocol=GostTLS" "-Dtls_prohibit_disabled_validation=false" "-Dcom.sun.security.enableCRLDP=true" -cp $cp org.springframework.boot.loader.JarLauncher --spring.profiles.active=sandbox --mdlp.api.client-mode=http
```

Важно: для такого запуска используется `-cp`, а не `-jar`. Если запустить через `-jar`, Java проигнорирует внешний classpath с CryptoPro jar-файлами.

### Запустить С Реальными Credentials

Передайте реальные значения песочницы через аргументы:

```powershell
java "-Djavax.net.ssl.trustStore=certs\mdlp-sandbox-truststore.jks" "-Djavax.net.ssl.trustStorePassword=changeit" "-Djavax.net.ssl.trustStoreType=JKS" "-Dmdlp.ssl.provider=JTLS" "-Dmdlp.ssl.protocol=GostTLS" "-Dmdlp.ssl.trust-manager-algorithm=GostX509" "-Dmdlp.ssl.trust-manager-provider=JTLS" "-Dhttps.default.protocol=GostTLS" "-Dtls_prohibit_disabled_validation=false" "-Dcom.sun.security.enableCRLDP=true" -cp $cp org.springframework.boot.loader.JarLauncher --spring.profiles.active=sandbox --mdlp.api.client-mode=http --mdlp.api.client-id="REAL_CLIENT_ID" --mdlp.api.client-secret="REAL_CLIENT_SECRET" --mdlp.api.user-id="REAL_USER_ID" --mdlp.api.password="REAL_PASSWORD" --mdlp.api.auth-type=PASSWORD
```

Если credentials неверные или используются учебные значения из документации, приложение должно дойти до API песочницы и получить прикладную ошибку:

```json
{
  "error_code": "api.authentication.error",
  "error_description": "Ошибка при выполнении операции: Проверьте аутентификационные данные"
}
```

Это диагностический результат: он означает, что Java, CryptoPro, TLS, endpoint и JSON-запрос настроены корректно, а проблема только в доступах.

Если credentials верные, ожидаемый успешный сценарий такой:

1. `POST /api/v1/auth` возвращает одноразовый `code`.
2. `POST /api/v1/token` возвращает настоящий session token.
3. В ответе будет `token` и `life_time`.
4. Этот token нужно использовать в последующих запросах как `Authorization: token <token>`.

### Частые Ошибки При Запуске

`UnsupportedClassVersionError class file version 55.0` означает, что приложение запущено на Java 8. Нужно Java 11.

`ClassNotFoundException: ru.CryptoPro.JCP.JCP` означает, что CryptoPro JCP jar-файлы не попали в `$cp`.

`NoSuchProviderException: no such provider: RevCheck` означает, что в classpath нет `JCPRevCheck` или провайдер не зарегистрирован.

`PKIX path building failed` означает, что не хватает сертификатов в `certs\mdlp-sandbox-truststore.jks` или не включён `GostX509`.

`api.authentication.error` означает, что запрос дошёл до песочницы, но credentials неверные.

## КриптоПро

Реальная интеграция с КриптоПро в этом примере не выполняется, но архитектурно она заложена.

Для production-реализации `SIGNED_CODE` нужно заменить `FakeCodeSigner` на реализацию, которая:

- принимает одноразовый `code`;
- подписывает его сертификатом пользователя;
- формирует откреплённую `PKCS7`-подпись;
- возвращает подпись в `BASE64`.

Документация также указывает, что для тестового контура нужно добавить тестовый корневой сертификат КриптоПро в доверенное хранилище.

## Запуск

Требуется Java 11. Если Maven запускается под другой Java, укажите `JAVA_HOME` перед запуском:

```shell с примером пути
set JAVA_HOME=C:\Users\smirn\.jdks\jbr_dcevm-11.0.16
set PATH=%JAVA_HOME%\bin;%PATH%
```

Тесты:

```shell
mvn test
```

Demo-приложение:

```shell
mvn spring-boot:run
```

REST-проверка после запуска:

```shell
curl -X POST http://localhost:8080/demo/mdlp/auth/token

curl -X POST http://localhost:8080/demo/mdlp/auth/logout ^
  -H "Authorization: token <token_from_previous_response>"
```

Для logout нужен уже полученный токен в заголовке `Authorization: token <token>`.


При включенном demo-runner приложение сразу на старте делает авторизацию (класс AuthDemoRunner).
Отключить консольный demo-runner можно настройкой:

```yaml
mdlp:
  demo:
    enabled: false
```

## Ручная Проверка

При запуске приложения в логах видны:

- выбранный контур МДЛП;
- endpoint для `/auth`;
- endpoint для `/token`;
- полученный fake-token;
- `life_time` токена;
- пример заголовка `Authorization: token ...`.

Для проверки промышленного контура достаточно запустить приложение с профилем `prod` и убедиться, что endpoints строятся от `https://api.mdlp.crpt.ru`.

## Как Встроить Как Модуль Или Микросервис

Как модуль:

- использовать `MdlpAuthorizationService` из другого Spring-приложения;
- оставить `MdlpAuthClient` и `CodeSigner` как заменяемые интерфейсы;
- настроить `mdlp.api.*` через внешний config.

Как микросервис:

- использовать `AuthController`;
- вынести credentials во внешний секрет-хранилище;
- включить `HttpMdlpAuthClient` через `mdlp.api.client-mode=http`;
- заменить `FakeCodeSigner` на КриптоПро-реализацию.

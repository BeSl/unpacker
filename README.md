# V8Unpack

Утилита для распаковки и упаковки файлов 1С:Предприятие (.cf, .epf, .erf и др.)

## Описание

V8Unpack - это Java-реализация утилиты для работы с файлами конфигураций и внешних обработок 1С:Предприятие. 
Утилита позволяет распаковывать файлы 1С.

## Возможности

- Распаковка файлов 1С (.cf, .epf, .erf) в отдельные компоненты

## Требования

- Java 8 или выше
- Maven (для сборки проекта)

## Сборка проекта

```bash
mvn clean package
```

## Использование

После сборки проекта можно запустить утилиту следующим образом:

```bash
java -jar target/v8unpack-1.0.0-jar-with-dependencies.jar [опции] [аргументы]
```

### Опции командной строки

- `-U[NPACK] in_filename.cf out_dirname` - Распаковать файл 1С
- `-PA[CK] in_dirname out_filename.cf` - Упаковать файл 1С
- `-I[NFLATE] in_filename.data out_filename` - Разжать данные
- `-D[EFLATE] in_filename out_filename.data` - Сжать данные
- `-P[ARSE] in_filename out_dirname` - Распарсить файл
- `-B[UILD] in_dirname out_filename` - Собрать файл
- `-E[XAMPLE]` - Показать примеры использования
- `-V[ERSION]` - Показать версию утилиты

### Примеры использования

#### Распаковка файла 1С

```bash
java -jar v8unpack.jar -unpack config.cf config.unp
```

#### Упаковка файла 1С

```bash
java -jar v8unpack.jar -pack config.unp config_new.cf
```

#### Сжатие данных

```bash
java -jar v8unpack.jar -deflate input.txt input.data
```

#### Разжатие данных

```bash
java -jar v8unpack.jar -inflate input.data output.txt
```

## Структура проекта

```
src/
├── main/
│   └── java/
│       └── com/
│           └── yourcompany/
│               └── v8unpack/
│                   ├── model/          # Модельные классы
│                   ├── service/        # Сервисные классы
│                   └── util/           # Утилитарные классы
└── test/                            # Тесты (в разработке)
```

## Лицензия

MIT License

## Автор

Copyright (c) 2025 YourCompany
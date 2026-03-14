# TODO API – Spring Boot REST Application

Prosta aplikacja backendowa zbudowana na Spring Boot, udostępniająca REST API do zarządzania zadaniami (TODO).

---

## Technologie

| Technologia         | Wersja   |
|---------------------|----------|
| Java                | 11+      |
| Spring Boot         | 2.7.18   |
| Spring Data JPA     | —        |
| H2 (in-memory DB)   | —        |
| Maven               | 3.6+     |
| Lombok              | —        |

---

## Uruchomienie aplikacji

### Wymagania wstępne

- **Java 11** lub nowsza (`java -version`)
- **Maven 3.6+** (`mvn -version`)

### Kroki

```bash
# 1. Sklonuj repozytorium
git clone https://github.com/your-username/todo-api.git
cd todo-api

# 2. Zbuduj projekt
mvn clean package -DskipTests

# 3. Uruchom aplikację
java -jar target/todo-api-1.0.0.jar
```

Aplikacja będzie dostępna pod adresem: **http://localhost:8080**

### Uruchomienie w trybie developerskim (Maven)

```bash
mvn spring-boot:run
```

### Konsola H2

Baza danych H2 jest dostępna w przeglądarce pod adresem:

```
http://localhost:8080/h2-console
```

Dane logowania:
- **JDBC URL:** `jdbc:h2:mem:tododb`
- **Username:** `sa`
- **Password:** _(puste)_

---

## Uruchamianie testów

```bash
# Uruchom wszystkie testy
mvn test

# Uruchom tylko testy jednostkowe (serwisowe)
mvn test -Dtest=TaskServiceImplTest

# Uruchom tylko testy integracyjne (kontroler)
mvn test -Dtest=TaskControllerIntegrationTest
```

---

## Struktura projektu

```
src/
├── main/
│   ├── java/com/example/todo/
│   │   ├── TodoApiApplication.java       # Klasa startowa
│   │   ├── controller/
│   │   │   └── TaskController.java       # Endpointy REST
│   │   ├── service/
│   │   │   ├── TaskService.java          # Interfejs serwisu
│   │   │   └── TaskServiceImpl.java      # Implementacja logiki biznesowej
│   │   ├── repository/
│   │   │   └── TaskRepository.java       # Repozytorium JPA
│   │   ├── model/
│   │   │   ├── Task.java                 # Encja JPA
│   │   │   └── TaskStatus.java           # Enum statusów
│   │   ├── dto/
│   │   │   ├── TaskRequest.java          # DTO – żądanie (wejście)
│   │   │   └── TaskResponse.java         # DTO – odpowiedź (wyjście)
│   │   └── exception/
│   │       ├── TaskNotFoundException.java
│   │       └── GlobalExceptionHandler.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/example/todo/
        ├── service/
        │   └── TaskServiceImplTest.java  # Testy jednostkowe serwisu
        └── controller/
            └── TaskControllerIntegrationTest.java
```

---

## Model danych – Task

| Pole          | Typ            | Opis                                 |
|---------------|----------------|--------------------------------------|
| `id`          | `Long`         | Unikalny identyfikator (auto)        |
| `title`       | `String`       | Tytuł zadania (**wymagany**)         |
| `description` | `String`       | Opis zadania (opcjonalny)            |
| `status`      | `TaskStatus`   | Status: `NEW`, `IN_PROGRESS`, `DONE` |
| `createdAt`   | `LocalDateTime`| Data i czas utworzenia (auto)        |

---

## API – Endpointy

Bazowy URL: `http://localhost:8080/api/tasks`

### POST `/api/tasks` – Utwórz zadanie

**Request body:**
```json
{
  "title": "Kupić mleko",
  "description": "2% tłuszczu, 2 litry",
  "status": "NEW"
}
```

**Response `201 Created`:**
```json
{
  "id": 1,
  "title": "Kupić mleko",
  "description": "2% tłuszczu, 2 litry",
  "status": "NEW",
  "createdAt": "2024-03-14T10:30:00"
}
```

---

### GET `/api/tasks` – Pobierz wszystkie zadania

**Response `200 OK`:**
```json
[
  {
    "id": 2,
    "title": "Zadzwonić do lekarza",
    "description": null,
    "status": "IN_PROGRESS",
    "createdAt": "2024-03-14T11:00:00"
  },
  {
    "id": 1,
    "title": "Kupić mleko",
    "description": "2% tłuszczu, 2 litry",
    "status": "NEW",
    "createdAt": "2024-03-14T10:30:00"
  }
]
```

---

### GET `/api/tasks/{id}` – Pobierz zadanie po ID

**Response `200 OK`:**
```json
{
  "id": 1,
  "title": "Kupić mleko",
  "description": "2% tłuszczu, 2 litry",
  "status": "NEW",
  "createdAt": "2024-03-14T10:30:00"
}
```

**Response `404 Not Found`:**
```json
{
  "status": 404,
  "message": "Task with id 99 not found",
  "timestamp": "2024-03-14T10:35:00"
}
```

---

### PUT `/api/tasks/{id}` – Zaktualizuj zadanie

**Request body:**
```json
{
  "title": "Kupić mleko i chleb",
  "description": "Mleko 2%, chleb żytni",
  "status": "DONE"
}
```

**Response `200 OK`:**
```json
{
  "id": 1,
  "title": "Kupić mleko i chleb",
  "description": "Mleko 2%, chleb żytni",
  "status": "DONE",
  "createdAt": "2024-03-14T10:30:00"
}
```

---

### DELETE `/api/tasks/{id}` – Usuń zadanie

**Response `204 No Content`** – brak treści odpowiedzi.

**Response `404 Not Found`** – gdy zadanie nie istnieje.

---

## Obsługa błędów

| HTTP Status | Opis                                      |
|-------------|-------------------------------------------|
| `400`       | Błąd walidacji (np. brak tytułu)          |
| `404`       | Zadanie o podanym ID nie istnieje         |
| `500`       | Nieoczekiwany błąd serwera               |

Przykład odpowiedzi przy błędzie walidacji (`400`):
```json
{
  "title": "Title must not be blank"
}
```

---

## Przykłady z `curl`

```bash
# Utwórz zadanie
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Nowe zadanie","status":"NEW"}'

# Pobierz wszystkie zadania
curl http://localhost:8080/api/tasks

# Pobierz zadanie o ID=1
curl http://localhost:8080/api/tasks/1

# Zaktualizuj zadanie
curl -X PUT http://localhost:8080/api/tasks/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Zaktualizowane","status":"DONE"}'

# Usuń zadanie
curl -X DELETE http://localhost:8080/api/tasks/1
```

# Airport Assistant – rövid jegyzet

## Idáig jutottam
- Level 2: saját backend, az app ezen keresztül megy (nem közvetlen GeoDB).
- Két modul: Android app (`app`) és Spring Boot backend (`backend`).
- Backend alap URL: `http://localhost:8081`
  - `POST /api/login` – body: `{"username":"user","password":"password"}`
  - `GET /api/cities?namePrefix=...&country=...&username=...`
  - `GET /api/history`

## Kellékek
- JDK 21 (Gradle toolchain is erre áll).
- MariaDB/MySQL: `localhost:3306`, adatbázis `citydb`, user/pass `city/city` (application.yml-ben ez a default).

## Indítás
1) DB: legyen `citydb`, `city/city` user jogosultsággal.
2) Backend a projekt gyökérből:
   ```bash
   JAVA_HOME=/usr/lib/jvm/java-21-openjdk PATH=/usr/lib/jvm/java-21-openjdk/bin:$PATH ./gradlew :backend:bootRun
   ```
   Flyway létrehozza a `users` + `history` táblákat és seedeli a `user/password` felhasználót.
3) Android: az `ApiClient`-ben a `BASE_URL` emulátorhoz van (`http://10.0.2.2:8081/`).

## Hitelesítés
- Default backend user: `user` / `password` (BCrypt hash-ben tárolva).



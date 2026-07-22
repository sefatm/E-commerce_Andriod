# Rural Mart Android

Rural Mart native Android application with the shared Spring Boot backend and MySQL database.

## Repository contents

- `Andriond/` - native Android app
- `backend/` - shared Spring Boot REST API
- `database/rural_mart.sql` - shared MySQL database export

## Backend setup

1. Create a MySQL database named `rural_mart`.
2. Import `database/rural_mart.sql`.
3. Update `backend/src/main/resources/application.properties` with your MySQL username and password.
4. Start the API:

```bash
cd backend
mvnw spring-boot:run
```

For a physical phone, keep the phone and computer on the same Wi-Fi and use the computer LAN IP in the Android API client.

## Android setup

Open `Andriond/` in Android Studio, sync Gradle, then run the `app` configuration on an emulator or physical device.

## Notes

This repository shares the same backend and database used by the Angular web and Flutter apps.

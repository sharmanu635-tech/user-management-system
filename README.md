# User Management System

A REST API for managing users, roles and permissions, built with **Java 21**, **Spring Boot 3.3.4** and **PostgreSQL**.

## Features

- Login with JWT authentication
- Forgot, reset and change password
- Create, view, update and delete users
- Change user status, block and unblock users
- View user activity
- Manage roles and assign them to users
- Permission-based access control
- Configurable password policy

## Tech stack

Java 21, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL, JWT, Spring Mail, Thymeleaf, MapStruct, Lombok, Swagger UI and Gradle.

## How to run

1. Install Java 21 and PostgreSQL.
2. Create the database:
   ```sql
   CREATE DATABASE user_management_db;
   ```
3. Create a `.env` file in the project root:
   ```
   DB_PASSWORD=
   JWT_SECRET=
   INITIAL_ADMIN_PASSWORD=
   MAIL_USERNAME=
   MAIL_PASSWORD=
   ```
   Mail settings are needed only for sending emails.
4. Start the application:
   ```bash
   ./gradlew bootRun        # Windows: gradlew.bat bootRun
   ```

The API runs at `http://localhost:8080`, and Swagger UI is at `http://localhost:8080/swagger-ui/index.html`.

The default admin email is `admin@example.com`. Send the login token as `Authorization: Bearer <token>`.

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | Log in |
| POST | `/auth/forgot-password` | Request a password reset |
| POST | `/auth/reset-password` | Reset a password |
| POST | `/auth/change-password` | Change your password |
| GET | `/users/me` | View your profile |
| POST | `/users` | Create a user |
| GET | `/users` | List users, with pagination and sorting |
| GET | `/users/{userId}` | View a user |
| PUT | `/users/{userId}` | Update a user |
| DELETE | `/users/{userId}` | Delete a user |
| PATCH | `/users/{userId}/status` | Change user status |
| POST | `/users/{userId}/block` | Block a user |
| POST | `/users/{userId}/unblock` | Unblock a user |
| GET | `/users/{userId}/activity` | View user activity |
| PUT | `/users/{userId}/roles` | Assign roles |
| POST | `/roles` | Create a role |
| GET | `/roles` | List roles |
| GET | `/roles/{roleId}` | View a role |
| PUT | `/roles/{roleId}` | Update a role |
| DELETE | `/roles/{roleId}` | Delete a role |
| GET | `/permissions` | List permissions |
| POST | `/password-policy` | Create the password policy |
| GET | `/password-policy` | View the password policy |
| PUT | `/password-policy` | Update the password policy |

This repository contains the backend only.
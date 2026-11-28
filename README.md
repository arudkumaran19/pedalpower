# PedalPower — Bike Rental & Ride-Sharing Platform

> A Java & Spring Boot web application for managing bike rentals, ride-sharing dispatches, driver availability, user tiers, and feedback using custom data structures and file-backed persistence.

---

## Overview

PedalPower models a multi-role bike rental and ride-sharing workflow built with **Spring Boot 3.4.5 (Java 17)** and **Thymeleaf**. Rather than relying on external collection libraries for core scheduling and sorting, the platform implements custom array-backed **Queue** (`CustomQueue<T>`) and sorting utilities (`CustomSorter`, `RequestSorter`) alongside an object-oriented domain hierarchy.

---

## Architecture & Key Features

- **OOP Domain Hierarchy:**
  - `Bike` base entity extended by `ElectricBike` and `ManualBike`
  - `User` base entity extended by `NormalUser` and `PremiumUser`
  - `Driver`, `RentalRequest`, `Ride`, and `Feedback` domain models
- **Custom Data Structures & Algorithms (`dsa/`):**
  - `CustomQueue<T>`: Array-backed FIFO queue for managing ride/rental request dispatch order
  - `CustomSorter` & `RequestSorter`: Custom sorting routines for prioritizing and ordering requests
- **Web Controllers & Templates:**
  - Dedicated Spring MVC controllers (`UserAuthController`, `UserController`, `BikeController`, `DriverController`, `RentalRequestController`, `RideController`, `FeedbackController`, `AdminController`)
  - Server-rendered Thymeleaf views across user portals, driver profiles, ride workflows, and admin dashboards
- **File-Backed Persistence:** Lightweight text-store persistence under `src/main/resources/data/` with sanitized demo fixtures

---

## Technology Stack

- **Backend:** Java 17, Spring Boot 3.4.5, Spring Web MVC
- **Templating & UI:** Thymeleaf, HTML5, CSS3
- **Build Tool:** Apache Maven (`mvnw` / `mvnw.cmd`)

---

## Local Setup

```bash
./mvnw spring-boot:run
```

The application starts on `http://localhost:8082`.

---

## Provenance

Migrated and sanitized (build artifacts removed, sample data anonymized, clean commit history) from the original `IT24103011/BikeRentalAndRideSharing` collaborative academic project.

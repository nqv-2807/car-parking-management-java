# Car Parking Management System (Java OOP & MySQL)

Desktop parking lot management application developed in **Java (Swing/OOP)** and **MySQL** (Group OOP Project — Class `68IT3`, HUCE).

## Role & Contributions (Nguyen Quang Vinh — Team Leader)

- Designed UML **Sequence Diagrams** for system workflows.
- Implemented **Login Authentication** (`MainApp`), **Main Dashboard Menu** (`ParkingSystemGUI`), **Employee Management** (`quanlynhanvien`), and **Revenue Statistics** (`RevenueStatistics`) modules.
- Integrated fee management (`FeeManagement`), member management (`MemberManagement`), and billing (`HoaDonThanhToan`) with MySQL via JDBC.

## Setup

1. Import `database/database_qlbdx.sql` (or individual table `.sql` scripts) into MySQL.
2. Set environment variable `DB_PASSWORD` (or update the JDBC placeholder in `src/qlbdx/`) before running `MainApp.java`.

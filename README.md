# Branch Manager

A full-stack branch management application built to explore enterprise application development using Java and Spring Boot.

The application manages company branches, employees, clients, suppliers, and sales through three roles: Admin, Manager, and Employee.

### Features
- Role-based login and access control.
- Branch and employee management.
- Client and supplier management.
- Sales tracking and reports.
- Role-specific dashboards.
- JWT-based authentication.

### Tech Stack
- **Backend:** Java, Spring Boot, Spring Security, Spring Data JPA
- **Frontend:** React, Vite, Tailwind CSS
- **Database:** MySQL / H2
- **Authentication:** JWT

### Running Locally

**Backend**
```bash
cd backend
mvn spring-boot:run
```

**Frontend**
```bash
cd frontend
npm install
npm run dev
```

Configure the database and application settings before running.


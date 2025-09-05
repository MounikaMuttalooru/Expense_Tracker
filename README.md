# Smart Expense Tracker

A comprehensive expense tracking application built with React frontend, Spring Boot backend, and PostgreSQL database.

## Features

- **User Authentication**: JWT-based login/signup system
- **Dashboard**: Interactive dashboard with expenses table and category filters
- **Charts & Analytics**: Visual representation of spending patterns and trends
- **Responsive Design**: Works seamlessly on mobile and web devices
- **CRUD Operations**: Full expense management (Create, Read, Update, Delete)
- **Reports**: Monthly summaries and export functionality (PDF/CSV)
- **Validation**: Comprehensive input validation and error handling
- **Testing**: Unit tests with JUnit5

## Tech Stack

### Frontend
- React 18
- Node.js
- Chart.js for data visualization
- Axios for API calls
- React Router for navigation
- Tailwind CSS for styling

### Backend
- Java 17
- Spring Boot 3.x
- Spring Security with JWT
- Spring Data JPA
- Spring Boot Actuator

### Database
- PostgreSQL 15

## Project Structure

```
smart-expense-tracker/
├── frontend/                 # React frontend application
├── backend/                  # Spring Boot backend application
├── database/                 # Database scripts and migrations
├── docs/                     # Documentation
└── README.md
```

## Quick Start

### Prerequisites
- Node.js 18+
- Java 17+
- PostgreSQL 15+
- Maven 3.8+ (for backend)

### Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd smart-expense-tracker
   ```

2. **Database Setup**
   ```bash
   # Create PostgreSQL database
   createdb expense_tracker
   
   # Run database scripts
   psql -d expense_tracker -f database/init.sql
   ```

3. **Backend Setup**
   ```bash
   cd backend
   # Using Maven (traditional)
   mvn clean install
   mvn spring-boot:run
   
   # Or using npm scripts (JSON configuration)
   npm install
   npm start
   ```

4. **Frontend Setup**
   ```bash
   cd frontend
   npm install
   npm start
   ```

5. **Access the Application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080
   - API Documentation: http://localhost:8080/swagger-ui.html

## API Endpoints

### Authentication
- `POST /api/auth/signup` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh JWT token

### Expenses
- `GET /api/expenses` - Get all expenses (with filters)
- `POST /api/expenses` - Create new expense
- `PUT /api/expenses/{id}` - Update expense
- `DELETE /api/expenses/{id}` - Delete expense

### Categories
- `GET /api/categories` - Get all categories
- `POST /api/categories` - Create new category

### Reports
- `GET /api/reports/monthly` - Get monthly summary
- `GET /api/reports/export/pdf` - Export to PDF
- `GET /api/reports/export/csv` - Export to CSV

## Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

MIT License

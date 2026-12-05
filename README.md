# DriveHub – Car Rental Management System

## Project Overview

DriveHub is an online car rental management system created with Java and Spring Boot. The application offers a centralized solution for managing vehicles, customers, employees and rental reservations.

Through a dedicated Customer portal, Customers can register, view vehicles, estimate rental fees, and make reservations.

## Technologies Used

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- PostgreSQL
- HTML5
- CSS3
- JavaScript
- Maven
- Git and GitHub

## Main Features

### Administrator

The business dashboard and rental statistics have been updated.The business dashboard and rental stats have been updated.
Aims to maximize value from vans and company cars.Seeks value added from vans and company cars.
- Customer management
- Employee management
- Employee account creation
- Rental reservation management
  Picking up and sending back cars.
- Vehicle image selection
- Completed rental revenue overview

### Employee

- Customer management
- Rental reservation management
  Confirming and refusing reservations.Reservations, confirmation and rejection.
  The collection and return of vehicles.
- Vehicle mileage recording

### Customer

When users register and log into an account.At the time of logging in and registering themselves.
- Vehicle catalogue with images
- Vehicle category filtering
  Automatic rental pricing prediction
- Online reservation requests
- Personal reservation history
- Reservation cancellation

## Application Architecture

The application is designed in accordance with the Model-View-Controller (MVC) design pattern, and backend architecture is layered.

| Layer | Responsibility |
|---|---|
Model | Specifies entities and database relationships |
Manages a database for access |
Service | Implements business logic and validation |
Controller - processes HTTP requests |
View – provides the user interface |
Security & configuration: Configure application security and configuration |

This design helps with making the code easier to maintain and separate responsibilities.

## Database Design

PostgreSQL is used to store and manage application data.

There are six main entities in the database:

| Entity | Description |
|---|---|
| Category | Vehicle categories |
Vehicle – Vehicle information, images, vehicle availability.
Customer: Customer and driver's licence details |
Employee: Employee information and employment status |
Rental refers to the process of transactions and reservations related to renting.
User | Authentication details and user roles |

Primary keys and foreign keys are used to establish relationships between entities and to enforce referential integrity.

## Rental Workflow

A reservation is made and its status set to PENDING.
An administrator/employee will check the reservation.
3. Reservation confirmed/rejected.
   Vehicle collection sets the rental status to ACTIVE.
   When the vehicle is returned the rental status changes from RENTAL IN PROGRESS to COMPLETED in the Vehicle Return procedure.
7. Vehicle availability and mileage updated.

Canceled reservations are not subject to a refund.Confirmed and pending reservations may also be canceled.

Business Rules and Validation - May 11, 2018

Registration plates are not duplicated.
Prevents duplicate customer email addresses and driving licences.
- Rental dates must be valid.
- Overlapping reservations are checked.
- Vehicles under maintenance cannot be reserved.
  The rental period must be in the driving licence's validity.
  The quantity of vehicle miles cannot be reduced.
  Vehicles with rental history will not be deleted.
  The daily rate is used to calculate the rental price with the rental duration.
  Images of vehicles are only available from a set of local resources.

## Security

Spring Security offers Authentication and Role Based Authorisation.

The application implements:

- BCrypt password hashing
- Role-based access control
- CSRF protection
- Session-based authentication
  Owner validation of customer reservation.
  Limits on disabled employee accounts -
- Server-side input validation
  Environment variables containing sensitive configuration information.Environment variables that contain sensitive configuration information.
- Limited administration capabilities

## Installation and Setup

### Requirements

- Java 21
- PostgreSQL
- Maven or Maven Wrapper
- IntelliJ IDEA or other IDE that is compatible

### Database Configuration

Create a database called drivehub in Postgres.

By default, the database connection URL is:

`jdbc:postgresql://localhost:5432/drivehub`

Set up the following environment variables:

| Variable | Description |
|---|---|
A URL for the database connection |
| DB_USERNAME | PostgreSQL username |
| DB_PASSWORD | PostgreSQL password |
Initial administrator password.
| PORT | Application port |

The default user name for the database is postgres and the default port is 8080.

### Database Backup

An automatic backup of the PostgreSQL database is available at:

`database/drivehub.sql`

The backup includes the database structure, relationships and demonstration data.

For security reasons, there is no intention to include authentication logs. The following environment variables are required to set up the administrator account when the application is started:The following environment variables are required to initialise the administrator account when the application runs:

Login accounts for customers and employees must be set up separately.

The backup was restored as a separate test database to check the restoration process.

### Running the Application

Start the Spring Boot application from IntelliJ IDEA/Run:

```bash
./mvnw spring-boot:run
```

Open the app in the web browser:

`http://localhost:8080`

The first administrator's email is:

`admin@drivehub.ie`

The first administrator password is set in the `ADMIN_PASSWORD` environment variable.

## Testing and Validation

Manual Testing was carried out during the development to check the functionality of the application.

Testing focused on:

- Authentication and authorisation
- Administrative functionality
  The management of the fleet of vehicles and customers.The administration of vehicles and customers.
- Employee account management
- Customer registration
- Rental reservation functionality
- Input validation
- Rental price calculation
- Vehicle image display
- Database backup restoration

The evidence is contained in the `evidence` directory and includes application screenshots and testing evidence.

## Application Screenshots

### Login

![Login](evidence/01-login.png)

### Administrator Dashboard

![Administrator Dashboard](evidence/02-admin-dashboard.png)

### Vehicle Management

![Vehicle Management](evidence/03-vehicle-management.png)

### Customer Management

![Customer Management](evidence/04-customer-management.png)

### Employee Management

![Employee Management](evidence/05-employee-management.png)

### Rental Management

![Rental Management](evidence/06-rental-management.png)

### Customer Registration

![Customer Registration](evidence/07-customer-registration.png)

### Customer Catalogue

![Customer Catalogue](evidence/08-customer-catalogue.png)

### Customer Booking

![Customer Booking](evidence/09-customer-booking.png)

### Customer Reservations

![Customer Reservations](evidence/10-my-reservations.png)

### Input Validation

![Input Validation](evidence/11-validation-error.png)

### Access Control

![Access Control](evidence/12-access-denied.png)

### Database Relationships

![Database Relationships](evidence/13-database-relationships.png)

Limitations and future improvements.

The application has been developed and tested in a local environment.

Possible improvement(s) for the future:

- Online payment integration
- Email reservation notifications
  Vehicle image can be uploaded dynamically.
- Advanced reporting
- Additional automated testing
  Better systems-level concurrency management for reservations.Enhanced systems-level concurrent reservation handling.
- Production deployment

## Academic Information

**Module:** Advanced Web Development

**Module Code:** B7IS134

**Academic Year:** 2026/2027

Project: DriveHub – Car Rental Management System

This application is designed to be a web application project of the academic development.
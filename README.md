
# MediaVault

## Project Description

MediaVault is a JavaFX desktop application designed to help users organize and manage their personal media collections and upcoming events. Users can keep track of their favorite media, monitor their completion status, and manage concerts and other events in one convenient application.

## Team Members

- Mason Martinez
- Anahy Garcia
- Arish Morani
- Connor Cowen

## Features

- User registration and login
- Personal media library
- Add, edit, and delete media entries
- Search and filter media collections
- Track media genres, platforms, and completion status
- View recently added media
- Manage concerts and upcoming events
- User profile management
- Persistent data storage using CSV files
- Collection statistics displaying total, completed, and remaining media with a completion progress bar.
- Surprise Me feature that randomly recommends unfinished media from the user's collection

## Technologies Used

- Java 21
- JavaFX 21.0.6
- FXML
- CSS
- Maven
- jBCrypt 0.4
- CSV file storage
- Git and GitHub

## System Requirements

- Java Development Kit (JDK) 21
- IntelliJ IDEA or another Java-compatible IDE
- Internet connection for downloading Maven dependencies during initial setup

## Installation and Setup

1. Clone or download the MediaVault repository from GitHub.
2. Open the main project folder in IntelliJ IDEA.
3. Configure the project to use JDK 21.
4. Allow Maven to download the required dependencies.
5. Open the terminal in the main project directory.
6. Run the appropriate command below.

### Windows

```powershell
.\mvnw.cmd javafx:run
```

### macOS and Linux

```bash
chmod +x mvnw
./mvnw javafx:run
```

If JAVA_HOME is not configured, set it to the location of your installed JDK 21 before running the application.

## How to Use

1. Launch the application.
2. Register a new account or log into an existing account.
3. Navigate to My Library to manage your media collection.
4. Add media by entering its title, type, genre, platform, and status.
5. Edit, search, filter, or delete existing media entries.
6. Navigate to Artists & Concerts to manage upcoming events.
7. Use the Home page to view a summary of your collection and events.

## Application Architecture

MediaVault follows the Model-View-Controller (MVC) architectural pattern.

### Model

The model classes represent application data, including users, media, events, and concerts.

### View

The views are implemented using JavaFX and FXML, with CSS used to style the application interface.

### Controller

The controller classes handle user interactions, application navigation, and communication between the views and data layers.

### Data Access Layer

The Data Access Object (DAO) classes handle reading, writing, and managing persistent data stored in CSV files.

## Data Storage

MediaVault stores application data locally using the following files:

- data/users.csv
- data/media.csv
- data/concerts.csv

This allows user information, media collections, and events to remain available after closing and reopening the application.

## Known Limitations

- Data is stored locally rather than in an online database.
- Java 21 is required to run the application.
- Initial setup requires downloading Maven dependencies.
- Additional platform compatibility testing may be needed.

## UML and MVC Architecture
The UML class diagram documents the relationships between the application's models, controllers, and data access classes. The MVC architecture diagram illustrates how the application components interact.
[View UML and MVC Architecture Diagrams](UML.md)

## Project Purpose

This application was developed as a team project for the Application Programming course at the University of Texas at San Antonio. The project demonstrates object-oriented programming, MVC architecture, graphical user interface development, persistent file storage, and collaborative software development using GitHub.

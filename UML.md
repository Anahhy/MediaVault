# MediaVault UML Class Diagram

## Overview

MediaVault uses the Model-View-Controller (MVC) architectural
pattern to separate application data, graphical interfaces,
user interactions, and persistent CSV file storage.

## UML Class Diagram

```mermaid
classDiagram
direction TB

namespace Models {
    class User {
        -int id
        -String name
        -String email
        +getId() int
        +getName() String
        +getEmail() String
        +setName(String name)
        +setEmail(String email)
    }

    class Media {
        -int id
        -int userId
        -String title
        -String type
        -String genre
        -String platform
        -String status
        -Integer releaseYear
        -String notes
        -LocalDate dateAdded
        +getId() int
        +getUserId() int
        +getTitle() String
        +getType() String
        +getGenre() String
        +getPlatform() String
        +getStatus() String
        +getReleaseYear() Integer
        +getNotes() String
        +getDateAdded() LocalDate
        +setTitle(String title)
        +setStatus(String status)
    }

    class Event {
        -int id
        -int userId
        -String artist
        -String venue
        -String city
        -LocalDate eventDate
        +getId() int
        +getUserId() int
        +getArtist() String
        +getVenue() String
        +getCity() String
        +getEventDate() LocalDate
    }

    class Concert {
    }
}

namespace DataAccess {
    class UserDAO {
        +register()
        +login()
        +emailExists()
        +getUserById()
        +deleteUser()
    }

    class MediaDAO {
        +addMedia()
        +getAllMedia()
        +searchMedia()
        +getMediaByType()
        +getMediaById()
        +updateMedia()
        +deleteMedia()
        +deleteMultipleMedia()
        +getRecentMedia()
        +deleteAllMediaForUser()
    }

    class EventDAO {
        +addEvent()
        +getAllEvents()
        +getUpcomingEvents()
        +getEventsByDate()
        +getEventsByMonth()
        +deleteEvent()
        +deleteAllEventsForUser()
    }

    class CSVUtil {
        +read()
        +write()
        -getFile()
        -parseLine()
    }
}

namespace Controllers {
    class LoginController {
        +login()
        +openRegister()
    }

    class RegisterController {
        +register()
        +backToLogin()
        +openLogin()
    }

    class MainController {
        -int currentUserId
        -String currentEmail
        +setCurrentUser()
        +showHome()
        +showLibrary()
        +showEvents()
        +showProfile()
        +logout()
        -loadPage()
    }

    class HomeController {
        +setCurrentUser()
        +openLibrary()
        +openEvents()
        +openAddMedia()
        +openAddEvent()
        -loadDashboard()
        -navigate()
        -openForm()
    }

    class LibraryController {
        -int currentUserId
        -String currentEmail
        -MediaDAO mediaDAO
        -Random random
        -Label totalMediaLabel
        -Label completedMediaLabel
        -Label remainingMediaLabel
        -Label completionLabel
        -ProgressBar completionProgressBar
        +initialize()
        +setCurrentUser()
        +searchMedia()
        +filterMedia()
        +openAddMedia()
        +editSelected()
        +deleteSelected()
        +recommendRandomMedia()
        -isCompleted()
        -updateStatistics()
        -displayRecommendation()
        -displayValue()
        -loadMedia()
    }

    class AddMediaController {
        -Media editingMedia
        +setCurrentUser()
        +setMediaToEdit()
        +createNewType()
        +saveMedia()
        +cancel()
        -returnToMain()
    }

    class MediaDetailsController {
        +setMedia()
        +goBack()
        +deleteMedia()
        -returnToLibrary()
    }

    class EventsController {
        -YearMonth currentMonth
        +initialize()
        +setCurrentUser()
        +previousMonth()
        +nextMonth()
        +deleteSelected()
        +openAddEvent()
        -loadEventList()
        -displayCalendar()
    }

    class AddEventController {
        +setCurrentUser()
        +saveEvent()
        +cancel()
        -returnToEvents()
    }

    class ProfileController {
        +setCurrentUser()
        +logout()
        +deleteAccount()
    }
}

class Main {
    +start(Stage stage)
    +main(String[] args)
}

class Application

Application <|-- Main
Event <|-- Concert

User "1" -- "0..*" Media : owns
User "1" -- "0..*" Event : manages

UserDAO ..> User
MediaDAO ..> Media
EventDAO ..> Event

UserDAO ..> CSVUtil
MediaDAO ..> CSVUtil
EventDAO ..> CSVUtil

UserDAO ..> MediaDAO
UserDAO ..> EventDAO

LoginController --> UserDAO
RegisterController --> UserDAO
ProfileController --> UserDAO

HomeController --> MediaDAO
HomeController --> EventDAO

LibraryController --> MediaDAO
AddMediaController --> MediaDAO
MediaDetailsController --> MediaDAO

EventsController --> EventDAO
AddEventController --> EventDAO

LoginController ..> MainController

MainController ..> HomeController
MainController ..> LibraryController
MainController ..> EventsController
MainController ..> ProfileController

HomeController ..> MainController
HomeController ..> AddMediaController
HomeController ..> AddEventController

LibraryController ..> AddMediaController
LibraryController ..> Media

AddMediaController ..> MainController
AddMediaController ..> Media

MediaDetailsController ..> MainController

EventsController ..> AddEventController
EventsController ..> Event

AddEventController ..> MainController
```

## MVC Architecture Diagram

```mermaid
flowchart TD
    U[User] --> V

    subgraph View
        V[JavaFX FXML Screens]
        CSS[CSS Styling]
        CSS --> V
    end

    subgraph Controller
        C[Application Controllers]
        L[LibraryController]
        S[Collection Statistics]
        R[Random Media Recommendation]

        C --> L
        L --> S
        L --> R
    end

    subgraph Model
        M[User, Media, Event, Concert]
        D[UserDAO, MediaDAO, EventDAO]
        CSV[CSVUtil]

        D --> M
        D --> CSV
    end

    V -->|User interactions| C
    C -->|Interface updates| V
    C -->|Data requests| D
    D -->|Returns application data| C
    CSV --> F[(Local CSV Files)]
```

## Architecture Description

### Model

The model classes represent the application's data.
User represents registered accounts, Media represents
personal collection items, and Event represents scheduled
events. Concert extends Event through inheritance.

### View

The graphical user interface is implemented using JavaFX,
FXML, and CSS.

The application includes login, registration, home, library,
media details, add media, events, add event, profile,
and main navigation screens.

### Controller

Controllers handle user interactions, navigation, input
validation, and communication with the data access layer.

LibraryController also provides collection statistics,
completion progress, and random recommendations for
unfinished media.

### Data Access Layer

UserDAO, MediaDAO, and EventDAO manage persistent application
records. CSVUtil provides shared CSV reading and writing
functionality.

### Class Relationships

- Concert inherits from Event.
- Main inherits from the JavaFX Application class.
- A user can own multiple media items.
- A user can manage multiple events.
- Controllers communicate with data access objects.
- Data access objects operate on model data.
- CSVUtil supports persistent file storage.
- UserDAO uses MediaDAO and EventDAO during account deletion.

## Diagram Scope

The class diagram includes the application's main classes,
selected attributes, important methods, and relationships.
Some implementation details, method parameters, and
accessor methods are omitted for readability.

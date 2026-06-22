# ☀️ Sonnenplatzerl

A web app that shows which venues in Vienna currently have sunny outdoor seating.

## About

Sonnenplatzerl combines map data from Mapbox with shadow simulation (ShadeMap) to calculate whether the outdoor area of a venue is currently in the sun or shade. Venue data (~6,000 restaurants, cafés, bars, Heurige, etc.) is sourced from the OpenStreetMap Overpass API and updated automatically every month.

Since OSM polygon data for outdoor areas was not usable, outdoor areas can be drawn directly on the map by users and are reviewed by an admin before being activated.

## Tech Stack

**Frontend**
- Vue 3 (Composition API)
- Mapbox GL JS
- mapbox-gl-shadow-simulator (ShadeMap)

**Backend**
- Java / Spring Boot
- PostgreSQL + PostGIS
- Hibernate Spatial (JTS)
- Spring Data JPA

**Infrastructure**
- Docker / Docker Compose

## Features

- Interactive map with Mapbox GL JS
- Shadow simulation via ShadeMap with adjustable time slider
- ~6,000 venues in Vienna sourced from OpenStreetMap
- Community feature: users can draw outdoor areas directly on the map
- Admin review of community-submitted outdoor areas
- Current weather display via OpenMeteo API
- Automatic monthly data import from OpenStreetMap
- Geodata (points & polygons) stored in PostGIS
- User login & registration
- Favourites list
- Personal pins
- Current location display

## Project Structure

```
sonnenplatzerl/
├── frontend/                          # Vue 3 App
│   ├── src/
│   │   ├── views/                     # MapView.vue, FavoritesView.vue etc.
│   │   ├── components/                # Reusable UI components
│   │   ├── stores/                    # Pinia stores
│   │   ├── router/                    # Vue Router
│   │   └── utils/                     # Helper functions (addressHelper, categoryHelper, cuisineHelper)
│   ├── .env                           # Tokens (not in Git!)
│   └── .env.example                   # Token template
└── backend/                           # Spring Boot App
    ├── src/main/java/com/example/sonnenplatzerl/
    │   ├── components/                # Spring components (e.g. JwtRequestFilter)
    │   ├── config/                    # Security and app configuration
    │   ├── controllers/               # REST controllers
    │   ├── dao/                       # Data Access Objects
    │   ├── dataImport/                # Overpass API import (Scheduler, Service, Mapper)
    │   ├── dtos/                      # Data Transfer Objects (request & response)
    │   ├── entities/                  # JPA Entities (Locale, Category, PersonalPin, User)
    │   ├── enums/                     # Enums (e.g. OutlineStatus)
    │   ├── exception/                 # Custom exceptions
    │   ├── interfaces/                # Interfaces
    │   ├── mapper/                    # Entity/DTO mappers
    │   ├── repositories/              # Spring Data Repositories
    │   ├── services/                  # Business logic
    │   └── util/                      # Utility classes (e.g. JwtUtil)
    ├── .env                           # DB credentials (not in Git!)
    ├── .env.example                   # DB credentials template
    └── docker-compose.yml             # PostgreSQL + PostGIS container
```

## Setup

### Prerequisites
- Node.js + npm
- Java 17+
- Docker Desktop

### 1. Clone the repository
```bash
git clone https://github.com/christinaschuberth-dev/sonnenplatzerl.git
cd sonnenplatzerl
```

### 2. Configure backend credentials
Create a `.env` file in the `backend/` folder (see `.env.example`):
```
DB_USER=your_db_user
DB_PASSWORD=your_db_password
DB_NAME=your_db_name
DB_PORT=5435
```

### 3. Start the database
```bash
cd backend
docker-compose up -d
```

### 4. Configure frontend tokens
Create a `.env` file in the `frontend/` folder (see `.env.example`):
```
VITE_MAPBOX_TOKEN=your_mapbox_token
VITE_SHADEMAP_TOKEN=your_shademap_token
```

Get your tokens here:
- Mapbox: https://account.mapbox.com
- ShadeMap: https://shademap.app

### 5. Start the frontend
```bash
cd frontend
npm install
npm run dev
```

### 6. Start the backend
Open the Spring Boot project in the `backend/` folder in IntelliJ and run it.

The data import (Overpass API → PostgreSQL) runs automatically once a month via `@Scheduled`.  
**To trigger an immediate import** (e.g. on first run): uncomment the `fixedRate` line in the scheduler and restart the backend. Remember to comment it out again afterwards.

## Team

### Christina Schuberth
- Mapbox and ShadeMap integration
- Database setup and architecture
- Overpass API data import
- Venue detail view
- Weather query (OpenMeteo API)
- Current location display on map
- Community feature: drawing and saving outdoor areas on the map
- Admin view and logic for reviewing community-submitted outdoor areas
- Favourites display
- Personal pins (view and logic)
- Time slider for shadow simulation

### Pauline Stelzer
- Register and login UI
- Authentication with Spring Security and JWT, including error handling and validation
- Database: GeoJSON conversion and data handling
- Displaying venues as Mapbox layers
- Color logic for markers and outlines (sun/shade state)
- Filter function
- Search function
- UI overhaul at end of project

# Democratie?

A web platform for exploring Dutch parliamentary elections. It brings election results, party positions, and political participation tools together in one place. The homepage currently highlights the 2023 Tweede Kamer election.

## Features

- Browse political parties, candidates, and election results.
- Explore geographic results and seat distribution on maps and charts.
- Compare parties and their positions, or take the voting guide (Stemwijzer).
- Follow political news and debates, and join discussion forums.
- Create an account to access profile and account features.

## Project background

This application was developed as a collaborative project during
the Software Engineering programme at the Amsterdam University
of Applied Sciences (HvA), from February to June 2026.

The goal was to make complex election data accessible through
an interactive and user-friendly web application.

## My contribution

My primary responsibility was developing the candidates page.
My contributions included:

- Developing the candidates page using Vue 3 and TypeScript.
- Implementing search, filtering and sorting functionalities.
- Displaying candidate information for individual political parties.
- Working with election data from XML files.
- Collaborating with team members throughout multiple development sprints.


## Challenges and learning outcomes

One of the main challenges was processing large XML datasets
and presenting election data in a clear and accessible way.

Through collaboration with my team, I gained a better understanding
of data processing, front-end development and the interaction
between front-end and back-end components.

This project also helped me improve my problem-solving skills,
independence and ability to work within a development team.

## Tech stack

- **Frontend:** Vue 3, TypeScript, Vite, Tailwind CSS
- **Backend:** Java 21, Spring Boot, REST API
- **Database:** H2 for local development; MariaDB in Docker/production
- **Deployment:** Docker Compose

## Run with Docker Compose

You need Docker with the Compose plugin. From the repository root, run:

```sh
docker compose up --build
```

Then open:

- Web app: <http://localhost:5173>
- API: <http://localhost:8081/api>
- API documentation: <http://localhost:8081/api/swagger-ui.html>

To stop the services, run `docker compose down` from the repository root.

### Election data

The Compose configuration mounts election data from `api/src/main/resources/TK2017`, `TK2021`, `TK2023`, and `TK2025`. These large XML datasets are not included in Git; obtain them separately and place them in the matching directories if you need to load election data. **Do not commit the election XML files**—a dataset can be about 2 GB per election.

## Run frontend and API separately

For local development, use Java 21 and Node.js 20.19+ (or 22.12+).

Start the API, which uses the development profile and an in-memory H2 database by default:

```sh
cd api
./mvnw spring-boot:run
```

In another terminal, start the frontend and point it at the API:

```sh
cd web
npm ci
VITE_API_URL=http://localhost:8081/api npm run dev
```

Vite prints the local frontend URL when it starts.

## Tests and build

```sh
# Frontend tests
cd web
npm test

# Frontend type-check and production build
npm run build

# Backend tests
cd ../api
./mvnw test
```

## Repository guide

- `web/` — Vue application, views, components, and frontend tests
- `api/` — Spring Boot API and its configuration
- `docs/` — project documentation, including architecture and data diagrams
- `docker-compose.yml` — local multi-service setup

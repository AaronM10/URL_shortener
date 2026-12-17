# URL Shortener

A URL shortening service built with **Spring Boot** and **PostgreSQL**. It's a small app, but I mainly built it to practise the infrastructure around a service: containerising it with **Docker**, running it on **Kubernetes**, and automating build/test/deploy with a **Jenkins** pipeline. It's set up so more microservices can be added alongside it later, rather than growing into one big app.

> 🚧 **Work in progress.** Creating short codes works now. Redirects, click tracking and user accounts are next (see [Roadmap](#roadmap)).

---

## Tech stack

| Area | Tools |
|---|---|
| Language / framework | Java 17, Spring Boot 3.3 (Web, Data JPA) |
| Database | PostgreSQL 16 |
| API docs | springdoc-openapi (Swagger UI) |
| Build | Gradle (wrapper included) |
| Containerisation | Docker (multi-stage build) |
| Orchestration | Kubernetes (Deployment, StatefulSet, Services, ConfigMap, Secrets) |
| CI/CD | Jenkins (declarative pipeline) |

---

## Architecture

```
              ┌──────────────────────────── Kubernetes cluster ────────────────────────────┐
              │                                                                             │
 Client ──► NodePort :30081 ──► urlshortener-app (Spring Boot, :8081)                        │
              │                       │                                                     │
              │                       ▼  JDBC                                               │
              │               postgres-service :5432 ──► urlshortener-db (PostgreSQL 16)    │
              │                                           └─ 1Gi PersistentVolumeClaim      │
              └─────────────────────────────────────────────────────────────────────────────┘
```

- **App:** a Spring Boot Deployment, exposed outside the cluster by a NodePort Service on port `30081`.
- **Database:** a PostgreSQL StatefulSet with a persistent volume so data survives pod restarts. An init script in a ConfigMap creates the table on first start.
- **Credentials:** the database username and password come from a Kubernetes Secret (`secret-postgres`) and are never hard-coded in the manifests.

### Code layout

```
services/UrL_shortener_Service/
├── src/main/java/Url_shortener/
│   ├── Application.java              # Spring Boot entry point
│   ├── Controllers/                  # REST endpoints
│   ├── Service/                      # Business logic (code generation)
│   ├── Repository/                   # Spring Data JPA repository
│   ├── Domain/                       # JPA entity
│   └── DTO/                          # Request/response objects
├── k8s/
│   ├── app.yaml                      # App Deployment + NodePort Service
│   ├── postgres.yaml                 # Postgres StatefulSet + Service
│   └── postgres-config.yml           # ConfigMap with init.sql
├── Dockerfile                        # Multi-stage build (JDK → JRE)
├── Jenkinsfile                       # CI/CD pipeline
└── build.gradle
```

---

## How it works

1. A client sends a long URL to `POST /shorten/create`.
2. The service generates a random **6-character code** using upper- and lowercase letters.
3. It checks the database for a clash and generates a new code if the one it made is already taken.
4. The code, the original URL and a click counter (starting at 0) are saved to PostgreSQL and returned.

---

## API

### Create a short URL

`POST /shorten/create`

**Request**
```json
{
  "longURL": "https://www.example.com/some/very/long/path"
}
```

**Response** `200 OK`
```json
{
  "code": "aBcDeF",
  "longURL": "https://www.example.com/some/very/long/path",
  "numberOfClicks": 0
}
```

**Example with curl**
```bash
curl -X POST http://localhost:8081/shorten/create \
  -H "Content-Type: application/json" \
  -d '{"longURL": "https://www.example.com"}'
```

Interactive API docs are at **`/swagger-ui.html`** while the app is running.

---

## Getting started

### Prerequisites

- Java 17
- Docker
- A Kubernetes cluster (e.g. Minikube, kind or Docker Desktop's built-in cluster) and `kubectl`
- *(Optional)* Jenkins with Docker available to the agent

### 1. Run locally with Gradle

You'll need a PostgreSQL instance running. Update the datasource settings in `src/main/resources/application.properties`, or override them with environment variables:

```bash
cd services/UrL_shortener_Service

export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/urlshortener
export SPRING_DATASOURCE_USERNAME=<your-user>
export SPRING_DATASOURCE_PASSWORD=<your-password>

./gradlew bootRun
```

The app starts on **http://localhost:8081**.

### 2. Build the Docker image

```bash
cd services/UrL_shortener_Service
docker build -t aaronm10/shortener-service:v1 .
```

The Dockerfile uses a multi-stage build. It compiles with the full JDK, then copies only the JAR into a smaller JRE image.

### 3. Deploy to Kubernetes

Create the database credentials Secret first. The manifests expect it to be named `secret-postgres`:

```bash
kubectl create secret generic secret-postgres \
  --from-literal=username=<db-user> \
  --from-literal=password=<db-password>
```

Then apply the manifests:

```bash
cd services/UrL_shortener_Service/k8s
kubectl apply -f postgres-config.yml
kubectl apply -f postgres.yaml
kubectl apply -f app.yaml
```

Check everything is running:

```bash
kubectl get pods
kubectl get svc
```

The API is then reachable at `http://<node-ip>:30081`. On Minikube, `minikube service urlshortener-app-service --url` gives you the address.

---

## CI/CD pipeline

The `Jenkinsfile` defines a declarative pipeline with these stages:

1. **Checkout:** pulls the latest code from the repo
2. **Build:** compiles the service with Gradle
3. **Test:** runs the JUnit test suite
4. **Build image:** containerises the service with Docker
5. **Push image:** pushes the image to Docker Hub
6. **Deploy:** deploys to Kubernetes *(placeholder, in progress)*

---

## Roadmap

- [ ] `GET /{code}` endpoint that redirects to the original URL
- [ ] Increment `numberOfClicks` on each redirect
- [ ] Validate submitted URLs
- [ ] Link short URLs to users (user service as a separate microservice)
- [ ] Automated Kubernetes deploy stage in Jenkins
- [ ] Unit and integration tests for the service layer
- [ ] Ingress in place of NodePort

---

## Author

**Aaron Mojica:** [github.com/AaronM10](https://github.com/AaronM10)

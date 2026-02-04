[![Live](https://img.shields.io/badge/Live-aibank.com-brightgreen)](https://aibank.com)

[![Deploy with Vercel](https://vercel.com/button)](https://vercel.com/new/clone?repository-url=https://github.com/hussaincode/AIBank&project-name=ai-bank&root-directory=frontend&env=VITE_API_BASE&envDescription=Backend%20base%20URL&envLink=https%3A%2F%2Faibank.com)

# Banking System (Microservices)

Full microservices banking system in Java Spring Boot with PostgreSQL, Docker, Kubernetes, Jenkins multibranch pipeline, and manual AWS EC2 + K8s deployment.

## Services
- `auth-service`: user registration/login + JWT issuance
- `accounts-service`: bank accounts and balances
- `ledger-service`: ledger entries
- `payments-service`: transfers
- `kyc-service`: KYC profiles
- `loans-service`: loans
- `cards-service`: cards
- `limits-service`: account limits
- `audit-service`: audit events
- `reports-service`: report requests
- `fraud-service`: fraud cases

Each service exposes a basic REST API at `/{service}` with `POST`, `GET /{id}`, and `GET ?userId=...` (except auth which uses `/auth/register` and `/auth/login`).

## Local Development (Docker Compose)
```bash
docker compose up --build
```
Ports:
- `auth-service` -> `http://localhost:8081`
- `accounts-service` -> `http://localhost:8082`
- `ledger-service` -> `http://localhost:8083`
- `payments-service` -> `http://localhost:8084`
- `kyc-service` -> `http://localhost:8085`
- `loans-service` -> `http://localhost:8086`
- `cards-service` -> `http://localhost:8087`
- `limits-service` -> `http://localhost:8088`
- `audit-service` -> `http://localhost:8089`
- `reports-service` -> `http://localhost:8090`
- `fraud-service` -> `http://localhost:8091`

## Auth Quickstart
```bash
# Register
curl -X POST http://localhost:8081/auth/register   -H "Content-Type: application/json"   -d '{"email":"demo@bank.com","passwordHash":"pass123","role":"USER"}'

# Login
TOKEN=$(curl -s -X POST http://localhost:8081/auth/login   -H "Content-Type: application/json"   -d '{"email":"demo@bank.com","password":"pass123"}' | jq -r .token)

# Use token
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8082/accounts?userId=1"
```

## Kubernetes (Manual)
Apply manifests:
```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/config.yaml
kubectl apply -f k8s/postgres/postgres.yaml
kubectl apply -f k8s/services
kubectl apply -f k8s/ingress.yaml
```
Update images after pushing:
```bash
kubectl -n banking set image deployment/auth-service auth-service=<ECR_REPO>/auth-service:<TAG>
```

## AWS EC2 + K8s (Manual Outline)
1. Provision EC2 instances (at least 1 control plane + 2 workers).
2. Install container runtime + Kubernetes (kubeadm).
3. Configure security groups for ports 22, 6443, and your ingress (80/443).
4. Install NGINX Ingress Controller.
5. Build and push Docker images to ECR.
6. Apply manifests in `k8s/`.

## Jenkins Multibranch
- Root `Jenkinsfile` uses shared library steps (`bank-shared-lib`).
- Template shared library lives in `ci/shared-library` (move to its own repo and register in Jenkins).

## Notes
- All services use PostgreSQL with their own database.
- Auth uses JWT; all non-auth services validate JWT tokens.
- This is a baseline scaffold. Add inter-service calls, eventing, and domain rules as needed.

## Payment Flow (Inter-service)
`payments-service` orchestrates a transfer:
- Debits the source account via `accounts-service`
- Credits the destination account via `accounts-service`
- Creates ledger entries via `ledger-service`
- Marks transfer `SUCCESS` or `FAILED`

It uses a service JWT generated with the shared `JWT_SECRET`.

## Flyway Migrations + Seeds
Each service includes Flyway migrations in `src/main/resources/db/migration`:
- `V1__init.sql` creates tables
- `V2__seed.sql` inserts dev seed data

Auth seed user (dev only):
- email: `demo@bank.com`
- password: `pass123`

Note: the auth service allows plaintext password matches **only for non-bcrypt hashes** (dev-only fallback). Remove this before production.

## Kustomize
Base and overlays live under `k8s/kustomize`:
- `k8s/kustomize/base`
- `k8s/kustomize/overlays/dev`
- `k8s/kustomize/overlays/stage`
- `k8s/kustomize/overlays/prod`

Example:
```bash
kubectl apply -k k8s/kustomize/overlays/dev
```

## mTLS + JWT Validation
All non-auth services now enforce JWT `issuer` and `audience` claims.

mTLS is supported via Spring Boot SSL config. Provide a server keystore and a truststore of client CAs, then set:
```
server:
  ssl:
    enabled: true
    key-store: ${SSL_KEYSTORE}
    key-store-password: ${SSL_KEYSTORE_PASSWORD}
    key-store-type: PKCS12
    trust-store: ${SSL_TRUSTSTORE}
    trust-store-password: ${SSL_TRUSTSTORE_PASSWORD}
    trust-store-type: PKCS12
    client-auth: need
```

You can mount certs as Kubernetes secrets and set the env vars above in each deployment.

## Helm
Helm chart is available at `helm/banking`.

Example install:
```bash
helm install banking helm/banking   --set image.registry=<ECR_REPO>   --set image.tag=prod
```

## Kafka Outbox + Strict Saga
- Payments emit outbox events to Kafka topic `bank.outbox`.
- Transfer execution is handled by `PaymentSagaProcessor` with compensation and retries.
- Configure Kafka via `KAFKA_BOOTSTRAP` and outbox topic via `OUTBOX_TOPIC`.

## Helm Profiles + TLS
Use environment-specific values:
```bash
helm install banking helm/banking -f helm/banking/values-prod.yaml
```

To enable TLS, set `ingress.tls.enabled=true` and provide a cert-manager issuer + secret name in values.
Secrets template is in `helm/banking/templates/secrets.yaml`.

## Frontend (React)
Frontend lives in `frontend/` and targets the same backend services.

Run locally:
```bash
cd frontend
npm install
npm run dev
```

Set API base URL:
```bash
VITE_API_BASE=http://localhost:8081
```

## Frontend Features
- Detail view (`GET /{id}`), update (`PUT /{id}`), delete (`DELETE /{id}`)
- Dashboard with simple charts and token claims
- Role-aware UI (update/delete disabled unless role is `ADMIN`)

## Frontend Additions
- Aggregated dashboard metrics (accounts, loans, limits)
- Search + pagination for lists
- Admin-only danger zone delete with confirmation

## Analytics Service
New service `analytics-service` provides server-side aggregation:
- `/analytics/summary` for dashboard totals
- `/analytics/search?query=...` for federated search

## Analytics Pagination + Audit
- `/analytics/search?query=...&page=1&size=20` returns paged results.
- `/analytics/audit` logs export/search actions to `audit-service`.

## Advanced Analytics
- Server-side cached aggregates (Postgres table `aggregate_metrics`)
- Search supports `userId`, `accountId`, `fromDate`, `toDate` filters
- Analytics search/export visible to `ADMIN` role only

## AI Bank Frontend Deployment (Vercel)
Frontend app name: **AI Bank**

Set backend URL:
- `frontend/.env.production` uses `https://aibank.com`

Vercel steps:
1. Import the `frontend` folder as a Vercel project.
2. Build command: `npm run build`
3. Output directory: `dist`
4. Environment variable: `VITE_API_BASE=https://aibank.com`

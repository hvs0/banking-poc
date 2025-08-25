# Banking POC — Completion Pack

This pack contains the missing deliverables for your POC:

- React UI (Super Admin + Customer)
- Documentation (setup, API examples, UI access)
- Test cases for System 1 & 2

## 1) Backend Ports & Auth (expected)

- **System 1 (Router)**: `http://localhost:8081`
- **System 2 (Core)**: `http://localhost:8082`

System 2 uses **HTTP Basic** with in-memory users (see `SecurityConfig`). Example users:

- `admin` / `admin123` — role `ADMIN`
- `alice` / `1234` — role `CUSTOMER` (card `4000123412341234`)
- `bob` / `1234` — role `CUSTOMER` (card `4000567890123456`)

> Adjust ports and credentials as per your code if different.

## 2) React UI (Role-Based)

### Run

```bash
cd react-ui
npm install
# Optionally set backend URLs:
# echo "VITE_SYSTEM1=http://localhost:8081
VITE_SYSTEM2=http://localhost:8082" > .env
npm run dev
```

Open the app at the URL printed in the terminal (default http://localhost:5173).

### Use

- Set **username/password** (stored only in sessionStorage for demo) to send **Basic Auth** headers.
- Choose **Customer** or **Super Admin** view from the dropdown.
- **Customer** can view **own transactions** and perform **Top-Up / Withdraw** via **System 1** router.
- **Super Admin** views **all transactions** (from System 2).

## 3) API Examples (curl)

### 3.1 Health (System 1)
```bash
curl -u alice:1234 http://localhost:8081/health
```

### 3.2 Routed Top-Up (via System 1)
```bash
curl -u alice:1234 -X POST http://localhost:8081/transaction   -H "Content-Type: application/json"   -d '{"cardNumber":"4000123412341234","pin":"1234","amount":200,"type":"topup"}'
```

### 3.3 Routed Withdraw (via System 1)
```bash
curl -u alice:1234 -X POST http://localhost:8081/transaction   -H "Content-Type: application/json"   -d '{"cardNumber":"4000123412341234","pin":"1234","amount":50,"type":"withdraw"}'
```

### 3.4 Unsupported Card Range (declined by System 1)
```bash
curl -u alice:1234 -X POST http://localhost:8081/transaction   -H "Content-Type: application/json"   -d '{"cardNumber":"5100123412341234","pin":"1234","amount":50,"type":"withdraw"}'
# => {"status":"DECLINED","reason":"Card range not supported"}
```

### 3.5 Customer — My Transactions (System 2)
```bash
curl -u alice:1234 http://localhost:8082/me/transactions
```

### 3.6 Admin — All Transactions (System 2)
```bash
curl -u admin:admin123 http://localhost:8082/admin/transactions
```

## 4) Test Cases (JUnit)

Place the provided test files into your projects:

- **System 1** → `system1-router/src/test/java/com/banking/poc/system1/TransactionRoutingTests.java`
- **System 2** → `system2-core/src/test/java/com/banking/poc/system2/CoreProcessTests.java`

Run with Maven:
```bash
mvn -f system1-router/pom.xml test
mvn -f system2-core/pom.xml test
```

Covers:
- successful withdraw/top-up
- invalid PIN
- invalid card
- insufficient balance (withdraw)
- unsupported card range
- admin sees all transactions; customer sees own

## 5) Security Notes

- PINs hashed using **SHA-256**; never stored/logged in plaintext.
- Basic Auth demo only; for production use OAuth/OIDC and CSRF protection for browser sessions.


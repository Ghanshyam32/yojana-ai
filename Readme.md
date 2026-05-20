# 🇮🇳 Government Scheme Eligibility Checker — Backend

A Spring Boot REST API that helps Indian citizens discover government welfare schemes they are eligible for, powered by **Gemini AI** for intelligent matching.

> Built as a solo portfolio project targeting real-world impact — helping underserved Indian youth and rural citizens navigate 100+ government schemes they often don't know about.

---

## ✨ What It Does

A user submits a short profile (income, occupation, age, state, category) and the system:

1. Fetches all active schemes from PostgreSQL
2. Pre-filters by income eligibility to reduce token usage
3. Sends the filtered list + user profile to **Gemini 2.5 Flash**
4. Gemini returns the top matching schemes with a one-line reason for each
5. API returns a clean JSON response ready for any frontend to consume

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.x |
| Database | PostgreSQL 17 |
| ORM | Spring Data JPA + Hibernate |
| Migrations | Flyway |
| AI | Google Gemini 2.5 Flash (via REST) |
| HTTP Client | Spring WebFlux `WebClient` |
| Validation | Jakarta Bean Validation |
| Build | Maven |

---

## 📁 Project Structure

```
src/main/java/com/ghanshyam/govt_scheme_project/
├── controller/
│   └── EligibilityController.java      # POST /api/check-eligibility
├── service/
│   ├── EligibilityService.java         # Orchestration + pre-filter logic
│   └── GeminiMatcherService.java       # Gemini API integration
├── model/
│   ├── Scheme.java                     # DB entity
│   ├── UserProfile.java                # Request body
│   └── MatchResult.java                # Response DTO
├── repository/
│   └── SchemeRepository.java
└── config/
    ├── WebClientConfig.java            # WebClient bean
    └── JacksonConfig.java              # ObjectMapper bean

src/main/resources/
├── application.properties
└── db/migration/
    ├── V1__create_schemes_table.sql
    └── V2__seed_schemes.sql            # 30 real Indian govt schemes
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- PostgreSQL 17
- Maven 3.8+
- Google Gemini API key ([get one free at Google AI Studio](https://aistudio.google.com/app/apikey))

### 1. Clone the repo

```bash
git clone https://github.com/your-username/govt-scheme-project.git
cd govt-scheme-project
```

### 2. Create the database

```sql
CREATE DATABASE "govt-scheme";
```

### 3. Configure `application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/govt-scheme
spring.datasource.username=your_pg_username
spring.datasource.password=your_pg_password

spring.jpa.open-in-view=false

gemini.api-key=YOUR_GEMINI_API_KEY_HERE
gemini.api-url=https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent
```

> ⚠️ Never commit your API key. Add `application.properties` to `.gitignore` or use environment variables.

### 4. Run

```bash
mvn spring-boot:run
```

Flyway will automatically create tables and seed 30 schemes on first run.

---

## 📡 API Reference

### Health Check

```
GET /api/health
```

**Response:**
```
OK
```

---

### Check Eligibility

```
POST /api/check-eligibility
Content-Type: application/json
```

**Request Body:**

```json
{
  "incomeRange": "BELOW_1L",
  "occupation": "FARMER",
  "landOwnership": "SMALL",
  "category": "OBC",
  "primaryNeed": "agriculture",
  "age": 35,
  "state": "Uttar Pradesh",
  "gender": "MALE"
}
```

**Field Reference:**

| Field | Allowed Values |
|---|---|
| `incomeRange` | `BELOW_1L`, `1L_TO_3L`, `3L_TO_8L`, `ABOVE_8L` |
| `occupation` | `FARMER`, `STUDENT`, `UNORGANISED`, `SALARIED`, `UNEMPLOYED` |
| `landOwnership` | `NONE`, `SMALL`, `LARGE` |
| `category` | `GENERAL`, `OBC`, `SC`, `ST` |
| `primaryNeed` | `agriculture`, `housing`, `health`, `education`, `employment`, `skill` |
| `gender` | `MALE`, `FEMALE`, `OTHER` |

**Sample Response:**

```json
[
  {
    "schemeCode": "PM_KISAN",
    "name": "PM Kisan Samman Nidhi",
    "benefitSummary": "₹6,000/year directly to bank account in 3 instalments",
    "reason": "Farmer with small landholding and low income qualifies for direct income support.",
    "applyUrl": "https://pmkisan.gov.in",
    "category": "INCOME",
    "ministry": "Ministry of Agriculture"
  },
  {
    "schemeCode": "AYUSHMAN_BHARAT",
    "name": "Ayushman Bharat PM-JAY",
    "benefitSummary": "₹5 lakh/year free hospitalisation at empanelled hospitals",
    "reason": "Low income agricultural worker likely qualifies for free health coverage.",
    "applyUrl": "https://pmjay.gov.in",
    "category": "HEALTH",
    "ministry": "Ministry of Health"
  }
]
```

---

## 🧠 How the AI Matching Works

```
User Profile
     │
     ▼
Pre-filter by income (Java) ──► reduces 30 → ~10 schemes
     │
     ▼
Gemini 2.5 Flash
  - Reads user profile
  - Analyses each scheme's eligibility criteria
  - Returns top 6 matches ranked by relevance
  - Writes a one-line reason per match
     │
     ▼
Hydrate with full scheme details from DB
     │
     ▼
JSON Response
```

Gemini is prompted with strict JSON-only output instructions and `thinkingBudget: 0` to keep responses fast and within token limits.

---

## 🗂 Schemes Coverage

The seed data includes 30 real Indian government schemes across categories:

| Category | Examples |
|---|---|
| Income Support | PM Kisan, e-Shram, MGNREGA |
| Housing | PM Awas Yojana (Urban + Gramin) |
| Health | Ayushman Bharat PM-JAY |
| Education | NSP Scholarship, Sukanya Samriddhi |
| Skill & Employment | PM Vishwakarma, PMKVY, Startup India |
| Credit | Mudra Yojana, KCC, Stand-Up India |

---

## 🔮 Roadmap

- [ ] React frontend (in progress)
- [ ] State-specific scheme filtering
- [ ] Scheme detail page with step-by-step apply guide
- [ ] Hindi language support
- [ ] Caching Gemini responses for repeated profiles
- [ ] User authentication + saved results

---

## 👨‍💻 Author

**Ghanshyam** — Java Backend Developer  
[LinkedIn](https://www.linkedin.com/in/ghanshyam-mishra-se/) · [GitHub](https://github.com/Ghanshyam32)

---

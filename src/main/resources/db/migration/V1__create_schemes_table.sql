-- V1__create_schemes_table.sql

CREATE TABLE schemes (
                         id              BIGSERIAL PRIMARY KEY,
                         scheme_code     VARCHAR(100) UNIQUE NOT NULL,
                         name            VARCHAR(300) NOT NULL,
                         description     TEXT NOT NULL,

    -- Plain English eligibility — this is what we feed to Gemini
                         eligibility_text TEXT NOT NULL,

    -- Structured fields for basic filtering (optional pre-filter before Gemini)
                         max_annual_income_inr   BIGINT,         -- NULL means no income limit
                         min_age                 INT,
                         max_age                 INT,
                         applicable_categories   TEXT[],         -- {'GEN','OBC','SC','ST'} or NULL for all
                         applicable_occupations  TEXT[],         -- {'FARMER','STUDENT','UNORGANISED',...}
                         applicable_states       TEXT[],         -- NULL means central (all states)

                         category        VARCHAR(100),           -- HOUSING, HEALTH, EDUCATION, INCOME, SKILL
                         benefit_summary VARCHAR(500) NOT NULL,  -- one-line benefit, shown in result card
                         apply_url       VARCHAR(1000),
                         ministry        VARCHAR(300),
                         is_active       BOOLEAN DEFAULT TRUE,
                         created_at      TIMESTAMP DEFAULT NOW(),
                         updated_at      TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_schemes_active ON schemes(is_active);
CREATE INDEX idx_schemes_category ON schemes(category);
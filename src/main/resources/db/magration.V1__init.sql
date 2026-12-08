CREATE TABLE auth.users (
                            id BIGSERIAL PRIMARY KEY,
                            name VARCHAR(255) NOT NULL,
                            email VARCHAR(255) NOT NULL UNIQUE,
                            password VARCHAR(255) NOT NULL,
                            role VARCHAR(10) DEFAULT 'USER' CHECK (role IN ('USER', 'ADMIN')),
                            address TEXT,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE auth.refresh_token (
                                    id BIGSERIAL PRIMARY KEY,
                                    token TEXT NOT NULL UNIQUE,
                                    user_id BIGINT NOT NULL,
                                    expires_at TIMESTAMP NOT NULL,
                                    created TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    CONSTRAINT fk_refresh_token_user
                                        FOREIGN KEY (user_id) REFERENCES auth.users(id) ON DELETE CASCADE
);

INSERT INTO auth.users (name, email, password, role, address)
VALUES (
           'Admin',
           'admin@fama.com',
           '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
           'ADMIN',
           'Admin HQ'
       );
-- Создание расширения для UUID если нужно
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Создание дополнительных ролей если необходимо
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'bank_user') THEN
        CREATE ROLE bank_user WITH LOGIN PASSWORD 'bank_password';
    END IF;
END
$$;

-- Предоставление прав на базу данных
GRANT ALL PRIVILEGES ON DATABASE bank_cards_db TO postgres;
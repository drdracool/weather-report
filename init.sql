-- 1. Create the role/user if it doesn't exist
DO
$$
    BEGIN
        IF NOT EXISTS (
            SELECT FROM pg_catalog.pg_roles
            WHERE rolname = 'draco'
        ) THEN
            CREATE ROLE draco LOGIN PASSWORD '111' CREATEDB;
        ELSE
            ALTER ROLE draco LOGIN PASSWORD '111' CREATEDB;
        END IF;
    END
$$;

-- 2. Grant schema permissions explicitly
GRANT USAGE, CREATE ON SCHEMA public TO draco;

-- 3. Grant privileges on all existing tables and sequences in public (if any exist)
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO draco;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO draco;

-- 4. Ensure draco automatically gets permissions on future tables created in public
ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL PRIVILEGES ON TABLES TO draco;

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT ALL PRIVILEGES ON SEQUENCES TO draco;
#!/bin/bash
# Create keycloak_db if it doesn't exist
psql -U postgres -tc "SELECT 1 FROM pg_database WHERE datname = 'keycloak_db'" | grep -q 1 || psql -U postgres -c "CREATE DATABASE keycloak_db"

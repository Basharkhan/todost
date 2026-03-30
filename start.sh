#!/bin/bash

# Start the database
echo "Starting MySQL database..."
if command -v docker-compose &> /dev/null
then
    docker-compose up -d
else
    docker compose up -d
fi

# Wait for MySQL to be ready (optional but recommended)
echo "Waiting for database to initialize..."
sleep 10

# Start the backend in the background
echo "Starting Spring Boot backend..."
cd backend
./mvnw spring-boot:run &
BACKEND_PID=$!
cd ..

# Start the frontend
echo "Starting Flutter frontend..."
cd frontend
flutter run

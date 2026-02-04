#!/bin/bash

#!curl --location 'http://localhost:8080/auth/login' \
  #!--header 'Content-Type: application/json' \
  #!--data-raw '{ "email": "admin@example.com", "password": "admin123" }'

curl -X POST \
  http://localhost:8080/auth/register \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Admin",
    "email": "admin@example.com",
    "password": "admin123"
}' 
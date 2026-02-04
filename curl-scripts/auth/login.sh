#!/bin/bash

#!curl.exe --request POST "http://localhost:8080/auth/login" `
#!--header "Content-Type: application/json" `
#!--data-raw '{ "email": "admin@example.com", "password": "admin123" }'

curl -X POST \
  http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "admin@example.com",
    "password": "admin123"
}' 
  
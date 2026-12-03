#!/bin/zsh

export GMAIL_USERNAME="mpredli@gmail.com"
export GMAIL_APP_PASSWORD="<GMAIL_APP_PASSWORD>"

curl -X POST http://localhost:8080/api/emails/send \
  -H "Content-Type: application/json" \
  -d '{
    "to": "mike@redlich.net",
    "subject": "Jakarta Mail 2.1 Demo Application",
    "body": "<p>Greetings from the <strong>Jakarta Mail 2.1</strong> demo application.</p>",
    "html": true
  }'

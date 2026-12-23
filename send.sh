#!/bin/zsh

export GMAIL_USERNAME="mpredli@gmail.com"
export GMAIL_APP_PASSWORD="<GMAIL_APP_PASSWORD>"

curl -i -X POST http://localhost:8080/mail/api/gmail/messages \
  -H "Content-Type: application/json" \
  -d '{
    "to": "mpredli@gmail.com",
    "subject": "Jakarta Mail 2.1 Demo Application",
    "body": "<p>Greetings from the <strong>Jakarta Mail 2.1</strong> demo application.</p>",
    "html": true
    }'

curl -i -X POST http://localhost:8080/mail/api/gmail/messages/ \
  -H "Content-Type: application/json" \
  -d '{
    "to":[mpredli@gmail.com"],
    "subject":"Jakarta Mail 2.1 Demo Application",
    "body":"<p>Greetings from the <strong>Jakarta Mail 2.1</strong> demo application using JNDI.</p>",
    "html":true
    }'

#!/bin/zsh

export GMAIL_USERNAME="mpredli@gmail.com"
export GMAIL_APP_PASSWORD="<GMAIL_APP_PASSWORD>"

curl -i -X POST http://localhost:8080/mail/api/gmail/messages/ \
  -H "Content-Type: application/json" \
  -d '{"to":["mpredli@gmail.com"],"subject":"Hello","body":"Sent via JNDI MailSession","html":false}'

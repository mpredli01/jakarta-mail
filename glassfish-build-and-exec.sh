#!/bin/zsh

mvn clean package && java -jar /usr/local/bin/glassfish-embedded/glassfish-embedded-all-9.0.0-M4.jar target/mail.war

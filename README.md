# GitHub Repo Service

REST API на Spring Boot 3.5 + Java 21 to obtain immutable GitHub repositories and their branches.

## Backing API

This service proxies requests to GitHub REST API v3 at https://api.github.com.  
See the official docs: https://developer.github.com/v3


## Build & Run

```bash
mvn clean package
java -jar target/github-repo-service-0.0.1-SNAPSHOT.jar

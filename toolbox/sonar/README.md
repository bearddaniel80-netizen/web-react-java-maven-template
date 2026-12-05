# sonarqube

[Back to main](../../README.md)

## Description
SonarQube (often just called Sonar) is an open-source platform from SonarSource for continuous code quality and security analysis. It scans source code in 30+ languages (Java, Python, C#, JavaScript, and more) to detect bugs, code smells, security vulnerabilities, and duplicated code, and it tracks test coverage and technical debt over time. It integrates with CI/CD pipelines and tools like Maven, Gradle, and GitHub Actions, and can enforce "quality gates" that block code failing agreed standards. Teams choose it to catch problems early, keep codebases maintainable, and enforce consistent standards across projects, with SonarCloud as the hosted option and SonarLint as an IDE plugin for real-time feedback.
---

## How to run

Compatiable with `bash` or `zsh`.

```bash
bash ./install.sh -sonar
```

```zsh
zsh ./install.sh -sonar
```

[Dashboard](http://localhost:9000)

---

## Login

Username:
```text
admin
```

Password:
```text
Aql-java1234
```

---

## Creating Token

SONAR_TOKEN is an authentication token you generate inside SonarQube. It lets the scanner upload results without using your username and password.

How to create it

Start SonarQube (docker compose up -d sonarqube sonar-db) and log in at http://localhost:9000.
Click your avatar (top right) → My Account → Security.
Under Generate Tokens, enter a name (e.g. local-scanner) and choose a token type:
Project Analysis Token: limited to one project. Safest, but you'd need one per service.
Global Analysis Token: works for all projects. Easiest for your three services.
User Token: acts as you, with your full permissions. Avoid it for scanners.
Click Generate and copy the value right away. SonarQube shows it only once. It looks like sqp_... or sqa_... followed by a long hex string.

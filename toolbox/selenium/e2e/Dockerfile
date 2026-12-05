FROM gradle:8.12-jdk21

WORKDIR /app

COPY java/ .

RUN gradle dependencies --no-daemon > /dev/null 2>&1 || true


CMD ["gradle", "test", "--no-daemon"]
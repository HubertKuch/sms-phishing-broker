# Builder
FROM gradle:jdk17-alpine as builder

RUN apk add --update

WORKDIR /app
COPY ./ /app/

RUN gradle jar --no-daemon

# Result Container
FROM amazoncorretto:17-alpine

WORKDIR /app

# Copy built assets
COPY --from=builder /app/build/libs/smsMessage-*.jar /app/app.jar

# Copy startup files
COPY ./entrypoint.sh /app/

CMD [ "sh", "/app/entrypoint.sh" ]

EXPOSE 8080
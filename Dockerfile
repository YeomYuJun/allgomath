# jar 를 어디서 가져올지 고른다. builder(기본)는 이미지 안에서 gradle 로 빌드하고,
# context 는 빌드 컨텍스트의 build/libs 에 이미 있는 jar 를 쓴다(gradle 을 돌리지 않는다).
# 배포 워크플로는 앞 단계에서 빌드한 jar 가 있으므로 --build-arg JAR_SOURCE=context 로 부른다.
# 고르지 않은 쪽 단계는 BuildKit 이 건너뛴다
ARG JAR_SOURCE=builder

FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /app

# Gradle wrapper와 필수 파일 복사
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# 의존성 사전 다운로드 (캐시 최적화)
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon

# 소스 코드 복사 및 빌드
COPY src src
RUN ./gradlew build -x test --no-daemon

FROM scratch AS jar-from-builder
COPY --from=builder /app/build/libs/*-SNAPSHOT.jar /app.jar

FROM scratch AS jar-from-context
COPY build/libs/*-SNAPSHOT.jar /app.jar

FROM jar-from-${JAR_SOURCE} AS jar

# Production 이미지
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# 필수 패키지 설치 (모니터링용)
RUN apt-get update && apt-get install -y \
    curl \
    htop \
    && rm -rf /var/lib/apt/lists/*

# JAR 파일 복사
COPY --from=jar /app.jar app.jar

# 로그 디렉토리 생성
RUN mkdir -p /app/logs

# 비루트 사용자 생성
RUN addgroup --system spring && adduser --system --group spring
RUN chown -R spring:spring /app
USER spring

# JVM 최적화 환경변수
ENV JAVA_OPTS="-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+UseCompressedOops"

# 포트 노출
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 애플리케이션 실행
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
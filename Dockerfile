# 1. Java 21 기반 이미지 사용
FROM eclipse-temurin:21-jdk-alpine

# 2. 작업 디렉토리 설정 (가급적 설정해 주는 것이 관리하기 편합니다)
WORKDIR /app

# 3. 빌드 결과물 복사
# ReMU 때처럼 특정 버전을 명시해도 되지만, 빌드 시마다 버전이 바뀔 수 있으므로
# 보통 아래와 같이 와일드카드를 써서 하나만 쏙 가져오게 합니다.
COPY build/libs/*.jar app.jar

# 4. 포트 노출 (StayFit은 스프링이니 8080!)
EXPOSE 8080

# 5. 애플리케이션 실행
ENTRYPOINT ["java", "-jar", "app.jar"]
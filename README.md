# contacts-backend

Java 21과 Spring Boot 3.x 기반 주소록 REST API 백엔드 프로젝트입니다.

## 기술 스택

- Java 21
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database
- Lombok
- Gradle
- JUnit 5, MockMvc

## Package Structure

기준 패키지: `com.example.contacts`

| Package | Role |
| --- | --- |
| `controller` | HTTP 요청과 응답 처리 |
| `service` | 비즈니스 로직 처리 |
| `repository` | 데이터베이스 접근 |
| `entity` | 데이터베이스 테이블 매핑 |
| `dto` | 요청/응답 데이터 전달 객체 |
| `exception` | 예외 처리 |

## 실행 방법

```bash
./gradlew bootRun
```

서버는 `http://localhost:8080`에서 실행됩니다.

프론트엔드는 `contacts-frontend` 폴더에서 실행합니다.

```bash
cd ../contacts-frontend
npm install
npm run dev
```

프론트엔드는 `http://localhost:5173`에서 실행되며, 백엔드 `http://localhost:8080`과 연동됩니다.

## 테스트 방법

```bash
./gradlew clean test
```

## 학습 문서

- [전체 구조 분석](docs/architecture.md)
- [데이터 흐름 분석](docs/data-flow.md)
- [객체지향 분석](docs/oop-analysis.md)
- [자료구조 분석](docs/data-structure-analysis.md)
- [API 실행 흐름 분석](docs/api-flow.md)
- [프론트엔드-백엔드 연동 흐름](docs/frontend-backend-flow.md)

## API 명세

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/` | 서버 실행 상태와 주요 경로 안내 |
| `POST` | `/api/contacts` | 연락처 생성 |
| `GET` | `/api/contacts` | 연락처 전체 조회 |
| `GET` | `/api/contacts/{id}` | 연락처 단건 조회 |
| `PUT` | `/api/contacts/{id}` | 연락처 수정 |
| `DELETE` | `/api/contacts/{id}` | 연락처 삭제 |
| `GET` | `/api/contacts/search?keyword=kim` | 이름 또는 전화번호 검색 |
| `GET` | `/hello` | Hello API |

## curl 테스트 예시

### 0. 서버 상태 확인

```bash
curl http://localhost:8080/
```

### 1. 연락처 생성

```bash
curl -X POST http://localhost:8080/api/contacts \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Kim Minjun",
    "phoneNumber": "010-1111-2222",
    "email": "kim@example.com",
    "address": "Seoul",
    "memo": "friend"
  }'
```

### 2. 전체 조회

```bash
curl http://localhost:8080/api/contacts
```

### 3. 단건 조회

```bash
curl http://localhost:8080/api/contacts/1
```

### 4. 연락처 수정

```bash
curl -X PUT http://localhost:8080/api/contacts/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Kim Updated",
    "phoneNumber": "010-9999-8888",
    "email": "updated@example.com",
    "address": "Busan",
    "memo": "updated memo"
  }'
```

### 5. 연락처 삭제

```bash
curl -X DELETE http://localhost:8080/api/contacts/1
```

### 6. 이름/전화번호 검색

```bash
curl "http://localhost:8080/api/contacts/search?keyword=kim"
```

```bash
curl "http://localhost:8080/api/contacts/search?keyword=010"
```

## H2 콘솔 접속 방법

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:contactsdb`
- User Name: `sa`
- Password: 비워둠

## IntelliJ 설정

IntelliJ에서 프로젝트를 열 때는 `contacts-backend` 폴더를 Gradle 프로젝트로 엽니다.

- Project SDK: `Java 21`
- Gradle JVM: `Java 21` 권장, IntelliJ가 `Java 23`을 사용하는 경우도 Gradle Wrapper `8.10`에서 Sync 가능
- Gradle: `Use Gradle wrapper`
- Gradle Wrapper version: `8.10`

`jakarta`, `lombok`, `springframework` 심볼을 찾을 수 없다는 빨간 표시가 보이면 코드 문제가 아니라 Gradle 의존성이 IntelliJ에 import되지 않은 상태일 가능성이 높습니다. 아래 순서로 확인합니다.

1. `File > Project Structure > Project`에서 SDK를 `Java 21`로 설정합니다.
2. `Settings > Build, Execution, Deployment > Build Tools > Gradle`에서 `Use Gradle from`을 `gradle-wrapper.properties`로 설정합니다.
3. 같은 화면에서 `Gradle JVM`을 `Java 21` 또는 `Java 23`으로 설정합니다.
4. Gradle 도구 창에서 `Reload All Gradle Projects`를 실행합니다.
5. Lombok 관련 오류가 남으면 `Settings > Build, Execution, Deployment > Compiler > Annotation Processors`에서 annotation processing을 활성화합니다.
6. 계속 오류가 남으면 `File > Invalidate Caches...` 실행 후 프로젝트를 다시 엽니다.

## 예외 응답 형식

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-05-20T15:30:00",
  "fieldErrors": [
    {
      "field": "name",
      "message": "name must not be blank"
    }
  ]
}
```

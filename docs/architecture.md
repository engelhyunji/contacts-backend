# contacts-backend Architecture

이 문서는 `contacts-backend`와 연결된 `contacts-frontend`를 전체 구조 관점에서 설명한다. 초보자는 "요청이 어디로 들어와서 어디서 처리되는지"를 이해하고, 면접에서는 "계층형 아키텍처와 책임 분리"를 설명할 수 있어야 한다.

## 전체 그림

```text
React 화면
  -> HTTP 요청(fetch)
  -> Spring Controller
  -> Service
  -> Repository
  -> H2 Database
  -> Repository
  -> Service
  -> Controller
  -> JSON 응답
  -> React state 변경
  -> 화면 재렌더링
```

비유하면 React는 사용자가 보는 접수 창구이고, Spring Boot는 실제 업무를 처리하는 사무실이다. Controller는 접수 담당자, Service는 업무 담당자, Repository는 데이터 보관함 담당자, DB는 실제 보관함이다.

## 프로젝트 구조

```text
contacts-backend
  src/main/java/com/example/contacts
    config
    controller
    dto
    entity
    exception
    repository
    service
  src/main/resources/application.yml

contacts-frontend
  src/App.jsx
  src/main.jsx
  src/styles.css
```

## 패키지 역할

| 패키지 | 역할 |
| --- | --- |
| `config` | CORS 같은 웹 설정 |
| `controller` | HTTP 요청과 응답 처리 |
| `service` | 비즈니스 로직, 트랜잭션, Entity/DTO 변환 |
| `repository` | DB 접근 |
| `entity` | DB 테이블과 매핑되는 도메인 객체 |
| `dto` | API 요청/응답 데이터 객체 |
| `exception` | 예외와 에러 응답 처리 |

## 클래스 책임

| 클래스 | 위치 | 책임 |
| --- | --- | --- |
| `ContactsBackendApplication` | `src/main/java/com/example/contacts/ContactsBackendApplication.java` | Spring Boot 시작점 |
| `ContactController` | `controller/ContactController.java` | 연락처 API URL과 HTTP 응답 처리 |
| `HomeController` | `controller/HomeController.java` | `/` 서버 상태 응답 |
| `HelloController` | `controller/HelloController.java` | `/hello` 기본 응답 |
| `ContactService` | `service/ContactService.java` | 연락처 CRUD/Search 비즈니스 로직 |
| `ContactRepository` | `repository/ContactRepository.java` | JPA 기반 DB 접근 |
| `Contact` | `entity/Contact.java` | 연락처 Entity, 테이블 매핑, 수정 메서드 |
| `ContactCreateRequest` | `dto/ContactCreateRequest.java` | 생성 요청 DTO |
| `ContactUpdateRequest` | `dto/ContactUpdateRequest.java` | 수정 요청 DTO |
| `ContactResponse` | `dto/ContactResponse.java` | 응답 DTO |
| `GlobalExceptionHandler` | `exception/GlobalExceptionHandler.java` | 예외를 HTTP 에러 응답으로 변환 |
| `WebConfig` | `config/WebConfig.java` | 프론트엔드 CORS 허용 |

## ContactController 분석

`ContactController`는 `/api/contacts` 아래의 HTTP 요청을 받는다. 이 클래스는 DB를 직접 조회하지 않는다. 요청을 DTO로 받고, `ContactService`를 호출하고, 결과를 `ResponseEntity`로 감싸 반환한다.

주요 포인트:

- `@RestController`: 반환값을 JSON 응답으로 만든다.
- `@RequestMapping("/api/contacts")`: 공통 API 경로를 지정한다.
- `@RequiredArgsConstructor`: `final ContactService`를 받는 생성자를 만든다.
- `@RequestBody`: HTTP body JSON을 Java DTO로 변환한다.
- `@PathVariable`: `/api/contacts/{id}`의 id를 꺼낸다.
- `@RequestParam`: `/search?keyword=kim`의 keyword를 꺼낸다.
- `ResponseEntity`: HTTP 상태 코드와 body를 함께 제어한다.

면접식 답변:

> Controller는 HTTP 계층의 책임만 갖습니다. URL 매핑, 요청 DTO 수신, validation 트리거, Service 호출, HTTP 상태 코드 반환을 담당하고, 비즈니스 로직은 Service로 위임합니다.

## ContactService 분석

`ContactService`는 이 프로젝트의 핵심 업무 계층이다. Controller에서 받은 요청을 실제 업무 흐름으로 바꾼다.

책임:

- DTO를 Entity로 변환
- Entity를 DTO로 변환
- Repository 호출
- 없는 id 처리
- 트랜잭션 관리
- 생성, 조회, 수정, 삭제, 검색 규칙 처리

주요 포인트:

- `@Service`: Spring Bean으로 등록되는 서비스 계층 클래스다.
- `@Transactional`: DB 작업을 하나의 작업 단위로 묶는다.
- `@Transactional(readOnly = true)`: 조회 전용 트랜잭션이다.
- `ContactRepository` 주입: Service가 DB 접근을 Repository에 위임한다.

면접식 답변:

> Service는 유스케이스를 구현하는 계층입니다. Controller가 전달한 DTO를 받아 Entity로 변환하고, Repository를 통해 DB 작업을 수행한 뒤, 응답 DTO로 변환해 반환합니다.

## ContactRepository 분석

`ContactRepository`는 인터페이스지만 직접 구현체가 없어도 동작한다. `JpaRepository<Contact, Long>`를 상속하기 때문에 Spring Data JPA가 런타임에 구현체를 만들어준다.

주요 메서드:

- `findAll()`: 전체 조회
- `findById(Long id)`: id 단건 조회
- `save(Contact contact)`: 저장
- `delete(Contact contact)`: 삭제
- `findByNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(...)`: 이름 또는 전화번호 검색

면접식 답변:

> Repository는 데이터 접근을 추상화합니다. Service는 SQL이나 EntityManager를 직접 다루지 않고 Repository 인터페이스에 메시지를 보내 DB 작업을 수행합니다.

## Contact Entity 분석

`Contact`는 `contacts` 테이블과 매핑되는 Entity다.

필드:

- `id`
- `name`
- `phoneNumber`
- `email`
- `address`
- `memo`
- `createdAt`
- `updatedAt`

중요한 설계:

- 필드는 `private`
- getter만 제공
- 무분별한 setter 없음
- `updateContact()`로만 수정
- `@PrePersist`로 생성 시간 자동 설정
- `@PreUpdate`로 수정 시간 자동 갱신

면접식 답변:

> Contact Entity는 DB Row를 객체로 표현한 도메인 객체입니다. 상태를 private 필드로 숨기고, 의미 있는 메서드인 updateContact를 통해 상태를 변경하도록 하여 캡슐화를 적용했습니다.

## DTO 분석

DTO는 API 입출력용 객체다.

| DTO | 역할 |
| --- | --- |
| `ContactCreateRequest` | 생성 요청 데이터 |
| `ContactUpdateRequest` | 수정 요청 데이터 |
| `ContactResponse` | 응답 데이터 |

DTO를 나누는 이유:

- 생성 요청에는 `id`, `createdAt`, `updatedAt`이 필요 없다.
- 수정 요청은 수정 가능한 필드만 받는다.
- 응답은 서버가 만든 필드까지 포함한다.
- Entity를 외부에 직접 노출하지 않는다.

## React App.jsx 분석

`contacts-frontend/src/App.jsx`는 화면 상태와 API 요청을 관리한다.

주요 state:

| state | 자료형 | 역할 |
| --- | --- | --- |
| `contacts` | Array | 연락처 목록 |
| `form` | Object | 입력 폼 데이터 |
| `editingId` | number 또는 null | 수정 중인 연락처 id |
| `keyword` | string | 검색어 |
| `loading` | boolean | 요청 진행 상태 |
| `error` | string | 에러 메시지 |

`request()` 함수가 fetch 요청을 공통 처리한다. 백엔드 주소는 `http://localhost:8080`이다.

## 좋은 구조인 부분

- Controller와 Service 책임이 분리되어 있다.
- Entity를 Controller에서 직접 반환하지 않는다.
- DTO가 요청/응답별로 분리되어 있다.
- Repository를 인터페이스로 두어 DB 접근을 추상화했다.
- Entity가 setter 대신 의미 있는 수정 메서드를 가진다.
- 전역 예외 처리가 분리되어 있다.

## 개선 가능한 부분

- `ContactResponse.from()`과 Service의 `toResponse()` 중 하나로 변환 책임을 통일할 수 있다.
- 검색 조건이 복잡해지면 Repository 메서드 이름보다 `@Query`, Specification, QueryDSL을 고려할 수 있다.
- 프론트엔드 API 호출 로직을 `api/contactsApi.js`로 분리할 수 있다.
- 프론트엔드에서 생성/수정/삭제 후 전체 목록 재조회 대신 state를 부분 갱신할 수 있다.

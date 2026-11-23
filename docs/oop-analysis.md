# OOP Analysis

이 문서는 `contacts-backend`를 객체지향 프로그래밍 관점에서 설명한다.

## OOP 핵심 개념

| 개념 | 의미 |
| --- | --- |
| 객체 | 상태와 행동을 가진 단위 |
| 캡슐화 | 객체 내부 상태를 보호하고, 정해진 메서드로만 변경하게 하는 것 |
| 책임 분리 | 클래스마다 하나의 역할에 집중하게 하는 것 |
| 의존성 주입 | 필요한 객체를 직접 만들지 않고 외부에서 주입받는 것 |
| 메시지 전달 | 객체가 다른 객체의 메서드를 호출하며 협력하는 것 |

## 이 프로젝트에서 객체는 무엇인가

대표 객체:

- `Contact`
- `ContactCreateRequest`
- `ContactUpdateRequest`
- `ContactResponse`
- `ContactController`
- `ContactService`
- `ContactRepository`의 Spring Data JPA 구현체
- `ErrorResponse`

객체는 메모리 안에서 실제로 존재하는 값이다. 예를 들어 사용자가 연락처 생성을 요청하면 JSON은 `ContactCreateRequest` 객체가 되고, Service는 그것을 `Contact` Entity 객체로 바꾼다.

## Contact Entity는 왜 객체인가

`Contact`는 상태와 행동을 모두 가진다.

상태:

- `id`
- `name`
- `phoneNumber`
- `email`
- `address`
- `memo`
- `createdAt`
- `updatedAt`

행동:

- `updateContact(...)`
- `onCreate()`
- `onUpdate()`

따라서 `Contact`는 단순한 데이터 묶음이 아니라 "연락처"라는 도메인 객체다.

## DTO를 나눈 이유

| DTO | 이유 |
| --- | --- |
| `ContactCreateRequest` | 생성할 때 필요한 값만 받는다 |
| `ContactUpdateRequest` | 수정할 때 필요한 값만 받는다 |
| `ContactResponse` | 클라이언트에게 보여줄 값만 반환한다 |

생성 요청에는 `id`, `createdAt`, `updatedAt`이 필요 없다. 이 값들은 서버와 DB가 만든다. 응답에는 이 값들이 필요하다. 그래서 요청 DTO와 응답 DTO를 분리한다.

## ContactController의 책임

Controller는 HTTP 계층을 담당한다.

책임:

- URL 매핑
- request body/query/path 값 받기
- validation 실행
- Service 호출
- HTTP 상태 코드 반환

Controller는 비즈니스 로직을 직접 처리하지 않는다. Controller가 DB 조회나 Entity 수정을 직접 하면 HTTP 처리와 업무 규칙이 섞인다.

## ContactService의 책임

Service는 업무 규칙을 담당한다.

책임:

- 생성, 조회, 수정, 삭제, 검색 유스케이스 처리
- 트랜잭션 관리
- Repository 호출
- Entity/DTO 변환
- 없는 id에 대한 예외 처리

Service는 Controller와 Repository 사이의 중심 계층이다.

## ContactRepository가 인터페이스인 이유

`ContactRepository`는 `JpaRepository<Contact, Long>`를 상속한다. Spring Data JPA가 런타임에 구현체를 만들어준다.

장점:

- DB 접근을 추상화한다.
- Service가 SQL 세부사항을 몰라도 된다.
- 테스트와 유지보수에 유리하다.
- 메서드 이름으로 쿼리를 만들 수 있다.

## 의존성 주입

`ContactController`는 `ContactService`가 필요하다.

```java
private final ContactService contactService;
```

`ContactService`는 `ContactRepository`가 필요하다.

```java
private final ContactRepository contactRepository;
```

이 객체들은 직접 `new` 하지 않는다. Spring이 만들어서 생성자로 넣어준다.

`@RequiredArgsConstructor`는 `final` 필드를 받는 생성자를 자동으로 만든다.

예:

```java
public ContactController(ContactService contactService) {
    this.contactService = contactService;
}
```

## 캡슐화

`Contact`의 필드는 `private`이고 setter가 없다. 대신 `updateContact()`가 있다.

setter 방식:

```java
contact.setName(...)
contact.setPhoneNumber(...)
```

현재 방식:

```java
contact.updateContact(name, phoneNumber, email, address, memo);
```

`updateContact()`가 더 좋은 이유:

- 수정 의도가 명확하다.
- 상태 변경 지점을 한 곳에 모은다.
- 나중에 검증 규칙을 추가하기 쉽다.
- 아무 곳에서나 필드를 바꾸는 것을 막는다.

## 단일 책임 원칙

| 클래스 | 책임 |
| --- | --- |
| `ContactController` | HTTP 처리 |
| `ContactService` | 비즈니스 로직 |
| `ContactRepository` | DB 접근 |
| `Contact` | 연락처 상태와 변경 |
| `ContactCreateRequest` | 생성 요청 |
| `ContactUpdateRequest` | 수정 요청 |
| `ContactResponse` | 응답 데이터 |
| `GlobalExceptionHandler` | 예외 응답 변환 |

각 클래스가 자기 역할에 집중하기 때문에 변경 범위가 줄어든다.

## 객체 간 메시지 전달

생성:

```text
Controller -> Service: createContact(request)
Service -> Contact: new Contact(...)
Service -> Repository: save(contact)
Service -> Controller: ContactResponse 반환
```

수정:

```text
Controller -> Service: updateContact(id, request)
Service -> Repository: findById(id)
Service -> Contact: updateContact(...)
Service -> Controller: ContactResponse 반환
```

삭제:

```text
Controller -> Service: deleteContact(id)
Service -> Repository: findById(id)
Service -> Repository: delete(contact)
Controller -> Client: 204 No Content
```

## 좋은 설계

- Entity를 직접 반환하지 않는다.
- Controller에 비즈니스 로직이 없다.
- Service가 트랜잭션 경계다.
- Repository가 DB 접근을 추상화한다.
- Entity가 setter 대신 의미 있는 메서드를 가진다.
- 예외 처리가 전역으로 분리되어 있다.

## 개선 가능한 부분

- `ContactResponse.from()`과 Service의 `toResponse()` 중 하나로 변환 방식을 통일할 수 있다.
- DTO 변환이 많아지면 Mapper 클래스를 분리할 수 있다.
- Entity 내부에도 도메인 검증을 추가할 수 있다.
- 검색 조건이 복잡해지면 별도 검색 객체나 QueryDSL을 고려할 수 있다.

## 면접 답변용 요약

> 이 프로젝트는 Controller, Service, Repository, Entity, DTO로 책임을 나눈 계층형 구조입니다. Controller는 HTTP 요청을 받고 Service에 위임합니다. Service는 비즈니스 로직과 트랜잭션을 담당하며 Repository를 통해 DB에 접근합니다. Entity는 DB와 매핑되는 도메인 객체이고, DTO는 외부 API 입출력 전용 객체입니다. Contact Entity는 setter를 열지 않고 updateContact 메서드로 상태를 변경해 캡슐화를 적용했습니다.

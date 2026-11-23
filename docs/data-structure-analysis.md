# Data Structure Analysis

이 문서는 프로젝트에서 사용되는 자료구조를 설명한다.

## 주요 자료구조

| 자료구조 | 위치 | 역할 |
| --- | --- | --- |
| `Contact` 객체 | backend Entity | DB Row 하나를 Java 객체로 표현 |
| `ContactCreateRequest` | backend DTO | 생성 요청 JSON을 담는 객체 |
| `ContactUpdateRequest` | backend DTO | 수정 요청 JSON을 담는 객체 |
| `ContactResponse` | backend DTO | 응답 JSON으로 변환될 객체 |
| `List<Contact>` | Repository 결과 | Entity 여러 개의 목록 |
| `List<ContactResponse>` | Service/Controller 응답 | 응답 DTO 여러 개의 목록 |
| `Optional<Contact>` | id 조회 | 값이 있을 수도 없을 수도 있음을 표현 |
| `List<FieldError>` | validation 에러 | 잘못된 필드 목록 |
| JavaScript Array | React `contacts` | 화면에 표시할 연락처 목록 |
| JavaScript Object | React `form` | 입력 폼 데이터 |
| DB Row | H2 DB | 실제 저장된 연락처 한 줄 |
| JSON Object/Array | HTTP | 프론트엔드와 백엔드 사이의 데이터 형식 |

## List와 배열의 차이

배열은 크기가 고정된다.

```java
ContactResponse[] arr = new ContactResponse[10];
```

`List`는 크기가 변할 수 있다.

```java
List<ContactResponse> responses;
```

연락처 전체 조회나 검색은 결과가 0개, 1개, 여러 개일 수 있다. 그래서 고정 크기 배열보다 `List`가 적합하다.

## List<ContactResponse> 흐름

`ContactService.getAllContacts()`에서 생성된다.

```java
return contactRepository.findAll().stream()
        .map(this::toResponse)
        .toList();
```

흐름:

```text
DB Row 여러 개
  -> List<Contact>
  -> Stream<Contact>
  -> List<ContactResponse>
  -> JSON 배열
  -> React contacts 배열
```

검색도 같은 방식이다.

```java
return contactRepository
        .findByNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(keyword, keyword)
        .stream()
        .map(this::toResponse)
        .toList();
```

## Repository findAll() 결과

`findAll()`은 DB의 `contacts` 테이블 전체 Row를 조회한다.

DB:

| id | name | phone_number |
| --- | --- | --- |
| 1 | Kim | 010-1111-2222 |
| 2 | Lee | 010-3333-4444 |

Java 메모리:

```java
List<Contact> contacts = [
    Contact(id=1, name="Kim", ...),
    Contact(id=2, name="Lee", ...)
];
```

즉 DB Row 여러 개가 Entity 객체 여러 개가 되고, 이 객체들이 `List`에 담긴다.

## Entity와 DTO의 메모리 형태

`Contact` Entity:

- DB와 연결되는 객체
- JPA가 관리한다.
- 트랜잭션 안에서 변경 감지 대상이다.

`ContactResponse` DTO:

- API 응답용 객체
- DB와 직접 연결되지 않는다.
- JSON으로 변환된다.

```text
Contact Entity
  -> ContactResponse DTO
  -> JSON Object
```

## Optional<Contact>

`findById(id)`는 결과가 없을 수 있다. 그래서 `Contact`가 아니라 `Optional<Contact>`를 반환한다.

```java
contactRepository.findById(id)
        .orElseThrow(() -> new ContactNotFoundException(id));
```

의미:

- 값이 있으면 `Contact`
- 값이 없으면 예외 발생

이 덕분에 null 체크를 놓치는 실수를 줄일 수 있다.

## React 자료구조와 Java 자료구조 비교

| 개념 | React | Spring Boot |
| --- | --- | --- |
| 연락처 하나 | JavaScript Object | `ContactResponse` |
| 연락처 목록 | JavaScript Array | `List<ContactResponse>` |
| 입력 폼 | JavaScript Object `form` | `ContactCreateRequest`, `ContactUpdateRequest` |
| DB 저장 객체 | 없음 | `Contact` Entity |
| 검색어 | string | `String` |
| 없는 값 처리 | `null`, 빈 배열 | `Optional`, 빈 `List` |

## CRUD 자료구조

| API | 입력 | 내부 자료구조 | 출력 |
| --- | --- | --- | --- |
| 생성 | `ContactCreateRequest` | `Contact` | `ContactResponse` |
| 전체 조회 | 없음 | `List<Contact>` | `List<ContactResponse>` |
| 단건 조회 | `Long id` | `Optional<Contact>` | `ContactResponse` |
| 수정 | `Long id`, `ContactUpdateRequest` | `Contact` | `ContactResponse` |
| 삭제 | `Long id` | `Optional<Contact>` | 없음 |
| 검색 | `String keyword` | `List<Contact>` | `List<ContactResponse>` |

## 시간복잡도

| 작업 | 시간복잡도 관점 |
| --- | --- |
| Entity 생성 | `O(1)` |
| 단건 id 조회 | 보통 PK 인덱스 기반 `O(log n)` 또는 매우 빠른 조회 |
| 전체 조회 | `O(n)` |
| 검색 | `LIKE '%keyword%'`라 보통 `O(n)`에 가까움 |
| List 변환 | 결과 개수만큼 순회하므로 `O(n)` |
| 삭제 | 조회 비용 + Row 1개 삭제 |
| 수정 | 조회 비용 + Row 1개 update |

## 면접 답변용 요약

> 백엔드는 DB Row를 Contact Entity로 조회하고, Service에서 ContactResponse DTO로 변환합니다. 전체 조회와 검색은 결과가 여러 개일 수 있으므로 List<ContactResponse>를 사용하고, 단건 조회는 하나의 ContactResponse를 반환합니다. id 조회는 데이터가 없을 수 있기 때문에 Optional<Contact>로 표현하고, 없으면 예외를 발생시킵니다. 프론트엔드에서는 JSON 배열이 JavaScript Array로 변환되어 contacts state에 저장됩니다.

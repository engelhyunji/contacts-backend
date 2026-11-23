# API Flow

이 문서는 연락처 API 하나하나의 내부 실행 흐름을 설명한다.

공통 흐름:

```text
HTTP 요청
  -> ContactController
  -> ContactService
  -> ContactRepository
  -> DB
  -> Entity
  -> DTO
  -> JSON 응답
```

## 1. POST /api/contacts

연락처 생성 API다.

### 요청

```http
POST /api/contacts
Content-Type: application/json
```

```json
{
  "name": "Kim Minjun",
  "phoneNumber": "010-1111-2222",
  "email": "kim@example.com",
  "address": "Seoul",
  "memo": "friend"
}
```

### Controller

```java
createContact(@Valid @RequestBody ContactCreateRequest request)
```

`@RequestBody`가 JSON을 `ContactCreateRequest`로 변환한다. `@Valid`가 `name`, `phoneNumber`, `email` 검증을 실행한다.

### Service

```java
contactService.createContact(request)
```

흐름:

```text
ContactCreateRequest
  -> toEntity()
  -> Contact
  -> contactRepository.save(contact)
  -> toResponse()
  -> ContactResponse
```

### Repository/DB

```java
save(contact)
```

DB에서는 `insert`가 실행된다. 저장 직전에 `@PrePersist`가 `createdAt`, `updatedAt`을 채운다.

### 응답

```http
201 Created
```

```json
{
  "id": 1,
  "name": "Kim Minjun",
  "phoneNumber": "010-1111-2222",
  "email": "kim@example.com",
  "address": "Seoul",
  "memo": "friend",
  "createdAt": "2026-05-20T16:00:00",
  "updatedAt": "2026-05-20T16:00:00"
}
```

### 자료구조

- `ContactCreateRequest`
- `Contact`
- `ContactResponse`

### 예외

- validation 실패: 400
- DB 저장 실패: 500

## 2. GET /api/contacts

전체 조회 API다.

### 요청

```http
GET /api/contacts
```

### Controller

```java
getAllContacts()
```

### Service

```java
contactRepository.findAll().stream()
        .map(this::toResponse)
        .toList();
```

### Repository/DB

```java
findAll()
```

DB에서는 전체 Row 조회가 실행된다.

```sql
select * from contacts;
```

### 응답

```json
[
  {
    "id": 1,
    "name": "Kim Minjun",
    "phoneNumber": "010-1111-2222",
    "email": "kim@example.com",
    "address": "Seoul",
    "memo": "friend",
    "createdAt": "2026-05-20T16:00:00",
    "updatedAt": "2026-05-20T16:00:00"
  }
]
```

연락처가 없으면 `[]`이다.

### 자료구조

```text
List<Contact>
  -> List<ContactResponse>
  -> JSON Array
```

### 시간복잡도

전체 데이터 개수를 `n`이라고 하면 조회와 변환은 `O(n)`이다.

## 3. GET /api/contacts/{id}

단건 조회 API다.

### 요청

```http
GET /api/contacts/1
```

### Controller

```java
getContact(@PathVariable Long id)
```

`@PathVariable`이 URL의 `1`을 `Long id`로 바꾼다.

### Service

```java
Contact contact = getContactEntity(id);
return toResponse(contact);
```

### Repository/DB

```java
findById(id)
```

결과는 `Optional<Contact>`다.

```text
Optional<Contact>
  -> 값 있음: Contact
  -> 값 없음: ContactNotFoundException
```

### 응답

성공:

```json
{
  "id": 1,
  "name": "Kim Minjun",
  "phoneNumber": "010-1111-2222"
}
```

실패:

```json
{
  "status": 404,
  "message": "Contact not found. id=1",
  "timestamp": "2026-05-20T16:00:00",
  "fieldErrors": []
}
```

### 시간복잡도

PK 조회는 보통 인덱스 기반이라 빠르다. DTO 변환은 `O(1)`이다.

## 4. PUT /api/contacts/{id}

수정 API다.

### 요청

```http
PUT /api/contacts/1
Content-Type: application/json
```

```json
{
  "name": "Kim Updated",
  "phoneNumber": "010-9999-8888",
  "email": "updated@example.com",
  "address": "Busan",
  "memo": "updated memo"
}
```

### Controller

```java
updateContact(@PathVariable Long id,
              @Valid @RequestBody ContactUpdateRequest request)
```

id는 URL에서 오고, 수정 값은 body JSON에서 온다.

### Service

```java
Contact contact = getContactEntity(id);
contact.updateContact(...);
return toResponse(contact);
```

### Repository/DB

먼저 `findById(id)`로 수정 대상을 찾는다. 트랜잭션 안에서 Entity 값을 바꾸면 JPA 변경 감지로 update가 실행된다.

```text
select by id
  -> Contact Entity
  -> updateContact()
  -> @PreUpdate
  -> update contacts
```

### 응답

```json
{
  "id": 1,
  "name": "Kim Updated",
  "phoneNumber": "010-9999-8888",
  "email": "updated@example.com",
  "address": "Busan",
  "memo": "updated memo",
  "createdAt": "2026-05-20T16:00:00",
  "updatedAt": "2026-05-20T16:10:00"
}
```

### 예외

- validation 실패: 400
- id 없음: 404
- DB 실패: 500

## 5. DELETE /api/contacts/{id}

삭제 API다.

### 요청

```http
DELETE /api/contacts/1
```

### Controller

```java
deleteContact(@PathVariable Long id)
```

### Service

```java
Contact contact = getContactEntity(id);
contactRepository.delete(contact);
```

### Repository/DB

```text
findById(id)
  -> Contact
  -> delete(contact)
  -> delete from contacts where id = ?
```

### 응답

```http
204 No Content
```

body 없음.

### 예외

- id 없음: 404
- DB 실패: 500

## 6. GET /api/contacts/search?keyword=

검색 API다.

### 요청

```http
GET /api/contacts/search?keyword=kim
```

### Controller

```java
searchContacts(@RequestParam String keyword)
```

`@RequestParam`이 query string의 keyword를 꺼낸다.

### Service

```java
contactRepository
    .findByNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(keyword, keyword)
    .stream()
    .map(this::toResponse)
    .toList();
```

### Repository/DB

이름 또는 전화번호에 keyword가 포함된 Row를 찾는다.

```sql
where upper(name) like upper('%kim%')
   or upper(phone_number) like upper('%kim%')
```

### 응답

```json
[
  {
    "id": 1,
    "name": "Kim Minjun",
    "phoneNumber": "010-1111-2222"
  }
]
```

결과가 없으면:

```json
[]
```

### 자료구조

- `String keyword`
- `List<Contact>`
- `List<ContactResponse>`
- JSON 배열

### 시간복잡도

`LIKE '%keyword%'` 검색은 일반적으로 `O(n)`에 가깝다. 결과 변환은 결과 개수 `k`에 대해 `O(k)`다.

## 면접 답변용 요약

> 각 API는 Controller에서 HTTP 요청을 받고, Service로 유스케이스를 위임하며, Repository가 DB 접근을 담당합니다. 생성은 Request DTO를 Entity로 바꿔 저장하고, 조회와 검색은 Entity 목록을 Response DTO 목록으로 변환합니다. 단건 조회, 수정, 삭제는 findById가 Optional을 반환하므로 값이 없으면 ContactNotFoundException을 발생시켜 404로 응답합니다.

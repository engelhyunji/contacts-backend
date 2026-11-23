# Frontend Backend Flow

이 문서는 `contacts-frontend`의 React 화면과 `contacts-backend`의 Spring API가 어떻게 연결되는지 설명한다.

## 전체 흐름

```text
사용자 조작
  -> React state 변경
  -> fetch 요청
  -> Spring Controller
  -> Service
  -> Repository
  -> H2 DB
  -> JSON 응답
  -> React state 변경
  -> 화면 재렌더링
```

## React App.jsx 상태

`contacts-frontend/src/App.jsx`의 주요 state:

| state | 자료구조 | 역할 |
| --- | --- | --- |
| `contacts` | Array | 연락처 목록 카드 렌더링 |
| `form` | Object | 등록/수정 입력값 |
| `editingId` | number 또는 null | 수정 모드 여부 |
| `keyword` | string | 검색어 |
| `loading` | boolean | 로딩 표시 |
| `error` | string | 에러 메시지 표시 |

## API 요청 함수

`request(path, options)` 함수가 `fetch`를 감싼다.

```javascript
fetch(`${API_BASE_URL}${path}`, ...)
```

`API_BASE_URL`:

```javascript
http://localhost:8080
```

## 생성 흐름

React:

```text
사용자 입력
  -> form state 변경
  -> 등록 버튼 클릭
  -> handleSubmit()
  -> POST /api/contacts
```

요청 body:

```json
{
  "name": "Kim",
  "phoneNumber": "010-1111-2222",
  "email": "kim@example.com",
  "address": "Seoul",
  "memo": "friend"
}
```

Spring:

```text
ContactController.createContact()
  -> ContactService.createContact()
  -> ContactRepository.save()
  -> DB insert
  -> ContactResponse
```

React 응답 처리:

```text
resetForm()
  -> loadContacts()
  -> setContacts(data)
  -> 화면 재렌더링
```

## 수정 흐름

React:

```text
수정 버튼 클릭
  -> startEdit(contact)
  -> form에 기존 값 복사
  -> editingId 저장
  -> 수정 저장 클릭
  -> PUT /api/contacts/{editingId}
```

Spring:

```text
ContactController.updateContact()
  -> ContactService.updateContact()
  -> Repository.findById(id)
  -> Contact.updateContact()
  -> JPA 변경 감지
  -> DB update
  -> ContactResponse
```

React:

```text
resetForm()
  -> loadContacts()
  -> contacts 배열 갱신
```

## 삭제 흐름

React:

```text
삭제 버튼 클릭
  -> window.confirm()
  -> DELETE /api/contacts/{id}
```

Spring:

```text
ContactController.deleteContact()
  -> ContactService.deleteContact()
  -> Repository.findById(id)
  -> Repository.delete(contact)
  -> DB delete
  -> 204 No Content
```

React:

```text
loadContacts()
  -> setContacts(data)
  -> 삭제된 연락처가 사라진 화면 표시
```

## 검색 흐름

React:

```text
검색어 입력
  -> keyword state 변경
  -> 검색 버튼 클릭
  -> GET /api/contacts/search?keyword=kim
```

Spring:

```text
ContactController.searchContacts()
  -> ContactService.searchContacts(keyword)
  -> Repository 검색 메서드
  -> DB LIKE 검색
  -> List<Contact>
  -> List<ContactResponse>
```

React:

```text
JSON 배열 수신
  -> setContacts(data)
  -> 검색 결과만 카드로 렌더링
```

## 프론트엔드 자료구조와 백엔드 자료구조 비교

| 의미 | React | Spring |
| --- | --- | --- |
| 연락처 목록 | `contacts` Array | `List<ContactResponse>` |
| 연락처 하나 | JavaScript Object | `ContactResponse` |
| 입력 폼 | `form` Object | `ContactCreateRequest`, `ContactUpdateRequest` |
| DB 저장 객체 | 없음 | `Contact` Entity |
| 검색어 | `keyword` string | `String keyword` |
| 에러 | `error` string | `ErrorResponse` |

## CORS

프론트엔드는 `http://localhost:5173`에서 실행되고, 백엔드는 `http://localhost:8080`에서 실행된다. 주소가 다르므로 브라우저는 CORS 정책을 적용한다.

백엔드의 `WebConfig`에서 `/api/**`에 대해 `http://localhost:5173` origin을 허용한다.

## 실무 개선 포인트

- API 호출 함수를 `src/api/contactsApi.js`로 분리한다.
- 생성/수정/삭제 후 전체 목록 재조회 대신 React state를 부분 갱신할 수 있다.
- validation field error를 각 input 아래에 표시할 수 있다.
- `window.confirm` 대신 모달을 사용할 수 있다.
- 로딩 상태를 전체 화면 단위가 아니라 버튼/영역 단위로 나눌 수 있다.
- 검색 입력에 debounce를 적용할 수 있다.
- 백엔드 URL을 `.env` 파일의 `VITE_API_BASE_URL`로 분리할 수 있다.

## 면접 답변용 요약

> React는 contacts 배열과 form 객체를 state로 관리합니다. 사용자가 생성, 수정, 삭제, 검색을 수행하면 fetch로 Spring Boot API를 호출합니다. 백엔드는 Controller, Service, Repository 계층을 거쳐 DB 작업을 수행하고, 결과를 ContactResponse 또는 List<ContactResponse>로 반환합니다. 이 JSON 응답은 React에서 JavaScript 객체나 배열로 변환되어 state에 저장되고, state 변경으로 화면이 다시 렌더링됩니다.

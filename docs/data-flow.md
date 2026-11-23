# Data Flow

이 문서는 연락처 데이터가 React 화면에서 시작해 Spring Boot와 DB를 거쳐 다시 화면으로 돌아오는 흐름을 설명한다.

## 전체 데이터 흐름

```text
사용자
  -> React 입력/버튼 클릭
  -> React state 변경
  -> fetch HTTP 요청
  -> ContactController
  -> ContactService
  -> ContactRepository
  -> H2 Database
  -> Contact Entity
  -> ContactResponse DTO
  -> JSON 응답
  -> React setContacts/setForm
  -> 화면 재렌더링
```

초보자 비유:

사용자가 종이에 연락처를 적는다. React는 그 종이를 들고 백엔드 사무실에 전달한다. 백엔드는 내용을 주소록 보관함에 넣고, 저장된 결과를 다시 종이에 적어 돌려준다. React는 새 종이를 보고 화면을 다시 그린다.

## React 상태 관리

`contacts-frontend/src/App.jsx`에서 상태를 관리한다.

```javascript
const [contacts, setContacts] = useState([]);
const [form, setForm] = useState(emptyForm);
const [editingId, setEditingId] = useState(null);
const [keyword, setKeyword] = useState('');
const [loading, setLoading] = useState(false);
const [error, setError] = useState('');
```

| state | 의미 |
| --- | --- |
| `contacts` | 화면에 보여줄 연락처 배열 |
| `form` | 등록/수정 폼 입력값 객체 |
| `editingId` | 현재 수정 중인 연락처 id |
| `keyword` | 검색어 |
| `loading` | API 요청 중인지 여부 |
| `error` | 에러 메시지 |

## 백엔드 데이터 변환

백엔드에서는 데이터가 다음 형태로 바뀐다.

```text
요청 JSON
  -> ContactCreateRequest 또는 ContactUpdateRequest
  -> Contact Entity
  -> DB Row
  -> Contact Entity
  -> ContactResponse
  -> 응답 JSON
```

목록 조회와 검색은 여러 개를 다루므로 다음처럼 흐른다.

```text
DB Row 여러 개
  -> List<Contact>
  -> List<ContactResponse>
  -> JSON 배열
  -> React contacts 배열
```

## 생성 흐름

```text
React form 객체
  -> POST /api/contacts
  -> ContactCreateRequest
  -> ContactService.createContact()
  -> new Contact(...)
  -> ContactRepository.save()
  -> DB insert
  -> ContactResponse
  -> JSON object
  -> loadContacts()
  -> setContacts(data)
```

핵심:

- 프론트엔드 입력 폼은 JavaScript 객체다.
- 백엔드는 JSON을 `ContactCreateRequest`로 받는다.
- DB 저장은 `Contact` Entity로 한다.
- 응답은 `ContactResponse`로 한다.

## 수정 흐름

```text
사용자가 카드의 수정 버튼 클릭
  -> startEdit(contact)
  -> form state에 기존 값 복사
  -> 사용자가 값 수정
  -> PUT /api/contacts/{id}
  -> ContactUpdateRequest
  -> ContactService.updateContact()
  -> Repository.findById(id)
  -> Contact.updateContact(...)
  -> JPA 변경 감지
  -> DB update
  -> ContactResponse
  -> loadContacts()
  -> setContacts(data)
```

핵심:

- 수정 대상은 `editingId`로 기억한다.
- 수정할 값은 `form` 객체에 들어 있다.
- Entity는 setter 대신 `updateContact()`로 수정된다.

## 검색 흐름

```text
검색어 입력
  -> keyword state 변경
  -> 검색 버튼 클릭
  -> GET /api/contacts/search?keyword=...
  -> @RequestParam String keyword
  -> ContactService.searchContacts(keyword)
  -> Repository 검색 메서드
  -> DB LIKE 검색
  -> List<Contact>
  -> List<ContactResponse>
  -> JSON array
  -> setContacts(data)
```

검색 결과가 없으면 빈 배열 `[]`이 반환된다.

## 삭제 흐름

```text
삭제 버튼 클릭
  -> deleteContact(id)
  -> DELETE /api/contacts/{id}
  -> @PathVariable Long id
  -> ContactService.deleteContact(id)
  -> Repository.findById(id)
  -> Repository.delete(contact)
  -> DB delete
  -> 204 No Content
  -> loadContacts()
  -> setContacts(data)
```

삭제 응답에는 body가 없다. React의 `request()` 함수는 204면 `null`을 반환한다.

## React 재렌더링 원리

React는 state가 바뀌면 컴포넌트를 다시 실행한다.

```javascript
setContacts(data);
```

이 코드가 실행되면:

```text
contacts 배열 변경
  -> App 컴포넌트 다시 실행
  -> contacts.map(...) 다시 실행
  -> 연락처 카드 다시 그림
```

즉 화면을 직접 지우고 다시 그리는 것이 아니라, state가 바뀌면 React가 자동으로 새 화면을 계산한다.

## 면접 답변용 요약

> 프론트엔드는 form 객체와 contacts 배열을 React state로 관리합니다. 사용자가 CRUD 동작을 하면 fetch로 백엔드 API를 호출하고, 백엔드는 Controller, Service, Repository 계층을 거쳐 DB 작업을 수행합니다. DB 결과는 Entity로 조회되고 Service에서 Response DTO로 변환된 뒤 JSON으로 반환됩니다. React는 JSON 배열을 받아 setContacts로 state를 변경하고, state 변경에 의해 화면이 다시 렌더링됩니다.

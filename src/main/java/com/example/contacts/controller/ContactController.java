// package 선언은 이 클래스가 어떤 Java 패키지에 속하는지 나타낸다.
// controller 패키지는 HTTP 요청과 응답을 담당하는 계층이다.
package com.example.contacts.controller;

// 연락처 생성 요청 JSON을 담는 DTO가 필요해서 import한다.
import com.example.contacts.dto.ContactCreateRequest;
// Controller가 Entity를 직접 반환하지 않고 응답 전용 DTO를 반환하기 위해 import한다.
import com.example.contacts.dto.ContactResponse;
// 연락처 수정 요청 JSON을 담는 DTO가 필요해서 import한다.
import com.example.contacts.dto.ContactUpdateRequest;
// Controller가 비즈니스 로직을 직접 처리하지 않고 Service에 위임하기 위해 import한다.
import com.example.contacts.service.ContactService;
// @Valid는 DTO에 붙은 @NotBlank, @Email 같은 validation annotation을 실행한다.
import jakarta.validation.Valid;
// 전체 조회와 검색 결과처럼 여러 ContactResponse를 담는 List 자료구조를 사용하기 위해 import한다.
import java.util.List;
// @RequiredArgsConstructor는 final 필드를 받는 생성자를 Lombok이 자동으로 만들게 한다.
import lombok.RequiredArgsConstructor;
// HttpStatus는 201 Created 같은 HTTP 상태 코드를 명확히 지정할 때 사용한다.
import org.springframework.http.HttpStatus;
// ResponseEntity는 HTTP 상태 코드와 응답 body를 함께 제어하기 위해 사용한다.
import org.springframework.http.ResponseEntity;
// @DeleteMapping은 HTTP DELETE 요청과 Controller 메서드를 연결한다.
import org.springframework.web.bind.annotation.DeleteMapping;
// @GetMapping은 HTTP GET 요청과 Controller 메서드를 연결한다.
import org.springframework.web.bind.annotation.GetMapping;
// @PathVariable은 URL 경로에 포함된 값을 메서드 파라미터로 꺼낸다. 예: /api/contacts/1의 1
import org.springframework.web.bind.annotation.PathVariable;
// @PostMapping은 HTTP POST 요청과 Controller 메서드를 연결한다.
import org.springframework.web.bind.annotation.PostMapping;
// @PutMapping은 HTTP PUT 요청과 Controller 메서드를 연결한다.
import org.springframework.web.bind.annotation.PutMapping;
// @RequestBody는 HTTP 요청 body의 JSON을 Java DTO 객체로 변환한다.
import org.springframework.web.bind.annotation.RequestBody;
// @RequestMapping은 Controller 전체에 공통으로 적용할 URL 경로를 지정한다.
import org.springframework.web.bind.annotation.RequestMapping;
// @RequestParam은 query string 값을 메서드 파라미터로 꺼낸다. 예: /search?keyword=kim
import org.springframework.web.bind.annotation.RequestParam;
// @RestController는 이 클래스가 JSON 응답을 반환하는 REST API Controller임을 Spring에 알려준다.
import org.springframework.web.bind.annotation.RestController;

// @RestController는 @Controller와 @ResponseBody를 합친 역할을 한다.
// 이 클래스의 메서드 반환값은 View 이름이 아니라 JSON 응답 body로 변환된다.
@RestController
// 이 Controller의 모든 API 앞에 /api/contacts 경로를 붙인다.
// 예를 들어 @GetMapping은 최종적으로 GET /api/contacts가 된다.
@RequestMapping("/api/contacts")
// final 필드인 contactService를 파라미터로 받는 생성자를 자동 생성한다.
// Spring은 이 생성자를 통해 ContactService 객체를 주입한다.
@RequiredArgsConstructor
public class ContactController {

    // Controller는 HTTP 요청을 받고, 실제 비즈니스 로직은 ContactService에 위임한다.
    // OOP 관점에서 Controller의 책임은 요청/응답 처리이고, Service의 책임은 업무 규칙 처리다.
    // final 필드이므로 생성자 주입 방식으로 한 번 주입되면 바뀌지 않는다.
    private final ContactService contactService;

    // HTTP Method: POST
    // API 경로: POST /api/contacts
    // 입력값: HTTP 요청 body의 JSON -> ContactCreateRequest
    // 출력값: 생성된 연락처 정보 -> ContactResponse
    // 내부 흐름: Controller -> ContactService.createContact() -> Repository.save() -> DB insert -> ContactResponse
    // @PostMapping은 class level의 /api/contacts와 합쳐져 POST /api/contacts를 처리한다.
    @PostMapping
    // ResponseEntity<ContactResponse>는 HTTP 상태 코드와 ContactResponse JSON body를 함께 반환한다.
    // @Valid는 ContactCreateRequest 내부의 validation annotation을 검사한다.
    // @RequestBody는 사용자가 보낸 JSON body를 ContactCreateRequest 객체로 변환한다.
    // @RequestBody는 body 데이터, @PathVariable은 URL 경로 데이터, @RequestParam은 query string 데이터를 읽는다는 점이 다르다.
    public ResponseEntity<ContactResponse> createContact(@Valid @RequestBody ContactCreateRequest request) {
        // request에는 name, phoneNumber, email, address, memo가 들어 있다.
        // Controller는 생성 규칙을 직접 처리하지 않고 Service에 request DTO를 전달한다.
        ContactResponse response = contactService.createContact(request);
        // 생성 성공은 일반 200 OK보다 201 Created가 더 정확하다.
        // body에는 Entity가 아니라 응답 전용 DTO인 ContactResponse를 담아 반환한다.
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // HTTP Method: GET
    // API 경로: GET /api/contacts
    // 입력값: 없음
    // 출력값: 연락처 응답 DTO 목록 -> List<ContactResponse>
    // 내부 흐름: Controller -> ContactService.getAllContacts() -> Repository.findAll() -> DB select all -> List<ContactResponse>
    // @GetMapping은 class level의 /api/contacts와 합쳐져 GET /api/contacts를 처리한다.
    @GetMapping
    // List<ContactResponse>는 여러 연락처 응답 객체를 순서대로 담는 자료구조다.
    // DB에 연락처가 0개, 1개, 여러 개일 수 있으므로 단일 ContactResponse가 아니라 List가 필요하다.
    public ResponseEntity<List<ContactResponse>> getAllContacts() {
        // Service에서 전체 연락처를 조회하고 Entity 목록을 DTO 목록으로 변환한다.
        // Controller는 받은 List<ContactResponse>를 200 OK 응답 body로 반환한다.
        return ResponseEntity.ok(contactService.getAllContacts());
    }

    // HTTP Method: GET
    // API 경로: GET /api/contacts/{id}
    // 예: GET /api/contacts/1
    // 입력값: URL 경로의 id
    // 출력값: 연락처 응답 DTO 하나 -> ContactResponse
    // 내부 흐름: Controller -> ContactService.getContact(id) -> Repository.findById(id) -> DB select by id -> ContactResponse
    // @GetMapping("/{id}")는 /api/contacts/1 같은 URL을 처리한다.
    @GetMapping("/{id}")
    // @PathVariable은 URL 경로의 {id} 값을 Long id 파라미터에 넣는다.
    // 단건 조회는 id 하나가 연락처 하나를 가리키므로 List가 아니라 ContactResponse 하나를 반환한다.
    public ResponseEntity<ContactResponse> getContact(@PathVariable Long id) {
        // Service가 id로 연락처를 조회한다.
        // 없는 id면 Service에서 ContactNotFoundException이 발생하고 전역 예외 처리기가 404로 바꾼다.
        return ResponseEntity.ok(contactService.getContact(id));
    }

    // HTTP Method: PUT
    // API 경로: PUT /api/contacts/{id}
    // 예: PUT /api/contacts/1
    // 입력값: URL 경로의 id + HTTP body의 수정 JSON
    // 출력값: 수정된 연락처 응답 DTO -> ContactResponse
    // 내부 흐름: Controller -> ContactService.updateContact(id, request) -> Repository.findById(id) -> Entity.updateContact() -> DB update
    // @PutMapping("/{id}")는 특정 id의 연락처를 전체 수정하는 API와 연결된다.
    @PutMapping("/{id}")
    public ResponseEntity<ContactResponse> updateContact(
            // @PathVariable은 수정할 대상의 id를 URL 경로에서 가져온다.
            @PathVariable Long id,
            // @Valid는 수정 요청 DTO의 name, phoneNumber, email 검증을 실행한다.
            // @RequestBody는 수정할 값을 JSON body에서 읽어 ContactUpdateRequest로 만든다.
            @Valid @RequestBody ContactUpdateRequest request
    ) {
        // Controller는 수정 로직을 직접 수행하지 않는다.
        // id와 request DTO를 Service로 넘겨 "이 연락처를 이 값으로 수정해줘"라고 위임한다.
        return ResponseEntity.ok(contactService.updateContact(id, request));
    }

    // HTTP Method: DELETE
    // API 경로: DELETE /api/contacts/{id}
    // 예: DELETE /api/contacts/1
    // 입력값: URL 경로의 id
    // 출력값: 없음
    // 내부 흐름: Controller -> ContactService.deleteContact(id) -> Repository.findById(id) -> Repository.delete(contact) -> DB delete
    // @DeleteMapping("/{id}")는 특정 id의 연락처를 삭제하는 API와 연결된다.
    @DeleteMapping("/{id}")
    // ResponseEntity<Void>는 응답 body가 없다는 뜻이다.
    // 삭제 성공 시 보통 204 No Content를 반환한다.
    public ResponseEntity<Void> deleteContact(@PathVariable Long id) {
        // Service가 id로 연락처를 찾고 삭제한다.
        // 없는 id면 ContactNotFoundException이 발생하고 404 응답으로 변환된다.
        contactService.deleteContact(id);
        // 삭제 성공 후 반환할 JSON body가 없으므로 204 No Content를 반환한다.
        return ResponseEntity.noContent().build();
    }

    // HTTP Method: GET
    // API 경로: GET /api/contacts/search?keyword=kim
    // 입력값: query string의 keyword
    // 출력값: 검색된 연락처 응답 DTO 목록 -> List<ContactResponse>
    // 내부 흐름: Controller -> ContactService.searchContacts(keyword) -> Repository 검색 메서드 -> DB LIKE 검색 -> List<ContactResponse>
    // @GetMapping("/search")는 /api/contacts/search 경로를 처리한다.
    @GetMapping("/search")
    // @RequestParam은 ?keyword=kim 같은 query string 값을 String keyword에 넣는다.
    // 검색 결과는 0개, 1개, 여러 개일 수 있으므로 List<ContactResponse>로 반환한다.
    public ResponseEntity<List<ContactResponse>> searchContacts(@RequestParam String keyword) {
        // Service가 이름 또는 전화번호에 keyword가 포함된 연락처를 검색한다.
        // Repository는 List<Contact>를 반환하고, Service는 이를 List<ContactResponse>로 변환한다.
        return ResponseEntity.ok(contactService.searchContacts(keyword));
    }
}

/*
초보자용 쉬운 설명

1. ContactController는 무엇인가?
   - 사용자가 보내는 HTTP 요청을 가장 먼저 받는 "접수 창구"다.
   - 예를 들어 POST /api/contacts 요청이 오면 createContact 메서드가 실행된다.
   - Controller는 DB에 직접 저장하지 않고 ContactService에게 일을 맡긴다.

2. 사용자가 요청을 보내면 어떤 순서로 처리되는가?
   - 사용자가 HTTP 요청을 보낸다.
   - Spring이 URL과 HTTP method를 보고 ContactController의 알맞은 메서드를 찾는다.
   - JSON body, URL path, query string 값을 Java 파라미터로 바꾼다.
   - Controller가 ContactService 메서드를 호출한다.
   - Service가 Repository와 Entity를 사용해 실제 비즈니스 로직과 DB 작업을 처리한다.
   - Service가 ContactResponse 또는 List<ContactResponse>를 반환한다.
   - Controller가 ResponseEntity로 HTTP 상태 코드와 JSON body를 반환한다.

3. Controller, Service, DTO의 관계
   - Controller: HTTP 요청/응답 담당
   - Service: 생성, 조회, 수정, 삭제, 검색 같은 비즈니스 로직 담당
   - DTO: Controller와 클라이언트 사이에서 오가는 데이터 모양
   - Controller는 ContactCreateRequest, ContactUpdateRequest를 받고 ContactResponse를 반환한다.
   - Entity는 DB용 객체이므로 Controller에서 직접 반환하지 않는다.

4. @RequestBody, @PathVariable, @RequestParam 차이
   - @RequestBody: HTTP body JSON을 읽는다. 예: {"name": "Kim"}
   - @PathVariable: URL 경로 값을 읽는다. 예: /api/contacts/1의 1
   - @RequestParam: query string 값을 읽는다. 예: /search?keyword=kim의 kim

5. 면접에서 설명할 수 있는 요약 답변
   - ContactController는 REST API의 HTTP 계층입니다.
   - URL 매핑, 요청 DTO 수신, validation 실행, Service 호출, HTTP 응답 생성을 담당합니다.
   - 비즈니스 로직은 Controller에 두지 않고 ContactService에 위임합니다.
   - Entity를 직접 반환하지 않고 ContactResponse DTO를 반환해 API 응답 구조와 DB 내부 구조를 분리합니다.
   - 전체 조회와 검색은 결과가 여러 개일 수 있으므로 List<ContactResponse>를 사용하고,
     단건 조회는 id 하나가 연락처 하나를 가리키므로 ContactResponse 하나를 반환합니다.
*/

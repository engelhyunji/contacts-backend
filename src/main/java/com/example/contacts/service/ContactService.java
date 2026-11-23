// service 패키지는 Controller와 Repository 사이에서 비즈니스 로직을 담당하는 계층이다.
package com.example.contacts.service;

// 생성 요청 DTO를 Entity로 변환하기 위해 필요하다.
import com.example.contacts.dto.ContactCreateRequest;
// 클라이언트에 Entity를 직접 반환하지 않고 응답 DTO로 반환하기 위해 필요하다.
import com.example.contacts.dto.ContactResponse;
// 수정 요청 DTO를 받아 Entity 변경에 사용하기 위해 필요하다.
import com.example.contacts.dto.ContactUpdateRequest;
// DB 테이블과 매핑되는 Contact Entity를 생성, 조회, 수정, 삭제하기 위해 필요하다.
import com.example.contacts.entity.Contact;
// id로 연락처를 찾지 못했을 때 명확한 예외를 발생시키기 위해 필요하다.
import com.example.contacts.exception.ContactNotFoundException;
// DB 접근을 담당하는 Repository를 사용하기 위해 필요하다.
import com.example.contacts.repository.ContactRepository;
// 전체 조회와 검색 결과처럼 여러 응답 DTO를 담는 List 자료구조를 사용하기 위해 필요하다.
import java.util.List;
// final 필드를 받는 생성자를 Lombok이 자동 생성하도록 하기 위해 필요하다.
import lombok.RequiredArgsConstructor;
// @Service는 이 클래스가 Spring의 Service 계층 Bean임을 나타낸다.
import org.springframework.stereotype.Service;
// @Transactional은 DB 작업을 하나의 작업 단위로 묶고, 성공/실패에 따라 commit/rollback을 처리한다.
import org.springframework.transaction.annotation.Transactional;

// @Service는 Spring이 ContactService 객체를 생성하고 관리하게 한다.
// OOP 관점에서 Service는 Controller와 Repository 사이에서 업무 흐름을 조율하는 객체다.
@Service
// contactRepository final 필드를 파라미터로 받는 생성자를 자동 생성한다.
// Spring은 이 생성자를 통해 ContactRepository 구현체를 주입한다.
@RequiredArgsConstructor
public class ContactService {

    // ContactService는 DB에 직접 접근하지 않고 ContactRepository에 위임한다.
    // Repository를 주입받는 이유는 Service가 비즈니스 로직에 집중하고 DB 접근 책임을 분리하기 위해서다.
    private final ContactRepository contactRepository;

    // @Transactional은 생성 작업 전체를 하나의 트랜잭션으로 묶는다.
    // 생성은 DB에 새 Row를 insert하는 쓰기 작업이므로 readOnly = true를 사용하지 않는다.
    // 실행 흐름: ContactCreateRequest -> Contact Entity -> Repository.save() -> DB insert -> ContactResponse
    @Transactional
    public ContactResponse createContact(ContactCreateRequest request) {
        // 요청 DTO는 API 입력용 객체이고, Entity는 DB 저장용 객체다.
        // Entity와 DTO를 분리하면 DB 내부 구조를 API 외부에 직접 노출하지 않을 수 있다.
        Contact contact = toEntity(request);
        // save()는 Contact Entity를 DB에 저장한다.
        // 저장 과정에서 Contact의 @PrePersist가 실행되어 createdAt, updatedAt이 자동 설정된다.
        Contact savedContact = contactRepository.save(contact);
        // 저장된 Entity를 클라이언트 응답용 DTO로 변환한다.
        return toResponse(savedContact);
    }

    // readOnly = true는 이 메서드가 DB를 변경하지 않는 조회 전용 작업임을 나타낸다.
    // 조회 성능 최적화와 의도 표현에 도움이 된다.
    // 실행 흐름: Repository.findAll() -> List<Contact> -> stream/map/toList -> List<ContactResponse>
    @Transactional(readOnly = true)
    public List<ContactResponse> getAllContacts() {
        // findAll()은 DB의 contacts 테이블 Row들을 Contact Entity 목록으로 조회한다.
        // List<Contact>는 여러 Entity 객체를 순서대로 담는 자료구조다.
        return contactRepository.findAll().stream()
                // map(this::toResponse)는 Contact Entity 하나를 ContactResponse DTO 하나로 바꾼다.
                // 즉 Stream<Contact>를 Stream<ContactResponse>로 변환하는 단계다.
                .map(this::toResponse)
                // toList()는 변환된 ContactResponse들을 List<ContactResponse> 자료구조로 모은다.
                .toList();
    }

    // 단건 조회는 DB를 변경하지 않으므로 readOnly = true를 사용한다.
    // 실행 흐름: id -> Repository.findById(id) -> Optional<Contact> -> ContactResponse
    @Transactional(readOnly = true)
    public ContactResponse getContact(Long id) {
        // getContactEntity는 Optional<Contact>를 처리하고, 없으면 ContactNotFoundException을 발생시킨다.
        Contact contact = getContactEntity(id);
        // Entity를 그대로 반환하지 않고 응답 DTO로 변환한다.
        return toResponse(contact);
    }

    // 수정은 DB 상태를 바꾸는 작업이므로 일반 @Transactional을 사용한다.
    // 실행 흐름: id + ContactUpdateRequest -> Entity 조회 -> updateContact() -> JPA 변경 감지 -> DB update -> ContactResponse
    @Transactional
    public ContactResponse updateContact(Long id, ContactUpdateRequest request) {
        // 먼저 수정 대상 Entity를 조회한다.
        // 없는 id면 여기서 ContactNotFoundException이 발생한다.
        Contact contact = getContactEntity(id);
        // Entity의 상태 변경은 setter가 아니라 의미 있는 updateContact 메서드로 수행한다.
        // JPA 영속성 컨텍스트가 관리 중인 Entity이므로 트랜잭션 안에서 값이 바뀌면 변경 감지(dirty checking)가 동작한다.
        // 따라서 별도로 contactRepository.save(contact)를 다시 호출하지 않아도 트랜잭션 commit 시점에 update SQL이 실행된다.
        contact.updateContact(
                request.name(),
                request.phoneNumber(),
                request.email(),
                request.address(),
                request.memo()
        );
        // 수정된 Entity를 응답 DTO로 변환해 반환한다.
        return toResponse(contact);
    }

    // 삭제는 DB 상태를 바꾸는 작업이므로 일반 @Transactional을 사용한다.
    // 실행 흐름: id -> Entity 조회 -> Repository.delete(contact) -> DB delete
    @Transactional
    public void deleteContact(Long id) {
        // 삭제 전에도 먼저 Entity 존재 여부를 확인한다.
        // 존재하지 않는 id를 삭제하려고 하면 ContactNotFoundException이 발생한다.
        Contact contact = getContactEntity(id);
        // Repository에 Entity 삭제를 위임한다.
        contactRepository.delete(contact);
    }

    // 검색은 DB를 변경하지 않는 조회 작업이므로 readOnly = true를 사용한다.
    // 실행 흐름: keyword -> Repository 검색 메서드 -> List<Contact> -> List<ContactResponse>
    @Transactional(readOnly = true)
    public List<ContactResponse> searchContacts(String keyword) {
        // 메서드 이름을 Spring Data JPA가 해석해 이름 또는 전화번호에 keyword가 포함된 연락처를 찾는다.
        // 결과는 여러 개일 수 있으므로 List<Contact>로 반환된다.
        return contactRepository.findByNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(keyword, keyword)
                // List<Contact>를 Stream<Contact>로 바꾸어 하나씩 변환할 수 있게 한다.
                .stream()
                // 각 Contact Entity를 ContactResponse DTO로 변환한다.
                .map(this::toResponse)
                // 변환된 DTO들을 List<ContactResponse>로 다시 모은다.
                .toList();
    }

    // id로 Contact Entity를 찾는 공통 private 메서드다.
    // getContact, updateContact, deleteContact에서 중복되는 조회/예외 처리 로직을 모았다.
    private Contact getContactEntity(Long id) {
        // findById(id)는 데이터가 없을 가능성이 있으므로 Optional<Contact>를 반환한다.
        // Optional을 사용하면 null을 직접 다루는 대신 "없을 수 있음"을 타입으로 표현할 수 있다.
        return contactRepository.findById(id)
                // Optional 안에 Contact가 있으면 꺼내고, 없으면 ContactNotFoundException을 던진다.
                // 이 예외는 GlobalExceptionHandler에서 HTTP 404 응답으로 변환된다.
                .orElseThrow(() -> new ContactNotFoundException(id));
    }

    // 생성 요청 DTO를 DB 저장용 Entity로 변환한다.
    // DTO는 외부 API 입력용이고, Entity는 DB와 연결되는 도메인 객체다.
    private Contact toEntity(ContactCreateRequest request) {
        return new Contact(
                // request.name()은 record DTO의 name 값을 읽는 accessor 메서드다.
                request.name(),
                request.phoneNumber(),
                request.email(),
                request.address(),
                request.memo()
        );
    }

    // Contact Entity를 클라이언트 응답용 ContactResponse DTO로 변환한다.
    // Entity를 직접 반환하지 않으면 DB 내부 구조와 API 응답 구조를 분리할 수 있다.
    private ContactResponse toResponse(Contact contact) {
        return new ContactResponse(
                // Entity의 getter로 값을 읽어 응답 DTO에 복사한다.
                contact.getId(),
                contact.getName(),
                contact.getPhoneNumber(),
                contact.getEmail(),
                contact.getAddress(),
                contact.getMemo(),
                contact.getCreatedAt(),
                contact.getUpdatedAt()
        );
    }
}

/*
초보자용 쉬운 설명

1. ContactService의 핵심 역할
   - ContactService는 연락처 업무 담당자다.
   - Controller가 받은 요청을 실제 생성, 조회, 수정, 삭제, 검색 작업으로 바꾼다.
   - DB에 직접 SQL을 날리지 않고 ContactRepository에 DB 작업을 맡긴다.

2. Controller와 Repository 사이에서 하는 일
   - Controller는 HTTP 요청을 받고 Service를 호출한다.
   - Repository는 DB 저장/조회/삭제를 담당한다.
   - Service는 둘 사이에서 "무엇을 해야 하는지"를 결정한다.
   - 예: 없는 id면 예외를 던지고, Entity를 DTO로 바꾸고, 트랜잭션을 관리한다.

3. 트랜잭션이 필요한 이유
   - 생성, 수정, 삭제는 DB 상태를 바꾸는 작업이다.
   - 중간에 실패하면 어중간한 상태가 남지 않도록 rollback되어야 한다.
   - @Transactional은 작업이 성공하면 commit, 실패하면 rollback되도록 도와준다.
   - readOnly = true는 조회 전용 작업이라는 뜻으로, 수정하지 않는다는 의도를 명확히 하고 최적화에 도움을 준다.

4. DTO와 Entity 변환 흐름
   - 생성: ContactCreateRequest -> Contact Entity -> DB 저장 -> ContactResponse
   - 수정: ContactUpdateRequest -> 기존 Contact Entity 수정 -> ContactResponse
   - 조회/검색: DB Row -> Contact Entity -> ContactResponse
   - Entity는 DB용 객체이고 DTO는 API 입출력용 객체라서 분리한다.

5. Optional과 예외 처리
   - findById(id)는 결과가 없을 수 있으므로 Optional<Contact>를 반환한다.
   - Optional에 값이 없으면 ContactNotFoundException을 던진다.
   - GlobalExceptionHandler가 이 예외를 HTTP 404 JSON 응답으로 바꾼다.

6. JPA 변경 감지
   - updateContact에서는 Entity를 조회한 뒤 contact.updateContact(...)만 호출한다.
   - 트랜잭션 안에서 조회된 Entity는 JPA가 관리한다.
   - JPA는 트랜잭션 commit 시점에 Entity 값이 바뀐 것을 감지하고 update SQL을 실행한다.
   - 그래서 save()를 다시 호출하지 않아도 수정이 반영된다.

7. 면접에서 설명할 수 있는 요약 답변
   - ContactService는 연락처 유스케이스를 구현하는 Service 계층입니다.
   - Controller에서 전달받은 DTO를 Entity로 변환하고, Repository를 통해 DB 작업을 수행한 뒤 Response DTO로 변환해 반환합니다.
   - 조회는 readOnly 트랜잭션으로 처리하고, 생성/수정/삭제는 일반 트랜잭션으로 처리합니다.
   - findById 결과는 Optional로 처리해 없는 id일 때 ContactNotFoundException을 발생시키고, 전역 예외 처리에서 404로 변환합니다.
   - 수정은 JPA 변경 감지를 활용하므로 영속 상태 Entity의 값을 변경하면 트랜잭션 commit 시점에 update가 반영됩니다.
*/

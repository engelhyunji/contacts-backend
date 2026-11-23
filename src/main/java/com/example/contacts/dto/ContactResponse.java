// dto 패키지는 API 요청/응답에 사용하는 데이터 전달 객체를 모아둔다.
package com.example.contacts.dto;

// Entity 값을 Response DTO로 변환할 때 Contact 타입이 필요하다.
import com.example.contacts.entity.Contact;
// createdAt, updatedAt 응답 필드 타입으로 사용한다.
import java.time.LocalDateTime;

// ContactResponse는 클라이언트에게 반환하는 응답 DTO다.
// Entity를 직접 반환하지 않고 필요한 값만 담아 API 응답 구조를 안정적으로 유지한다.
public record ContactResponse(
        // DB에서 생성된 연락처 id다.
        Long id,
        // 연락처 이름이다.
        String name,
        // 연락처 전화번호다.
        String phoneNumber,
        // 연락처 이메일이다.
        String email,
        // 연락처 주소다.
        String address,
        // 연락처 메모다.
        String memo,
        // 연락처 생성 시각이다.
        LocalDateTime createdAt,
        // 연락처 마지막 수정 시각이다.
        LocalDateTime updatedAt
) {

    // Entity를 Response DTO로 바꾸는 정적 팩토리 메서드다.
    // DB용 객체인 Contact를 API 응답용 객체인 ContactResponse로 변환한다.
    public static ContactResponse from(Contact contact) {
        return new ContactResponse(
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
쉬운 설명 요약

ContactResponse는 "사용자에게 보여줄 연락처 결과지"다.
Contact Entity는 DB와 연결된 내부 객체이고, ContactResponse는 API 응답용 외부 객체다.

Response DTO를 쓰는 이유:
- Entity를 직접 노출하지 않는다.
- API 응답에 필요한 필드만 보낼 수 있다.
- DB 구조가 바뀌어도 API 응답 구조를 더 안정적으로 유지할 수 있다.

record라서 id(), name(), phoneNumber() 같은 accessor가 자동으로 만들어진다.
*/

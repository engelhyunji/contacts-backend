// dto 패키지는 API 요청/응답에 사용하는 데이터 전달 객체를 모아둔다.
package com.example.contacts.dto;

// @Email은 값이 있을 때 이메일 형식인지 검증한다.
import jakarta.validation.constraints.Email;
// @NotBlank는 null, 빈 문자열, 공백 문자열을 허용하지 않는다.
import jakarta.validation.constraints.NotBlank;

// record는 데이터를 담는 불변에 가까운 Java 객체를 간결하게 선언하는 문법이다.
// ContactCreateRequest는 연락처 생성 API에서 HTTP 요청 JSON을 담는 Request DTO다.
// Entity와 DTO를 분리하면 DB 저장 구조와 API 입력 구조를 독립적으로 관리할 수 있다.
public record ContactCreateRequest(
        // name은 필수 입력값이므로 비어 있으면 validation 실패가 발생한다.
        @NotBlank(message = "name must not be blank")
        String name,

        // phoneNumber도 필수 입력값이므로 비어 있으면 validation 실패가 발생한다.
        @NotBlank(message = "phoneNumber must not be blank")
        String phoneNumber,

        // email은 선택값이지만, 값이 들어오면 이메일 형식이어야 한다.
        @Email(message = "email must be valid")
        String email,

        // address는 선택 입력값이다.
        String address,

        // memo는 선택 입력값이다.
        String memo
) {
}

/*
쉬운 설명 요약

ContactCreateRequest는 "연락처 등록 신청서"다.
사용자가 POST /api/contacts로 보낸 JSON이 이 객체에 담긴다.

DTO가 필요한 이유:
- Entity는 DB 저장용 객체다.
- DTO는 API 요청/응답용 객체다.
- 생성 요청에는 id, createdAt, updatedAt이 필요 없으므로 Entity와 분리한다.

record의 의미:
- 필드, 생성자, getter 역할의 accessor를 간단히 만들어준다.
- request.name()처럼 값을 읽을 수 있다.
*/

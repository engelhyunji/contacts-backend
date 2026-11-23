// dto 패키지는 API 요청/응답에 사용하는 데이터 전달 객체를 모아둔다.
package com.example.contacts.dto;

// @Email은 값이 있을 때 이메일 형식인지 검증한다.
import jakarta.validation.constraints.Email;
// @NotBlank는 null, 빈 문자열, 공백 문자열을 허용하지 않는다.
import jakarta.validation.constraints.NotBlank;

// ContactUpdateRequest는 연락처 수정 API에서 HTTP 요청 JSON을 담는 Request DTO다.
// 생성 요청 DTO와 분리하면 나중에 생성 규칙과 수정 규칙이 달라져도 각각 독립적으로 변경할 수 있다.
public record ContactUpdateRequest(
        // 수정 후에도 name은 필수 값이어야 한다.
        @NotBlank(message = "name must not be blank")
        String name,

        // 수정 후에도 phoneNumber는 필수 값이어야 한다.
        @NotBlank(message = "phoneNumber must not be blank")
        String phoneNumber,

        // email은 선택 값이지만 값이 있으면 이메일 형식이어야 한다.
        @Email(message = "email must be valid")
        String email,

        // address는 선택 수정 값이다.
        String address,

        // memo는 선택 수정 값이다.
        String memo
) {
}

/*
쉬운 설명 요약

ContactUpdateRequest는 "연락처 수정 신청서"다.
사용자가 PUT /api/contacts/{id}로 보낸 JSON이 이 객체에 담긴다.

Request DTO와 Response DTO를 나누는 이유:
- Request DTO는 사용자가 서버에 보내는 값이다.
- Response DTO는 서버가 사용자에게 돌려주는 값이다.
- 수정 요청에는 id나 생성 시간이 body에 들어올 필요가 없다.
*/

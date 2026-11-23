// exception 패키지는 애플리케이션 예외와 에러 응답 구조를 모아둔다.
package com.example.contacts.exception;

// 에러 발생 시각을 응답에 포함하기 위해 사용한다.
import java.time.LocalDateTime;
// validation 실패 필드 목록을 담기 위해 List 자료구조를 사용한다.
import java.util.List;

// ErrorResponse는 에러 상황에서 클라이언트에게 반환할 JSON 구조다.
// record를 사용해 status, message, timestamp, fieldErrors를 간결하게 표현한다.
public record ErrorResponse(
        // HTTP 상태 코드 숫자 값이다. 예: 400, 404, 500
        int status,
        // 에러 메시지다.
        String message,
        // 에러가 발생한 시각이다.
        LocalDateTime timestamp,
        // validation 실패 시 어떤 필드가 잘못됐는지 담는 목록이다.
        // 자료구조 관점에서 List<FieldError>는 필드 에러 여러 개를 순서대로 담는다.
        List<FieldError> fieldErrors
) {

    // fieldErrors가 없는 일반 에러 응답을 쉽게 만들기 위한 보조 생성자다.
    // List.of()는 빈 불변 List를 만든다.
    public ErrorResponse(int status, String message, LocalDateTime timestamp) {
        this(status, message, timestamp, List.of());
    }

    // validation 실패 필드 하나를 표현하는 작은 DTO다.
    // 예: field = "name", message = "name must not be blank"
    public record FieldError(
            String field,
            String message
    ) {
    }
}

/*
쉬운 설명 요약

ErrorResponse는 "에러 결과지"다.
성공 응답에는 ContactResponse를 보내고, 실패 응답에는 ErrorResponse를 보낸다.

구조:
- status: HTTP 상태 코드
- message: 에러 설명
- timestamp: 에러 발생 시각
- fieldErrors: validation 실패 필드 목록

fieldErrors가 List인 이유:
- name과 email처럼 여러 필드가 동시에 잘못될 수 있다.
- 그래서 FieldError 하나가 아니라 List<FieldError>로 담는다.
*/

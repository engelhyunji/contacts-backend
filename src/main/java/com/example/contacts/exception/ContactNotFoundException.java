// exception 패키지는 애플리케이션에서 사용하는 예외와 예외 응답 처리를 모아둔다.
package com.example.contacts.exception;

// ContactNotFoundException은 id로 연락처를 찾지 못했을 때 발생시키는 도메인 예외다.
// RuntimeException을 상속하면 메서드마다 throws를 강제하지 않고 전역 예외 처리에서 한 번에 처리할 수 있다.
public class ContactNotFoundException extends RuntimeException {

    // 찾지 못한 id를 메시지에 포함해 디버깅과 응답 메시지에 활용한다.
    public ContactNotFoundException(Long id) {
        super("Contact not found. id=" + id);
    }
}

/*
쉬운 설명 요약

ContactNotFoundException은 "그 id의 연락처는 없습니다"라는 상황을 표현하는 예외다.

왜 필요한가?
- null을 반환하는 것보다 실패 이유가 명확하다.
- Service에서 없는 id를 발견하면 이 예외를 던진다.
- GlobalExceptionHandler가 이 예외를 HTTP 404 응답으로 바꾼다.

RuntimeException을 상속하는 이유:
- 매번 throws 선언을 하지 않아도 된다.
- Spring의 전역 예외 처리와 함께 사용하기 좋다.
*/

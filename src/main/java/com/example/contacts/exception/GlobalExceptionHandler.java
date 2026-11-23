// exception 패키지는 예외와 예외 응답 변환을 담당한다.
package com.example.contacts.exception;

// 에러 응답에 현재 시각을 넣기 위해 사용한다.
import java.time.LocalDateTime;
// validation field error 여러 개를 담기 위해 사용한다.
import java.util.List;
// 400, 404, 500 같은 HTTP 상태 코드를 표현한다.
import org.springframework.http.HttpStatus;
// HTTP 상태 코드와 ErrorResponse body를 함께 반환하기 위해 사용한다.
import org.springframework.http.ResponseEntity;
// Spring validation이 제공하는 필드 에러 정보를 읽기 위해 사용한다.
import org.springframework.validation.FieldError;
// @Valid 검증 실패 시 Spring이 발생시키는 예외다.
import org.springframework.web.bind.MethodArgumentNotValidException;
// @ExceptionHandler는 특정 예외가 발생했을 때 실행할 메서드를 지정한다.
import org.springframework.web.bind.annotation.ExceptionHandler;
// @RestControllerAdvice는 모든 RestController에서 발생한 예외를 공통으로 처리한다.
import org.springframework.web.bind.annotation.RestControllerAdvice;

// 전역 예외 처리 클래스다.
// Controller나 Service에서 발생한 예외를 잡아 일관된 JSON 에러 응답으로 바꾼다.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ContactNotFoundException이 발생하면 이 메서드가 실행된다.
    // 예: GET /api/contacts/999 요청에서 id 999가 없을 때
    @ExceptionHandler(ContactNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleContactNotFoundException(ContactNotFoundException exception) {
        // 없는 연락처는 HTTP 404 Not Found가 적절하다.
        HttpStatus status = HttpStatus.NOT_FOUND;
        // ErrorResponse를 만들어 404 상태 코드와 함께 반환한다.
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), exception.getMessage(), LocalDateTime.now()));
    }

    // @Valid 검증 실패로 MethodArgumentNotValidException이 발생하면 이 메서드가 실행된다.
    // 예: name이 비어 있거나 email 형식이 잘못된 경우
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception) {
        // validation 실패는 클라이언트 요청이 잘못된 것이므로 HTTP 400 Bad Request를 반환한다.
        HttpStatus status = HttpStatus.BAD_REQUEST;
        // Spring의 FieldError 목록을 우리 API의 ErrorResponse.FieldError 목록으로 변환한다.
        // 자료구조 흐름: List<Spring FieldError> -> Stream -> List<ErrorResponse.FieldError>
        List<ErrorResponse.FieldError> fieldErrors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toFieldError)
                .toList();

        // status, message, timestamp, fieldErrors를 담은 에러 응답 DTO를 만든다.
        ErrorResponse response = new ErrorResponse(
                status.value(),
                "Validation failed",
                LocalDateTime.now(),
                fieldErrors
        );
        // 400 상태 코드와 JSON body를 함께 반환한다.
        return ResponseEntity.status(status).body(response);
    }

    // 처리되지 않은 RuntimeException은 이 메서드가 마지막으로 처리한다.
    // 예측하지 못한 서버 오류는 HTTP 500으로 반환한다.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException exception) {
        // 서버 내부 오류이므로 500 Internal Server Error를 사용한다.
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), exception.getMessage(), LocalDateTime.now()));
    }

    // Spring의 FieldError를 API 응답용 FieldError DTO로 변환한다.
    private ErrorResponse.FieldError toFieldError(FieldError fieldError) {
        return new ErrorResponse.FieldError(fieldError.getField(), fieldError.getDefaultMessage());
    }
}

/*
쉬운 설명 요약

GlobalExceptionHandler는 "에러 응답 담당자"다.
Controller나 Service에서 예외가 발생하면 여기서 잡아서 JSON 응답으로 바꾼다.

예외 처리 흐름:
- ContactNotFoundException -> 404 Not Found
- MethodArgumentNotValidException -> 400 Bad Request
- RuntimeException -> 500 Internal Server Error

validation fieldErrors:
- 여러 필드가 동시에 잘못될 수 있다.
- 그래서 List<ErrorResponse.FieldError> 자료구조로 잘못된 필드 목록을 반환한다.

이 클래스 덕분에 각 Controller 메서드마다 try-catch를 반복하지 않아도 된다.
*/

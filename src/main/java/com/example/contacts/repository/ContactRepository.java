// repository 패키지는 DB 접근을 담당하는 계층이다.
package com.example.contacts.repository;

// Contact는 contacts 테이블과 매핑되는 Entity 타입이다.
import com.example.contacts.entity.Contact;
// 검색 결과처럼 여러 Contact Entity를 반환할 때 List 자료구조가 필요하다.
import java.util.List;
// JpaRepository는 Spring Data JPA가 제공하는 기본 CRUD Repository 인터페이스다.
import org.springframework.data.jpa.repository.JpaRepository;

// ContactRepository는 직접 구현 클래스를 만들지 않아도 동작한다.
// Spring Data JPA가 애플리케이션 실행 시점에 이 인터페이스의 구현체를 자동으로 생성한다.
// JpaRepository<Contact, Long>에서 Contact는 관리할 Entity 타입이고, Long은 Contact의 id 타입이다.
public interface ContactRepository extends JpaRepository<Contact, Long> {

    // name 컬럼에 전달받은 문자열이 포함된 연락처를 대소문자 구분 없이 검색한다.
    // 결과가 0개, 1개, 여러 개일 수 있으므로 List<Contact>를 반환한다.
    List<Contact> findByNameContainingIgnoreCase(String name);

    // phoneNumber 컬럼에 전달받은 문자열이 포함된 연락처를 대소문자 구분 없이 검색한다.
    // Spring Data JPA는 메서드 이름의 findBy, Containing, IgnoreCase를 해석해 쿼리를 만든다.
    List<Contact> findByPhoneNumberContainingIgnoreCase(String phoneNumber);

    // 이름 또는 전화번호에 keyword가 포함된 연락처를 검색한다.
    // Or는 두 조건 중 하나라도 만족하면 결과에 포함한다는 뜻이다.
    // 자료구조 관점에서 DB Row 여러 개가 Contact Entity 여러 개로 변환되어 List<Contact>에 담긴다.
    List<Contact> findByNameContainingIgnoreCaseOrPhoneNumberContainingIgnoreCase(String name, String phoneNumber);
}

/*
쉬운 설명 요약

ContactRepository는 DB 보관함 담당자다.
Service가 "전체 연락처 찾아줘", "id로 찾아줘", "저장해줘", "삭제해줘"라고 요청하면 Repository가 DB와 대화한다.

JpaRepository<Contact, Long>의 의미:
- Contact: 이 Repository가 다루는 Entity
- Long: Contact의 기본키 id 타입

구현체가 없는데도 동작하는 이유:
- Spring Data JPA가 인터페이스를 분석해 실행 중에 구현 객체를 만들어준다.

메서드 이름으로 쿼리를 만드는 원리:
- findByNameContainingIgnoreCase라는 이름을 보고
  "name에 특정 문자열이 포함되고, 대소문자는 무시하는 검색"이라는 쿼리를 만든다.

List<Contact>가 필요한 이유:
- 검색 결과는 여러 개일 수 있다.
- 그래서 Contact 하나가 아니라 Contact 여러 개를 담는 List<Contact>를 반환한다.
*/

// entity 패키지는 DB 테이블과 매핑되는 객체를 모아두는 계층이다.
package com.example.contacts.entity;

// @Column은 Entity 필드와 DB 컬럼의 세부 설정을 지정한다.
import jakarta.persistence.Column;
// @Entity는 이 클래스가 JPA Entity, 즉 DB 테이블과 매핑되는 객체임을 의미한다.
import jakarta.persistence.Entity;
// @GeneratedValue는 id 값을 DB가 자동 생성하도록 설정한다.
import jakarta.persistence.GeneratedValue;
// GenerationType.IDENTITY는 DB의 auto increment 전략을 사용한다.
import jakarta.persistence.GenerationType;
// @Id는 이 필드가 테이블의 기본키(primary key)임을 나타낸다.
import jakarta.persistence.Id;
// @PrePersist는 Entity가 처음 저장되기 직전에 실행될 메서드를 지정한다.
import jakarta.persistence.PrePersist;
// @PreUpdate는 Entity가 수정되어 DB update 되기 직전에 실행될 메서드를 지정한다.
import jakarta.persistence.PreUpdate;
// @Table은 Entity가 매핑될 DB 테이블 이름을 지정한다.
import jakarta.persistence.Table;
// createdAt, updatedAt 같은 날짜/시간 값을 표현하기 위해 사용한다.
import java.time.LocalDateTime;
// AccessLevel.PROTECTED는 기본 생성자를 JPA는 사용할 수 있지만 외부에서는 함부로 쓰기 어렵게 한다.
import lombok.AccessLevel;
// @Getter는 모든 필드의 getter를 Lombok이 자동 생성하게 한다.
import lombok.Getter;
// @NoArgsConstructor는 JPA가 Entity를 만들 때 필요한 기본 생성자를 자동 생성한다.
import lombok.NoArgsConstructor;

// @Getter는 필드 값을 읽을 수 있게 getter를 만든다.
// setter는 만들지 않으므로 외부에서 필드를 무분별하게 바꿀 수 없다.
@Getter
// @Entity는 이 클래스가 JPA가 관리하는 Entity임을 나타낸다.
// DB Row 하나가 Java 메모리에서는 Contact 객체 하나로 표현된다.
@Entity
// @Table(name = "contacts")는 이 Entity가 contacts 테이블과 연결된다는 뜻이다.
@Table(name = "contacts")
// JPA는 Entity를 조회할 때 기본 생성자가 필요하다.
// protected로 제한해 일반 코드에서 의미 없이 new Contact()를 호출하는 것을 막는다.
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contact {

    // @Id는 id 필드가 contacts 테이블의 기본키임을 나타낸다.
    @Id
    // IDENTITY 전략은 DB가 id 값을 자동 증가로 생성하게 한다.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // name은 연락처 이름 컬럼과 연결된다.
    // nullable = false는 DB에서 null을 허용하지 않는다는 뜻이다.
    @Column(nullable = false)
    private String name;

    // phoneNumber는 연락처 전화번호 컬럼과 연결된다.
    // 필수 값이므로 nullable = false로 설정한다.
    @Column(nullable = false)
    private String phoneNumber;

    // email은 선택 값이므로 별도 nullable = false가 없다.
    private String email;

    // address는 선택 값이다.
    private String address;

    // memo는 선택 값이다.
    private String memo;

    // createdAt은 Entity가 처음 생성된 시간을 저장한다.
    // updatable = false는 생성 후 수정 SQL에 포함하지 않겠다는 뜻이다.
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // updatedAt은 Entity가 마지막으로 수정된 시간을 저장한다.
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // 생성 요청 DTO에서 받은 값으로 Contact Entity를 만들 때 사용하는 생성자다.
    // id, createdAt, updatedAt은 DB/JPA lifecycle에서 정해지므로 생성자 파라미터로 받지 않는다.
    public Contact(String name, String phoneNumber, String email, String address, String memo) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.memo = memo;
    }

    // 연락처 수정은 setter 여러 개를 열어두지 않고 의미 있는 메서드 하나로 처리한다.
    // 캡슐화 관점에서 "연락처 수정"이라는 상태 변경 규칙을 Entity 내부에 모으는 방식이다.
    public void updateContact(String name, String phoneNumber, String email, String address, String memo) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.memo = memo;
    }

    // @PrePersist는 이 Entity가 처음 DB에 insert 되기 직전에 실행된다.
    // 생성 시각과 수정 시각을 같은 현재 시각으로 설정한다.
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    // @PreUpdate는 이 Entity가 DB에 update 되기 직전에 실행된다.
    // 수정 시각만 현재 시각으로 갱신한다.
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

/*
쉬운 설명 요약

Contact는 주소록 카드 한 장이다.
DB의 contacts 테이블 한 줄이 Java에서는 Contact 객체 하나가 된다.

Entity의 의미:
- DB 테이블과 연결되는 Java 객체다.
- JPA가 이 객체를 보고 insert, select, update, delete를 수행한다.

캡슐화:
- 필드는 private이다.
- getter만 열고 setter는 열지 않았다.
- 수정은 updateContact 메서드로만 하게 만들었다.

updateContact가 setter보다 좋은 이유:
- 여러 필드를 아무 곳에서나 바꾸는 것을 막는다.
- "연락처 수정"이라는 의도를 메서드 이름으로 표현한다.
- 나중에 수정 규칙을 추가하기 쉽다.

createdAt, updatedAt:
- createdAt은 처음 저장된 시간이다.
- updatedAt은 마지막 수정 시간이다.
- @PrePersist, @PreUpdate가 자동으로 시간을 채운다.
*/

// config 패키지는 애플리케이션 설정 클래스를 모아둔다.
package com.example.contacts.config;

// @Configuration은 이 클래스가 Spring 설정 클래스임을 나타낸다.
import org.springframework.context.annotation.Configuration;
// CorsRegistry는 어떤 경로에 어떤 CORS 정책을 적용할지 등록하는 객체다.
import org.springframework.web.servlet.config.annotation.CorsRegistry;
// WebMvcConfigurer는 Spring MVC 설정을 커스터마이징할 때 구현하는 인터페이스다.
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// @Configuration은 Spring이 이 클래스를 설정 Bean으로 읽게 한다.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // addCorsMappings는 Spring MVC의 CORS 허용 규칙을 등록하는 메서드다.
    // CORS는 브라우저가 서로 다른 출처(origin)의 요청을 제한하는 보안 정책이다.
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // /api/** 경로에 대해 CORS를 허용한다.
        // 즉 /api/contacts, /api/contacts/search 같은 API가 대상이다.
        registry.addMapping("/api/**")
                // 프론트엔드 Vite dev server 주소인 http://localhost:5173에서 오는 요청을 허용한다.
                // 백엔드는 http://localhost:8080이라 포트가 다르므로 브라우저 기준으로 다른 origin이다.
                .allowedOrigins("http://localhost:5173")
                // 프론트엔드에서 사용할 HTTP method를 허용한다.
                // OPTIONS는 브라우저가 실제 요청 전에 보내는 preflight 요청에 필요하다.
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // Content-Type 같은 요청 header를 허용한다.
                .allowedHeaders("*");
    }
}

/*
쉬운 설명 요약

WebConfig는 웹 설정 파일이다.

CORS란?
- 브라우저가 다른 출처의 서버로 요청을 보낼 때 적용하는 보안 규칙이다.
- 프론트엔드는 http://localhost:5173
- 백엔드는 http://localhost:8080
- 포트가 다르므로 브라우저는 서로 다른 origin으로 본다.

왜 필요한가?
- React 앱이 백엔드 API를 호출하려면 백엔드가 "localhost:5173에서 오는 요청을 허용한다"고 알려줘야 한다.

설정 의미:
- addMapping("/api/**"): API 경로에만 CORS 적용
- allowedOrigins("http://localhost:5173"): React 개발 서버 허용
- allowedMethods(...): GET, POST, PUT, DELETE, OPTIONS 허용
- allowedHeaders("*"): 모든 요청 header 허용
*/

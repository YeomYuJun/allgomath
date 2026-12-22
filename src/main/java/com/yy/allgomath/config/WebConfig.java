package com.yy.allgomath.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.autoconfigure.security.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.imageio.ImageIO;
import java.util.List;

@Configuration
@EnableWebSecurity
public class WebConfig {

    @PostConstruct
    public void initImageIOPlugins() {
        // WebP 등 플러그인 이미지 포맷을 스캔
        ImageIO.scanForPlugins();
    }

    /**
     * 관리 포트(9099) 전용 체인. 없으면 아래 체인의 authenticated() 가 걸려 Prometheus 스크레이프가 403 이 된다.
     * 이 포트는 도커 네트워크 내부에서만 도달 가능해 네트워크 경계로 보호한다.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(EndpointRequest.toAnyEndpoint())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/**").permitAll()
                        // actuator 본체는 9099 로 분리됨. 여기 허용 대상은 HealthPingController 뿐이다.
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    /**
     * 브라우저의 교차 출처 호출을 허용할 Origin 패턴. 운영 FE 는 같은 도메인의 /api 로 호출하고,
     * 로컬 개발 서버(5173)와 미리보기(4173)만 다른 출처에서 직접 부른다.
     */
    @Value("${allgomath.cors.allowed-origin-patterns:https://allgomath.com,https://d2qbdf5fpx2lej.cloudfront.net,http://localhost:*,http://127.0.0.1:*}")
    private List<String> allowedOriginPatterns;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(allowedOriginPatterns);
        configuration.setAllowedMethods(List.of("GET", "POST", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Accept"));
        // 쿠키나 인증 헤더를 쓰는 API 가 없으므로 자격 증명 포함 요청은 허용하지 않는다
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
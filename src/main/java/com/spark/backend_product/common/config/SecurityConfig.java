package com.spark.backend_product.common.config;

import com.spark.backend_product.common.error.CustomAccessDeniedHandler;
import com.spark.backend_product.common.error.CustomAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String[] SWAGGER_PATHS = {
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/v3/api-docs/**",
    };

    // GET /wishes는 LoginMember가 X-Internal-Token을 검증하므로 Spring Security에서는 통과시킨다
    private static final String[] PUBLIC_GET_PATHS = {
            "/api/v1/products",
            "/api/v1/products/categories",
            "/api/v1/products/categories/*",
            "/api/v1/products/main/**",
            "/api/v1/products/wishes",
            "/api/v1/products/*",
            "/api/v1/products/*/sell",
            "/api/v1/products/*/sold",
    };

    // 게이트웨이 인증 후 LoginMember가 X-Internal-Token을 검증하므로 Spring Security에서는 통과시킨다
    private static final String[] PUBLIC_POST_PATHS = {
            "/api/v1/products",
            "/api/v1/products/media/temp",
            "/api/v1/products/*/wishes",
    };

    private static final String[] PUBLIC_PUT_PATHS = {
            "/api/v1/products/*",
    };

    private static final String[] PUBLIC_DELETE_PATHS = {
            "/api/v1/products/*",
            "/api/v1/products/media/temp",
            "/api/v1/products/media/temp/*",
    };

    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement((session) ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests((auth) -> auth
                        .requestMatchers(SWAGGER_PATHS).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_GET_PATHS).permitAll()
                        .requestMatchers(HttpMethod.POST, PUBLIC_POST_PATHS).permitAll()
                        .requestMatchers(HttpMethod.PUT, PUBLIC_PUT_PATHS).permitAll()
                        .requestMatchers(HttpMethod.DELETE, PUBLIC_DELETE_PATHS).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling((exception) -> exception
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler));

        return http.build();
    }

}

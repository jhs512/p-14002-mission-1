package com.back.global.security

import com.back.global.rsData.RsData
import com.back.standard.util.Ut
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer
import org.springframework.security.config.http.SessionCreationPolicy.STATELESS
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
class SecurityConfig(
    private val customAuthenticationFilter: CustomAuthenticationFilter,
    private val customOAuth2LoginSuccessHandler: AuthenticationSuccessHandler,
    private val customOAuth2AuthorizationRequestResolver: CustomOAuth2AuthorizationRequestResolver
) {

    @Bean
    @Throws(Exception::class)
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .authorizeHttpRequests { auth ->
                auth
                    .requestMatchers("/favicon.ico").permitAll()
                    .requestMatchers("/h2-console/**").permitAll()
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/*/posts/{id:\\d+}",
                        "/api/*/posts",
                        "/api/*/posts/{postId:\\d+}/comments",
                        "/api/*/posts/{postId:\\d+}/comments/{id:\\d+}"
                    ).permitAll()
                    .requestMatchers("/api/*/members/login", "/api/*/members/logout").permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/*/members").permitAll()
                    .requestMatchers("/api/*/adm/**").hasRole("ADMIN")
                    .requestMatchers("/api/*/**").authenticated()
                    .anyRequest().permitAll()
            }
            .headers { headers ->
                headers
                    .frameOptions { frameOptions ->
                        frameOptions.sameOrigin()
                    }
            }
            .csrf { it.disable() }
            .formLogin { it.disable() }
            .logout { it.disable() }
            .httpBasic { it.disable() }
            .sessionManagement { sessionManagement ->
                sessionManagement.sessionCreationPolicy(STATELESS)
            }
            .oauth2Login { oauth2Login ->
                oauth2Login
                    .successHandler(customOAuth2LoginSuccessHandler)
                    .authorizationEndpoint { authorizationEndpoint ->
                        authorizationEndpoint
                            .authorizationRequestResolver(customOAuth2AuthorizationRequestResolver)
                    }
            }
            .addFilterBefore(customAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .exceptionHandling { exceptionHandling ->
                exceptionHandling
                    .authenticationEntryPoint { request, response, authException ->
                        response.contentType = "application/json;charset=UTF-8"
                        response.status = 401
                        response.writer.write(
                            Ut.json.toString(
                                RsData<Void>(
                                    "401-1",
                                    "로그인 후 이용해주세요."
                                )
                            )
                        )
                    }
                    .accessDeniedHandler { request, response, accessDeniedException ->
                        response.contentType = "application/json;charset=UTF-8"
                        response.status = 403
                        response.writer.write(
                            Ut.json.toString(
                                RsData<Void>(
                                    "403-1",
                                    "권한이 없습니다."
                                )
                            )
                        )
                    }
            }

        return http.build()
    }

    @Bean
    fun corsConfigurationSource(): UrlBasedCorsConfigurationSource {
        val configuration = CorsConfiguration()

        // 허용할 오리진 설정
        configuration.allowedOrigins = listOf("https://cdpn.io", "http://localhost:3000")
        configuration.allowedMethods = listOf("GET", "POST", "PUT", "PATCH", "DELETE")

        // 자격 증명 허용 설정
        configuration.allowCredentials = true

        // 허용할 헤더 설정
        configuration.allowedHeaders = listOf("*")

        // CORS 설정을 소스에 등록
        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/api/**", configuration)

        return source
    }
}
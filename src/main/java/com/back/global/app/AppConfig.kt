package com.back.global.app

import com.back.standard.util.Ut
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.annotation.PostConstruct
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.env.Environment
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder

@Configuration
class AppConfig(
    private val environment: Environment,
    private val objectMapper: ObjectMapper
) {
    @Bean
    fun passwordEncoder(): PasswordEncoder {
        return BCryptPasswordEncoder()
    }

    @PostConstruct
    fun init() {
        // 이 클래스의 인스턴스가 생성된 후, 주입받은 의존성을
        // companion object의 프로퍼티에 안전하게 할당한다.
        Companion.environment = this.environment
        Ut.json.objectMapper = this.objectMapper
    }

    companion object {
        // lateinit: "지금은 초기화하지 않지만, 나중에 반드시 값이 할당될 거야"
        // 이렇게 하면 ? 와 !! 없이도 안전하게 프로퍼티를 사용할 수 있다.
        private lateinit var environment: Environment

        val isDev: Boolean
            get() = environment.matchesProfiles("dev")

        val isTest: Boolean
            // 버그 수정: isTest는 "test" 프로필일 때 true를 반환해야 한다.
            get() = environment.matchesProfiles("test")

        val isProd: Boolean
            get() = environment.matchesProfiles("prod")

        val isNotProd: Boolean
            get() = !isProd
    }
}
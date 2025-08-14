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
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @PostConstruct
    fun init() {
        // 외부 유틸에 ObjectMapper 연결
        Ut.json.objectMapper = objectMapper

        // 정적 접근용 필드에 세팅
        env = environment
        mapper = objectMapper
    }

    companion object {
        @JvmStatic
        private lateinit var env: Environment

        @JvmStatic
        lateinit var mapper: ObjectMapper
            private set

        @JvmStatic
        val isDev: Boolean
            get() = ::env.isInitialized && env.matchesProfiles("dev")

        @JvmStatic
        val isTest: Boolean
            get() = ::env.isInitialized && env.matchesProfiles("test")

        @JvmStatic
        val isProd: Boolean
            get() = ::env.isInitialized && env.matchesProfiles("prod")

        @JvmStatic
        val isNotProd: Boolean
            get() = !isProd
    }
}

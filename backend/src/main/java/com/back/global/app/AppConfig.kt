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
    environment: Environment,
    objectMapper: ObjectMapper
) {

    init {
        Companion.environment = environment
        Companion.objectMapper = objectMapper
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    @PostConstruct
    fun postConstruct() {
        Ut.json.objectMapper = objectMapper
    }

    companion object {
        private lateinit var environment: Environment
        private lateinit var objectMapper: ObjectMapper

        @JvmStatic
        val isDev: Boolean
            get() = environment.matchesProfiles("dev")

        @JvmStatic
        val isTest: Boolean
            get() = environment.matchesProfiles("test")

        @JvmStatic
        val isProd: Boolean
            get() = environment.matchesProfiles("prod")

        @JvmStatic
        val isNotProd: Boolean
            get() = !isProd
    }
}

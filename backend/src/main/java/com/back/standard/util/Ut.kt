package com.back.standard.util

import com.fasterxml.jackson.databind.ObjectMapper
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.io.BufferedReader
import java.io.InputStreamReader
import java.security.Key
import java.util.*
import kotlin.concurrent.thread

object Ut {

    object jwt {

        /**
         * JWT 생성
         */
        @JvmStatic
        fun encode(secret: String, expireSeconds: Int, body: Map<String, Any>): String {
            val claimsBuilder = Jwts.claims()
            body.forEach { (k, v) -> claimsBuilder.add(k, v) }
            val claims = claimsBuilder.build()

            val issuedAt = Date()
            val expiration = Date(issuedAt.time + 1000L * expireSeconds)

            val secretKey: Key = Keys.hmacShaKeyFor(secret.toByteArray())

            return Jwts.builder()
                .claims(claims)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(secretKey)
                .compact()
        }

        /**
         * JWT 유효성 검사
         */
        @JvmStatic
        fun isValid(secret: String, jwtStr: String): Boolean {
            val secretKey = Keys.hmacShaKeyFor(secret.toByteArray())
            return try {
                Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parse(jwtStr)
                true
            } catch (_: Exception) {
                false
            }
        }

        /**
         * JWT Payload 추출
         * 실패 시 빈 Map 반환
         */
        @JvmStatic
        fun payload(secret: String, jwtStr: String): Map<String, Any> {
            val secretKey = Keys.hmacShaKeyFor(secret.toByteArray())
            return try {
                val parsed = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parse(jwtStr)

                // jjwt 0.12+에서 payload 타입은 상황에 따라 달라질 수 있음 → Map으로 안전 캐스팅 시도
                val raw = parsed.payload
                @Suppress("UNCHECKED_CAST")
                when (raw) {
                    is Map<*, *> -> raw.filterKeys { it is String }
                        .mapKeys { it.key as String } as Map<String, Any>
                    else -> emptyMap()
                }
            } catch (_: Exception) {
                emptyMap()
            }
        }
    }

    object json {
        @JvmStatic
        var objectMapper: ObjectMapper = ObjectMapper()

        /**
         * 객체를 JSON 문자열로 직렬화
         */
        @JvmStatic
        fun stringify(obj: Any?, defaultValue: String? = null): String? =
            try {
                objectMapper.writeValueAsString(obj)
            } catch (_: Exception) {
                defaultValue
            }
    }

    object cmd {

        /**
         * 외부 명령 실행 (표준/에러 스트림 통합 출력)
         * args 예: "npm{{DOT_CMD}}", "run", "build"
         */
        @JvmStatic
        fun run(vararg args: String) {
            val isWindows = System.getProperty("os.name")
                .lowercase(Locale.getDefault())
                .contains("win")

            val processed = args.map { it.replace("{{DOT_CMD}}", if (isWindows) ".cmd" else "") }

            val builder = ProcessBuilder(processed)
            builder.redirectErrorStream(true)

            val process = builder.start()

            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.lineSequence().forEach { line -> println(line) }
            }

            val exitCode = process.waitFor()
            println("종료 코드: $exitCode")
        }

        /**
         * 비동기 실행
         */
        @JvmStatic
        fun runAsync(vararg args: String) {
            thread(start = true, name = "Ut.cmd.runAsync") {
                run(*args)
            }
        }
    }
}

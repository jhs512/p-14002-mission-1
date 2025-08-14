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
        @JvmStatic
        fun toString(secret: String, expireSeconds: Int, body: Map<String, Any?>): String {
            val claims = Jwts.claims().also { claims ->
                body.forEach { (k, v) -> claims.add(k, v) }
            }.build()

            val issuedAt = Date()
            val expiration = Date(issuedAt.time + expireSeconds * 1000L)
            val secretKey: Key = Keys.hmacShaKeyFor(secret.toByteArray())

            return Jwts.builder()
                .claims(claims)
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(secretKey)
                .compact()
        }

        @JvmStatic
        fun isValid(secret: String, jwtStr: String?): Boolean {
            val secretKey = Keys.hmacShaKeyFor(secret.toByteArray())
            return runCatching {
                Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parse(jwtStr)
            }.isSuccess
        }

        @JvmStatic
        fun payload(secret: String, jwtStr: String?): MutableMap<String, Any>? {
            val secretKey = Keys.hmacShaKeyFor(secret.toByteArray())
            return runCatching {
                @Suppress("UNCHECKED_CAST")
                Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parse(jwtStr)
                    .payload as? MutableMap<String, Any>?
            }.getOrNull()
        }
    }

    object json {
        var objectMapper: ObjectMapper? = null

        @JvmStatic
        @JvmOverloads
        fun toString(obj: Any?, defaultValue: String? = null): String? =
            runCatching { objectMapper?.writeValueAsString(obj) }
                .getOrElse { defaultValue }
    }

    object cmd {
        fun run(vararg args: String) {
            val isWindows = System.getProperty("os.name")
                .lowercase(Locale.getDefault())
                .contains("win")

            val processedArgs = args.map {
                it.replace("{{DOT_CMD}}", if (isWindows) ".cmd" else "")
            }

            val builder = ProcessBuilder(processedArgs)
                .redirectErrorStream(true)

            val process = builder.start()

            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                reader.lineSequence().forEach(::println)
            }

            val exitCode = process.waitFor()
            println("종료 코드: $exitCode")
        }

        @JvmStatic
        fun runAsync(vararg args: String) {
            thread { run(*args) }
        }
    }
}

package com.back.standard.util

import com.fasterxml.jackson.databind.ObjectMapper
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import java.io.BufferedReader
import java.io.InputStreamReader
import java.security.Key
import java.util.*
import javax.crypto.SecretKey

object Ut {
    
    object jwt {
        fun toString(secret: String, expireSeconds: Int, body: Map<String, Any?>): String {
            val claimsBuilder = Jwts.claims()
            
            for ((key, value) in body) {
                claimsBuilder.add(key, value)
            }
            
            val claims: Claims = claimsBuilder.build()
            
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
        
        fun isValid(secret: String, jwtStr: String): Boolean {
            val secretKey: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())
            
            return try {
                Jwts
                    .parser()
                    .verifyWith(secretKey)
                    .build()
                    .parse(jwtStr)
                true
            } catch (e: Exception) {
                false
            }
        }
        
        fun payload(secret: String, jwtStr: String): Map<String, Any?>? {
            val secretKey: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())
            
            return try {
                Jwts
                    .parser()
                    .verifyWith(secretKey)
                    .build()
                    .parse(jwtStr)
                    .payload as Map<String, Any?>
            } catch (e: Exception) {
                null
            }
        }
    }
    
    object json {
        lateinit var objectMapper: ObjectMapper
        
        fun toString(obj: Any): String {
            return toString(obj, null)
        }
        
        fun toString(obj: Any, defaultValue: String?): String {
            return try {
                objectMapper.writeValueAsString(obj)
            } catch (e: Exception) {
                defaultValue ?: ""
            }
        }
    }
    
    object cmd {
        
        fun run(vararg args: String) {
            val isWindows = System
                .getProperty("os.name")
                .lowercase()
                .contains("win")
            
            val processedArgs = args.map { arg ->
                arg.replace("{{DOT_CMD}}", if (isWindows) ".cmd" else "")
            }.toTypedArray()
            
            val builder = ProcessBuilder(*processedArgs)
            
            // 에러 스트림도 출력 스트림과 함께 병합
            builder.redirectErrorStream(true)
            
            // 프로세스 시작
            val process = builder.start()
            
            // 결과 출력
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    println(line) // 결과 한 줄씩 출력
                }
            }
            
            // 종료 코드 확인
            val exitCode = process.waitFor()
            println("종료 코드: $exitCode")
        }
        
        fun runAsync(vararg args: String) {
            Thread {
                run(*args)
            }.start()
        }
    }
}
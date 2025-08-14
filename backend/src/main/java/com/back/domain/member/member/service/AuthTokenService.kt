package com.back.domain.member.member.service

import com.back.domain.member.member.entity.Member
import com.back.standard.util.Ut
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Map

@Service
class AuthTokenService {
    @Value("\${custom.jwt.secretKey}")
    private val jwtSecretKey: String? = null

    @Value("\${custom.accessToken.expirationSeconds}")
    private val accessTokenExpirationSeconds = 0

    fun genAccessToken(member: Member): String {
        val id = member.id.toLong()
        val username = member.username
        val name = member.name

        return Ut.jwt.toString(
            jwtSecretKey!!,
            accessTokenExpirationSeconds,
            Map.of("id", id, "username", username, "name", name)
        )
    }

    fun payload(accessToken: String?): MutableMap<String, Any?>? {
        val parsedPayload: MutableMap<String, Any>? = Ut.jwt.payload(jwtSecretKey!!, accessToken)

        if (parsedPayload == null) return null

        // 1. as? 와 ?: 를 사용해 안전하게 값을 꺼내고, 실패 시 null 반환
        val id = parsedPayload["id"] as? Int ?: return null
        val username = parsedPayload["username"] as? String ?: return null
        val name = parsedPayload["name"] as? String ?: return null

        // 2. 코틀린의 mapOf 사용
        return mutableMapOf("id" to id, "username" to username, "name" to name)
    }
}
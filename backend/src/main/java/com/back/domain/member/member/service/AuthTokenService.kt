package com.back.domain.member.member.service

import com.back.domain.member.member.entity.Member
import com.back.standard.util.Ut
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class AuthTokenService {
    @Value("\${custom.jwt.secretKey}")
    private lateinit var jwtSecretKey: String

    @Value("\${custom.accessToken.expirationSeconds}")
    private var accessTokenExpirationSeconds: Int = 0

    fun genAccessToken(member: Member): String {
        return Ut.jwt.toString(
            jwtSecretKey,
            accessTokenExpirationSeconds,
            mutableMapOf<String, Any>(
                "id" to member.id.toLong(),
                "username" to member.username,
                "name" to member.name
            )
        )
    }

    fun payload(accessToken: String): Map<String, Any>? {
        return Ut.jwt.payload(jwtSecretKey, accessToken)?.let { parsedPayload ->
            mapOf(
                "id" to parsedPayload["id"] as Int,
                "username" to parsedPayload["username"] as String,
                "name" to parsedPayload["name"] as String
            )
        }
    }
}
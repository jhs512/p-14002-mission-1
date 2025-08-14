package com.back.domain.member.member.service

import com.back.domain.member.member.entity.Member
import com.back.standard.util.Ut
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class AuthTokenService {
    @Value("\${custom.jwt.secretKey}")
    private val jwtSecretKey: String? = null

    @Value("\${custom.accessToken.expirationSeconds}")
    private val accessTokenExpirationSeconds = 0

    fun genAccessToken(member: Member): String {
        val id = member.id
        val username = member.username
        val name = member.name

        return Ut.jwt.toString(
            jwtSecretKey,
            accessTokenExpirationSeconds,
            java.util.Map.of<String, Any>("id", id, "username", username, "name", name)
        )
    }

    fun payload(accessToken: String?): Map<String, Any?>? {
        val parsedPayload = Ut.jwt.payload(jwtSecretKey, accessToken) ?: return null

        val id = parsedPayload["id"] as Int
        val username = parsedPayload["username"] as String?
        val name = parsedPayload["name"] as String?

        return java.util.Map.of<String, Any?>("id", id, "username", username, "name", name)
    }
}
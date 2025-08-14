package com.back.global.security

import com.back.domain.member.member.service.MemberService
import org.slf4j.LoggerFactory
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
class CustomOAuth2UserService(
    private val memberService: MemberService
) : DefaultOAuth2UserService() {

    private val log = LoggerFactory.getLogger(CustomOAuth2UserService::class.java)

    // 카카오톡, 구글, 네이버 로그인 성공 시 실행
    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oAuth2User = super.loadUser(userRequest)
        val providerTypeCode = userRequest.clientRegistration.registrationId.uppercase(Locale.getDefault())

        val (oauthUserId, nickname, profileImgUrl) = when (providerTypeCode) {
            "KAKAO" -> {
                val properties = oAuth2User.attributes["properties"] as? Map<*, *>
                Triple(
                    oAuth2User.name,
                    properties?.get("nickname") as? String,
                    properties?.get("profile_image") as? String
                )
            }

            "GOOGLE" -> Triple(
                oAuth2User.name,
                oAuth2User.attributes["name"] as? String,
                oAuth2User.attributes["picture"] as? String
            )

            "NAVER" -> {
                val response = oAuth2User.attributes["response"] as? Map<*, *>
                Triple(
                    response?.get("id") as? String,
                    response?.get("nickname") as? String,
                    response?.get("profile_image") as? String
                )
            }

            else -> Triple(null, null, null)
        }

        val username = "${providerTypeCode}__${oauthUserId ?: ""}"
        val password = ""

        val member = memberService.modifyOrJoin(username, password, nickname, profileImgUrl).data
            ?: throw IllegalStateException("회원 생성 또는 조회 실패")

        return SecurityUser(
            id = member.id,
            username = member.username,
            password = member.password,
            nickname = member.name,
            authorities = member.authorities
        )
    }
}

package com.back.global.security

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import org.slf4j.LoggerFactory
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional(readOnly = true)
class CustomOAuth2UserService(
    private val memberService: MemberService,
) : DefaultOAuth2UserService() {

    private val log = LoggerFactory.getLogger(javaClass)

    private data class OAuth2UserInfo(
        val providerTypeCode: String,
        val oauthId: String,
        val nickname: String?,
        val profileImgUrl: String?
    )

    @Transactional
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oAuth2User = super.loadUser(userRequest)
        val providerTypeCode = userRequest.clientRegistration.registrationId.uppercase(Locale.getDefault())
        val attributes = oAuth2User.attributes

        val userInfo = when (providerTypeCode) {
            "KAKAO" -> {
                val kakaoAccount = attributes["kakao_account"] as? Map<*, *>
                val profile = kakaoAccount?.get("profile") as? Map<*, *>
                OAuth2UserInfo(
                    providerTypeCode = providerTypeCode,
                    oauthId = oAuth2User.name,
                    nickname = profile?.get("nickname") as? String,
                    profileImgUrl = profile?.get("profile_image_url") as? String
                )
            }
            "GOOGLE" -> {
                OAuth2UserInfo(
                    providerTypeCode = providerTypeCode,
                    oauthId = oAuth2User.name,
                    nickname = attributes["name"] as? String,
                    profileImgUrl = attributes["picture"] as? String
                )
            }
            "NAVER" -> {
                val response = attributes["response"] as? Map<*, *>
                OAuth2UserInfo(
                    providerTypeCode = providerTypeCode,
                    oauthId = response?.get("id") as? String ?: "",
                    nickname = response?.get("nickname") as? String,
                    profileImgUrl = response?.get("profile_image") as? String
                )
            }
            else -> throwUnsupportedOAuth2ProviderException(providerTypeCode)
        }

        log.debug("OAuth2 User Info: {}", userInfo)

        val username = "${userInfo.providerTypeCode}__${userInfo.oauthId}"
        val password = ""

        // --- 여기를 수정했습니다 ---
        val member = memberService.modifyOrJoin(
            username = username,
            password = password,
            nickname = userInfo.nickname ?: "이름없음", // 닉네임이 null이면 "이름없음"을 대신 사용
            profileImgUrl = userInfo.profileImgUrl
        ).data ?: throw IllegalStateException("Member data is null after modifyOrJoin")

        return SecurityUser(
            member.id,
            member.username,
            member.password,
            member.name,
            member.authorities
        )
    }

    private fun throwUnsupportedOAuth2ProviderException(providerTypeCode: String): Nothing {
        throw IllegalStateException("지원하지 않는 OAuth2 공급자입니다: $providerTypeCode")
    }
}
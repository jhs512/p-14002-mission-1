package com.back.global.security

import com.back.domain.member.member.service.MemberService
import com.back.global.rq.Rq
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.*

@Component
class CustomOAuth2LoginSuccessHandler(
    private val memberService: MemberService,
    private val rq: Rq
) : AuthenticationSuccessHandler {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse?,
        authentication: Authentication?
    ) {
        // 현재 로그인한 사용자를 DB에서 조회
        val actor = rq.actorFromDb ?: throw IllegalStateException("로그인 사용자 정보가 없습니다.")

        val accessToken = memberService.genAccessToken(actor)

        rq.setCookie("apiKey", actor.apiKey)
        rq.setCookie("accessToken", accessToken)

        // 기본 리다이렉트 URL
        var redirectUrl = "/"

        // state 파라미터 확인
        request.getParameter("state")?.let { stateParam ->
            // Base64 URL-safe 디코딩
            val decodedState = String(Base64.getUrlDecoder().decode(stateParam), StandardCharsets.UTF_8)
            // '#' 앞 부분을 redirectUrl로 사용
            redirectUrl = decodedState.split("#", limit = 2).firstOrNull().orEmpty()
        }

        // 최종 리다이렉트
        rq.sendRedirect(redirectUrl)
    }
}

package com.back.global.security

import com.back.domain.member.member.service.MemberService
import com.back.global.rq.Rq
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import java.nio.charset.StandardCharsets
import java.util.Base64

@Component
class CustomOAuth2LoginSuccessHandler(
    private val memberService: MemberService,
    private val rq: Rq
) : AuthenticationSuccessHandler {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val securityUser = authentication.principal as SecurityUser
        val member = memberService.findById(securityUser.id)
            ?: throw IllegalStateException("${securityUser.id}번 회원은 존재하지 않습니다.")

        val accessToken = memberService.genAccessToken(member)

        rq.setCookie("apiKey", member.apiKey)
        rq.setCookie("accessToken", accessToken)

        val redirectUrl = request.getParameter("state")
            ?.let { Base64.getUrlDecoder().decode(it) }
            ?.let { String(it, StandardCharsets.UTF_8) }
            ?.split("#", limit = 2)
            ?.firstOrNull() ?: "/"

        rq.sendRedirect(redirectUrl)
    }
}
package com.back.global.security

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import com.back.global.exception.ServiceException
import com.back.global.rq.Rq
import com.back.global.rsData.RsData
import com.back.standard.util.Ut
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class CustomAuthenticationFilter(
    private val memberService: MemberService,
    private val rq: Rq
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        try {
            work(request, response, filterChain)
        } catch (e: ServiceException) {
            val rsData: RsData<Void> = e.rsData
            response.contentType = "application/json;charset=UTF-8"
            response.status = rsData.statusCode
            response.writer.write(Ut.json.toString(rsData))
        }
    }

    private fun work(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        if (isAuthenticationNotRequired(request.requestURI)) {
            filterChain.doFilter(request, response)
            return
        }

        val (apiKey, accessToken) = extractTokens(request)
        if (apiKey.isBlank() && accessToken.isBlank()) {
            filterChain.doFilter(request, response)
            return
        }

        var memberOrNull: Member? = null
        var isAccessTokenValid = false

        if (accessToken.isNotBlank()) {
            memberService.payload(accessToken)?.let { payload ->
                val id = (payload["id"] as? Number)?.toLong()
                if (id != null) {
                    memberOrNull = memberService.findById(id)
                    isAccessTokenValid = memberOrNull != null
                }
            }
        }

        if (memberOrNull == null && apiKey.isNotBlank()) {
            memberOrNull = memberService.findByApiKey(apiKey)
                ?: throw ServiceException("401-3", "API 키가 유효하지 않습니다.")
        }

        // --- 핵심 수정 부분 ---
        // 모든 확인이 끝난 최종 결과를, 절대 변하지 않는 'val'에 담는다.
        val member = memberOrNull ?: throw ServiceException("401-4", "인증 정보가 유효하지 않습니다.")

        // 이제 컴파일러는 'member'가 절대 null이 아님을 보장하므로, 아래 코드에서 오류가 발생하지 않는다.
        if (accessToken.isNotBlank() && !isAccessTokenValid) {
            val newAccessToken = memberService.genAccessToken(member)
            rq.setCookie("accessToken", newAccessToken)
            rq.setHeader("Authorization", newAccessToken)
        }

        setAuthentication(member)

        filterChain.doFilter(request, response)
    }

    private fun isAuthenticationNotRequired(uri: String): Boolean {
        if (!uri.startsWith("/api/")) return true
        val whiteList = setOf(
            "/api/v1/members/login",
            "/api/v1/members/logout",
            "/api/v1/members/join"
        )
        return uri in whiteList
    }

    private fun extractTokens(request: HttpServletRequest): Pair<String, String> {
        val headerAuthorization = rq.getHeader("Authorization", "")
        if (headerAuthorization.isNotBlank()) {
            if (!headerAuthorization.startsWith("Bearer ")) {
                throw ServiceException("401-2", "Authorization 헤더가 Bearer 형식이 아닙니다.")
            }
            val parts = headerAuthorization.removePrefix("Bearer ").split(" ", limit = 2)
            val apiKey = parts.getOrNull(0) ?: ""
            val accessToken = parts.getOrNull(1) ?: ""
            return apiKey to accessToken
        }

        val apiKey = rq.getCookieValue("apiKey", "")
        val accessToken = rq.getCookieValue("accessToken", "")
        return apiKey to accessToken
    }

    private fun setAuthentication(member: Member) {
        val user: UserDetails = SecurityUser(
            member.id,
            member.username,
            "",
            member.name,
            member.authorities
        )

        val authentication = UsernamePasswordAuthenticationToken(
            user,
            user.password,
            user.authorities
        )

        SecurityContextHolder.getContext().authentication = authentication
    }
}
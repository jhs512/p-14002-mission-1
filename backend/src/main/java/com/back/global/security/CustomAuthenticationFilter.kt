package com.back.global.security

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import com.back.global.exception.ServiceException
import com.back.global.rq.Rq
import com.back.standard.util.Ut.json.toString
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class CustomAuthenticationFilter(
    private val memberService: MemberService,
    private val rq: Rq
) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(CustomAuthenticationFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        log.debug("Processing request for ${request.requestURI}")

        try {
            work(request, response, filterChain)
        } catch (e: ServiceException) {
            val rsData = e.rsData
            response.contentType = "application/json;charset=UTF-8"
            response.status = rsData.statusCode
            response.writer.write(toString(rsData))
        }
    }

    private fun work(request: HttpServletRequest, response: HttpServletResponse, filterChain: FilterChain) {
        // API 요청이 아니라면 패스
        if (!request.requestURI.startsWith("/api/")) {
            filterChain.doFilter(request, response)
            return
        }

        // 인증/인가가 필요없는 API 요청이라면 패스
        val excludedUris = listOf("/api/v1/members/login", "/api/v1/members/logout", "/api/v1/members/join")
        if (request.requestURI in excludedUris) {
            filterChain.doFilter(request, response)
            return
        }

        // 헤더에서 Authorization 가져오기
        val headerAuth = rq.getHeader("Authorization", "").orEmpty()
        val (apiKey, accessToken) = if (headerAuth.isNotBlank()) {
            if (!headerAuth.startsWith("Bearer ")) throw ServiceException("401-2", "Authorization 헤더가 Bearer 형식이 아닙니다.")
            val bits = headerAuth.split(" ", limit = 3)
            bits[1] to bits.getOrElse(2) { "" }
        } else {
            rq.getCookieValue("apiKey", "").orEmpty() to rq.getCookieValue("accessToken", "").orEmpty()
        }

        log.debug("apiKey: $apiKey")
        log.debug("accessToken: $accessToken")

        if (apiKey.isBlank() && accessToken.isBlank()) {
            filterChain.doFilter(request, response)
            return
        }

        var member: Member? = null
        var isAccessTokenValid = false

        if (accessToken.isNotBlank()) {
            memberService.payload(accessToken)?.let { payload ->
                val id = payload["id"] as? Int
                val username = payload["username"] as? String ?: throw ServiceException("401-3", "사용자 이름이 유효하지 않습니다.")
                val name = payload["name"] as? String ?: throw ServiceException("401-3", "이름이 유효하지 않습니다.")
                if (id != null) {
                    member = Member(id, username, name)
                    isAccessTokenValid = true
                }
            }
        }

        if (member == null) {
            member = memberService.findByApiKey(apiKey)
                ?: throw ServiceException("401-3", "API 키가 유효하지 않습니다.")
        }

        if (accessToken.isNotBlank() && !isAccessTokenValid) {
            val newAccessToken = memberService.genAccessToken(member!!)
            rq.setCookie("accessToken", newAccessToken)
            rq.setHeader("Authorization", newAccessToken)
        }

        member?.let { safeMember ->
            val user: UserDetails = SecurityUser(
                id = safeMember.id,
                username = safeMember.username,
                password = "",
                nickname = safeMember.name,
                authorities = safeMember.authorities
            )

            val authentication: Authentication =
                UsernamePasswordAuthenticationToken(user, user.password, user.authorities)
            SecurityContextHolder.getContext().authentication = authentication
        } ?: run {
            throw ServiceException("401-3", "사용자 정보가 없습니다.")
        }

        filterChain.doFilter(request, response)
    }
}

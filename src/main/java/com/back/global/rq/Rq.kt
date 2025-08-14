package com.back.global.rq

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import com.back.global.security.SecurityUser
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.context.annotation.RequestScope

@Component
@RequestScope
class Rq(
    private val req: HttpServletRequest,
    private val resp: HttpServletResponse,
    private val memberService: MemberService
) {

    val securityUser: SecurityUser? by lazy {
        SecurityContextHolder.getContext().authentication?.principal as? SecurityUser
    }

    val actor: Member? by lazy {
        securityUser?.let { memberService.findById(it.id) }
            ?: throw IllegalStateException("actor can not be null")
    }

    val actorFromDb: Member by lazy {
        actor ?: throw IllegalStateException("actorFromDb can not be null")
    }

    fun getHeader(name: String, defaultValue: String): String {
        return req.getHeader(name)?.takeIf { it.isNotBlank() } ?: defaultValue
    }

    fun setCookie(name: String, value: String) {
        val cookie = Cookie(name, value).apply {
            path = "/"
            isHttpOnly = true
            domain = "localhost"
            secure = true
            setAttribute("SameSite", "Strict")
            maxAge = if (value.isBlank()) 0 else 60 * 60 * 24 * 365
        }
        resp.addCookie(cookie)
    }

    fun getCookieValue(name: String, defaultValue: String): String {
        return req.cookies?.find { it.name == name }?.value?.takeIf { it.isNotBlank() } ?: defaultValue
    }

    fun deleteCookie(name: String) {
        setCookie(name, "")
    }

    fun sendRedirect(url: String) {
        resp.sendRedirect(url)
    }
}
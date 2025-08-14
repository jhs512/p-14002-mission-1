package com.back.global.rq

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import com.back.global.security.SecurityUser
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

@Component
class Rq(
    private val req: HttpServletRequest,
    private val resp: HttpServletResponse,
    private val memberService: MemberService
) {

    val actor: Member?
        get() {
            val principal = SecurityContextHolder.getContext().authentication?.principal
            return if (principal is SecurityUser) {
                Member(id = principal.id, username = principal.username, name = principal.nickname!!)
            } else null
        }

    val actorFromDb: Member?
        get() = actor?.let { memberService.findById(it.id) }

    fun getHeader(name: String, defaultValue: String? = null): String? {
        val value = req.getHeader(name)?.takeIf { it.isNotBlank() }
        return value ?: defaultValue
    }

    fun setHeader(name: String, value: String?) {
        val headerValue = value?.takeIf { it.isNotBlank() } ?: ""
        if (headerValue.isEmpty()) {
            req.removeAttribute(name)
        } else {
            resp.setHeader(name, headerValue)
        }
    }

    fun getCookieValue(name: String, defaultValue: String? = null): String? {
        return req.cookies
            ?.firstOrNull { it.name == name && it.value.isNotBlank() }
            ?.value ?: defaultValue
    }

    fun setCookie(name: String, value: String?) {
        val cookieValue = value.orEmpty()
        val cookie = Cookie(name, cookieValue).apply {
            path = "/"
            isHttpOnly = true
            domain = "localhost"
            secure = true
            setAttribute("SameSite", "Strict")
            maxAge = if (cookieValue.isBlank()) 0 else 60 * 60 * 24 * 365
        }
        resp.addCookie(cookie)
    }

    fun deleteCookie(name: String) {
        setCookie(name, null)
    }

    fun sendRedirect(url: String) {
        resp.sendRedirect(url)
    }
}

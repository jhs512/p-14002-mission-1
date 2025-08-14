package com.back.global.rq

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import com.back.global.security.SecurityUser
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

@Component
class Rq(
    private val req: HttpServletRequest,
    private val resp: HttpServletResponse,
    private val memberService: MemberService
) {

    val actor: Member
        get() {
            val authentication = SecurityContextHolder.getContext()?.authentication
                ?: throw IllegalStateException("인증된 사용자가 없습니다.")
            
            val principal = authentication.principal as? SecurityUser
                ?: throw IllegalStateException("인증된 사용자가 없습니다.")
            
            return Member(principal.id, principal.username, principal.nickname)
        }

    val actorFromDb: Member
        get() = memberService.findById(actor.id)

    fun getHeader(name: String, defaultValue: String): String {
        return req.getHeader(name)?.takeIf { it.isNotBlank() } ?: defaultValue
    }

    fun setHeader(name: String, value: String?) {
        val actualValue = value ?: ""

        if (actualValue.isBlank()) {
            req.removeAttribute(name)
        } else {
            resp.setHeader(name, actualValue)
        }
    }

    fun getCookieValue(name: String, defaultValue: String): String {
        return req.cookies
            ?.find { it.name == name }
            ?.value
            ?.takeIf { it.isNotBlank() }
            ?: defaultValue
    }

    fun setCookie(name: String, value: String?) {
        val actualValue = value ?: ""

        val cookie = Cookie(name, actualValue)
        cookie.path = "/"
        cookie.isHttpOnly = true
        cookie.domain = "localhost"
        cookie.secure = true
        cookie.setAttribute("SameSite", "Strict")

        if (actualValue.isBlank()) {
            cookie.maxAge = 0
        } else {
            cookie.maxAge = 60 * 60 * 24 * 365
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
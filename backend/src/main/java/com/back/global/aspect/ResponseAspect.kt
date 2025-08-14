package com.back.global.aspect

import com.back.global.rsData.RsData
import jakarta.servlet.http.HttpServletResponse
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.stereotype.Component

@Aspect
@Component
class ResponseAspect(private val response: HttpServletResponse) {

    companion object {
        private const val RESPONSE_POINTCUT =
            "execution(public com.back.global.rsData.RsData *(..)) && " +
                    "(within(@org.springframework.stereotype.Controller *) || within(@org.springframework.web.bind.annotation.RestController *)) && " +
                    "(@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
                    "@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
                    "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
                    "@annotation(org.springframework.web.bind.annotation.DeleteMapping) || " +
                    "@annotation(org.springframework.web.bind.annotation.RequestMapping))"
    }

    @Around(RESPONSE_POINTCUT)
    @Throws(Throwable::class)
    fun handleResponse(joinPoint: ProceedingJoinPoint): Any {
        val proceed = joinPoint.proceed()
        val rsData = proceed as RsData<*>
        response.status = rsData.statusCode
        return proceed
    }
}

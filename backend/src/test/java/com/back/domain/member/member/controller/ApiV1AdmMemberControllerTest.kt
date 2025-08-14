package com.back.domain.member.member.controller

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import org.hamcrest.Matchers
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.test.context.support.WithUserDetails
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.transaction.annotation.Transactional

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultHandlers.print
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiV1AdmMemberControllerTest {
    @Autowired
    private lateinit var memberService: MemberService
    
    @Autowired
    private lateinit var mvc: MockMvc

    @Test
    @DisplayName("다건조회")
    @WithUserDetails("admin")
    @Throws(Exception::class)
    fun t1() {
        val resultActions: ResultActions = mvc
            .perform(
                get("/api/v1/adm/members")
            )
            .andDo(print())

        val members: List<Member> = memberService.findAll()

        resultActions
            .andExpect(handler().handlerType(ApiV1AdmMemberController::class.java))
            .andExpect(handler().methodName("getItems"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(members.size))

        for (i in members.indices) {
            val member = members[i]
            resultActions
                .andExpect(jsonPath("$[%d].id".format(i)).value(member.id))
                .andExpect(jsonPath("$[%d].createDate".format(i)).value(Matchers.startsWith(member.createDate.toString().substring(0, 20))))
                .andExpect(jsonPath("$[%d].modifyDate".format(i)).value(Matchers.startsWith(member.modifyDate.toString().substring(0, 20))))
                .andExpect(jsonPath("$[%d].name".format(i)).value(member.name))
                .andExpect(jsonPath("$[%d].username".format(i)).value(member.username))
                .andExpect(jsonPath("$[%d].isAdmin".format(i)).value(member.isAdmin))
        }
    }

    @Test
    @DisplayName("다건조회, without permission")
    @WithUserDetails("user1")
    @Throws(Exception::class)
    fun t3() {
        val resultActions: ResultActions = mvc
            .perform(
                get("/api/v1/adm/members")
            )
            .andDo(print())

        resultActions
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.resultCode").value("403-1"))
            .andExpect(jsonPath("$.msg").value("권한이 없습니다."))
    }

    @Test
    @DisplayName("단건조회")
    @WithUserDetails("admin")
    @Throws(Exception::class)
    fun t2() {
        val id = 1

        val resultActions: ResultActions = mvc
            .perform(
                get("/api/v1/adm/members/$id")
            )
            .andDo(print())

        val member: Member = memberService.findById(id)!!

        resultActions
            .andExpect(handler().handlerType(ApiV1AdmMemberController::class.java))
            .andExpect(handler().methodName("getItem"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(member.id))
            .andExpect(jsonPath("$.createDate").value(Matchers.startsWith(member.createDate.toString().substring(0, 20))))
            .andExpect(jsonPath("$.modifyDate").value(Matchers.startsWith(member.modifyDate.toString().substring(0, 20))))
            .andExpect(jsonPath("$.name").value(member.name))
            .andExpect(jsonPath("$.username").value(member.username))
            .andExpect(jsonPath("$.isAdmin").value(member.isAdmin))
    }

    @Test
    @DisplayName("단건조회, without permission")
    @WithUserDetails("user1")
    @Throws(Exception::class)
    fun t4() {
        val id = 1

        val resultActions: ResultActions = mvc
            .perform(
                get("/api/v1/adm/members/$id")
            )
            .andDo(print())

        val member: Member = memberService.findById(id)!!

        resultActions
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.resultCode").value("403-1"))
            .andExpect(jsonPath("$.msg").value("권한이 없습니다."))
    }
}
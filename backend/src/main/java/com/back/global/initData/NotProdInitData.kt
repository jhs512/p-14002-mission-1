package com.back.global.initData

import com.back.domain.member.member.service.MemberService
import com.back.domain.post.post.service.PostService
import com.back.global.app.CustomConfigProperties
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

// ---------------------------
// 1️⃣ 서비스로 분리
// ---------------------------
@Service
class NotProdInitDataService(
    private val memberService: MemberService,
    private val postService: PostService,
    private val customConfigProperties: CustomConfigProperties
) {

    @Transactional
    fun work1() {
        if (memberService.count() > 0) return

        val memberSystem = memberService.join("system", "1234", "시스템")
        memberSystem.modifyApiKey(memberSystem.username)

        val memberAdmin = memberService.join("admin", "1234", "관리자")
        memberAdmin.modifyApiKey(memberAdmin.username)

        val memberUser1 = memberService.join("user1", "1234", "유저1")
        memberUser1.modifyApiKey(memberUser1.username)

        val memberUser2 = memberService.join("user2", "1234", "유저2")
        memberUser2.modifyApiKey(memberUser2.username)

        val memberUser3 = memberService.join("user3", "1234", "유저3")
        memberUser3.modifyApiKey(memberUser3.username)

        customConfigProperties.notProdMembers.forEach { notProdMember ->
            val socialMember = memberService.join(
                notProdMember.username ?: throw IllegalArgumentException("Username must not be null"),
                "",
                notProdMember.nickname ?: throw IllegalArgumentException("Nickname must not be null"),
                notProdMember.profileImgUrl
            )
            val apiKey = notProdMember.apiKey
                ?: throw IllegalArgumentException("설정 파일에 ${notProdMember.username}의 apiKey가 비어있습니다.")

            socialMember.modifyApiKey(apiKey)
        }
    }

    @Transactional
    fun work2() {
        if (postService.count() > 0) return

        val memberUser1 = memberService.findByUsername("user1") ?: throw IllegalArgumentException("user1 not found")
        val memberUser2 = memberService.findByUsername("user2") ?: throw IllegalArgumentException("user2 not found")
        val memberUser3 = memberService.findByUsername("user3") ?: throw IllegalArgumentException("user3 not found")

        val post1 = postService.write(memberUser1, "제목 1", "내용 1")
        val post2 = postService.write(memberUser1, "제목 2", "내용 2")
        val post3 = postService.write(memberUser2, "제목 3", "내용 3")

        post1.addComment(memberUser1, "댓글 1-1")
        post1.addComment(memberUser1, "댓글 1-2")
        post1.addComment(memberUser2, "댓글 1-3")
        post2.addComment(memberUser3, "댓글 2-1")
        post2.addComment(memberUser3, "댓글 2-2")
    }
}

// ---------------------------
// 2️⃣ Runner 등록 (Configuration)
// ---------------------------
@Profile("!prod")
@Configuration
class NotProdInitDataConfig(
    private val notProdInitDataService: NotProdInitDataService
) {
    @Bean
    fun notProdInitDataApplicationRunner(): ApplicationRunner = ApplicationRunner {
        notProdInitDataService.work1()
        notProdInitDataService.work2()
    }
}

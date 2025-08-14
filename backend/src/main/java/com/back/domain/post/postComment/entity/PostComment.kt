package com.back.domain.post.postComment.entity

import com.back.domain.member.member.entity.Member
import com.back.domain.post.post.entity.Post
import com.back.global.exception.ServiceException
import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.Entity
import jakarta.persistence.ManyToOne

@Entity
class PostComment(
    @ManyToOne
    val author: Member, // 1. 주 생성자에서 바로 프로퍼티 선언 (val: 읽기 전용)
    @ManyToOne
    val post: Post,     // 1. 연관관계는 보통 변경되지 않으므로 val로 선언
    var content: String // 1. 내용은 수정될 수 있으므로 var로 선언

) : BaseEntity() {
    /*
     참고: 위와 같이 주 생성자만 사용하는 코드가 동작하려면,
     build.gradle.kts에 'kotlin-jpa' 플러그인이 적용되어 있어야 합니다.
     이 플러그인이 JPA가 요구하는 기본 생성자를 자동으로 만들어줍니다.
    */

    // 2. getter는 코틀린 프로퍼티 문법으로 자동 생성되므로 불필요

    fun modify(content: String) {
        this.content = content
    }

    fun checkActorCanModify(actor: Member) {
        // 3. '!=' 연산자는 내부적으로 equals()를 호출하므로 안전합니다.
        if (this.author != actor) {
            // 4. 문자열 포매팅 대신 코틀린의 문자열 템플릿 사용
            throw ServiceException("403-1", "${id}번 댓글 수정권한이 없습니다.")
        }
    }

    fun checkActorCanDelete(actor: Member) {
        if (this.author != actor) {
            throw ServiceException("403-2", "${id}번 댓글 삭제권한이 없습니다.")
        }
    }
}
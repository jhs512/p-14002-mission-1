package com.back.domain.post.post.entity

import com.back.domain.member.member.entity.Member
import com.back.domain.post.postComment.entity.PostComment
import com.back.global.exception.ServiceException
import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany

@Entity
class Post(
    @ManyToOne(fetch = FetchType.LAZY)
    val author: Member, // 1. 주 생성자에서 프로퍼티 직접 선언 (val: 읽기 전용)

    var title: String,  // 1. 수정 가능하므로 var

    var content: String // 1. 수정 가능하므로 var

) : BaseEntity() {
    /*
     참고: 위와 같이 주 생성자만 사용하는 코드가 동작하려면,
     build.gradle.kts에 'kotlin-jpa' 플러그인이 적용되어 있어야 합니다.
     이 플러그인이 JPA가 요구하는 기본 생성자를 자동으로 만들어줍니다.
    */

    @OneToMany(mappedBy = "post", fetch = FetchType.LAZY, cascade = [CascadeType.PERSIST, CascadeType.REMOVE], orphanRemoval = true)
    // 2. 내부적으로 수정이 필요하므로 MutableList 사용, 외부에 노출 시 List로 하여 불변성 유지
    val comments: MutableList<PostComment> = mutableListOf()

    // 3. getter는 코틀린 프로퍼티 문법으로 자동 생성되므로 불필요

    fun modify(title: String, content: String) {
        this.title = title
        this.content = content
    }

    fun addComment(author: Member, content: String): PostComment {
        val postComment = PostComment(author, this, content)
        comments.add(postComment)
        return postComment
    }

    fun findCommentById(id: Int): PostComment? {
        // 4. Java 스트림 대신 코틀린의 firstOrNull 확장 함수 사용
        return comments.firstOrNull { it.id == id }
    }

    fun deleteComment(postComment: PostComment): Boolean {
        // 5. 코틀린에서는 파라미터의 null 여부를 타입으로 명시하므로, null 체크 불필요
        return comments.remove(postComment)
    }

    fun checkActorCanModify(actor: Member) {
        // 6. 코틀린의 '!=' 연산자는 내부적으로 equals()를 호출
        if (author != actor) {
            // 7. 코틀린의 문자열 템플릿 사용
            throw ServiceException("403-1", "${id}번 글 수정권한이 없습니다.")
        }
    }

    fun checkActorCanDelete(actor: Member) {
        if (author != actor) {
            throw ServiceException("403-2", "${id}번 글 삭제권한이 없습니다.")
        }
    }
}
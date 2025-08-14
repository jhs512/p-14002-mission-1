package com.back.domain.post.post.entity

import com.back.domain.member.member.entity.Member
import com.back.domain.post.postComment.entity.PostComment
import com.back.global.exception.ServiceException
import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.Entity
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany

@Entity
class Post() : BaseEntity() {

    @ManyToOne
    lateinit var author: Member

    lateinit var title: String

    lateinit var content: String

    @OneToMany
    val comments: MutableList<PostComment> = mutableListOf()

    // 실제 사용 생성자
    constructor(author: Member, title: String, content: String) : this() {
        this.author = author
        this.title = title
        this.content = content
    }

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
        return comments.firstOrNull { it.id == id }
    }

    fun deleteComment(postComment: PostComment?): Boolean {
        return postComment != null && comments.remove(postComment)
    }

    fun checkActorCanModify(actor: Member) {
        if (actor != author) {
            throw ServiceException("403-1", "${id}번 글 수정권한이 없습니다.")
        }
    }

    fun checkActorCanDelete(actor: Member) {
        if (actor != author) {
            throw ServiceException("403-2", "${id}번 글 삭제권한이 없습니다.")
        }
    }
}

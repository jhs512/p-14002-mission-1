package com.back.domain.post.post.entity

import com.back.domain.member.member.entity.Member
import com.back.domain.post.postComment.entity.PostComment
import com.back.global.exception.ServiceException
import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.Entity
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.CascadeType.PERSIST
import jakarta.persistence.CascadeType.REMOVE
import jakarta.persistence.FetchType.LAZY

@Entity
class Post : BaseEntity {
    @ManyToOne
    lateinit var author: Member
        private set
    
    var title: String = ""
        private set
    
    var content: String = ""
        private set

    @OneToMany(mappedBy = "post", fetch = LAZY, cascade = [PERSIST, REMOVE], orphanRemoval = true)
    val comments: MutableList<PostComment> = mutableListOf()

    constructor() : super()

    constructor(author: Member, title: String, content: String) : super() {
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

    fun findCommentById(id: Int): PostComment {
        return comments.find { it.id == id }
            ?: throw ServiceException("404-1", "댓글을 찾을 수 없습니다.")
    }

    fun deleteComment(postComment: PostComment): Boolean {
        return comments.remove(postComment)
    }

    fun checkActorCanModify(actor: Member) {
        if (author != actor) {
            throw ServiceException("403-1", "${id}번 글 수정권한이 없습니다.")
        }
    }

    fun checkActorCanDelete(actor: Member) {
        if (author != actor) {
            throw ServiceException("403-2", "${id}번 글 삭제권한이 없습니다.")
        }
    }
}
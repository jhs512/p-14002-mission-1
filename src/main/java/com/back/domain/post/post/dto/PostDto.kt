package com.back.domain.post.post.dto

import com.back.domain.post.post.entity.Post

import java.time.LocalDateTime


open class PostDto(
    val id: Long,
    val createDate: LocalDateTime,
    val modifyDate: LocalDateTime,
    val authorId: Long,
    val authorName: String,
    val title: String
) {
    constructor(post: Post) : this(
        id = post.id,
        createDate = post.createDate,
        modifyDate = post.modifyDate,
        authorId = post.author.id,
        authorName = post.author.name,
        title = post.title

    )
}






//    private val id: Int = post.getId()
//    private val createDate: LocalDateTime = post.getCreateDate()
//    private val modifyDate: LocalDateTime = post.getModifyDate()
//    private val authorId: Int = post.getAuthor().getId()
//    private val authorName: String = post.getAuthor().getName()
//    private val title: String = post.getTitle()
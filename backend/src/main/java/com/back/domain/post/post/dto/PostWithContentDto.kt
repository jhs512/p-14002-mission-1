package com.back.domain.post.post.dto

import com.back.domain.post.post.entity.Post
import java.time.LocalDateTime

data class PostWithContentDto(
    val content: String,
    val id: Int,
    val createDate: LocalDateTime,
    val modifyDate: LocalDateTime,
    val authorId: Int,
    val authorName: String,
    val title: String
) {
    constructor(post: Post) : this(
        content = post.content,
        id = post.id,
        createDate = post.createDate ?: LocalDateTime.now(),
        modifyDate = post.modifyDate ?: LocalDateTime.now(),
        authorId = post.author.id,
        authorName = post.author.name,
        title = post.title
    )
}
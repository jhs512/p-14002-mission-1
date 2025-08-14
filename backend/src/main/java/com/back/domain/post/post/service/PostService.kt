package com.back.domain.post.post.service

import com.back.domain.member.member.entity.Member
import com.back.domain.post.post.entity.Post
import com.back.domain.post.post.repository.PostRepository
import com.back.domain.post.postComment.entity.PostComment
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PostService(
    private val postRepository: PostRepository
) {
    fun count(): Long = postRepository.count()

    @Transactional
    fun write(author: Member, title: String, content: String): Post {
        val post = Post(author, title, content)
        return postRepository.save(post)
    }

    fun findById(id: Int): Post? =
        postRepository.findById(id).orElse(null)

    fun findAll(): List<Post> =
        postRepository.findAll().filterNotNull()

    @Transactional
    fun modify(post: Post, title: String, content: String) {
        post.modify(title, content) // 영속 상태라면 save 불필요
    }

    @Transactional
    fun writeComment(author: Member, post: Post, content: String): PostComment =
        post.addComment(author, content)

    @Transactional
    fun deleteComment(post: Post, postComment: PostComment?): Boolean =
        post.deleteComment(postComment)

    @Transactional
    fun modifyComment(postComment: PostComment, content: String) {
        postComment.modify(content)
    }

    @Transactional
    fun delete(post: Post) {
        postRepository.delete(post)
    }

    fun findLatest(): Post? =
        postRepository.findFirstByOrderByIdDesc().orElse(null)

    fun flush() = postRepository.flush()
}

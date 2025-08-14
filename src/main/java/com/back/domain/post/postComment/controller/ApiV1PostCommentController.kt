package com.back.domain.post.postComment.controller

import com.back.domain.member.member.entity.Member
import com.back.domain.post.post.service.PostService
import com.back.domain.post.postComment.dto.PostCommentDto
import com.back.global.rq.Rq
import com.back.global.rsData.RsData
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/posts/{postId}/comments")
@Tag(name = "ApiV1PostCommentController", description = "API 댓글 컨트롤러")
@SecurityRequirement(name = "bearerAuth")
class ApiV1PostCommentController(
    private val postService: PostService,
    private val rq: Rq
) {

    @GetMapping
    @Transactional(readOnly = true)
    @Operation(summary = "다건 조회")
    fun getItems(@PathVariable postId: Long): RsData<List<PostCommentDto>> {
        val post = postService.findById(postId)
            ?: throw NoSuchElementException("${postId}번 게시물을 찾을 수 없습니다.")

        val comments = post.comments.map { PostCommentDto(it) }

        return RsData("200-0", "성공", comments)
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "단건 조회")
    fun getItem(
        @PathVariable postId: Long,
        @PathVariable id: Long
    ): RsData<PostCommentDto> {
        val post = postService.findById(postId)
            ?: throw NoSuchElementException("${postId}번 게시물을 찾을 수 없습니다.")

        val postComment = post.findCommentById(id)
            ?: throw NoSuchElementException("${id}번 댓글을 찾을 수 없습니다.")

        return RsData("200-0", "성공", PostCommentDto(postComment))
    }

    @DeleteMapping("/{id}")
    @Transactional
    @Operation(summary = "삭제")
    fun delete(
        @PathVariable postId: Long,
        @PathVariable id: Long
    ): RsData<Void> {
        val actor: Member = rq.actor
        val post = postService.findById(postId)
            ?: throw NoSuchElementException("${postId}번 게시물을 찾을 수 없습니다.")

        val postComment = post.findCommentById(id)
            ?: throw NoSuchElementException("${id}번 댓글을 찾을 수 없습니다.")

        postComment.checkActorCanDelete(actor)
        postService.deleteComment(post, postComment)

        return RsData("200-1", "${id}번 댓글이 삭제되었습니다.")
    }

    data class PostCommentModifyReqBody(
        @field:NotBlank @field:Size(min = 2, max = 100)
        val content: String
    )

    @PutMapping("/{id}")
    @Transactional
    @Operation(summary = "수정")
    fun modify(
        @PathVariable postId: Long,
        @PathVariable id: Long,
        @Valid @RequestBody reqBody: PostCommentModifyReqBody
    ): RsData<Void> {
        val actor: Member = rq.actor
        val post = postService.findById(postId)
            ?: throw NoSuchElementException("${postId}번 게시물을 찾을 수 없습니다.")

        val postComment = post.findCommentById(id)
            ?: throw NoSuchElementException("${id}번 댓글을 찾을 수 없습니다.")

        postComment.checkActorCanModify(actor)
        postService.modifyComment(postComment, reqBody.content)

        return RsData("200-1", "${id}번 댓글이 수정되었습니다.")
    }

    data class PostCommentWriteReqBody(
        @field:NotBlank @field:Size(min = 2, max = 100)
        val content: String
    )

    @PostMapping
    @Transactional
    @Operation(summary = "작성")
    fun write(
        @PathVariable postId: Long,
        @Valid @RequestBody reqBody: PostCommentWriteReqBody
    ): RsData<PostCommentDto> {
        val actor: Member = rq.actor
        val post = postService.findById(postId)
            ?: throw NoSuchElementException("${postId}번 게시물을 찾을 수 없습니다.")

        val postComment = postService.writeComment(actor, post, reqBody.content)
        postService.flush()

        return RsData(
            "201-1",
            "${postComment.id}번 댓글이 작성되었습니다.",
            PostCommentDto(postComment)
        )
    }
}
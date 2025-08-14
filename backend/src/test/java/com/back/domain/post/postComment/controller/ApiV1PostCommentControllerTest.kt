package com.back.domain.post.postComment.controller

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.service.MemberService
import com.back.domain.post.post.entity.Post
import com.back.domain.post.post.service.PostService
import com.back.domain.post.postComment.entity.PostComment
import org.hamcrest.Matchers
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithUserDetails
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActions
import org.springframework.transaction.annotation.Transactional

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultHandlers.print
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiV1PostCommentControllerTest {
    @Autowired
    private lateinit var mvc: MockMvc

    @Autowired
    private lateinit var postService: PostService

    @Autowired
    private lateinit var memberService: MemberService

    @Test
    @DisplayName("댓글 단건조회")
    @Throws(Exception::class)
    fun t1() {
        val postId = 1
        val id = 1

        val resultActions: ResultActions = mvc
            .perform(
                get("/api/v1/posts/$postId/comments/$id")
            )
            .andDo(print())

        val post: Post = postService.findById(postId)!!
        val postComment: PostComment = post.findCommentById(id)!!

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("getItem"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(postComment.id))
            .andExpect(jsonPath("$.createDate").value(Matchers.startsWith(postComment.createDate.toString().substring(0, 20))))
            .andExpect(jsonPath("$.modifyDate").value(Matchers.startsWith(postComment.modifyDate.toString().substring(0, 20))))
            .andExpect(jsonPath("$.authorId").value(postComment.author!!.id))
            .andExpect(jsonPath("$.authorName").value(postComment.author!!.name))
            .andExpect(jsonPath("$.postId").value(postComment.post!!.id))
            .andExpect(jsonPath("$.content").value(postComment.content))
    }

    @Test
    @DisplayName("댓글 다건조회")
    @Throws(Exception::class)
    fun t2() {
        val postId = 1

        val resultActions: ResultActions = mvc
            .perform(
                get("/api/v1/posts/$postId/comments")
            )
            .andDo(print())

        val post: Post = postService.findById(postId)!!
        val comments: List<PostComment> = post.comments

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("getItems"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(comments.size))

        for (i in comments.indices) {
            val postComment = comments[i]

            resultActions
                .andExpect(jsonPath("$[%d].id".format(i)).value(postComment.id))
                .andExpect(jsonPath("$[%d].createDate".format(i)).value(Matchers.startsWith(postComment.createDate.toString().substring(0, 20))))
                .andExpect(jsonPath("$[%d].modifyDate".format(i)).value(Matchers.startsWith(postComment.modifyDate.toString().substring(0, 20))))
                .andExpect(jsonPath("$[%d].authorId".format(i)).value(postComment.author!!.id))
                .andExpect(jsonPath("$[%d].authorName".format(i)).value(postComment.author!!.name))
                .andExpect(jsonPath("$[%d].postId".format(i)).value(postComment.post!!.id))
                .andExpect(jsonPath("$[%d].content".format(i)).value(postComment.content))
        }
    }

    @Test
    @DisplayName("댓글 삭제")
    @WithUserDetails("user1")
    @Throws(Exception::class)
    fun t3() {
        val postId = 1
        val id = 1

        val resultActions: ResultActions = mvc
            .perform(
                delete("/api/v1/posts/$postId/comments/$id")
            )
            .andDo(print())

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("delete"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.resultCode").value("200-1"))
            .andExpect(jsonPath("$.msg").value("${id}번 댓글이 삭제되었습니다."))
    }

    @Test
    @DisplayName("댓글 삭제, without permission")
    @Throws(Exception::class)
    fun t7() {
        val postId = 1
        val id = 1

        val actor: Member = memberService.findByUsername("user3")!!
        val actorApiKey: String = actor.apiKey!!

        val resultActions: ResultActions = mvc
            .perform(
                delete("/api/v1/posts/$postId/comments/$id")
                    .header("Authorization", "Bearer $actorApiKey")
            )
            .andDo(print())

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("delete"))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.resultCode").value("403-2"))
            .andExpect(jsonPath("$.msg").value("${id}번 댓글 삭제권한이 없습니다."))
    }

    @Test
    @DisplayName("댓글 수정")
    @WithUserDetails("user1")
    @Throws(Exception::class)
    fun t4() {
        val postId = 1
        val id = 1

        val resultActions: ResultActions = mvc
            .perform(
                put("/api/v1/posts/$postId/comments/$id")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "content": "내용 new"
                        }
                    """)
            )
            .andDo(print())

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("modify"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.resultCode").value("200-1"))
            .andExpect(jsonPath("$.msg").value("${id}번 댓글이 수정되었습니다."))
    }

    @Test
    @DisplayName("댓글 수정, without permission")
    @Throws(Exception::class)
    fun t6() {
        val postId = 1
        val id = 1

        val actor: Member = memberService.findByUsername("user3")!!
        val actorApiKey: String = actor.apiKey!!

        val resultActions: ResultActions = mvc
            .perform(
                put("/api/v1/posts/$postId/comments/$id")
                    .header("Authorization", "Bearer $actorApiKey")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "content": "내용 new"
                        }
                    """)
            )
            .andDo(print())

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("modify"))
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.resultCode").value("403-1"))
            .andExpect(jsonPath("$.msg").value("${id}번 댓글 수정권한이 없습니다."))
    }

    @Test
    @DisplayName("댓글 작성")
    @WithUserDetails("user1")
    @Throws(Exception::class)
    fun t5() {
        val postId = 1

        val resultActions: ResultActions = mvc
            .perform(
                post("/api/v1/posts/$postId/comments")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        {
                            "content": "내용"
                        }
                    """)
            )
            .andDo(print())

        val post: Post = postService.findById(postId)!!

        val postComment: PostComment = post.comments.last()

        resultActions
            .andExpect(handler().handlerType(ApiV1PostCommentController::class.java))
            .andExpect(handler().methodName("write"))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.resultCode").value("201-1"))
            .andExpect(jsonPath("$.msg").value("${postComment.id}번 댓글이 작성되었습니다."))
            .andExpect(jsonPath("$.data.id").value(postComment.id))
            .andExpect(jsonPath("$.data.createDate").value(Matchers.startsWith(postComment.createDate.toString().substring(0, 20))))
            .andExpect(jsonPath("$.data.modifyDate").value(Matchers.startsWith(postComment.modifyDate.toString().substring(0, 20))))
            .andExpect(jsonPath("$.data.authorId").value(postComment.author!!.id))
            .andExpect(jsonPath("$.data.authorName").value(postComment.author!!.name))
            .andExpect(jsonPath("$.data.postId").value(postComment.post!!.id))
            .andExpect(jsonPath("$.data.content").value("내용"))
    }
}
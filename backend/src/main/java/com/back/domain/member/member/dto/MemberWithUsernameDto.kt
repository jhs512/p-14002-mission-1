package com.back.domain.member.member.dto

import com.back.domain.member.member.entity.Member
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDateTime

data class MemberWithUsernameDto(
    val username: String,
    val id: Int,
    val createDate: LocalDateTime,
    val modifyDate: LocalDateTime,
    val name: String,
    @JsonProperty("isAdmin")
    val admin: Boolean,
    val profileImageUrl: String
) {
    constructor(member: Member) : this(
        username = member.username,
        id = member.id,
        createDate = member.createDate ?: LocalDateTime.now(),
        modifyDate = member.modifyDate ?: LocalDateTime.now(),
        name = member.name,
        admin = member.isAdmin,
        profileImageUrl = member.profileImgUrlOrDefault
    )
}
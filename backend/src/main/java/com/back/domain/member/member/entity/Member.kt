package com.back.domain.member.member.entity

import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.*

@Entity
class Member() : BaseEntity() {

    @Column(unique = true)
    lateinit var username: String

    lateinit var password: String

    lateinit var name: String

    var profileImgUrl: String? = null

    @Column(unique = true)
    var apiKey: String? = UUID.randomUUID().toString()

    // 실제 사용 생성자들
    constructor(username: String, password: String, name: String, profileImgUrl: String?) : this() {
        this.username = username
        this.password = password
        this.name = name
        this.profileImgUrl = profileImgUrl
    }

    constructor(username: String, name: String) : this() {
        this.username = username
        this.name = name
    }

    fun modifyApiKey(newApiKey: String?) {
        apiKey = newApiKey
    }

    val isAdmin: Boolean
        get() = username in listOf("system", "admin")

    val authorities: List<GrantedAuthority>
        get() = buildList {
            if (isAdmin) add(SimpleGrantedAuthority("ROLE_ADMIN"))
        }

    fun modify(nickname: String, newProfileImgUrl: String?) {
        name = nickname
        profileImgUrl = newProfileImgUrl
    }

    val profileImgUrlOrDefault: String
        get() = profileImgUrl ?: "https://placehold.co/600x600?text=U_U"
}
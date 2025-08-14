package com.back.domain.member.member.entity

import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.*

@Entity
class Member : BaseEntity {
    @Column(unique = true)
    var username: String = ""
        private set
    
    var password: String = ""
        private set
    
    var nickname: String = ""
        private set
    
    @Column(unique = true)
    var apiKey: String = ""
        private set
    
    var profileImgUrl: String = ""
        private set

    constructor() : super()

    constructor(id: Int, username: String, nickname: String) : super() {
        this.id = id
        this.username = username
        this.nickname = nickname
    }

    constructor(username: String, password: String, nickname: String, profileImgUrl: String) : super() {
        this.username = username
        this.password = password
        this.nickname = nickname
        this.profileImgUrl = profileImgUrl
        this.apiKey = UUID.randomUUID().toString()
    }

    val name: String
        get() = nickname

    fun modifyApiKey(apiKey: String) {
        this.apiKey = apiKey
    }

    val isAdmin: Boolean
        get() = username == "system" || username == "admin"

    val authorities: Collection<GrantedAuthority>
        get() = buildList {
            if (isAdmin) add("ROLE_ADMIN")
        }.map { SimpleGrantedAuthority(it) }

    fun modify(nickname: String, profileImgUrl: String) {
        this.nickname = nickname
        this.profileImgUrl = profileImgUrl
    }

    val profileImgUrlOrDefault: String
        get() = profileImgUrl.ifEmpty { "https://placehold.co/600x600?text=U_U" }
}
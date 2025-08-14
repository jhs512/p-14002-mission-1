package com.back.domain.member.member.entity

import com.back.global.jpa.entity.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.*

@Entity
class Member(
    @Column(unique = true)
    val username: String,

    var password: String?,

    name: String,

    profileImgUrl: String? = null

) : BaseEntity() {

    var name: String = name

    @Column(unique = true)
    var apiKey: String? = null

    var profileImgUrl: String? = profileImgUrl

    init {
        this.apiKey = UUID.randomUUID().toString()
    }

    fun modifyApiKey(apiKey: String?) {
        this.apiKey = apiKey
    }

    val isAdmin: Boolean
        get() = username == "system" || username == "admin"

    val authorities: Collection<GrantedAuthority>
        get() = authoritiesAsStringList.map { SimpleGrantedAuthority(it) }

    private val authoritiesAsStringList: List<String>
        get() {
            val authorities = mutableListOf<String>()
            if (isAdmin) {
                authorities.add("ROLE_ADMIN")
            }
            return authorities
        }

    fun modify(name: String, profileImgUrl: String?) {
        this.name = name
        this.profileImgUrl = profileImgUrl
    }

    val profileImgUrlOrDefault: String
        get() = profileImgUrl ?: "https://placehold.co/600x600?text=U_U"
}
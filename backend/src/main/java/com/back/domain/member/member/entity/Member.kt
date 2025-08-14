package com.back.domain.member.member.entity

import com.back.global.jpa.entity.BaseEntity
import io.jsonwebtoken.security.Keys.password
import jakarta.persistence.Column
import jakarta.persistence.Entity
import org.springframework.data.jpa.domain.AbstractPersistable_.id
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import java.util.*

@Entity
// 1. 주 생성자에서 필수 파라미터를 모두 정의
class Member(
    @Column(unique = true, nullable = false)
    var username: String,

    @Column(nullable = false)
    var password: String,

    @Column(nullable = false)
    var name: String,

    var profileImgUrl: String? = null, // 선택적 정보는 nullable + 기본값 null

    @Column(unique = true, nullable = false)
    var apiKey: String = UUID.randomUUID().toString()

) : BaseEntity() {

    init {
        // username, password 등의 유효성 검사를 여기에서 수행할 수 있음
        require(username.isNotBlank()) { "username은 비어 있을 수 없습니다." }
    }

    constructor(id: Int, username: String, name: String) : this(
        username = username,
        password = "", // ⬅️ 주 생성자가 요구하는 password 자리에 빈 값을 채워줌
        name = name
    ) {
        this.id = id // ⬅️ BaseEntity의 _id 필드에 id를 할당
    }




    val isAdmin: Boolean
        get() = username == "system" || username == "admin"

    val authorities: MutableCollection<GrantedAuthority>
        get() {
            val authorities = mutableListOf<GrantedAuthority>()
            if (isAdmin) {
                authorities.add(SimpleGrantedAuthority("ROLE_ADMIN"))
            }
            return authorities
        }

    fun modify(name: String, profileImgUrl: String?) {
        this.name = name
        this.profileImgUrl = profileImgUrl
    }

    fun modifyApiKey(apiKey: String) {
        this.apiKey = apiKey
    }

    val profileImgUrlOrDefault: String
        get() = profileImgUrl ?: "https://placehold.co/600x600?text=U_U"

    // 3. 테스트용 ID 주입은 별도의 public 메서드로 분리하는 것이 좋음
    fun forceId(id: Int) {
        this._id = id
    }
}
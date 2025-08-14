package com.back.global.jpa.entity

import jakarta.persistence.*
import lombok.AccessLevel
import lombok.Setter
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime
import java.util.*

@MappedSuperclass // 엔티티의 부모 클래스에는 이걸 달아야 한다.
@EntityListeners(AuditingEntityListener::class)
abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var _id: Int? = null
        protected set

    // 외부에는 Non-null 타입의 id 노출
    var id: Int
        get() = _id ?: 0
        set(value) {
            _id = value
        }

    @CreatedDate
    @Column(updatable = false) // 3. 생성일은 업데이트되지 않도록 설정
    lateinit var createDate: LocalDateTime // 4. lateinit var로 변경

    @LastModifiedDate
    lateinit var modifyDate: LocalDateTime // 4. lateinit var로 변경

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        // 5. 프록시 객체 문제 해결을 위해 instanceof 또는 클래스 이름 비교로 변경
        if (other == null || other !is BaseEntity) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return Objects.hashCode(id)
    }
}
package com.back.global.app

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "custom")
class CustomConfigProperties {

    var notProdMembers: MutableList<NotProdMember> = mutableListOf()

    data class NotProdMember(
        var username: String? = null,
        var apiKey: String? = null,
        var nickname: String? = null,
        var profileImgUrl: String? = null
    )
}

package com.back.domain.member.member.service

import com.back.domain.member.member.entity.Member
import com.back.domain.member.member.repository.MemberRepository
import com.back.global.exception.ServiceException
import com.back.global.rsData.RsData
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class MemberService(
    private val authTokenService: AuthTokenService,
    private val memberRepository: MemberRepository,
    private val passwordEncoder: PasswordEncoder
) {
    fun count(): Long {
        return memberRepository.count()
    }


    @JvmOverloads
    @Transactional
    fun join(
        username: String,
        password: String, // non-null로 변경하여 명확성 확보
        nickname: String,
        profileImgUrl: String? = null // profileImgUrl은 선택적이므로 nullable
    ): Member {

        memberRepository.findByUsername(username)?.let {
            throw ServiceException("409-1", "이미 존재하는 아이디입니다.")
        }

        val encodedPassword = passwordEncoder.encode(password)

        val member = Member(
            username = username,
            password = encodedPassword,
            name = nickname,
            profileImgUrl = profileImgUrl
        )

        return memberRepository.save(member)
    }

    fun findByUsername(username: String): Member? {
        return memberRepository.findByUsername(username)
    }

    fun findByApiKey(apiKey: String): Member? {
        return memberRepository.findByApiKey(apiKey)
    }

    fun genAccessToken(member: Member): String {
        return authTokenService.genAccessToken(member)
    }

    fun payload(accessToken: String): MutableMap<String, Any?>? {
        return authTokenService.payload(accessToken)
    }

    fun findById(id: Int): Member? {
        return memberRepository.findById(id).orElse(null)
    }

    fun findAll(): List<Member> {
        return memberRepository.findAll()
    }

    fun checkPassword(member: Member, password: String) {
        // member.password는 non-null로 가정
        if (!passwordEncoder.matches(password, member.password)) {
            throw ServiceException("401-1", "비밀번호가 일치하지 않습니다.")
        }
    }

    @Transactional
    fun modifyOrJoin(
        username: String,
        password: String,
        nickname: String?,
        profileImgUrl: String?
    ): RsData<Member> {
        val member = findByUsername(username)

        if (nickname == null || nickname.isBlank()) {
            throw ServiceException("400-1", "닉네임은 필수 입력 항목입니다.")
        }

        if (member == null) {
            val newMember = join(username, password, nickname, profileImgUrl)
            return RsData("201-1", "회원가입이 완료되었습니다.", newMember)
        }

        modify(member, nickname, profileImgUrl)
        return RsData("200-1", "회원 정보가 수정되었습니다.", member)
    }

    @Transactional
    fun modify(member: Member, nickname: String, profileImgUrl: String?) {
        member.modify(nickname, profileImgUrl)
    }
}
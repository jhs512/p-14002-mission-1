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
    fun count(): Long = memberRepository.count()

    @Transactional
    fun join(
        username: String,
        password: String,
        nickname: String,
        profileImgUrl: String? = null
    ): Member {
        // username 중복 체크 (nullable 반환인 경우)
        val exists = memberRepository.findByUsername(username) != null
        if (exists) throw ServiceException("409-1", "이미 존재하는 아이디입니다.")

        val encoded = passwordEncoder.encode(password)
        val member = Member(username, encoded, nickname, profileImgUrl)
        return memberRepository.save(member)
    }

    // --- Optional -> nullable 변환 (레포가 Optional 반환 시) ---
    fun findByUsername(username: String): Member? =
        memberRepository.findByUsername(username).orElse(null)

    fun findByApiKey(apiKey: String): Member? =
        memberRepository.findByApiKey(apiKey).orElse(null)

    fun findById(id: Int): Member? =
        memberRepository.findById(id).orElse(null)

    // --- List<Member?> -> List<Member> 변환 (요소 non-null 강제) ---
    fun findAll(): List<Member> =
        memberRepository.findAll()
            .filterNotNull()   // 요소 null 제거
            .toList()          // 불변 리스트로

    // --- String? -> String (non-null 강제) ---
    fun genAccessToken(member: Member): String =
        authTokenService.genAccessToken(member)
            ?: throw ServiceException("500-1", "액세스 토큰 생성 실패")

    // --- MutableMap<String?, Any?>? -> Map<String, Any> 변환 ---
    fun payload(accessToken: String): Map<String, Any> =
        authTokenService.payload(accessToken)
            ?.filterKeys { it != null }                 // null key 제거
            ?.mapKeys { (k, _) -> k as String }         // 키 non-null 보장
            ?.mapValues { (_, v) -> v as Any }          // 값 Any로 업캐스팅
            ?.toMap() ?: emptyMap()

    fun checkPassword(member: Member, rawPassword: String) {
        if (!passwordEncoder.matches(rawPassword, member.password)) {
            throw ServiceException("401-1", "비밀번호가 일치하지 않습니다.")
        }
    }

    @Transactional
    fun modifyOrJoin(
        username: String,
        password: String,
        nickname: String,
        profileImgUrl: String?
    ): RsData<Member> {
        val existing = findByUsername(username)
        return if (existing == null) {
            val created = join(username, password, nickname, profileImgUrl)
            RsData("201-1", "회원가입이 완료되었습니다.", created)
        } else {
            modify(existing, nickname, profileImgUrl)
            RsData("200-1", "회원 정보가 수정되었습니다.", existing)
        }
    }

    @Transactional
    fun modify(member: Member, nickname: String, profileImgUrl: String?) {
        member.modify(nickname, profileImgUrl)
    }
}

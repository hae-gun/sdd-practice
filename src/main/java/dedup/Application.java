package dedup;

/**
 * 지원 건.
 *
 * @param id        지원 건 고유 ID
 * @param programId 지원한 공고 ID
 * @param email     지원자 이메일
 * @param status    지원 건 상태
 */
public record Application(String id, String programId, String email, ApplicationStatus status) {
}

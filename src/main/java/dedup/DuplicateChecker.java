package dedup;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** 지원 건 중복 판정. 명세: specs/2026-12-17-dedup/plan.md */
public final class DuplicateChecker {

    private DuplicateChecker() {
    }

    /**
     * 두 지원 건이 중복이면 true.
     *
     * <p>같은 ID, 취소 상태, 다른 공고 중 하나에 해당하면 이메일을 보지 않고 false를 돌려준다(D12).
     * 그 외에는 이메일을 비교하며, 어느 한쪽 이메일이 비어 있으면 {@link MissingEmailException}을 던진다.
     */
    public static boolean isDuplicate(Application a, Application b) {
        if (Objects.equals(a.id(), b.id())) {
            return false; // AC6
        }
        if (a.status() == ApplicationStatus.CANCELLED || b.status() == ApplicationStatus.CANCELLED) {
            return false; // AC7
        }
        if (!Objects.equals(a.programId(), b.programId())) {
            return false; // AC4
        }
        String emailA = requireEmail(a);
        String emailB = requireEmail(b);
        return emailA.equals(emailB); // AC3, AC5
    }

    /**
     * existing 중 candidate와 중복인 건을 들어온 순서대로 돌려준다.
     *
     * <p>candidate의 이메일이 비어 있으면 {@link MissingEmailException}을 던진다(AC11).
     * existing에서 이메일이 빈 건은 건너뛴다(AC12).
     */
    public static List<Application> findDuplicates(Application candidate, List<Application> existing) {
        requireEmail(candidate); // AC11
        return existing.stream()
                .filter(other -> !normalizeEmail(other.email()).isEmpty()) // AC12
                .filter(other -> isDuplicate(candidate, other)) // AC10, AC13
                .toList(); // AC16: 입력 순서 유지
    }

    /** 앞뒤 공백을 지우고 전체를 소문자로 바꾼다. null은 빈 문자열이 된다. (AC1, AC2) */
    static String normalizeEmail(String email) {
        if (email == null) {
            return "";
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static String requireEmail(Application application) {
        String email = normalizeEmail(application.email());
        if (email.isEmpty()) {
            throw new MissingEmailException(application.id());
        }
        return email;
    }
}

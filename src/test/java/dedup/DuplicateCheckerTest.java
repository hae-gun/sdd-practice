package dedup;

import static dedup.ApplicationStatus.CANCELLED;
import static dedup.ApplicationStatus.DRAFT;
import static dedup.ApplicationStatus.SUBMITTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** 명세: specs/2026-12-17-dedup/plan.md 의 AC1~AC16 */
class DuplicateCheckerTest {

    private static Application app(String id, String programId, String email, ApplicationStatus status) {
        return new Application(id, programId, email, status);
    }

    private static Application app(String id, String programId, String email) {
        return app(id, programId, email, SUBMITTED);
    }

    @Nested
    @DisplayName("이메일 정규화")
    class Normalize {

        @Test
        @DisplayName("AC1: 앞뒤 공백을 지우고 전체를 소문자로 바꾼다")
        void ac1_trimsAndLowercasesWholeAddress() {
            assertEquals("kim@example.com", DuplicateChecker.normalizeEmail("  Kim@Example.COM "));
        }

        @Test
        @DisplayName("AC1: 표기만 다른 같은 이메일은 중복이다")
        void ac1_differentNotationIsSameEmail() {
            Application a = app("1", "P1", " Kim@Example.COM ");
            Application b = app("2", "P1", "kim@example.com");
            assertTrue(DuplicateChecker.isDuplicate(a, b));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   ", "\t\n"})
        @DisplayName("AC2: null, 빈 문자열, 공백만 있는 값은 비어 있다")
        void ac2_blankOrNullIsEmpty(String email) {
            assertEquals("", DuplicateChecker.normalizeEmail(email));
        }
    }

    @Nested
    @DisplayName("isDuplicate")
    class IsDuplicate {

        @Test
        @DisplayName("AC3: 다른 ID, 같은 공고, 같은 이메일, 취소 아님이면 true")
        void ac3_duplicate() {
            assertTrue(DuplicateChecker.isDuplicate(
                    app("1", "P1", "kim@example.com"),
                    app("2", "P1", "kim@example.com")));
        }

        @Test
        @DisplayName("AC3: DRAFT와 SUBMITTED는 같게 취급한다")
        void ac3_draftAndSubmittedAreTreatedTheSame() {
            assertTrue(DuplicateChecker.isDuplicate(
                    app("1", "P1", "kim@example.com", DRAFT),
                    app("2", "P1", "kim@example.com", SUBMITTED)));
            assertTrue(DuplicateChecker.isDuplicate(
                    app("1", "P1", "kim@example.com", DRAFT),
                    app("2", "P1", "kim@example.com", DRAFT)));
        }

        @Test
        @DisplayName("AC4: 공고가 다르면 이메일이 같아도 false")
        void ac4_differentProgram() {
            assertFalse(DuplicateChecker.isDuplicate(
                    app("1", "P1", "kim@example.com"),
                    app("2", "P2", "kim@example.com")));
        }

        @Test
        @DisplayName("AC5: 이메일이 다르면 false")
        void ac5_differentEmail() {
            assertFalse(DuplicateChecker.isDuplicate(
                    app("1", "P1", "kim@example.com"),
                    app("2", "P1", "lee@example.com")));
        }

        @Test
        @DisplayName("AC6: ID가 같으면 false")
        void ac6_sameId() {
            Application a = app("1", "P1", "kim@example.com");
            assertFalse(DuplicateChecker.isDuplicate(a, a));
        }

        @Test
        @DisplayName("AC7: 어느 한쪽이라도 CANCELLED면 false")
        void ac7_cancelled() {
            Application active = app("1", "P1", "kim@example.com", SUBMITTED);
            Application cancelled = app("2", "P1", "kim@example.com", CANCELLED);
            assertFalse(DuplicateChecker.isDuplicate(active, cancelled));
            assertFalse(DuplicateChecker.isDuplicate(cancelled, active));
            assertFalse(DuplicateChecker.isDuplicate(
                    cancelled, app("3", "P1", "kim@example.com", CANCELLED)));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   "})
        @DisplayName("AC8: 비교가 필요한데 이메일이 비어 있으면 MissingEmailException")
        void ac8_missingEmailThrows(String email) {
            Application empty = app("1", "P1", email);
            Application normal = app("2", "P1", "kim@example.com");
            assertThrows(MissingEmailException.class, () -> DuplicateChecker.isDuplicate(empty, normal));
            assertThrows(MissingEmailException.class, () -> DuplicateChecker.isDuplicate(normal, empty));
        }

        @Test
        @DisplayName("AC8: MissingEmailException은 IllegalArgumentException이다")
        void ac8_exceptionIsIllegalArgument() {
            assertThrows(IllegalArgumentException.class, () -> DuplicateChecker.isDuplicate(
                    app("1", "P1", ""), app("2", "P1", "kim@example.com")));
        }

        @Test
        @DisplayName("AC15: 같은 ID면 이메일이 비어 있어도 예외 없이 false")
        void ac15_sameIdWithEmptyEmail() {
            Application empty = app("1", "P1", "");
            assertFalse(DuplicateChecker.isDuplicate(empty, empty));
        }

        @Test
        @DisplayName("AC15: CANCELLED면 이메일이 비어 있어도 예외 없이 false")
        void ac15_cancelledWithEmptyEmail() {
            assertFalse(DuplicateChecker.isDuplicate(
                    app("1", "P1", "", CANCELLED), app("2", "P1", "kim@example.com")));
            assertFalse(DuplicateChecker.isDuplicate(
                    app("1", "P1", "kim@example.com"), app("2", "P1", null, CANCELLED)));
        }

        @Test
        @DisplayName("AC15: 공고가 다르면 이메일이 비어 있어도 예외 없이 false")
        void ac15_differentProgramWithEmptyEmail() {
            assertFalse(DuplicateChecker.isDuplicate(
                    app("1", "P1", ""), app("2", "P2", "kim@example.com")));
        }

        @Test
        @DisplayName("AC9: 인자 순서를 바꿔도 결과가 같다")
        void ac9_symmetric() {
            List<Application[]> pairs = List.of(
                    new Application[] {app("1", "P1", "kim@example.com"), app("2", "P1", "KIM@example.com")},
                    new Application[] {app("1", "P1", "kim@example.com"), app("2", "P1", "lee@example.com")},
                    new Application[] {app("1", "P1", "kim@example.com"), app("2", "P2", "kim@example.com")},
                    new Application[] {app("1", "P1", "kim@example.com", CANCELLED), app("2", "P1", "kim@example.com")});
            for (Application[] pair : pairs) {
                assertEquals(
                        DuplicateChecker.isDuplicate(pair[0], pair[1]),
                        DuplicateChecker.isDuplicate(pair[1], pair[0]));
            }
        }
    }

    @Nested
    @DisplayName("findDuplicates")
    class FindDuplicates {

        @Test
        @DisplayName("AC10: 중복인 기존 건만 모두 돌려준다")
        void ac10_returnsOnlyDuplicates() {
            Application candidate = app("new", "P1", "kim@example.com");
            Application dup1 = app("1", "P1", "kim@example.com");
            Application otherProgram = app("2", "P2", "kim@example.com");
            Application otherEmail = app("3", "P1", "lee@example.com");
            Application cancelled = app("4", "P1", "kim@example.com", CANCELLED);
            Application dup2 = app("5", "P1", "KIM@example.com", DRAFT);

            assertEquals(List.of(dup1, dup2), DuplicateChecker.findDuplicates(
                    candidate, List.of(dup1, otherProgram, otherEmail, cancelled, dup2)));
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = {"", "   "})
        @DisplayName("AC11: 새 건의 이메일이 비어 있으면 MissingEmailException")
        void ac11_candidateMissingEmailThrows(String email) {
            Application candidate = app("new", "P1", email);
            assertThrows(MissingEmailException.class, () -> DuplicateChecker.findDuplicates(
                    candidate, List.of(app("1", "P1", "kim@example.com"))));
        }

        @Test
        @DisplayName("AC11: existing이 비어 있어도 새 건의 이메일이 비면 예외")
        void ac11_throwsEvenWhenExistingIsEmpty() {
            assertThrows(MissingEmailException.class,
                    () -> DuplicateChecker.findDuplicates(app("new", "P1", ""), List.of()));
        }

        @Test
        @DisplayName("AC11: 새 건이 CANCELLED여도 이메일이 비면 예외")
        void ac11_throwsEvenWhenCandidateIsCancelled() {
            assertThrows(MissingEmailException.class, () -> DuplicateChecker.findDuplicates(
                    app("new", "P1", "", CANCELLED), List.of(app("1", "P1", "kim@example.com"))));
        }

        @Test
        @DisplayName("AC12: 기존 건 중 이메일이 빈 건은 예외 없이 건너뛴다")
        void ac12_skipsExistingWithEmptyEmail() {
            Application candidate = app("new", "P1", "kim@example.com");
            Application dup = app("2", "P1", "kim@example.com");
            List<Application> existing = List.of(
                    app("1", "P1", ""),
                    app("3", "P1", null),
                    app("4", "P1", "   "),
                    dup);
            assertEquals(List.of(dup), DuplicateChecker.findDuplicates(candidate, existing));
        }

        @Test
        @DisplayName("AC13: 같은 ID의 건(임시저장 후 제출)은 결과에 넣지 않는다")
        void ac13_excludesSameId() {
            Application draft = app("101", "P1", "kim@example.com", DRAFT);
            Application submitting = app("101", "P1", "kim@example.com", SUBMITTED);
            assertEquals(List.of(), DuplicateChecker.findDuplicates(submitting, List.of(draft)));
        }

        @Test
        @DisplayName("AC14: existing이 비어 있으면 빈 목록")
        void ac14_emptyExisting() {
            assertEquals(List.of(),
                    DuplicateChecker.findDuplicates(app("new", "P1", "kim@example.com"), List.of()));
        }

        @Test
        @DisplayName("AC16: 결과는 existing에 들어온 순서를 유지한다")
        void ac16_preservesInputOrder() {
            Application candidate = app("new", "P1", "kim@example.com");
            Application c = app("c", "P1", "kim@example.com");
            Application a = app("a", "P1", "kim@example.com");
            Application b = app("b", "P1", "kim@example.com");
            assertEquals(List.of(c, a, b), DuplicateChecker.findDuplicates(candidate, List.of(c, a, b)));
            assertEquals(List.of(b, c, a), DuplicateChecker.findDuplicates(candidate, List.of(b, c, a)));
        }
    }
}

# 지원 건 중복 판정: 계획

- 작성일: 2026-12-17
- 상태: 결정 완료, 구현 전
- 결정 기록: [decisions.md](decisions.md)

## 목표

같은 사람이 같은 공고에 두 번 이상 지원했는지 판정하는 함수 두 개를 만든다.

- `isDuplicate(a, b)`: 두 지원 건이 중복인지 `boolean`으로 돌려준다.
- `findDuplicates(candidate, existing)`: 새 지원 건과 중복인 기존 지원 건들을 `List`로 돌려준다. 안에서 `isDuplicate`를 사용한다. (D7)

지원 건은 다음 정보를 가진다.

| 필드 | 뜻 |
|---|---|
| `id` | 지원 건 고유 ID |
| `programId` | 지원한 공고 ID |
| `email` | 지원자 이메일 |
| `status` | 지원 건 상태. enum `ApplicationStatus`의 `DRAFT`(임시저장), `SUBMITTED`(제출 완료), `CANCELLED`(취소) 중 하나 (D10) |

이메일이 비어 있을 때 던지는 예외는 `IllegalArgumentException`을 상속한 `MissingEmailException`이다. (D11)

## 하지 않을 것

- 전화번호, 이름, 회원 ID 등 이메일 외의 정보로 같은 사람인지 판단하지 않는다. (D1)
- Gmail의 점(`.`)이나 `+태그`처럼 서비스별 이메일 규칙은 적용하지 않는다. (D2)
- 다른 공고에 지원한 건끼리는 비교하지 않는다. 기간에 따른 재지원 허용도 다루지 않는다. (D3)
- `findDuplicates` 결과를 지원 시각 등으로 정렬하지 않는다. (D13)
- 지원 건을 저장하거나 불러오는 일, 중복일 때 지원자에게 보여 줄 안내는 다루지 않는다. 이 함수는 판정만 한다.
- `vibe` 브랜치의 기존 Python 구현(`application_dedup.py`)은 이 명세와 언어도 기준도 다르다. 이 명세는 그 코드를 고치는 것이 아니라 새로 구현하는 것을 전제로 한다.

## 수용 기준

### 이메일 정규화

- AC1. 이메일은 앞뒤 공백을 제거하고 `@` 앞뒤 전체를 소문자로 바꾼 뒤 비교해야 한다(MUST). 예: ` Kim@Example.COM `과 `kim@example.com`은 같은 이메일이다. (D2, D14)
- AC2. 정규화한 이메일이 빈 문자열이거나 `null`이면 그 이메일은 "비어 있다"고 본다(MUST). 공백만 있는 값도 여기에 해당한다. (D4)

### `isDuplicate(a, b)`

- AC3. 두 건의 `id`가 다르고, `programId`가 같고, 정규화한 이메일이 같고, 어느 쪽도 `CANCELLED`가 아니면 `true`를 돌려줘야 한다(MUST). `DRAFT`와 `SUBMITTED`는 같게 취급한다. (D1, D3, D6, D10)
- AC4. `programId`가 다르면 이메일이 같아도 `false`를 돌려줘야 한다(MUST). (D3)
- AC5. 정규화한 이메일이 다르면 `false`를 돌려줘야 한다(MUST). (D1)
- AC6. 두 건의 `id`가 같으면 `false`를 돌려줘야 한다(MUST). (D5)
- AC7. 두 건 중 어느 한쪽이라도 `CANCELLED`면 `false`를 돌려줘야 한다(MUST). (D6)
- AC8. AC4, AC6, AC7 중 어느 것에도 해당하지 않는데 `a`나 `b`의 이메일이 비어 있으면 `MissingEmailException`을 던져야 한다(MUST). (D4, D11, D12)
- AC15. AC4, AC6, AC7 중 하나에 해당하면 이메일이 비어 있어도 예외 없이 `false`를 돌려줘야 한다(MUST). (D12)
- AC9. `isDuplicate(a, b)`와 `isDuplicate(b, a)`는 같은 값을 돌려주거나 둘 다 같은 예외를 던져야 한다(MUST).

### `findDuplicates(candidate, existing)`

- AC10. `existing` 중 `isDuplicate(candidate, x)`가 `true`인 건만 모두 돌려줘야 한다(MUST). (D7)
- AC11. `candidate`의 이메일이 비어 있으면 `MissingEmailException`을 던져야 한다(MUST). `existing`이 비어 있거나 `candidate`가 `CANCELLED`여도 마찬가지다. (D8, D11)
- AC12. `existing`에 이메일이 빈 건이 있으면 예외를 던지지 않고 그 건을 건너뛰어야 한다(MUST). (D8)
- AC13. `existing`에 `candidate`와 같은 `id`의 건이 있어도 그 건은 결과에 포함하지 않아야 한다(MUST). 임시저장 건을 제출하는 경우가 여기에 해당한다. (D5)
- AC14. `existing`이 비어 있으면 빈 목록을 돌려줘야 한다(MUST).
- AC16. 결과 목록은 `existing`에 들어온 순서를 유지해야 한다(MUST). (D13)

AC11과 AC15는 일부러 다르다. `candidate`가 `CANCELLED`이면서 이메일이 비어 있으면, `isDuplicate`는 `false`를 돌려주지만 `findDuplicates`는 예외를 던진다. (D12)

## 검증 방법

- 언어와 도구: Java 21, Gradle Wrapper(`./gradlew`), JUnit 5. (D9, D15)
- 수용 기준마다 테스트를 하나 이상 만든다. `@DisplayName`이나 테스트 메서드 이름에 해당 기준 번호(AC1 등)를 적어 어느 기준을 검증하는지 알 수 있게 한다.
- 예외를 던져야 하는 기준(AC8, AC11)은 `assertThrows(MissingEmailException.class, ...)`로 검증한다.
- 순서 기준(AC16)은 목록을 순서까지 비교한다.
- 실행: `./gradlew test`
- 완료 조건: 모든 테스트가 통과하고, AC1~AC16이 모두 테스트로 다뤄진다.

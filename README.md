# sdd-practice
# Main Branch develop

지원 건이 중복인지 판정하는 함수를 명세 기반 개발(SDD, Spec-Driven Development)로 만든 연습 프로젝트입니다.

## 진행 과정

코드를 쓰기 전에 명세를 먼저 만들고, 명세에 적힌 수용 기준대로 구현과 테스트를 작성했습니다.

1. **결정할 것 질문하기**: Claude가 결정해야 할 문제와 선택지를 한 번에 하나씩 제시하고, 사용자가 골랐습니다. 코드는 쓰지 않았습니다.
2. **명세 정리**: 답한 내용을 `specs/2026-12-17-dedup/` 아래 두 파일로 정리했습니다.
   - [`plan.md`](specs/2026-12-17-dedup/plan.md): 목표, 하지 않을 것, 수용 기준(MUST 문장 AC1~AC16), 검증 방법
   - [`decisions.md`](specs/2026-12-17-dedup/decisions.md): 결정 D1~D15마다 문제, 선택지, 선택, 근거, 누가 제안하고 누가 선택했는지
3. **명세 변경**: 처음에는 Python으로 정했지만, 사용자가 Python에 익숙하지 않아 Java + Gradle + JUnit 5로 바꿨습니다. 바뀐 내용은 `decisions.md`의 D9에 기록했습니다.
4. **남은 가정 결정**: 질문에서 다루지 않아 Claude가 임시로 정한 가정 6개(상태 값, 예외 종류, 규칙 우선순위 등)를 다시 하나씩 질문해 결정(D10~D15)으로 바꿨습니다.
5. **명세 커밋**: 구현 전에 명세만 먼저 커밋했습니다.
6. **구현과 테스트**: 수용 기준마다 테스트를 하나 이상 만들고, 테스트 이름에 기준 번호를 붙였습니다.

모든 결정의 근거와 출처는 [`decisions.md`](specs/2026-12-17-dedup/decisions.md)에 있습니다.

## 중복 판정 규칙 요약

다음을 모두 만족하면 두 지원 건은 중복입니다.

- 지원 건 ID가 다르다. (같은 건끼리는 중복이 아니다. 예: 임시저장 건을 제출할 때)
- 같은 공고에 지원했다.
- 어느 쪽도 취소(`CANCELLED`) 상태가 아니다.
- 이메일이 같다. 앞뒤 공백을 지우고 전체를 소문자로 바꿔 비교한다.

이메일이 비어 있으면 `MissingEmailException`을 던집니다. 단, `findDuplicates`에서 기존 목록의 이메일이 빈 건은 건너뜁니다. 자세한 기준은 [`plan.md`](specs/2026-12-17-dedup/plan.md)를 봅니다.

## 구조

```
specs/2026-12-17-dedup/         명세 (plan.md, decisions.md)
src/main/java/dedup/
  DuplicateChecker.java         isDuplicate, findDuplicates
  Application.java              지원 건 (id, programId, email, status)
  ApplicationStatus.java        DRAFT, SUBMITTED, CANCELLED
  MissingEmailException.java    이메일이 비어 있을 때 던지는 예외
src/test/java/dedup/
  DuplicateCheckerTest.java     AC1~AC16 테스트
```

## 사용법

```java
Application a = new Application("1", "P1", "kim@example.com", ApplicationStatus.SUBMITTED);
Application b = new Application("2", "P1", " KIM@example.com ", ApplicationStatus.DRAFT);

DuplicateChecker.isDuplicate(a, b);              // true
DuplicateChecker.findDuplicates(a, List.of(b));  // [b]
```

## 테스트 실행

Java 21이 필요합니다. Gradle은 Wrapper가 내려받으므로 따로 설치하지 않아도 됩니다.

```sh
./gradlew test
```

"""지원 건 중복 판정.

판정 규칙:
  두 지원 건이 서로 다른 건(id가 다름)이고, 같은 공고(program_id)에 지원했으며,
  지원자 연락처(이메일 또는 전화번호) 중 하나라도 정규화 후 같으면 중복이다.

정규화:
  - 이메일: 앞뒤 공백 제거, 소문자 변환. 빈 값은 비교하지 않는다.
  - 전화번호: 숫자만 남기고, 국가번호 +82는 0으로 바꾼다. 빈 값은 비교하지 않는다.
"""

from __future__ import annotations

import re
from dataclasses import dataclass
from typing import Iterable


@dataclass(frozen=True)
class Application:
    id: str
    program_id: str
    email: str = ""
    phone: str = ""


def normalize_email(email: str | None) -> str:
    return (email or "").strip().lower()


def normalize_phone(phone: str | None) -> str:
    digits = re.sub(r"\D", "", phone or "")
    if digits.startswith("82"):
        digits = "0" + digits[2:]
    return digits


def is_duplicate(a: Application, b: Application) -> bool:
    """두 지원 건이 중복이면 True."""
    if a.id == b.id:
        return False
    if a.program_id != b.program_id:
        return False

    email_a, email_b = normalize_email(a.email), normalize_email(b.email)
    if email_a and email_a == email_b:
        return True

    phone_a, phone_b = normalize_phone(a.phone), normalize_phone(b.phone)
    if phone_a and phone_a == phone_b:
        return True

    return False


def find_duplicates(
    new: Application, existing: Iterable[Application]
) -> list[Application]:
    """기존 지원 건 중 new와 중복인 건을 모두 돌려준다."""
    return [app for app in existing if is_duplicate(new, app)]

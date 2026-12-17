import unittest

from application_dedup import (
    Application,
    find_duplicates,
    is_duplicate,
    normalize_email,
    normalize_phone,
)


class NormalizeTest(unittest.TestCase):
    def test_email_trims_and_lowercases(self):
        self.assertEqual(normalize_email("  Kim@Example.COM "), "kim@example.com")

    def test_email_none_is_empty(self):
        self.assertEqual(normalize_email(None), "")

    def test_phone_keeps_digits_only(self):
        self.assertEqual(normalize_phone("010-1234-5678"), "01012345678")
        self.assertEqual(normalize_phone("(010) 1234 5678"), "01012345678")

    def test_phone_converts_country_code(self):
        self.assertEqual(normalize_phone("+82 10-1234-5678"), "01012345678")

    def test_phone_none_is_empty(self):
        self.assertEqual(normalize_phone(None), "")


class IsDuplicateTest(unittest.TestCase):
    def test_same_email_same_program_is_duplicate(self):
        a = Application("1", "P1", email="kim@example.com")
        b = Application("2", "P1", email="KIM@example.com ")
        self.assertTrue(is_duplicate(a, b))

    def test_same_phone_same_program_is_duplicate(self):
        a = Application("1", "P1", phone="010-1234-5678")
        b = Application("2", "P1", phone="+82 10 1234 5678")
        self.assertTrue(is_duplicate(a, b))

    def test_email_differs_but_phone_matches_is_duplicate(self):
        a = Application("1", "P1", email="a@example.com", phone="01012345678")
        b = Application("2", "P1", email="b@example.com", phone="010-1234-5678")
        self.assertTrue(is_duplicate(a, b))

    def test_different_program_is_not_duplicate(self):
        a = Application("1", "P1", email="kim@example.com")
        b = Application("2", "P2", email="kim@example.com")
        self.assertFalse(is_duplicate(a, b))

    def test_different_contacts_is_not_duplicate(self):
        a = Application("1", "P1", email="a@example.com", phone="010-1111-1111")
        b = Application("2", "P1", email="b@example.com", phone="010-2222-2222")
        self.assertFalse(is_duplicate(a, b))

    def test_empty_contacts_do_not_match(self):
        a = Application("1", "P1")
        b = Application("2", "P1")
        self.assertFalse(is_duplicate(a, b))

    def test_same_id_is_not_duplicate_of_itself(self):
        a = Application("1", "P1", email="kim@example.com")
        self.assertFalse(is_duplicate(a, a))

    def test_is_symmetric(self):
        a = Application("1", "P1", phone="+82-10-1234-5678")
        b = Application("2", "P1", phone="01012345678")
        self.assertEqual(is_duplicate(a, b), is_duplicate(b, a))


class FindDuplicatesTest(unittest.TestCase):
    def test_returns_only_matching_applications(self):
        new = Application("new", "P1", email="kim@example.com")
        existing = [
            Application("1", "P1", email="kim@example.com"),
            Application("2", "P2", email="kim@example.com"),
            Application("3", "P1", email="lee@example.com"),
        ]
        self.assertEqual([a.id for a in find_duplicates(new, existing)], ["1"])

    def test_empty_existing_returns_empty(self):
        new = Application("new", "P1", email="kim@example.com")
        self.assertEqual(find_duplicates(new, []), [])


if __name__ == "__main__":
    unittest.main()

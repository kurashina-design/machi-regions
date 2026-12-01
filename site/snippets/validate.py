import re

from machi_regions import get_municipality


def check(code):
    if not re.fullmatch(r"[0-9]{5}", code):
        return "format: five ASCII digits expected"
    found = get_municipality(code)
    return f"ok: {found['item']['name']}" if found else "unknown: not a current municipality"


# Codes as they might come from a spreadsheet or an old database.
for code in ["03201", "3201", "２２１００", "13100", "12345"]:
    print(code, check(code))

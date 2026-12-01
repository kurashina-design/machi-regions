from collections import Counter

from machi_regions import list_municipalities, list_prefectures


# Count each type. Designated cities are left out, so each place is counted once through its wards.
def count_types(prefecture_code):
    items = list_municipalities(prefecture_code, exclude_designated_cities=True)["items"]
    return Counter(m["municipality_type"] for m in items)


nagano = count_types("20")
print(" ".join(f"{type_}={n}" for type_, n in nagano.items()))


def villages(p):
    return count_types(p["code"])["village"]


top = sorted(list_prefectures()["items"], key=villages, reverse=True)[:3]
print(", ".join(f"{p['name']} {villages(p)}" for p in top))

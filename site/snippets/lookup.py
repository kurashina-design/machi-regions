from machi_regions import get_municipality, get_prefecture

found = get_municipality("01101")  # None when the code is unknown
if found:
    m = found["item"]
    # The first two digits are the prefecture code.
    prefecture = get_prefecture(m["code"][:2])["item"]
    print(m["code"], prefecture["name"], m["name"], m["name_kana"], m["name_romaji"])
    print(m["municipality_type"], m["city"], m["ward"], m["latitude"], m["longitude"])
print("found" if get_municipality("1101") else "not found")

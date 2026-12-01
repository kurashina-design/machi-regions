from machi_regions import prefectures_by_code, search_municipalities

prefectures = prefectures_by_code()["by_code"]

# Convert only a unique exact match. Everything else goes to a person.
for text in ["岩手県紫波町", "Sapporo-shi Chuo-ku", "府中市", "北海道"]:
    result = search_municipalities(text, limit=5)
    if result["top_match_type"] == "exact" and result["top_match_count"] == 1:
        print(text, "->", result["items"][0]["code"])
    elif result["total_matches"] == 0:
        print(text, "-> not found")
    else:
        top = result["items"][: result["top_match_count"]]
        candidates = [prefectures[m["prefecture_code"]]["name"] + m["name"] for m in top]
        print(text, "-> check:", " / ".join(candidates))

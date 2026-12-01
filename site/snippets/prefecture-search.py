from machi_regions import search_prefectures

# The 都, 道, 府 and 県 suffixes can be left out.
for query in ["とうきょう", "大阪", "Hokkaido", "ｷｮｳﾄ"]:
    p = search_prefectures(query)["items"][0]
    print(query, "->", p["code"], p["name"], p["name_romaji"])

from machi_regions import search_municipalities

queries = ["しわちょう", "ｼﾜﾁｮｳ", "shiwa cho", "Shiwa-chō", "ふくおかけん かすやまち", "粕屋郡粕屋町", "塩釜市"]
for query in queries:
    result = search_municipalities(query)
    m = result["items"][0]
    print(f"{query} -> {m['code']} {m['name']} ({result['top_match_type']})")

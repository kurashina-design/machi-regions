from machi_regions import search_municipalities

all_wards = search_municipalities("中央区", limit=3)
print(all_wards["total_matches"], " ".join(m["code"] for m in all_wards["items"]))

# Only Osaka (27).
osaka = search_municipalities("中央区", prefecture_code="27")
print(osaka["total_matches"], osaka["items"][0]["code"], osaka["items"][0]["name"])

# Count the wards of Sapporo without the city itself. A limit of 0 returns only the counts.
counts = search_municipalities("札幌市", exclude_designated_cities=True, limit=0)
print(counts["total_matches"], len(counts["items"]))

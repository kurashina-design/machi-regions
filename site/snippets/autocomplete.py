from machi_regions import search_municipalities

# Suggestions for a search box, best match first.
result = search_municipalities("ちゅうお", limit=3)
for m in result["items"]:
    print(m["code"], m["name"], m["name_romaji"])
print(f"and {result['total_matches'] - len(result['items'])} more")

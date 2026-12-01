from machi_regions import search_municipalities


# Use the first item only when it is the one exact match.
def unique_code(result):
    unique = result["items"] and result["top_match_type"] == "exact" and result["top_match_count"] == 1
    return result["items"][0]["code"] if unique else None


result = search_municipalities("伊達市")
print(unique_code(result) or "ask the user")
for m in result["items"][: result["top_match_count"]]:
    print(m["code"], m["prefecture_code"], m["name"])

# Narrow the search to Fukushima (07).
print(unique_code(search_municipalities("伊達市", prefecture_code="07")))

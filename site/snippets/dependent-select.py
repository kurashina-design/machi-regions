from machi_regions import list_municipalities, list_prefectures

# Options for two selects: store the code, show the name.
prefectures = [{"value": p["code"], "label": p["name"]} for p in list_prefectures()["items"]]
municipalities = [{"value": m["code"], "label": m["name"]} for m in list_municipalities("03")["items"]]

print(len(prefectures), prefectures[2]["value"], prefectures[2]["label"])
print(len(municipalities), municipalities[0]["value"], municipalities[0]["label"])

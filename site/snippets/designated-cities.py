from machi_regions import list_municipalities

all_items = list_municipalities("01")["items"]
# Leave out designated cities such as 札幌市 and keep their wards.
wards = list_municipalities("01", exclude_designated_cities=True)["items"]

print(len(all_items), len(wards))
for m in [all_items[0], wards[0]]:
    print(m["code"], m["name"], m["municipality_type"])

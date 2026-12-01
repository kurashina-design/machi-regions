from machi_regions import list_municipalities, list_prefectures

points = [
    m
    for p in list_prefectures()["items"]
    for m in list_municipalities(p["code"], exclude_designated_cities=True)["items"]
    if m["latitude"] is not None and m["longitude"] is not None
]

# A simple equirectangular projection is enough for an overview.
circles = [
    f'<circle cx="{(m["longitude"] - 122) * 20:.1f}" cy="{(46 - m["latitude"]) * 24:.1f}" r="1.5">'
    f'<title>{m["name"]}</title></circle>'
    for m in points
]
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 520 560">{"".join(circles)}</svg>'

print(len(points))
print(circles[0])

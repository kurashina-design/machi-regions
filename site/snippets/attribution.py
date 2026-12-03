from machi_regions import list_municipalities

# Every response carries the source and the date the data is valid for.
result = list_municipalities("03")
source = result["source"]
print(f"出典: {source['publisher']}「{source['dataset']}」（{source['last_modified']}更新）を {source['processed_by']} が machi-regions で加工")
print(f"as of {result['as_of']}, {source['license']}, {source['url']}")

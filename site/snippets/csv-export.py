import csv
import sys

from machi_regions import list_municipalities

# Toyama (16).
result = list_municipalities("16")
columns = ["code", "name", "name_kana", "municipality_type", "latitude", "longitude"]
writer = csv.writer(sys.stdout, lineterminator="\n")
writer.writerow(["code", "name", "nameKana", "municipalityType", "latitude", "longitude"])
for m in result["items"]:
    writer.writerow([m[column] for column in columns])
# Keep the credit the data license asks for together with the data.
source = result["source"]
print(f"# {source['publisher']} {source['dataset']}, processed by {source['processed_by']}, as of {result['as_of']}")

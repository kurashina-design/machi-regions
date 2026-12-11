# machi-regions

[English](https://github.com/kurashina-design/machi-regions/blob/main/python/README.md)

日本の都道府県（47件）と市区町村・行政区（1,918件）の名前・コード・読み・代表点を、オフラインで使うためのライブラリです。フォームの選択肢、送信された地域コードの検証、地域別の集計に使えます。Node.js版・Java版も同じデータと同じAPIで提供しています。

- データ基準日: 2026-12-11（デジタル庁 アドレス・ベース・レジストリの 2024-03-12 更新版から抽出し、総務省のコード一覧と照合）
- コードは先頭のゼロを含む文字列です。都道府県は2桁（`"03"`）、市区町村・行政区は5桁（`"03201"`）です。
- データはパッケージに同梱しているので、実行時にネットワーク接続は不要です。

## インストール

```sh
pip install machi-regions
```

Python 3.11以降で動きます。wheelには `py.typed` が含まれ、型チェッカーは公開関数の戻り値とキーごとの型を参照できます。

## 使い方

```python
from machi_regions import (
    get_municipality,
    get_prefecture,
    get_prefecture_with_municipalities,
    list_municipalities,
    list_prefectures,
    prefectures_by_code,
)

prefectures = list_prefectures()["items"]          # コード順の47都道府県
iwate = prefectures_by_code()["by_code"]["03"]
hokkaido_options = list_municipalities("01", exclude_designated_cities=True)["items"]
hokkaido = get_prefecture_with_municipalities("01")
print(hokkaido["name"])                             # 北海道
assert get_prefecture("03")["item"] == iwate
print(get_municipality("03201")["item"]["name_romaji"])  # Morioka-shi
```

キーはスネークケースです（`name_kana`、`municipality_type`、`as_of` など）。レスポンスの外側は辞書、一覧の `items` はコード順のタプル、辞書 `by_code` と各項目は読み取り専用のマッピングです。辞書の列挙順は保証しません。不正・未登録のコードに対し、市区町村一覧は空のタプル、逆引きは `None` を返します。

`exclude_designated_cities=True` を指定すると、札幌市などの政令指定都市本体を省き、その行政区を残します。`list_municipalities` と `get_prefecture_with_municipalities` で使えます。

市区町村の一覧と逆引きには `municipality_type` が付きます。値は `MunicipalityType` 型で、`"city"`、`"town"`、`"village"`、`"designated_city"`、`"designated_city_ward"`、`"special_ward"` のいずれかです。

```python
from machi_regions import MunicipalityType, get_municipality

result = get_municipality("01667")
if result is not None:
    kind: MunicipalityType = result["item"]["municipality_type"]
    print(kind)  # village
```

郡名は `county`、町・村の名前は `town` に入り、カナとローマ字は `county_kana`、`county_romaji`、`town_kana`、`town_romaji` です。該当しない場合は `None` です。`latitude` と `longitude` はABR代表点の緯度・経度（JGD2011、単位は度）で、代表点がない場合は両方とも `None` です。

### 名前からの検索

```python
from machi_regions import search_municipalities

found = search_municipalities("福岡県粕屋郡粕屋町", limit=20)
# 先頭の1件を答えにするのは、完全一致が1件だけのとき
if found["items"] and found["top_match_type"] == "exact" and found["top_match_count"] == 1:
    print(found["items"][0]["code"])  # 40349（糟屋郡粕屋町）
```

`search_prefectures(query)` と `search_municipalities(query, *, prefecture_code=None, exclude_designated_cities=False, limit=None)` は、名前・カナ・ローマ字で検索します。郡を省いた名前、都道府県名を付けた名前、ひらがなでも引けます。「粕屋郡」（正しくは糟屋郡）のような表記揺れは、登録した別名で扱います。結果には、該当件数の `total_matches`、先頭の一致の種類の `top_match_type`、先頭と同じ順位の件数の `top_match_count` が付きます。`limit` に `int` 以外を渡すと `TypeError` です。照合の規則は[名前検索の照合規則](https://github.com/kurashina-design/machi-regions/blob/main/docs/name-search.ja.md)を参照してください。

### JSONへの変換

結果をJSONにするには `to_json_compatible` を使います。キーはNode.js版・Java版と同じcamelCaseになります。

```python
import json
from machi_regions import get_prefecture, to_json_compatible

print(json.dumps(to_json_compatible(get_prefecture("03")), ensure_ascii=False))
# {"item": {"code": "03", "name": "岩手県", "nameKana": "イワテケン", ...}, "source": {..., "lastModified": "2024-03-12"}, "asOf": "2026-12-11"}
```

スネークケースのキーのままJSONにする場合は `json.dumps(result, default=dict)` を使います。

引数・戻り値・各フィールドの意味は [APIリファレンス](https://github.com/kurashina-design/machi-regions/blob/main/docs/api-reference.ja.md) を参照してください。

## データの出典

デジタル庁「[アドレス・ベース・レジストリ](https://dataset.address-br.digital.go.jp/)」の都道府県マスター、市区町村マスター、各位置参照拡張を Kurashina Design が加工して作成しました。利用条件は[公共データ利用規約（第1.0版）（PDL1.0）](https://www.digital.go.jp/policies/base_registry_address_tos)です。出典と加工内容の詳細はパッケージに同梱した `machi_regions/NOTICE` にあります。

## ライセンス

コードは [Apache License 2.0](https://github.com/kurashina-design/machi-regions/blob/main/LICENSE)、同梱の地域データは公共データ利用規約（第1.0版）（PDL1.0）に従います。パッケージのメタデータでは `Apache-2.0 AND LicenseRef-PDL-1.0` と表します。適用範囲と、データを使うときの出典の書き方は [LICENSING.md](https://github.com/kurashina-design/machi-regions/blob/main/LICENSING.md) を参照してください。machi-regions、Kurashina Design、jomon-imago の名前とロゴはライセンスの許諾に含まれません。

Copyright 2026 Tomohiro Kaneda (Kurashina Design)

## ソースからのインストールと開発

リポジトリのルートで実行します。ビルド時に共通のデータと `NOTICE` がパッケージに取り込まれます。

```sh
python3 -m pip install ./python
python3 -m unittest discover -s python/tests
```

型情報の配布を確認するには、wheelとmypyを検証用の環境にインストールしてから、リポジトリのルートで `python -m mypy --strict python/tests/public_types.py` を実行します。[コンソールサンプルの起動手順](https://github.com/kurashina-design/machi-regions/blob/main/python/examples/README.md)もあります。

## リンク

- [Webサイト](https://machi-regions.kurashina.jp/ja)
- [ソースコードとほかの言語版](https://github.com/kurashina-design/machi-regions)
- [不具合の報告](https://github.com/kurashina-design/machi-regions/issues)

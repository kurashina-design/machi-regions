# Python版のサンプル

Python 3.11以降を使います。リポジトリのルートで実行してください。

```sh
python3 -m venv .venv
source .venv/bin/activate
python -m pip install ./python
python python/examples/console.py
```

[コンソールサンプル](console.py)は、北海道の情報と配下の市区町村・行政区を表示します。別の都道府県を見るには `"01"` をその都道府県の2桁コードに変えてください。

札幌市本体を省き、その行政区を一覧に残すには、呼び出しを次のように変更します。

```python
prefecture = get_prefecture_with_municipalities("01", exclude_designated_cities=True)
```

APIの自動テストは、同じ仮想環境で実行できます。

```sh
python -m unittest discover -s python/tests
```

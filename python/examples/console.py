"""Display a prefecture and its municipalities."""

from pprint import pprint

from machi_regions import get_prefecture_with_municipalities, list_municipalities, get_municipality


def main() -> None:
    prefecture = get_prefecture_with_municipalities("01")
    if prefecture is None:
        raise SystemExit("都道府県コードが見つかりません。")

    pprint(
        {
            **prefecture,
            "municipalities": [dict(item) for item in prefecture["municipalities"]],
            "source": dict(prefecture["source"]),
        },
        sort_dicts=False,
    )

    for i in list_municipalities('40').get('items'):
        print(i)

    print()

    print(get_municipality('40544').get('item'))

if __name__ == "__main__":
    main()

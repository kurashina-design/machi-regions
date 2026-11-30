# ライセンスの適用範囲

machi-regions は、コードとデータで適用される条件が異なります。

| 対象 | 条件 | 本文・記録 |
| --- | --- | --- |
| コード（Node.js・Python・Javaの各実装、スクリプト、テスト、サンプル、文書） | Apache License 2.0 | `LICENSE` |
| 名前検索の別名表（`data/search-aliases.json` と、各パッケージに同梱した `search-aliases.json`） | Apache License 2.0 | `LICENSE`。表記揺れの対応はこのプロジェクトが作成したもの |
| 地域データ（`data/regions.json` と、各パッケージに同梱した `regions.json`） | 公共データ利用規約（第1.0版）（PDL1.0） | `NOTICE` の「同梱データの出典」、[利用規約](https://www.digital.go.jp/policies/base_registry_address_tos) |

パッケージのメタデータでは、両方を含むことを SPDX の式 `Apache-2.0 AND LicenseRef-PDL-1.0` で表します。`LicenseRef-PDL-1.0` は、この文書と `NOTICE` に記載した PDL1.0 を指します。

## 地域データを使うとき

地域データは、デジタル庁「アドレス・ベース・レジストリ」を Kurashina Design が加工したものです。PDL1.0 に従い、データを再配布したり、データを使った成果物を公開したりするときは、出典を記載してください。記載例:

> 出典: デジタル庁「アドレス・ベース・レジストリ」（Kurashina Design が machi-regions で加工）

データをさらに加工した場合は、加工したことも記載してください。加工したデータを、デジタル庁が作成したかのように公表・利用することはできません。正確な条件は[利用規約](https://www.digital.go.jp/policies/base_registry_address_tos)を確認してください。

## 名前とブランド

machi-regions、Kurashina Design、jomon-imago の名前とロゴは、Apache License 2.0 の許諾に含まれません（第6条）。改変版や派生物を配布するときは、公式版や Kurashina Design の提供・提携と誤認させる名前やロゴを使わないでください。出典として「machi-regions を使用」と記載することは問題ありません。

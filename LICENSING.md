# Licensing / ライセンスの適用範囲

English first, then Japanese. / 英語の後に日本語があります。

## English

### What applies to what

The code and the data of machi-regions are under different terms.

| Part | Terms | Text and records |
| --- | --- | --- |
| Code (the Node.js, Python and Java implementations, scripts, tests, examples and documents) | Apache License 2.0 | `LICENSE` |
| The name search alias table (`data/search-aliases.json` and the `search-aliases.json` bundled in each package) | Apache License 2.0 | `LICENSE`. The variant spellings were compiled by this project |
| Region data (`data/regions.json` and the `regions.json` bundled in each package) | Public Data License 1.0 (PDL1.0) | "Source of the bundled data" in `NOTICE`, and the [terms of use](https://www.digital.go.jp/policies/base_registry_address_tos) |

Package metadata states that both are included with the SPDX expression `Apache-2.0 AND LicenseRef-PDL-1.0`. `LicenseRef-PDL-1.0` refers to the PDL1.0 described in this document and in `NOTICE`.

### Using the region data

The region data is processed by Kurashina Design from the Digital Agency's Address Base Registry, and the Digital Agency's [Public Data License 1.0](https://www.digital.go.jp/policies/base_registry_address_tos) (PDL1.0) applies to it. Those terms ask anyone who uses the data to credit the source and, when the data is edited or processed, to say so and by whom. They also say processed data must not be presented as if it were the government's original, unprocessed data.

This line can be used as is to credit the source:

> Source: Address Base Registry, Digital Agency (processed by Kurashina Design in machi-regions)

See the [terms of use](https://www.digital.go.jp/policies/base_registry_address_tos) for the exact conditions.

### Names and brands

The names and logos of machi-regions, Kurashina Design and jomon-imago are not licensed under the Apache License 2.0 (section 6). When you distribute a modified version or a derived work, do not use names or logos that suggest it is the official version or provided by or affiliated with Kurashina Design. Stating "uses machi-regions" as a credit is fine.

## 日本語

### ライセンスの適用範囲

machi-regions は、コードとデータで適用される条件が異なります。

| 対象 | 条件 | 本文・記録 |
| --- | --- | --- |
| コード（Node.js・Python・Javaの各実装、スクリプト、テスト、サンプル、文書） | Apache License 2.0 | `LICENSE` |
| 名前検索の別名表（`data/search-aliases.json` と、各パッケージに同梱した `search-aliases.json`） | Apache License 2.0 | `LICENSE`。表記揺れの対応はこのプロジェクトが作成したもの |
| 地域データ（`data/regions.json` と、各パッケージに同梱した `regions.json`） | 公共データ利用規約（第1.0版）（PDL1.0） | `NOTICE` の「同梱データの出典」、[利用規約](https://www.digital.go.jp/policies/base_registry_address_tos) |

パッケージのメタデータでは、両方を含むことを SPDX の式 `Apache-2.0 AND LicenseRef-PDL-1.0` で表します。`LicenseRef-PDL-1.0` は、この文書と `NOTICE` に記載した PDL1.0 を指します。

### 地域データを使うとき

地域データは、デジタル庁「アドレス・ベース・レジストリ」を Kurashina Design が加工したもので、デジタル庁の[公共データ利用規約（第1.0版）](https://www.digital.go.jp/policies/base_registry_address_tos)（PDL1.0）が適用されます。この規約は、データを利用する際に出典を記載すること、編集・加工した場合はその旨と主体を記載することを定めています。また、加工した情報を、国が作成した未加工のもののように公表・利用することを禁じています。

出典の記載には、次の文をそのまま使えます。

> 出典: デジタル庁「アドレス・ベース・レジストリ」（Kurashina Design が machi-regions で加工）

条件の詳細は、デジタル庁の[利用規約](https://www.digital.go.jp/policies/base_registry_address_tos)で確かめてください。

### 名前とブランド

machi-regions、Kurashina Design、jomon-imago の名前とロゴは、Apache License 2.0 の許諾に含まれません（第6条）。改変版や派生物を配布するときは、公式版や Kurashina Design の提供・提携と誤認させる名前やロゴを使わないでください。出典として「machi-regions を使用」と記載することは問題ありません。

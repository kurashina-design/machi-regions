/** フォームの表示名と送信値。 */
export interface RegionOption {
  /** 表示名。例: "岩手県"、"福岡市中央区"、"紫波郡紫波町" */
  readonly name: string;
  /** 先頭のゼロを含む文字列。都道府県は2桁（"03"）、市区町村・行政区は5桁（"03201"）。 */
  readonly code: string;
  /** ABR代表点の緯度・経度（JGD2011）。座標がない場合は null。 */
  readonly latitude: number | null;
  readonly longitude: number | null;
}

export interface Prefecture extends RegionOption {
  /** ABRの都道府県名のカタカナ読み。 */
  readonly nameKana: string;
  /** ABRの都道府県名のローマ字表記。例: "Iwate" */
  readonly nameRomaji: string;
}

/** 市区町村・行政区の区分。JSON上の値は3言語共通。 */
export type MunicipalityType =
  | "city"
  | "town"
  | "village"
  | "designated_city"
  | "designated_city_ward"
  | "special_ward";

export interface MunicipalityOption extends RegionOption {
  readonly municipalityType: MunicipalityType;
  /** 郡・市区町村・行政区のカタカナ読みをつないだもの。 */
  readonly nameKana: string;
  /** 郡・市区町村・行政区のローマ字表記を半角スペースでつないだもの。 */
  readonly nameRomaji: string;
  /** 郡名。該当しない場合は null。 */
  readonly county: string | null;
  readonly countyKana: string | null;
  readonly countyRomaji: string | null;
  /** 町・村の名前。市・区の場合は null。 */
  readonly town: string | null;
  readonly townKana: string | null;
  readonly townRomaji: string | null;
}

/** 市区町村・行政区。name は郡名、市区町村名、行政区名をつないだ表示名。 */
export interface Municipality extends MunicipalityOption {
  /** 所属する都道府県の2桁コード。例: "03" */
  readonly prefectureCode: string;
  /** 市町村名。特別区では区名、政令指定都市の行政区では親の市名。 */
  readonly city: string;
  readonly cityKana: string;
  readonly cityRomaji: string;
  /** 政令指定都市の行政区名。該当しない場合は null。 */
  readonly ward: string | null;
  readonly wardKana: string | null;
  readonly wardRomaji: string | null;
}

/** 利用者向けの出典情報。 */
export interface DataSource {
  readonly publisher: string;
  readonly dataset: string;
  readonly url: string;
  readonly license: string;
  readonly processedBy: string;
  /** 元の配布ファイルの更新日（YYYY-MM-DD）。配布元の HTTP Last-Modified から取った日付。 */
  readonly lastModified: string;
}

export interface RegionList<Item> {
  readonly items: readonly Item[];
  readonly source: DataSource;
  /**
   * この日に有効な都道府県・市区町村を表す基準日（YYYY-MM-DD）。同梱したABRの施行日・廃止日で抽出し、
   * ABRの最新版と総務省のコード一覧で確かめた日。元ファイルの更新日は source.lastModified。
   */
  readonly asOf: string;
}

export interface PrefectureWithMunicipalities extends Prefecture {
  readonly municipalities: readonly MunicipalityOption[];
  /** 市区町村・行政区一覧の出典。 */
  readonly source: DataSource;
  /**
   * この日に有効な都道府県・市区町村を表す基準日（YYYY-MM-DD）。同梱したABRの施行日・廃止日で抽出し、
   * ABRの最新版と総務省のコード一覧で確かめた日。元ファイルの更新日は source.lastModified。
   */
  readonly asOf: string;
}

export interface RegionLookup<Item> {
  readonly item: Item;
  readonly source: DataSource;
  /**
   * この日に有効な都道府県・市区町村を表す基準日（YYYY-MM-DD）。同梱したABRの施行日・廃止日で抽出し、
   * ABRの最新版と総務省のコード一覧で確かめた日。元ファイルの更新日は source.lastModified。
   */
  readonly asOf: string;
}

export interface PrefectureCodeIndex {
  /** 2桁コードをキーにした読み取り専用の辞書。列挙順は保証しない。 */
  readonly byCode: Readonly<Partial<Record<string, Prefecture>>>;
  readonly source: DataSource;
  /**
   * この日に有効な都道府県・市区町村を表す基準日（YYYY-MM-DD）。同梱したABRの施行日・廃止日で抽出し、
   * ABRの最新版と総務省のコード一覧で確かめた日。元ファイルの更新日は source.lastModified。
   */
  readonly asOf: string;
}

export interface ListMunicipalitiesOptions {
  /** 政令指定都市本体を省き、行政区を残す。既定値は false。 */
  readonly excludeDesignatedCities?: boolean;
}

/** 名前検索の一致の種類。完全一致、前方一致、部分一致。 */
export type MatchType = "exact" | "prefix" | "partial";

/** 名前検索の結果。items は一致の種類、表記揺れの段階、コード順に並ぶ。 */
export interface RegionSearchResult<Item> {
  readonly items: readonly Item[];
  /** 絞り込みの後、limit を適用する前の該当件数。 */
  readonly totalMatches: number;
  /** 先頭の項目の一致の種類。該当なしなら null。 */
  readonly topMatchType: MatchType | null;
  /** 先頭の項目と同じ順位の件数。1なら先頭は唯一の最良の候補。該当なしなら0。 */
  readonly topMatchCount: number;
  readonly source: DataSource;
  /**
   * この日に有効な都道府県・市区町村を表す基準日（YYYY-MM-DD）。同梱したABRの施行日・廃止日で抽出し、
   * ABRの最新版と総務省のコード一覧で確かめた日。元ファイルの更新日は source.lastModified。
   */
  readonly asOf: string;
}

export interface SearchMunicipalitiesOptions extends ListMunicipalitiesOptions {
  /** 2桁の都道府県コードで絞り込む。未登録のコードなら該当なし。null は指定なしと同じ。 */
  readonly prefectureCode?: string | null;
  /**
   * 返す項目数の上限。省略または null で上限なし、0以下なら items は空（件数は返る）。
   * 符号付き32ビットの整数でなければ TypeError、範囲外なら RangeError。
   */
  readonly limit?: number | null;
}

import type { DataSource, Municipality, Prefecture } from "./types";

/** 同梱データの生成元を特定するための情報。 */
interface DatasetSource extends DataSource {
  readonly downloadUrl: string;
  readonly termsUrl: string;
  /** 配布ファイルの更新日（YYYY-MM-DD）。 */
  readonly lastModified: string;
  /** 展開後のCSVのSHA-256（16進数）。 */
  readonly csvSha256: string;
}

/** data/regions.json の構造。 */
export interface RegionsDataset {
  /** 施行日・廃止日による抽出の基準日（YYYY-MM-DD）。 */
  readonly asOf: string;
  readonly sources: {
    readonly prefectures: DatasetSource;
    readonly municipalities: DatasetSource;
    readonly prefecturesPosition?: DatasetSource & { readonly crs: string };
    readonly municipalitiesPosition?: DatasetSource & { readonly crs: string };
  };
  readonly prefectures: readonly Prefecture[];
  readonly municipalities: readonly (
    Omit<Municipality, "municipalityType" | "town" | "townKana" | "townRomaji">
    & { readonly municipalityType: string }
  )[];
}

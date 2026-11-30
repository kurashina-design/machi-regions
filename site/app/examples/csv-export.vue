<script setup lang="ts">
import { getMunicipality, listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const prefectureCode = ref("03");
const prefectureItems = listPrefectures().items.map((p) => ({ label: p.name, value: p.code }));

const columns = ["code", "name", "nameKana", "nameRomaji", "municipalityType", "latitude", "longitude"] as const;
const quote = (value: unknown) => `"${String(value ?? "").replace(/"/g, '""')}"`;

const list = computed(() => listMunicipalities(prefectureCode.value));
const csv = computed(() => [
  columns.join(","),
  ...list.value.items.map((m) => columns.map((column) => quote(getMunicipality(m.code)?.item[column])).join(",")),
  // Keep the credit the data license asks for together with the data.
  `# Source: Digital Agency, Address Base Registry (processed by Kurashina Design with machi-regions), as of ${list.value.asOf}`,
].join("\r\n"));

function download() {
  // A UTF-8 byte order mark lets spreadsheet apps detect the encoding of Japanese text.
  const blob = new Blob(["﻿", csv.value], { type: "text/csv;charset=utf-8" });
  const link = document.createElement("a");
  link.href = URL.createObjectURL(blob);
  link.download = `municipalities-${prefectureCode.value}.csv`;
  link.click();
  URL.revokeObjectURL(link.href);
}

// Site helper: shows these values live next to the demo.
useDemoState({ rows: computed(() => list.value.items.length), asOf: computed(() => list.value.asOf) });
</script>

<template>
  <div class="space-y-3">
    <div class="flex flex-wrap items-center gap-2">
      <USelect
        v-model="prefectureCode"
        :items="prefectureItems"
        class="w-48"
      />
      <UButton
        icon="i-lucide-download"
        label="Download CSV"
        @click="download"
      />
    </div>
    <pre class="max-h-72 overflow-auto rounded-md bg-elevated/60 p-3 text-xs">{{ csv }}</pre>
  </div>
</template>

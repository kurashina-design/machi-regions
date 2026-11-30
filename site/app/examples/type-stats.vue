<script setup lang="ts">
import { listMunicipalities, listPrefectures, type MunicipalityType } from "@kurashina-design/machi-regions";

const types: MunicipalityType[] = ["designated_city_ward", "special_ward", "city", "town", "village"];
const colors: Record<string, string> = {
  designated_city_ward: "bg-violet-500",
  special_ward: "bg-sky-500",
  city: "bg-primary",
  town: "bg-emerald-500",
  village: "bg-amber-500",
};

// Count each type per prefecture. Designated cities are left out so that each place is counted once.
const rows = listPrefectures().items.map((p) => {
  const items = listMunicipalities(p.code, { excludeDesignatedCities: true }).items;
  const counts = Object.fromEntries(types.map((type) => [type, items.filter((m) => m.municipalityType === type).length]));
  return { code: p.code, name: p.name, total: items.length, counts };
});
const max = Math.max(...rows.map((r) => r.total));
const sort = ref<"code" | "total" | "village">("code");
const sorted = computed(() => [...rows].sort((a, b) =>
  sort.value === "code" ? a.code.localeCompare(b.code) : sort.value === "total" ? b.total - a.total : b.counts.village! - a.counts.village!));

// Site helper: shows these values live next to the demo.
useDemoState({ first: computed(() => sorted.value[0]) });
</script>

<template>
  <div class="space-y-3">
    <div class="flex flex-wrap items-center gap-3 text-xs">
      <UTabs
        v-model="sort"
        :items="[{ label: 'By code', value: 'code' }, { label: 'Most', value: 'total' }, { label: 'Most villages', value: 'village' }]"
        :content="false"
        size="xs"
      />
      <span
        v-for="type in types"
        :key="type"
        class="flex items-center gap-1"
      ><span
        class="size-2.5 rounded-sm"
        :class="colors[type]"
      />{{ type }}</span>
    </div>
    <ol class="max-h-96 space-y-1 overflow-y-auto pr-1">
      <li
        v-for="row in sorted"
        :key="row.code"
        class="flex items-center gap-2 text-xs"
      >
        <span class="w-16 shrink-0 truncate">{{ row.name }}</span>
        <span
          class="flex h-3 overflow-hidden rounded-sm"
          :style="{ width: `${(row.total / max) * 100}%` }"
        >
          <span
            v-for="type in types"
            :key="type"
            :class="colors[type]"
            :style="{ width: `${(row.counts[type]! / row.total) * 100}%` }"
          />
        </span>
        <span class="tabular-nums text-muted">{{ row.total }}</span>
      </li>
    </ol>
  </div>
</template>

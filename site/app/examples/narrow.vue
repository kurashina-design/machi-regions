<script setup lang="ts">
import { listPrefectures, searchMunicipalities } from "@kurashina-design/machi-regions";

const query = ref("中央");
// A select cannot hold null, so "all" stands for no filter and becomes null for the library.
const selectedPrefecture = ref("all");
const prefectureCode = computed(() => (selectedPrefecture.value === "all" ? null : selectedPrefecture.value));
const excludeDesignatedCities = ref(false);
const limit = ref(5);

const prefectureItems = [
  { label: "All prefectures", value: "all" },
  ...listPrefectures().items.map((p) => ({ label: p.name, value: p.code })),
];

const result = computed(() => searchMunicipalities(query.value, {
  prefectureCode: prefectureCode.value,
  excludeDesignatedCities: excludeDesignatedCities.value,
  limit: limit.value,
}));

// Site helper: shows these values live next to the demo.
useDemoState({
  options: computed(() => ({ prefectureCode: prefectureCode.value, excludeDesignatedCities: excludeDesignatedCities.value, limit: limit.value })),
  totalMatches: computed(() => result.value.totalMatches),
  items: computed(() => result.value.items.map((m) => `${m.code} ${m.name}`)),
});
</script>

<template>
  <div class="space-y-4">
    <div class="grid gap-3 sm:grid-cols-2">
      <UFormField label="Query">
        <UInput
          v-model="query"
          class="w-full"
        />
      </UFormField>
      <UFormField label="prefectureCode">
        <USelect
          v-model="selectedPrefecture"
          :items="prefectureItems"
          class="w-full"
        />
      </UFormField>
      <UFormField :label="`limit: ${limit}`">
        <USlider
          v-model="limit"
          :min="0"
          :max="20"
        />
      </UFormField>
      <USwitch
        v-model="excludeDesignatedCities"
        label="excludeDesignatedCities"
        class="self-end"
      />
    </div>
    <p class="text-sm text-muted">
      Showing {{ result.items.length }} of {{ result.totalMatches }} matches.
    </p>
  </div>
</template>

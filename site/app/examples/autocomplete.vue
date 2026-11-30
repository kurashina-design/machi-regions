<script setup lang="ts">
import { searchMunicipalities } from "@kurashina-design/machi-regions";

const searchTerm = ref("しわ");
const code = ref<string>();

// The library ranks the matches, so the menu keeps its order and does not filter again (ignore-filter).
const result = computed(() => searchMunicipalities(searchTerm.value, { limit: 10 }));
const items = computed(() => result.value.items.map((m) => ({
  label: m.name,
  value: m.code,
  description: `${m.code} · ${m.nameKana}`,
})));

// Site helper: shows these values live next to the demo.
useDemoState({
  code,
  counts: computed(() => ({
    totalMatches: result.value.totalMatches,
    topMatchType: result.value.topMatchType,
    topMatchCount: result.value.topMatchCount,
  })),
});
</script>

<template>
  <UFormField
    label="Municipality"
    help="Type a name, kana or romaji: 紫波, しわちょう, Shiwa"
  >
    <UInputMenu
      v-model="code"
      v-model:search-term="searchTerm"
      :items="items"
      value-key="value"
      ignore-filter
      placeholder="Search…"
      icon="i-lucide-search"
      class="w-full"
    />
  </UFormField>
</template>

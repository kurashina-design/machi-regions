<script setup lang="ts">
import { getMunicipality, listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const prefectureCode = ref("03");
const municipalityCode = ref<string | undefined>("03201");

const prefectureItems = listPrefectures().items.map((p) => ({ label: p.name, value: p.code }));
// Recomputed when the prefecture changes. The codes are what you store; the names are only for display.
const municipalityItems = computed(() =>
  listMunicipalities(prefectureCode.value).items.map((m) => ({ label: m.name, value: m.code })));

watch(prefectureCode, () => (municipalityCode.value = undefined));

const selected = computed(() => (municipalityCode.value ? getMunicipality(municipalityCode.value)?.item ?? null : null));

// Site helper: shows these values live next to the demo.
useDemoState({ prefectureCode, municipalityCode, selected });
</script>

<template>
  <div class="grid gap-4 sm:grid-cols-2">
    <UFormField label="Prefecture">
      <USelect
        v-model="prefectureCode"
        :items="prefectureItems"
        class="w-full"
      />
    </UFormField>
    <UFormField label="Municipality">
      <USelect
        v-model="municipalityCode"
        :items="municipalityItems"
        placeholder="Select…"
        class="w-full"
      />
    </UFormField>
  </div>
</template>

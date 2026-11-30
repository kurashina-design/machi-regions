<script setup lang="ts">
import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const prefectures = listPrefectures().items;
const selected = ref("13");

// Every municipality has a representative point (latitude, longitude, JGD2011).
// A simple equirectangular projection is enough to draw Japan without a map library.
const scale = 20;
const project = (lat: number, lon: number) => ({
  x: (lon - 122.5) * scale * Math.cos((36 * Math.PI) / 180),
  y: (46 - lat) * scale,
});

const points = prefectures.flatMap((p) => listMunicipalities(p.code, { excludeDesignatedCities: true }).items
  .filter((m) => m.latitude !== null && m.longitude !== null)
  .map((m) => ({ ...project(m.latitude!, m.longitude!), code: m.code, name: `${p.name} ${m.name}`, prefectureCode: p.code })));

const prefectureItems = prefectures.map((p) => ({ label: p.name, value: p.code }));
const count = computed(() => points.filter((point) => point.prefectureCode === selected.value).length);

// Site helper: shows these values live next to the demo.
useDemoState({ selected, points: computed(() => `${count.value} of ${points.length} points`) });
</script>

<template>
  <div class="space-y-3">
    <USelect
      v-model="selected"
      :items="prefectureItems"
      class="w-48"
    />
    <svg
      viewBox="0 0 520 450"
      class="w-full rounded-lg border border-default bg-elevated/40"
      role="img"
      :aria-label="`Representative points of ${points.length} municipalities`"
    >
      <circle
        v-for="point in points"
        :key="point.code"
        :cx="point.x"
        :cy="point.y"
        :r="point.prefectureCode === selected ? 2.6 : 1.4"
        :class="point.prefectureCode === selected ? 'fill-primary' : 'fill-(--ui-text-dimmed) opacity-50'"
        @click="selected = point.prefectureCode"
      >
        <title>{{ point.code }} {{ point.name }}</title>
      </circle>
    </svg>
  </div>
</template>

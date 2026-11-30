<script setup lang="ts">
import { listMunicipalities } from "@kurashina-design/machi-regions";

const excludeDesignatedCities = ref(true);

// Sapporo is a designated city (01100) with ten wards (01101-01110).
// A form that needs one level of choice usually shows only the wards.
const items = computed(() =>
  listMunicipalities("01", { excludeDesignatedCities: excludeDesignatedCities.value }).items
    .filter((m) => m.name.startsWith("札幌市")));

// Site helper: shows these values live next to the demo.
useDemoState({
  excludeDesignatedCities,
  items: computed(() => items.value.map((m) => `${m.code} ${m.name} (${m.municipalityType})`)),
});
</script>

<template>
  <div class="space-y-4">
    <USwitch
      v-model="excludeDesignatedCities"
      label="excludeDesignatedCities"
    />
    <ul class="grid gap-1.5 sm:grid-cols-2">
      <li
        v-for="m in items"
        :key="m.code"
        class="flex items-center gap-2 rounded-md border border-default px-3 py-1.5 text-sm"
      >
        <code class="text-xs text-muted">{{ m.code }}</code>
        <span class="flex-1">{{ m.name }}</span>
        <UBadge
          :label="m.municipalityType"
          size="sm"
          color="neutral"
          variant="subtle"
        />
      </li>
    </ul>
  </div>
</template>

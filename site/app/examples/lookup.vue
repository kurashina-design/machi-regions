<script setup lang="ts">
import { getMunicipality, getPrefecture } from "@kurashina-design/machi-regions";

const code = ref("01101");

// Codes are strings with leading zeros. A number such as 1101 would lose the zero, so keep them as text.
const municipality = computed(() => getMunicipality(code.value));
const prefecture = computed(() => getPrefecture(code.value.slice(0, 2)));

// Site helper: shows these values live next to the demo.
useDemoState({ "getMunicipality(code)": municipality });
</script>

<template>
  <div class="space-y-4">
    <UFormField
      label="Municipality code (5 digits)"
      :error="code.length === 5 && !municipality ? 'Not a current municipality code' : undefined"
    >
      <UInput
        v-model="code"
        maxlength="5"
        inputmode="numeric"
        class="w-40 font-mono"
      />
    </UFormField>
    <div class="flex flex-wrap gap-1.5">
      <UButton
        v-for="sample in ['01101', '13101', '40349', '47382', '99999']"
        :key="sample"
        :label="sample"
        size="xs"
        color="neutral"
        :variant="sample === code ? 'solid' : 'subtle'"
        class="font-mono"
        @click="code = sample"
      />
    </div>
    <dl
      v-if="municipality"
      class="grid grid-cols-[auto_1fr] gap-x-4 gap-y-1 text-sm"
    >
      <dt class="text-muted">
        Prefecture
      </dt>
      <dd>{{ prefecture?.item.name }} ({{ prefecture?.item.nameRomaji }})</dd>
      <dt class="text-muted">
        Name
      </dt>
      <dd class="font-medium">
        {{ municipality.item.name }}
      </dd>
      <dt class="text-muted">
        Kana
      </dt>
      <dd>{{ municipality.item.nameKana }}</dd>
      <dt class="text-muted">
        Romaji
      </dt>
      <dd>{{ municipality.item.nameRomaji }}</dd>
      <dt class="text-muted">
        Type
      </dt>
      <dd>{{ municipality.item.municipalityType }}</dd>
      <dt class="text-muted">
        Point
      </dt>
      <dd class="font-mono text-xs">
        {{ municipality.item.latitude }}, {{ municipality.item.longitude }}
      </dd>
    </dl>
  </div>
</template>

<script setup lang="ts">
import { searchPrefectures } from "@kurashina-design/machi-regions";

const query = ref("とうきょう");
const result = computed(() => searchPrefectures(query.value));

// Site helper: shows these values live next to the demo.
useDemoState({ "searchPrefectures(query)": result });
</script>

<template>
  <div class="space-y-4">
    <UInput
      v-model="query"
      placeholder="東京, とうきょう, Tokyo, 大阪府…"
      class="w-full"
    />
    <div class="flex flex-wrap gap-1.5">
      <UButton
        v-for="sample in ['とうきょう', 'Osaka', 'ﾎｯｶｲﾄﾞｳ', '京都', '島']"
        :key="sample"
        :label="sample"
        size="xs"
        color="neutral"
        :variant="sample === query ? 'solid' : 'subtle'"
        @click="query = sample"
      />
    </div>
    <ul class="flex flex-wrap gap-2">
      <li
        v-for="p in result.items"
        :key="p.code"
      >
        <UBadge
          :label="`${p.code} ${p.name}`"
          color="primary"
          variant="soft"
          size="lg"
        />
      </li>
    </ul>
  </div>
</template>

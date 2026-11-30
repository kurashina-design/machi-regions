<script setup lang="ts">
import { getMunicipality } from "@kurashina-design/machi-regions";

// Every response carries its source and the date the data was extracted.
const result = getMunicipality("03201")!;
const { source, asOf } = result;

// The Public Data License (PDL 1.0) asks you to credit the source and say that the data was processed.
const credit = `出典: ${source.publisher}「${source.dataset}」（${asOf}時点）を Kurashina Design が machi-regions で加工`;

// Site helper: shows these values live next to the demo.
useDemoState({ source, asOf });
</script>

<template>
  <div class="space-y-4">
    <div class="rounded-lg border border-default p-4">
      <p class="text-lg font-semibold">
        {{ result.item.name }}
      </p>
      <p class="text-sm text-muted">
        {{ result.item.nameKana }} · {{ result.item.code }}
      </p>
      <p class="mt-4 border-t border-default pt-2 text-xs text-muted">
        {{ credit }}
        <ULink
          :to="source.url"
          target="_blank"
          class="underline"
        >{{ source.url }}</ULink>
      </p>
    </div>
  </div>
</template>

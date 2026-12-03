<script setup lang="ts">
import { getMunicipality } from "@kurashina-design/machi-regions";

// Every response carries its source, with the date of the original file, and asOf:
// the date the data was checked and the regions in effect on that day.
const result = getMunicipality("03201")!;
const { source, asOf } = result;

// The Public Data License (PDL 1.0) asks you to credit the source and say that the data was processed.
const credit = `出典: ${source.publisher}「${source.dataset}」（${source.lastModified}更新）を ${source.processedBy} が machi-regions で加工`;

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
        {{ result.item.nameKana }} · {{ result.item.code }} · as of {{ asOf }}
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

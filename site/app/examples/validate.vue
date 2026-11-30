<script setup lang="ts">
import { getMunicipality } from "@kurashina-design/machi-regions";

// Codes as they might come from a spreadsheet or an old database.
const input = ref(["03201", "3201", "40349", "13100", "01100", "12345", "２２１００"].join("\n"));

type Status = "ok" | "format" | "unknown";

const rows = computed(() => input.value
  .split(/\r?\n/)
  .map((line) => line.trim())
  .filter(Boolean)
  .map((raw) => {
    if (!/^[0-9]{5}$/.test(raw)) return { raw, status: "format" as Status, name: null };
    const found = getMunicipality(raw);
    return { raw, status: (found ? "ok" : "unknown") as Status, name: found?.item.name ?? null };
  }));

const summary = computed(() => ({
  ok: rows.value.filter((r) => r.status === "ok").length,
  format: rows.value.filter((r) => r.status === "format").length,
  unknown: rows.value.filter((r) => r.status === "unknown").length,
}));

const colors = { ok: "success", format: "warning", unknown: "error" } as const;

// Site helper: shows these values live next to the demo.
useDemoState({ summary });
</script>

<template>
  <div class="grid gap-4 sm:grid-cols-2">
    <UFormField
      label="One code per line"
      help="Try a code without its leading zero, or full-width digits."
    >
      <UTextarea
        v-model="input"
        :rows="8"
        class="w-full font-mono"
      />
    </UFormField>
    <ul class="space-y-1 text-sm">
      <li
        v-for="(row, index) in rows"
        :key="index"
        class="flex items-center gap-2"
      >
        <UBadge
          :label="row.status"
          :color="colors[row.status]"
          variant="subtle"
          size="sm"
          class="w-16 justify-center"
        />
        <code>{{ row.raw }}</code>
        <span class="truncate text-muted">{{ row.name }}</span>
      </li>
    </ul>
  </div>
</template>

<script setup lang="ts">
import { prefecturesByCode, searchMunicipalities } from "@kurashina-design/machi-regions";

// Place names typed by people, for example in an imported customer list.
const input = ref(["岩手県紫波町", "ふくおかけん かすやまち", "府中市", "東京都府中市", "Sapporo-shi Chuo-ku", "さいたま市", "北海道"].join("\n"));
const prefectures = prefecturesByCode().byCode;

const rows = computed(() => input.value.split(/\r?\n/).filter((line) => line.trim()).map((text) => {
  const result = searchMunicipalities(text, { limit: 5 });
  const unique = result.topMatchType === "exact" && result.topMatchCount === 1;
  return {
    text,
    // Only a unique exact match is converted automatically. Everything else goes to a person.
    code: unique ? result.items[0]!.code : null,
    note: unique
      ? `${prefectures[result.items[0]!.prefectureCode]?.name} ${result.items[0]!.name}`
      : result.totalMatches === 0
        ? "not found"
        : `check: ${result.items.slice(0, result.topMatchCount || 3).map((m) => `${prefectures[m.prefectureCode]?.name}${m.name}`).join(" / ")}`,
  };
}));

// Site helper: shows these values live next to the demo.
useDemoState({ converted: computed(() => rows.value.map((r) => r.code)) });
</script>

<template>
  <div class="space-y-4">
    <UTextarea
      v-model="input"
      :rows="7"
      class="w-full"
      aria-label="Place names, one per line"
    />
    <table class="w-full text-sm">
      <tbody class="divide-y divide-default">
        <tr
          v-for="(row, index) in rows"
          :key="index"
        >
          <td class="py-1.5 pr-3">
            {{ row.text }}
          </td>
          <td class="py-1.5 pr-3 font-mono">
            <span v-if="row.code">{{ row.code }}</span>
            <UIcon
              v-else
              name="i-lucide-circle-help"
              class="size-4 text-warning"
            />
          </td>
          <td class="py-1.5 text-xs text-muted">
            {{ row.note }}
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

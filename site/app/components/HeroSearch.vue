<script setup lang="ts">
import { getMunicipality, listMunicipalities, searchMunicipalities } from "@kurashina-design/machi-regions";

const { t } = useI18n();
const query = ref("かすやまち");

/** Digits are treated as the start of a municipality code; anything else is a name search. */
const result = computed(() => {
  const text = query.value.trim();
  if (/^[0-9]{2,5}$/.test(text)) {
    const items = text.length === 5
      ? [getMunicipality(text)?.item ?? []].flat()
      : (listMunicipalities(text.slice(0, 2))?.items ?? []).filter((item) => item.code.startsWith(text));
    return { items: items.slice(0, 6), totalMatches: items.length, topMatchType: items.length ? "exact" : null, topMatchCount: items.length };
  }
  const found = searchMunicipalities(text, { limit: 6 });
  return { ...found, items: [...found.items] };
});

const samples = ["かすやまち", "粕屋郡粕屋町", "Chuo-ku", "伊達市", "ｼﾜﾁｮｳ", "0320"];
</script>

<template>
  <div class="space-y-4">
    <div class="flex items-center gap-2 text-sm font-medium text-highlighted">
      <UIcon
        name="i-lucide-search"
        class="size-4 text-primary"
      />
      {{ t('hero.demoTitle') }}
    </div>
    <UInput
      v-model="query"
      :placeholder="t('hero.demoPlaceholder')"
      icon="i-lucide-map-pin"
      size="xl"
      class="w-full"
      :aria-label="t('hero.demoPlaceholder')"
    />
    <div class="flex flex-wrap gap-1.5">
      <UButton
        v-for="sample in samples"
        :key="sample"
        :label="sample"
        size="xs"
        color="neutral"
        :variant="sample === query ? 'solid' : 'subtle'"
        @click="query = sample"
      />
    </div>

    <div class="flex items-center justify-between text-xs text-muted">
      <span>
        <code>totalMatches</code> {{ result.totalMatches }}
        · <code>topMatchType</code> {{ result.topMatchType ?? 'null' }}
        · <code>topMatchCount</code> {{ result.topMatchCount }}
      </span>
    </div>

    <ul
      class="divide-y divide-default rounded-lg border border-default"
      aria-live="polite"
    >
      <li
        v-for="item in result.items"
        :key="item.code"
        class="flex items-center gap-3 px-3 py-2.5"
      >
        <code class="rounded bg-elevated px-1.5 py-0.5 text-xs text-muted">{{ item.code }}</code>
        <div class="min-w-0 flex-1">
          <p class="truncate font-medium text-highlighted">
            {{ item.name }}
          </p>
          <p class="truncate text-xs text-muted">
            {{ item.nameKana }} · {{ item.nameRomaji }}
          </p>
        </div>
        <UBadge
          :label="t(`types.${item.municipalityType}`)"
          color="neutral"
          variant="subtle"
          size="sm"
        />
      </li>
      <li
        v-if="!result.items.length"
        class="px-3 py-6 text-center text-sm text-muted"
      >
        {{ t('hero.demoEmpty') }}
      </li>
      <li
        v-else-if="result.totalMatches > result.items.length"
        class="px-3 py-2 text-xs text-muted"
      >
        {{ t('hero.demoMore', { count: result.totalMatches - result.items.length }) }}
      </li>
    </ul>
    <p class="text-xs text-dimmed">
      {{ t('hero.demoHint') }}
    </p>
  </div>
</template>

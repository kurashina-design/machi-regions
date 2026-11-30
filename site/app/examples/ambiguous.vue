<script setup lang="ts">
import { prefecturesByCode, searchMunicipalities } from "@kurashina-design/machi-regions";

const query = ref("伊達市");
const prefectureCode = ref<string>();
const prefectures = prefecturesByCode().byCode;

const result = computed(() => searchMunicipalities(query.value, { prefectureCode: prefectureCode.value, limit: 10 }));

// The rule from the docs: take the first item only when it is the one best exact match.
const answer = computed(() => {
  const r = result.value;
  return r.items.length > 0 && r.topMatchType === "exact" && r.topMatchCount === 1 ? r.items[0]! : null;
});

// When several items tie, offer their prefectures so the user can narrow the search.
const tied = computed(() => result.value.items.slice(0, answer.value ? 0 : result.value.topMatchCount));

watch(query, () => (prefectureCode.value = undefined));

// Site helper: shows these values live next to the demo.
useDemoState({
  prefectureCode,
  counts: computed(() => ({
    totalMatches: result.value.totalMatches,
    topMatchType: result.value.topMatchType,
    topMatchCount: result.value.topMatchCount,
  })),
  answer: computed(() => answer.value?.code ?? null),
});
</script>

<template>
  <div class="space-y-4">
    <div class="flex flex-wrap gap-1.5">
      <UButton
        v-for="sample in ['伊達市', '府中市', '中央区', '北海道中央区', '鹿島市']"
        :key="sample"
        :label="sample"
        size="xs"
        color="neutral"
        :variant="sample === query ? 'solid' : 'subtle'"
        @click="query = sample"
      />
    </div>
    <UInput
      v-model="query"
      class="w-full"
    />

    <UAlert
      v-if="answer"
      color="success"
      variant="subtle"
      icon="i-lucide-circle-check"
      :title="`${prefectures[answer.prefectureCode]?.name} ${answer.name}`"
      :description="`Unique exact match: ${answer.code}`"
    />
    <div
      v-else-if="tied.length"
      class="space-y-2"
    >
      <UAlert
        color="warning"
        variant="subtle"
        icon="i-lucide-split"
        :title="`${tied.length} equally good matches. Which one?`"
      />
      <div class="flex flex-wrap gap-2">
        <UButton
          v-for="m in tied"
          :key="m.code"
          :label="`${prefectures[m.prefectureCode]?.name} ${m.name}`"
          color="neutral"
          variant="outline"
          @click="prefectureCode = m.prefectureCode"
        />
      </div>
    </div>
    <UAlert
      v-else
      color="neutral"
      variant="subtle"
      icon="i-lucide-search-x"
      title="No match. Try kana, romaji or another spelling."
    />
  </div>
</template>

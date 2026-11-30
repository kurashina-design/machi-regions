<script setup lang="ts">
import { listMunicipalities, listPrefectures } from "@kurashina-design/machi-regions";

const { t, locale } = useI18n();
const localePath = useLocalePath();

useSeoMeta({
  title: "machi-regions",
  description: () => t("hero.description"),
  ogTitle: "machi-regions",
  ogDescription: () => t("hero.description"),
});

const prefectures = listPrefectures();
const municipalityCount = prefectures.items
  .reduce((sum, prefecture) => sum + listMunicipalities(prefecture.code).items.length, 0);
const stats = computed(() => [
  { value: String(prefectures.items.length), label: t("stats.prefectures") },
  { value: municipalityCount.toLocaleString(locale.value), label: t("stats.municipalities") },
  { value: "3", label: t("stats.languages") },
  { value: prefectures.asOf, label: t("stats.asOf") },
]);

const features = computed(() =>
  [
    ["offline", "i-lucide-wifi-off"],
    ["official", "i-lucide-landmark"],
    ["search", "i-lucide-languages"],
    ["ambiguity", "i-lucide-split"],
    ["languages", "i-lucide-code-xml"],
    ["mcp", "i-lucide-bot"],
  ].map(([key, icon]) => ({
    title: t(`features.${key}.title`),
    description: t(`features.${key}.description`),
    icon,
  })),
);

const installs = computed(() => [
  {
    label: "Node.js",
    slot: "node",
    code: `npm install @kurashina-design/machi-regions

import { searchMunicipalities } from "@kurashina-design/machi-regions";
searchMunicipalities("粕屋町").items[0].code; // "40349"`,
  },
  {
    label: "Python",
    slot: "python",
    code: `pip install machi-regions

from machi_regions import search_municipalities
search_municipalities("粕屋町")["items"][0]["code"]  # "40349"`,
  },
  {
    label: "Java",
    slot: "java",
    code: `<dependency>
  <groupId>jp.kurashina</groupId>
  <artifactId>machi-regions</artifactId>
  <version><!-- latest --></version>
</dependency>

MachiRegions.searchMunicipalities("粕屋町").items().get(0).code(); // "40349"`,
  },
  {
    label: t("install.mcp"),
    slot: "mcp",
    code: `claude mcp add machi-regions -- npx -y @kurashina-design/machi-regions-mcp`,
  },
]);

const { data: list } = await useExampleList();
const categories = computed(() => exampleCategories
  .map((category) => ({
    category,
    count: (list.value ?? []).filter((e) => e.category === category).length,
  }))
  .filter((c) => c.count));

const categoryIcons: Record<string, string> = {
  forms: "i-lucide-text-cursor-input",
  search: "i-lucide-search",
  codes: "i-lucide-hash",
  data: "i-lucide-chart-scatter",
};
</script>

<template>
  <div>
    <div class="relative overflow-hidden">
      <div
        class="hero-grid pointer-events-none absolute inset-0 -z-10"
        aria-hidden="true"
      />
      <UPageHero
        :title="t('hero.title')"
        :description="t('hero.description')"
        :links="[
          { label: t('hero.examples'), to: localePath('/examples'), trailingIcon: 'i-lucide-arrow-right', size: 'xl' },
          { label: t('hero.start'), to: localePath('/docs/getting-started'), color: 'neutral', variant: 'subtle', size: 'xl' },
        ]"
        orientation="horizontal"
      >
        <template #headline>
          <UBadge
            :label="t('hero.badge')"
            variant="subtle"
          />
        </template>
        <UCard
          variant="outline"
          class="bg-default/80 backdrop-blur"
        >
          <HeroSearch />
        </UCard>
      </UPageHero>
    </div>

    <UContainer>
      <dl class="grid grid-cols-2 gap-px overflow-hidden rounded-xl border border-default bg-(--ui-border) sm:grid-cols-4">
        <div
          v-for="stat in stats"
          :key="stat.label"
          class="bg-default px-5 py-6 text-center"
        >
          <dt class="text-sm text-muted">
            {{ stat.label }}
          </dt>
          <dd class="mt-1 text-2xl font-semibold tabular-nums text-highlighted sm:text-3xl">
            {{ stat.value }}
          </dd>
        </div>
      </dl>
    </UContainer>

    <UPageSection
      :title="t('features.title')"
      :features="features"
    />

    <UPageSection
      :title="t('home.examples.title')"
      :description="t('home.examples.description')"
      :links="[{ label: t('home.examples.link'), to: localePath('/examples'), trailingIcon: 'i-lucide-arrow-right' }]"
    >
      <UPageGrid class="lg:grid-cols-4">
        <UPageCard
          v-for="c in categories"
          :key="c.category"
          :icon="categoryIcons[c.category]"
          :title="t(`examples.categories.${c.category}`)"
          :description="t(`examples.categoryDescriptions.${c.category}`)"
          :to="`${localePath('/examples')}#${c.category}`"
          variant="outline"
        >
          <template #footer>
            <span class="text-sm text-muted">{{ t('home.examples.count', { count: c.count }) }}</span>
          </template>
        </UPageCard>
      </UPageGrid>
    </UPageSection>

    <UPageSection :title="t('install.title')">
      <UTabs
        :items="installs"
        class="mx-auto w-full max-w-3xl"
      >
        <template
          v-for="item in installs"
          :key="item.slot"
          #[item.slot]
        >
          <pre class="overflow-x-auto rounded-md bg-elevated p-4 text-sm"><code>{{ item.code }}</code></pre>
        </template>
      </UTabs>
    </UPageSection>

    <UPageSection
      :title="t('brand.title')"
      :description="t('brand.description')"
    >
      <template #headline>
        <div class="mb-2 flex justify-center">
          <BrandLogo class="h-8 sm:h-10" />
        </div>
      </template>
      <template #links>
        <UButton
          :label="t('brand.link')"
          to="https://github.com/kurashina-design"
          target="_blank"
          icon="i-simple-icons-github"
          color="neutral"
          variant="outline"
        />
      </template>
    </UPageSection>
  </div>
</template>

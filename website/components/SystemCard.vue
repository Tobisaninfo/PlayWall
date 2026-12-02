<script setup lang="ts">
const props = defineProps<{
  systemId: SystemId
  highlighted: boolean
  /** Variant to preselect in the dropdown (only used when the system offers several downloads). */
  preselectedId?: PlatformId | null
}>()

const {t, te} = useI18n()

const platformIds = SYSTEM_PLATFORMS[props.systemId]

const systemName = computed(() => t(`download.platforms.${platformIds[0]}.name`))

const rows = computed(() =>
    platformIds.flatMap((id) => {
      const url = release.platforms[id]
      if (!url) {
        return []
      }
      return [{
        id,
        url,
        arch: t(`download.platforms.${id}.arch`),
        extension: t(`download.platforms.${id}.extension`),
        label: te(`download.platforms.${id}.label`) ? t(`download.platforms.${id}.label`) : undefined,
        requirements: t(`download.platforms.${id}.requirements`).split('\n'),
        instructions: te(`download.platforms.${id}.instructions`) ? t(`download.platforms.${id}.instructions`) : undefined,
      }]
    }),
)

const selectedId = ref<PlatformId | null>(null)
const guideModal = ref<{ open: () => void } | null>(null)
const selectId = `download-variant-${props.systemId}`

// Explicit choice wins, then the detected variant, then the first available download.
const selectedRow = computed(
    () => rows.value.find((row) => row.id === selectedId.value)
        ?? rows.value.find((row) => row.id === props.preselectedId)
        ?? rows.value[0],
)
</script>

<template>
  <div
      class="flex flex-col gap-4 rounded-xl border p-5 transition-colors"
      :class="highlighted ? 'border-pw-blue bg-pw-blue/5' : 'border-white/40 bg-white/[0.02]'"
  >
    <div class="flex flex-wrap items-start justify-between gap-x-3 gap-y-1.5">
      <div>
        <div class="flex items-center gap-2">
          <OsIcon :system="systemId" class="h-5 w-5 flex-none" :class="highlighted ? 'text-pw-blue' : 'text-pw-text-muted'"/>
          <p class="font-display text-lg font-semibold text-pw-text">{{ systemName }}</p>
        </div>
        <p v-if="rows.length === 1" class="font-mono text-xs uppercase tracking-wide text-pw-text-muted">
          {{ rows[0]?.arch }}
        </p>
      </div>
      <span
          v-if="highlighted"
          class="rounded-full bg-pw-blue-strong px-2.5 py-1 font-mono text-[11px] uppercase tracking-wide text-white"
      >
        {{ t('download.recommended') }}
      </span>
    </div>

    <template v-if="rows.length === 1 && rows[0]">
      <div class="flex flex-1 flex-col gap-2">
        <ul class="flex flex-col gap-1.5">
          <li
              v-for="requirement in rows[0].requirements"
              :key="requirement"
              class="flex items-start gap-2 text-sm text-pw-text-hint"
          >
            <span class="mt-[7px] h-1.5 w-1.5 flex-none rounded-full bg-pw-blue"/>
            <span>{{ requirement }}</span>
          </li>
        </ul>
      </div>
      <p v-if="rows[0].instructions" class="text-xs text-pw-text-muted">{{ rows[0].instructions }}</p>
      <a
          :href="rows[0].url"
          download
          class="flex items-center gap-2.5 rounded-md bg-pw-blue-strong px-4 py-2.5 text-sm font-medium text-white transition-opacity hover:opacity-90"
      >
        <DownloadIcon class="h-5 w-5 flex-none"/>
        <span class="flex flex-1 flex-col items-start justify-center">
          <span>{{ t('download.downloadCta') }} ({{ rows[0].extension }})</span>
          <span class="text-xs font-normal text-white/75">{{ rows[0].arch }}</span>
        </span>
      </a>
    </template>

    <div v-else-if="selectedRow" class="flex flex-1 flex-col gap-4">
      <div class="flex flex-col gap-1.5">
        <label :for="selectId" class="font-mono text-xs uppercase tracking-wide text-pw-text-muted">
          {{ t('download.variantLabel') }}
        </label>
        <div class="relative">
          <select
              :id="selectId"
              :value="selectedRow.id"
              class="w-full appearance-none rounded-md border border-white/40 bg-pw-panel-dark py-2 pl-3 pr-10 text-sm text-pw-text focus:border-pw-blue focus:outline-none"
              @change="selectedId = ($event.target as HTMLSelectElement).value as PlatformId"
          >
            <option v-for="row in rows" :key="row.id" :value="row.id">
              {{ row.label ?? `${row.arch} (${row.extension})` }}
            </option>
          </select>
          <svg
              viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"
              stroke-linejoin="round" aria-hidden="true"
              class="pointer-events-none absolute right-3 top-1/2 h-4 w-4 -translate-y-1/2 text-pw-text-muted"
          >
            <path d="m6 9 6 6 6-6"/>
          </svg>
        </div>
      </div>

      <ul class="flex flex-1 flex-col gap-1.5">
        <li
            v-for="requirement in selectedRow.requirements"
            :key="requirement"
            class="flex items-start gap-2 text-sm text-pw-text-hint"
        >
          <span class="mt-[7px] h-1.5 w-1.5 flex-none rounded-full bg-pw-blue"/>
          <span>{{ requirement }}</span>
        </li>
      </ul>
      <p v-if="selectedRow.instructions" class="text-xs text-pw-text-muted">{{ selectedRow.instructions }}</p>
      <template v-if="systemId === 'linux'">
        <button
            type="button"
            class="self-start text-sm text-pw-blue underline underline-offset-2 transition-opacity hover:opacity-80"
            @click="guideModal?.open()"
        >
          {{ t('download.guide.button') }}
        </button>
        <LinuxRequirementsModal
            ref="guideModal"
            :platform-id="selectedRow.id"
            :url="selectedRow.url"
            :label="selectedRow.label ?? `${selectedRow.arch} (${selectedRow.extension})`"
        />
      </template>
      <a
          :href="selectedRow.url"
          download
          class="flex items-center gap-2.5 rounded-md bg-pw-blue-strong px-4 py-2.5 text-sm font-medium text-white transition-opacity hover:opacity-90"
      >
        <DownloadIcon class="h-5 w-5 flex-none"/>
        <span class="flex flex-1 flex-col items-start justify-center">
          <span>{{ t('download.downloadCta') }} ({{ selectedRow.extension }})</span>
          <span class="text-xs font-normal text-white/75">{{ selectedRow.arch }}</span>
        </span>
      </a>
    </div>
  </div>
</template>

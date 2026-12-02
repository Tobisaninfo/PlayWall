<script setup lang="ts">
const {t, locale} = useI18n()
const localePath = useLocalePath()

usePageSeo('snapshot.title', 'snapshot.subtitle')
// Hidden page: not linked in the navigation, not in the sitemap and not to be indexed
useHead({meta: [{name: 'robots', content: 'noindex, nofollow'}]})

const {status, version, entries, reload} = useLatestSnapshot()

const groups = computed(() =>
    SNAPSHOT_GROUP_ORDER
        .map((id) => ({id, entries: entries.value.filter((entry) => entry.group === id)}))
        .filter((group) => group.entries.length > 0),
)

function variantLabel(entry: SnapshotEntry): string {
  const key = `download.platforms.${entry.id}`
  if (entry.id === 'companion') {
    return t('snapshot.companionVariant')
  }
  // Linux variants have a dedicated label ("AppImage (ARM64)"), Windows and macOS combine architecture and format
  return entry.group === 'linux' ? t(`${key}.label`) : `${t(`${key}.arch`)} (${t(`${key}.extension`)})`
}

// dateStyle/timeStyle cannot be combined with timeZoneName, so the fields are listed individually
const dateFormat = computed(() => new Intl.DateTimeFormat(locale.value, {
  year: 'numeric',
  month: 'short',
  day: 'numeric',
  hour: '2-digit',
  minute: '2-digit',
  timeZoneName: 'short',
}))

function formatDate(date: Date | null): string {
  return date ? dateFormat.value.format(date) : '–'
}
</script>

<template>
  <div>
    <!-- Clearly marks this page as a snapshot without shouting -->
    <section class="mx-auto max-w-5xl px-6 pb-4 pt-28">
      <div class="flex flex-col gap-3 rounded-xl border border-pw-warning/60 bg-pw-warning/10 p-6">
        <div class="flex flex-wrap items-center gap-3">
          <span class="rounded-md bg-pw-warning px-2.5 py-1 font-mono text-sm font-semibold uppercase tracking-wide text-pw-bg">
            {{ t('snapshot.badge') }}
          </span>
          <h1 class="font-display text-2xl font-semibold text-pw-text sm:text-3xl">{{ t('snapshot.bannerTitle') }}</h1>
        </div>
        <p class="text-sm text-pw-text-hint">{{ t('snapshot.bannerText') }}</p>
        <p v-if="version" class="font-mono text-sm text-pw-text-muted">
          {{ t('snapshot.versionLabel') }}: <span class="font-semibold text-pw-warning">{{ version }}</span>
        </p>
      </div>
    </section>

    <section class="mx-auto max-w-5xl px-6 pb-24 pt-8">
      <p v-if="status === 'loading'" class="text-center text-lg text-pw-text-hint" role="status">
        {{ t('snapshot.loading') }}
      </p>

      <div v-else-if="status === 'error'" class="flex flex-col items-center gap-4 text-center" role="alert">
        <p class="text-lg text-pw-danger">{{ t('snapshot.error') }}</p>
        <button
            type="button"
            class="rounded-md bg-pw-blue-strong px-4 py-2 text-sm font-medium text-white transition-opacity hover:opacity-90"
            @click="reload"
        >
          {{ t('snapshot.retry') }}
        </button>
      </div>

      <p v-else-if="groups.length === 0" class="text-center text-lg text-pw-text-hint">{{ t('snapshot.empty') }}</p>

      <div v-else class="flex flex-col gap-6">
        <div
            v-for="group in groups"
            :key="group.id"
            class="overflow-hidden rounded-xl border border-pw-warning/50 bg-white/[0.02]"
        >
          <div class="flex items-center gap-2 border-b border-pw-warning/30 bg-pw-warning/10 px-5 py-3">
            <OsIcon v-if="group.id !== 'companion'" :system="group.id" class="h-5 w-5 flex-none text-pw-warning"/>
            <h2 class="font-display text-lg font-semibold text-pw-text">{{ t(`snapshot.groups.${group.id}`) }}</h2>
          </div>

          <div class="overflow-x-auto">
            <!-- Fixed layout with identical column widths in every group, so the columns line up across all tables -->
            <table class="w-full min-w-[40rem] table-fixed text-left text-sm">
              <colgroup>
                <col class="w-[24%]">
                <col class="w-[26%]">
                <col>
              </colgroup>
              <thead class="font-mono text-xs uppercase tracking-wide text-pw-text-muted">
                <tr>
                  <th scope="col" class="px-5 py-2 font-normal">{{ t('snapshot.columns.variant') }}</th>
                  <th scope="col" class="px-5 py-2 font-normal">{{ t('snapshot.columns.deployed') }}</th>
                  <th scope="col" class="px-5 py-2 font-normal">{{ t('snapshot.columns.download') }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="entry in group.entries" :key="entry.id" class="border-t border-white/20 align-top">
                  <td class="px-5 py-3 font-medium text-pw-text">{{ variantLabel(entry) }}</td>
                  <td class="whitespace-nowrap px-5 py-3 text-pw-text-hint">
                    <time :datetime="entry.deployedAt?.toISOString()">{{ formatDate(entry.deployedAt) }}</time>
                  </td>
                  <td class="px-5 py-3">
                    <a
                        :href="entry.url"
                        download
                        class="inline-flex items-center gap-2 rounded-md bg-pw-blue-strong px-3 py-1.5 text-sm font-medium text-white transition-opacity hover:opacity-90"
                    >
                      <DownloadIcon class="h-4 w-4 flex-none"/>
                      {{ t('download.downloadCta') }}
                    </a>
                    <!-- Exact file name in Artifactory, small and in parentheses -->
                    <span class="mt-1.5 block break-all font-mono text-[11px] text-pw-text-muted">({{ entry.fileName }})</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <p class="mt-10 text-center text-sm text-pw-text-muted">
        <NuxtLink :to="localePath('download')" class="underline underline-offset-2 hover:text-pw-text">
          {{ t('snapshot.stableLink') }}
        </NuxtLink>
      </p>
    </section>
  </div>
</template>

export type SnapshotLoadStatus = 'loading' | 'ready' | 'error'

async function fetchText(url: string): Promise<string> {
    const response = await fetch(url, {cache: 'no-store'})
    if (!response.ok) {
        throw new Error(`GET ${url} -> ${response.status}`)
    }
    return response.text()
}

/**
 * Determines the newest snapshot at runtime (not at build time) from the Maven metadata, which is read through the
 * download proxy and not directly from Artifactory. Runs in the browser only.
 */
export function useLatestSnapshot() {
    const status = ref<SnapshotLoadStatus>('loading')
    const version = ref<string | null>(null)
    const entries = ref<SnapshotEntry[]>([])

    async function load() {
        status.value = 'loading'
        try {
            const latest = parseLatestSnapshotVersion(await fetchText(`${SNAPSHOT_CLIENT_PROXY}/maven-metadata.xml`))
            if (!latest) {
                throw new Error('No snapshot version found')
            }

            const [clientMetadata, companionMetadata] = await Promise.all([
                fetchText(`${SNAPSHOT_CLIENT_PROXY}/${latest}/maven-metadata.xml`),
                // The plugin is optional: a missing plugin must not break the page
                fetchText(`${SNAPSHOT_COMPANION_PROXY}/${latest}/maven-metadata.xml`).catch(() => null),
            ])

            version.value = latest
            entries.value = buildSnapshotEntries(latest, clientMetadata, companionMetadata)
            status.value = 'ready'
        } catch (error) {
            console.error('Cannot load the latest snapshot', error)
            status.value = 'error'
        }
    }

    onMounted(load)

    return {status, version, entries, reload: load}
}

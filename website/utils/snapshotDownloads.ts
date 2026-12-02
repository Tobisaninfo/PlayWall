import type {PlatformId} from './release'

/** Download proxy locations (see nginx.conf); the Maven metadata is served through the same paths. */
export const SNAPSHOT_CLIENT_PROXY = '/downloads-snapshots'
export const SNAPSHOT_COMPANION_PROXY = '/downloads-companion-snapshots'

export type SnapshotEntryId = PlatformId | 'companion'
export type SnapshotGroupId = 'windows' | 'macos' | 'linux' | 'companion'

interface SnapshotTarget {
    id: SnapshotEntryId
    group: SnapshotGroupId
    artifactId: 'PlayWallClient' | 'PlayWallCompanionPlugin'
    classifier: string | null
    extension: string
}

/** Every download of a snapshot, in display order. Mirrors the platforms of scripts/fetch-release-info.mjs. */
export const SNAPSHOT_TARGETS: SnapshotTarget[] = [
    {id: 'windows-amd64', group: 'windows', artifactId: 'PlayWallClient', classifier: 'installer', extension: 'exe'},
    {id: 'macos-arm64', group: 'macos', artifactId: 'PlayWallClient', classifier: 'installer', extension: 'dmg'},
    {
        id: 'linux-amd64-appimage',
        group: 'linux',
        artifactId: 'PlayWallClient',
        classifier: 'installer',
        extension: 'x86_64.AppImage'
    },
    {
        id: 'linux-amd64',
        group: 'linux',
        artifactId: 'PlayWallClient',
        classifier: 'installer',
        extension: 'amd64.tar.gz'
    },
    {
        id: 'linux-arm64-appimage',
        group: 'linux',
        artifactId: 'PlayWallClient',
        classifier: 'installer',
        extension: 'aarch64.AppImage'
    },
    {
        id: 'linux-arm64',
        group: 'linux',
        artifactId: 'PlayWallClient',
        classifier: 'installer',
        extension: 'aarch64.tar.gz'
    },
    {id: 'companion', group: 'companion', artifactId: 'PlayWallCompanionPlugin', classifier: null, extension: 'tgz'},
]

export const SNAPSHOT_GROUP_ORDER: SnapshotGroupId[] = ['windows', 'macos', 'linux', 'companion']

export interface SnapshotFile {
    classifier: string | null
    extension: string
    /** Timestamped version, e.g. "8.4.0-20261127.223318-68" */
    value: string
    updated: Date | null
}

export interface SnapshotEntry {
    id: SnapshotEntryId
    group: SnapshotGroupId
    url: string
    /** Exact file name in Artifactory, e.g. "PlayWallClient-8.4.0-20261127.223318-68-installer.exe" */
    fileName: string
    deployedAt: Date | null
}

/** "20261127223318" (UTC, as written by Maven/Artifactory) -> Date */
export function parseMavenTimestamp(value: string | undefined): Date | null {
    const match = value?.trim().match(/^(\d{4})(\d{2})(\d{2})(\d{2})(\d{2})(\d{2})$/)
    if (!match) {
        return null
    }
    const [, year, month, day, hour, minute, second] = match.map(Number)
    return new Date(Date.UTC(year!, month! - 1, day!, hour!, minute!, second!))
}

function compareVersions(a: string, b: string): number {
    const parts = (version: string) => version.replace(/-SNAPSHOT$/, '').split('.').map((part) => Number.parseInt(part, 10) || 0)
    const [pa, pb] = [parts(a), parts(b)]
    for (let i = 0; i < Math.max(pa.length, pb.length); i++) {
        const diff = (pa[i] ?? 0) - (pb[i] ?? 0)
        if (diff !== 0) {
            return diff
        }
    }
    return 0
}

/** Latest snapshot version from the artifact level maven-metadata.xml (e.g. "8.4.0-SNAPSHOT"), or null. */
export function parseLatestSnapshotVersion(metadataXml: string): string | null {
    const latest = metadataXml.match(/<latest>([^<]+)<\/latest>/)?.[1]?.trim()
    if (latest) {
        return latest
    }
    const versions = [...metadataXml.matchAll(/<version>([^<]+-SNAPSHOT)<\/version>/g)].map((m) => m[1]!.trim())
    return versions.sort(compareVersions).at(-1) ?? null
}

/** Files listed in the version level maven-metadata.xml of a snapshot. */
export function parseSnapshotFiles(metadataXml: string): SnapshotFile[] {
    return [...metadataXml.matchAll(/<snapshotVersion>([\s\S]*?)<\/snapshotVersion>/g)].flatMap((match) => {
        const body = match[1]!
        const extension = body.match(/<extension>([^<]+)<\/extension>/)?.[1]?.trim()
        const value = body.match(/<value>([^<]+)<\/value>/)?.[1]?.trim()
        if (!extension || !value) {
            return []
        }
        return [{
            classifier: body.match(/<classifier>([^<]+)<\/classifier>/)?.[1]?.trim() ?? null,
            extension,
            value,
            updated: parseMavenTimestamp(body.match(/<updated>([^<]+)<\/updated>/)?.[1]),
        }]
    })
}

/**
 * Resolves all known downloads of the given snapshot version. Downloads that are not (yet) in the metadata are left
 * out. The companion metadata is optional.
 */
export function buildSnapshotEntries(version: string, clientMetadataXml: string, companionMetadataXml: string | null): SnapshotEntry[] {
    const filesByArtifact = {
        PlayWallClient: parseSnapshotFiles(clientMetadataXml),
        PlayWallCompanionPlugin: companionMetadataXml ? parseSnapshotFiles(companionMetadataXml) : [],
    }

    return SNAPSHOT_TARGETS.flatMap((target) => {
        const file = filesByArtifact[target.artifactId].find((f) => f.extension === target.extension && f.classifier === target.classifier)
        if (!file) {
            return []
        }
        const fileName = `${target.artifactId}-${file.value}${target.classifier ? `-${target.classifier}` : ''}.${file.extension}`
        const proxy = target.artifactId === 'PlayWallClient' ? SNAPSHOT_CLIENT_PROXY : SNAPSHOT_COMPANION_PROXY
        return [{
            id: target.id,
            group: target.group,
            url: `${proxy}/${version}/${fileName}`,
            fileName,
            deployedAt: file.updated,
        }]
    })
}

import {describe, expect, it} from 'vitest'
import {
    buildSnapshotEntries,
    parseLatestSnapshotVersion,
    parseMavenTimestamp,
    parseSnapshotFiles,
} from './snapshotDownloads'

const ARTIFACT_METADATA = `<?xml version="1.0" encoding="UTF-8"?>
<metadata>
  <versioning>
    <latest>8.4.0-SNAPSHOT</latest>
    <versions>
      <version>8.2.0-SNAPSHOT</version>
      <version>8.10.0-SNAPSHOT</version>
      <version>8.4.0-SNAPSHOT</version>
    </versions>
  </versioning>
</metadata>`

const CLIENT_METADATA = `<metadata><versioning><snapshotVersions>
  <snapshotVersion><classifier>installer</classifier><extension>exe</extension><value>8.4.0-20261127.222416-66</value><updated>20261127222416</updated></snapshotVersion>
  <snapshotVersion><extension>jar</extension><value>8.4.0-20261127.222416-66</value><updated>20261127222416</updated></snapshotVersion>
  <snapshotVersion><classifier>installer</classifier><extension>x86_64.AppImage</extension><value>8.4.0-20261127.223318-68</value><updated>20261127223318</updated></snapshotVersion>
</snapshotVersions></versioning></metadata>`

const COMPANION_METADATA = `<metadata><versioning><snapshotVersions>
  <snapshotVersion><extension>pom</extension><value>8.4.0-20261127.222416-67</value><updated>20261127222416</updated></snapshotVersion>
  <snapshotVersion><extension>tgz</extension><value>8.4.0-20261127.222416-67</value><updated>20261127222416</updated></snapshotVersion>
</snapshotVersions></versioning></metadata>`

describe('parseLatestSnapshotVersion', () => {
    it('uses the <latest> element', () => {
        expect(parseLatestSnapshotVersion(ARTIFACT_METADATA)).toBe('8.4.0-SNAPSHOT')
    })

    it('falls back to the highest version numerically (8.10 > 8.4)', () => {
        expect(parseLatestSnapshotVersion(ARTIFACT_METADATA.replace(/<latest>.*<\/latest>/, ''))).toBe('8.10.0-SNAPSHOT')
    })

    it('returns null when there is no snapshot version', () => {
        expect(parseLatestSnapshotVersion('<metadata/>')).toBeNull()
    })
})

describe('parseMavenTimestamp', () => {
    it('parses the UTC timestamp', () => {
        expect(parseMavenTimestamp('20261127223318')?.toISOString()).toBe('2026-11-27T22:33:18.000Z')
    })

    it('returns null for malformed input', () => {
        expect(parseMavenTimestamp('2026-11-27')).toBeNull()
        expect(parseMavenTimestamp(undefined)).toBeNull()
    })
})

describe('parseSnapshotFiles', () => {
    it('reads classifier, extension, value and update time', () => {
        const files = parseSnapshotFiles(CLIENT_METADATA)
        expect(files).toHaveLength(3)
        expect(files[0]).toMatchObject({classifier: 'installer', extension: 'exe', value: '8.4.0-20261127.222416-66'})
        expect(files[1]?.classifier).toBeNull()
    })
})

describe('buildSnapshotEntries', () => {
    const entries = buildSnapshotEntries('8.4.0-SNAPSHOT', CLIENT_METADATA, COMPANION_METADATA)

    it('builds the proxy url and the exact Artifactory file name', () => {
        const exe = entries.find((e) => e.id === 'windows-amd64')
        expect(exe?.fileName).toBe('PlayWallClient-8.4.0-20261127.222416-66-installer.exe')
        expect(exe?.url).toBe('/downloads-snapshots/8.4.0-SNAPSHOT/PlayWallClient-8.4.0-20261127.222416-66-installer.exe')
        expect(exe?.deployedAt?.toISOString()).toBe('2026-11-27T22:24:16.000Z')
    })

    it('uses the companion proxy and no classifier for the plugin', () => {
        const companion = entries.find((e) => e.id === 'companion')
        expect(companion?.fileName).toBe('PlayWallCompanionPlugin-8.4.0-20261127.222416-67.tgz')
        expect(companion?.url.startsWith('/downloads-companion-snapshots/8.4.0-SNAPSHOT/')).toBe(true)
    })

    it('leaves out downloads that are not in the metadata and keeps the display order', () => {
        expect(entries.map((e) => e.id)).toEqual(['windows-amd64', 'linux-amd64-appimage', 'companion'])
    })

    it('works without companion metadata', () => {
        expect(buildSnapshotEntries('8.4.0-SNAPSHOT', CLIENT_METADATA, null).some((e) => e.id === 'companion')).toBe(false)
    })
})

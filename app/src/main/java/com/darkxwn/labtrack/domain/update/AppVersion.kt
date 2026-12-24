package com.darkxwn.labtrack.domain.update

data class AppVersion(
    val core: List<Int>,
    val preRelease: List<PreReleaseToken>,
    val raw: String
) : Comparable<AppVersion> {

    val isPreRelease: Boolean
        get() = preRelease.isNotEmpty()

    override fun compareTo(other: AppVersion): Int {
        val maxCore = maxOf(core.size, other.core.size)
        for (i in 0 until maxCore) {
            val left = core.getOrElse(i) { 0 }
            val right = other.core.getOrElse(i) { 0 }
            if (left != right) return left.compareTo(right)
        }

        if (preRelease.isEmpty() && other.preRelease.isEmpty()) return 0
        if (preRelease.isEmpty()) return 1
        if (other.preRelease.isEmpty()) return -1

        val minLen = minOf(preRelease.size, other.preRelease.size)
        for (i in 0 until minLen) {
            val cmp = preRelease[i].compareTo(other.preRelease[i])
            if (cmp != 0) return cmp
        }
        return preRelease.size.compareTo(other.preRelease.size)
    }

    sealed interface PreReleaseToken : Comparable<PreReleaseToken> {
        data class Numeric(val value: Int) : PreReleaseToken
        data class Text(val value: String) : PreReleaseToken

        override fun compareTo(other: PreReleaseToken): Int = when {
            this is Numeric && other is Numeric -> value.compareTo(other.value)
            this is Text && other is Text -> value.compareTo(other.value)
            this is Numeric && other is Text -> -1
            else -> 1
        }
    }

    companion object {
        fun parse(rawVersion: String): AppVersion? {
            val cleaned = rawVersion.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('+')
                .trim()
            if (cleaned.isEmpty()) return null

            val dashIndex = cleaned.indexOf('-')
            val corePart = if (dashIndex >= 0) cleaned.substring(0, dashIndex) else cleaned
            val prePart = if (dashIndex >= 0) cleaned.substring(dashIndex + 1) else ""

            val coreSegments = corePart.split('.')
            if (coreSegments.isEmpty()) return null
            val coreInts = coreSegments.map { seg ->
                if (seg.isEmpty() || !seg.all { it.isDigit() }) return null
                seg.toIntOrNull() ?: return null
            }

            val preTokens = if (prePart.isEmpty()) {
                emptyList()
            } else {
                val rawTokens = prePart.split('.')
                if (rawTokens.any { it.isEmpty() }) return null
                rawTokens.map { token ->
                    if (token.all { it.isDigit() }) {
                        PreReleaseToken.Numeric(token.toIntOrNull() ?: return null)
                    } else {
                        PreReleaseToken.Text(token.lowercase())
                    }
                }
            }

            return AppVersion(
                core = coreInts,
                preRelease = preTokens,
                raw = rawVersion.trim()
            )
        }
    }
}

data class ApkAssetInfo(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

data class AppReleaseInfo(
    val tagName: String,
    val version: AppVersion,
    val isPreRelease: Boolean,
    val releaseNotes: String,
    val publishedAt: String,
    val apkAsset: ApkAssetInfo
)

object ReleaseSelector {

    fun filterNewerReleases(
        releases: List<AppReleaseInfo>,
        currentVersion: AppVersion,
        includePreReleases: Boolean
    ): List<AppReleaseInfo> = releases
        .filter { release ->
            val allowedByChannel = includePreReleases || !release.isPreRelease
            allowedByChannel && release.version > currentVersion
        }
        .sortedByDescending { it.version }

    fun selectApkAsset(
        assets: List<ApkAssetInfo>,
        supportedAbis: Array<String>
    ): ApkAssetInfo? {
        val apkAssets = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
        if (apkAssets.isEmpty()) return null

        for (abi in supportedAbis) {
            val normalizedAbi = abi.lowercase()
            val match = apkAssets.firstOrNull { asset ->
                asset.name.lowercase().contains(normalizedAbi)
            }
            if (match != null) return match
        }

        return apkAssets.firstOrNull { it.name.contains("universal", ignoreCase = true) }
            ?: apkAssets.first()
    }
}

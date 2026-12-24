package com.darkxwn.labtrack.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.darkxwn.labtrack.domain.update.ApkAssetInfo
import com.darkxwn.labtrack.domain.update.AppReleaseInfo
import com.darkxwn.labtrack.domain.update.AppVersion
import com.darkxwn.labtrack.domain.update.ReleaseSelector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object AppUpdateManager {

    private const val RELEASES_API_URL = "https://api.github.com/repos/darkxwn/LabTrack/releases?per_page=25"
    private const val UPDATES_SUBDIR = "updates"
    private const val MAX_REDIRECTS = 5

    private val json = Json {
        ignoreUnknownKeys = true
    }

    @Serializable
    private data class GitHubReleaseDto(
        @SerialName("tag_name") val tagName: String = "",
        val draft: Boolean = false,
        val prerelease: Boolean = false,
        val body: String? = null,
        @SerialName("published_at") val publishedAt: String? = null,
        val assets: List<GitHubAssetDto> = emptyList()
    )

    @Serializable
    private data class GitHubAssetDto(
        val name: String = "",
        @SerialName("browser_download_url") val browserDownloadUrl: String = "",
        val size: Long = 0L
    )

    suspend fun fetchReleases(): Result<List<AppReleaseInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = openConnectionWithRedirects(RELEASES_API_URL, isJsonApi = true)
            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("GitHub API returned HTTP $code")
                }
                val rawBody = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val dtos = json.decodeFromString(ListSerializer(GitHubReleaseDto.serializer()), rawBody)
                dtos.mapNotNull { dto ->
                    if (dto.draft) return@mapNotNull null
                    val parsedVersion = AppVersion.parse(dto.tagName) ?: return@mapNotNull null
                    val apkAssets = dto.assets.mapNotNull { asset ->
                        if (asset.name.isBlank() || asset.browserDownloadUrl.isBlank()) null
                        else ApkAssetInfo(
                            name = asset.name,
                            downloadUrl = asset.browserDownloadUrl,
                            sizeBytes = asset.size
                        )
                    }
                    val chosenApk = ReleaseSelector.selectApkAsset(apkAssets, Build.SUPPORTED_ABIS)
                        ?: return@mapNotNull null
                    AppReleaseInfo(
                        tagName = dto.tagName,
                        version = parsedVersion,
                        isPreRelease = dto.prerelease || parsedVersion.isPreRelease,
                        releaseNotes = dto.body?.trim().orEmpty(),
                        publishedAt = dto.publishedAt.orEmpty(),
                        apkAsset = chosenApk
                    )
                }.sortedByDescending { it.version }
            } finally {
                connection.disconnect()
            }
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: AppReleaseInfo,
        onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, UPDATES_SUBDIR).apply { mkdirs() }
            val safeName = release.apkAsset.name.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val targetFile = File(updatesDir, "${safeTag}_$safeName")
            val partFile = File(updatesDir, "${safeTag}_$safeName.part")

            updatesDir.listFiles()?.forEach { existing ->
                if (existing.absolutePath != targetFile.absolutePath) {
                    existing.delete()
                }
            }

            if (targetFile.exists() && isValidApkFile(targetFile, release.apkAsset.sizeBytes)) {
                onProgress(targetFile.length(), targetFile.length())
                return@runCatching targetFile
            }
            targetFile.delete()

            val connection = openConnectionWithRedirects(release.apkAsset.downloadUrl, isJsonApi = false)
            try {
                val code = connection.responseCode
                if (code !in 200..299) {
                    error("APK download failed with HTTP $code")
                }
                val contentLength = connection.contentLengthLong.takeIf { it > 0L } ?: release.apkAsset.sizeBytes
                var totalRead = 0L
                connection.inputStream.use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            totalRead += read
                            onProgress(totalRead, contentLength)
                        }
                        output.flush()
                    }
                }
                if (!isValidApkFile(partFile, expectedSize = 0L)) {
                    partFile.delete()
                    error("Downloaded file is not a valid APK package")
                }
                if (!partFile.renameTo(targetFile)) {
                    partFile.copyTo(targetFile, overwrite = true)
                    partFile.delete()
                }
                targetFile
            } catch (t: Throwable) {
                partFile.delete()
                throw t
            } finally {
                connection.disconnect()
            }
        }
    }

    fun canInstallPackages(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun openConnectionWithRedirects(rawUrl: String, isJsonApi: Boolean): HttpURLConnection {
        var currentUrl = rawUrl
        repeat(MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = if (isJsonApi) 10_000 else 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "LabTrack-Android")
                if (isJsonApi) {
                    setRequestProperty("Accept", "application/vnd.github+json")
                }
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    error("Redirect without Location header")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects while requesting $rawUrl")
    }

    private fun isValidApkFile(file: File, expectedSize: Long): Boolean {
        if (!file.exists() || file.length() < 4L) return false
        if (expectedSize > 0L && file.length() != expectedSize) return false
        val header = ByteArray(2)
        FileInputStream(file).use { stream ->
            if (stream.read(header) != 2) return false
        }
        return header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
    }
}

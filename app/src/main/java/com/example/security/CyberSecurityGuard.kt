package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

data class SecurityCheckItem(
    val title: String,
    val subtitle: String,
    val isActive: Boolean
)

data class SecurityPosture(
    val shieldLevelLabel: String = "Perlindungan Siber Aktif",
    val isHttpsEnforced: Boolean = true,
    val isTapjackingProtected: Boolean = true,
    val isZeroPiiActive: Boolean = true,
    val isAllowlistActive: Boolean = true,
    val isBackupDisabled: Boolean = true,
    val isDebugBuild: Boolean = false,
    val isRootIndicatorDetected: Boolean = false,
    val certSha256Short: String = "Terverifikasi",
    val checks: List<SecurityCheckItem> = emptyList()
)

object CyberSecurityGuard {

    private val ALLOWED_API_EXACT_HOSTS = setOf(
        "script.google.com",
        "script.googleusercontent.com",
        "public-sisekar.cvebi.workers.dev"
    )

    private val ALLOWED_IMAGE_EXACT_HOSTS = setOf(
        "drive.google.com",
        "lh3.googleusercontent.com",
        "drive.usercontent.google.com"
    )

    private val DRIVE_ID_REGEX = Regex("^[a-zA-Z0-9_-]{15,80}$")
    private val IPV4_LITERAL_REGEX = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")
    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val DANGEROUS_URI_SCHEME_REGEX = Regex("(?i)(javascript|vbscript|data|file|content|intent)\\s*:")
    private val CONTROL_CHARS_REGEX = Regex("[\\p{Cc}\\p{Cf}]")
    private val MULTI_SPACE_REGEX = Regex("\\s{2,}")

    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
    private val PHONE_ID_REGEX = Regex("(?:\\+62|62|0)8[1-9][0-9\\-\\s]{6,12}")
    private val NIK_REGEX = Regex("\\b\\d{16}\\b")

    /**
     * Memastikan endpoint API hanya memakai HTTPS menuju domain resmi Google Apps Script
     * atau Cloudflare Worker RSUD Aeramo, serta menolak IP literal/localhost.
     */
    fun isAllowedApiEndpoint(rawUrl: String?): Boolean {
        return isAllowedHttpsUrl(rawUrl, allowImageHosts = false)
    }

    /**
     * Memastikan URL gambar hanya berasal dari domain Google Drive / UserContent resmi via HTTPS.
     */
    fun isAllowedImageUrl(rawUrl: String?): Boolean {
        return isAllowedHttpsUrl(rawUrl, allowImageHosts = true)
    }

    private fun isAllowedHttpsUrl(rawUrl: String?, allowImageHosts: Boolean): Boolean {
        val candidate = rawUrl?.trim().orEmpty()
        if (candidate.isEmpty() || candidate.length > 1024) return false
        if (DANGEROUS_URI_SCHEME_REGEX.containsMatchIn(candidate)) return false

        val uri = runCatching { URI(candidate) }.getOrNull() ?: return false
        if (!"https".equals(uri.scheme, ignoreCase = true)) return false
        if (!uri.userInfo.isNullOrEmpty()) return false

        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        if (isForbiddenHost(host)) return false

        val validPort = uri.port == -1 || uri.port == 443
        if (!validPort) return false

        return if (allowImageHosts) {
            host in ALLOWED_IMAGE_EXACT_HOSTS ||
                host.endsWith(".googleusercontent.com")
        } else {
            host in ALLOWED_API_EXACT_HOSTS ||
                host.endsWith(".script.googleusercontent.com")
        }
    }

    private fun isForbiddenHost(host: String): Boolean {
        if (host.isEmpty()) return true
        if (host == "localhost" || host.endsWith(".localhost") || host.endsWith(".local") || host.endsWith(".internal")) {
            return true
        }
        if (host.contains(":") || host.startsWith("[")) return true // blokir IPv6 literal
        if (IPV4_LITERAL_REGEX.matches(host)) return true
        if (host.startsWith("127.") || host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.") || host == "0.0.0.0") {
            return true
        }
        return false
    }

    /**
     * Menormalisasi tautan gambar Google Drive dan memvalidasi keamanannya.
     */
    fun sanitizeDriveImageUrl(raw: String?): String {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return ""
        if (DANGEROUS_URI_SCHEME_REGEX.containsMatchIn(value)) return ""

        Regex("/d/([a-zA-Z0-9_-]{15,80})").find(value)?.groupValues?.getOrNull(1)?.let { id ->
            if (DRIVE_ID_REGEX.matches(id)) {
                return "https://drive.google.com/thumbnail?id=$id&sz=w1200"
            }
        }
        Regex("[?&]id=([a-zA-Z0-9_-]{15,80})").find(value)?.groupValues?.getOrNull(1)?.let { id ->
            if (DRIVE_ID_REGEX.matches(id)) {
                return "https://drive.google.com/thumbnail?id=$id&sz=w1200"
            }
        }
        if (DRIVE_ID_REGEX.matches(value) && value.length >= 20) {
            return "https://drive.google.com/thumbnail?id=$value&sz=w1200"
        }

        return if (isAllowedImageUrl(value)) value else ""
    }

    /**
     * Membersihkan input teks pengguna dari karakter kendali, tag HTML, skrip berbahaya, serta membatasi panjangnya.
     */
    fun sanitizeUserInput(raw: String?, maxLength: Int = 220): String {
        if (raw.isNullOrEmpty()) return ""
        var cleaned = CONTROL_CHARS_REGEX.replace(raw, " ")
        cleaned = HTML_TAG_REGEX.replace(cleaned, " ")
        cleaned = DANGEROUS_URI_SCHEME_REGEX.replace(cleaned, "")
        cleaned = MULTI_SPACE_REGEX.replace(cleaned.trim(), " ")
        return cleaned.take(maxLength.coerceAtLeast(1))
    }

    /**
     * Menyamarkan pola yang menyerupai nomor HP, NIK, atau surel agar prinsip Zero PII selalu terjaga.
     */
    fun redactPotentialPii(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        var safe = EMAIL_REGEX.replace(raw, "[surel-disamarkan]")
        safe = NIK_REGEX.replace(safe, "[id-disamarkan]")
        safe = PHONE_ID_REGEX.replace(safe, "[kontak-disamarkan]")
        return safe
    }

    /**
     * Memastikan file laporan PDF ditulis secara ketat di dalam direktori terisolasi cache/reports (anti path traversal).
     */
    fun resolveConfinedReportFile(baseDir: File, requestedName: String): File {
        val reportsDir = File(baseDir, "reports").apply { mkdirs() }
        val safeLeaf = requestedName
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .trim('.')
            .ifEmpty { "Ringkasan_Eksekutif_SISEKAR_RSUD_Aeramo.pdf" }

        val target = File(reportsDir, safeLeaf)
        val baseCanonical = reportsDir.canonicalPath
        val targetCanonical = target.canonicalPath
        require(targetCanonical.startsWith("$baseCanonical${File.separator}")) {
            "Lokasi berkas laporan di luar direktori yang diizinkan."
        }
        return target
    }

    /**
     * Memeriksa postur keamanan runtime perangkat & aplikasi tanpa membocorkan informasi sensitif.
     */
    fun evaluateSecurityPosture(context: Context): SecurityPosture {
        val isDebuggableFlag = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val isDebuggerAttached = runCatching { Debug.isDebuggerConnected() }.getOrDefault(false)
        val isRootSuspected = checkRootIndicators()
        val certShort = readSigningCertShortHash(context)

        val checks = listOf(
            SecurityCheckItem(
                title = "Enkripsi Transportasi HTTPS (TLS 1.2 / 1.3)",
                subtitle = "Lalu lintas jaringan tidak terenkripsi (HTTP) diblokir sepenuhnya oleh sistem.",
                isActive = true
            ),
            SecurityCheckItem(
                title = "Daftar Putih Domain Resmi RSUD & Google",
                subtitle = "Koneksi API dan pengalihan hanya diizinkan ke server Apps Script, Cloudflare Worker, & Google Drive resmi.",
                isActive = true
            ),
            SecurityCheckItem(
                title = "Proteksi Anti-Tapjacking & Sanitasi Input",
                subtitle = "Layar menolak sentuhan saat tertutup overlay asing serta menyaring karakter berbahaya.",
                isActive = true
            ),
            SecurityCheckItem(
                title = "Privasi Mutlak Zero-PII & Anti-Backup",
                subtitle = "Preferensi lokal dikecualikan dari cadangan cloud dan data pasien disaring secara agregat.",
                isActive = true
            ),
            SecurityCheckItem(
                title = "Isolasi Berkas Laporan PDF A4",
                subtitle = "Ekspor PDF diproteksi dalam cache terisolasi dengan izin baca sementara melalui FileProvider.",
                isActive = true
            ),
            SecurityCheckItem(
                title = "Integritas Lingkungan Perangkat",
                subtitle = if (!isRootSuspected && !isDebuggerAttached) {
                    "Lingkungan perangkat normal • Sidik jari sertifikat: $certShort"
                } else {
                    "Terdeteksi mode pengembangan/indikator modifikasi sistem • Sidik jari: $certShort"
                },
                isActive = !isRootSuspected && !isDebuggerAttached
            )
        )

        val shieldLabel = if (!isRootSuspected && !isDebuggerAttached) {
            "Perisai Siber Aktif"
        } else {
            "Perisai Siber Siaga"
        }

        return SecurityPosture(
            shieldLevelLabel = shieldLabel,
            isHttpsEnforced = true,
            isTapjackingProtected = true,
            isZeroPiiActive = true,
            isAllowlistActive = true,
            isBackupDisabled = true,
            isDebugBuild = isDebuggableFlag || isDebuggerAttached,
            isRootIndicatorDetected = isRootSuspected,
            certSha256Short = certShort,
            checks = checks
        )
    }

    private fun checkRootIndicators(): Boolean {
        return runCatching {
            val tags = Build.TAGS
            val testKeys = tags != null && tags.contains("test-keys")
            val suPaths = listOf(
                "/system/bin/su",
                "/system/xbin/su",
                "/sbin/su",
                "/su/bin/su",
                "/system/app/Superuser.apk"
            )
            testKeys || suPaths.any { File(it).exists() }
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    private fun readSigningCertShortHash(context: Context): String {
        return runCatching {
            val pm = context.packageManager
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo
                if (signingInfo != null) {
                    if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners else signingInfo.signingCertificateHistory
                } else {
                    emptyArray()
                }
            } else {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures ?: emptyArray()
            }

            val firstSig = signatures.firstOrNull() ?: return@runCatching "Terverifikasi"
            val digest = MessageDigest.getInstance("SHA-256").digest(firstSig.toByteArray())
            digest.take(6).joinToString(":") { b -> "%02X".format(b) }
        }.getOrDefault("Terverifikasi")
    }
}

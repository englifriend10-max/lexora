package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

object SecurityUtils {
    private val random = SecureRandom()

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val combined = "$salt:$password".toByteArray(Charsets.UTF_8)
        val digest = md.digest(combined)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(input: String, salt: String, expectedHash: String): Boolean {
        val computed = hashPassword(input, salt)
        return MessageDigest.isEqual(
            computed.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun isSafeExternalUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
        return scheme in setOf("https", "http", "mailto", "tel", "whatsapp")
    }

    fun openSafeUrl(context: Context, rawUrl: String): Boolean {
        if (!isSafeExternalUrl(rawUrl)) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim())).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun generateCertificateId(studentId: Long): String {
        val year = SimpleDateFormat("yyyy", Locale.US).format(Date())
        val short = UUID.randomUUID().toString().replace("-", "").take(6).uppercase(Locale.US)
        return "LXR-$year-${studentId.toString().padStart(3, '0')}-$short"
    }

    fun copyMediaToAppStorage(
        context: Context,
        sourceUri: Uri,
        prefix: String,
        maxBytes: Long = 25L * 1024L * 1024L
    ): Result<String> = runCatching {
        val resolver = context.contentResolver
        val mime = resolver.getType(sourceUri).orEmpty()
        val ext = when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            mime.contains("mp4") -> "mp4"
            mime.contains("webm") -> "webm"
            mime.contains("quicktime") || mime.contains("mov") -> "mov"
            else -> "jpg"
        }
        val dir = File(context.filesDir, "media").apply { mkdirs() }
        val target = File(dir, "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.$ext")
        var totalRead = 0L
        resolver.openInputStream(sourceUri)?.use { input ->
            target.outputStream().use { output ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    totalRead += read
                    if (totalRead > maxBytes) {
                        target.delete()
                        error("File exceeds ${maxBytes / (1024 * 1024)} MB limit.")
                    }
                    output.write(buffer, 0, read)
                }
            }
        } ?: error("Unable to read selected file.")
        if (totalRead == 0L) {
            target.delete()
            error("Selected file is empty.")
        }
        Uri.fromFile(target).toString()
    }

    fun formatDate(millis: Long): String {
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.US)
        return fmt.format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
        return fmt.format(Date(millis))
    }

    fun formatDuration(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0) {
            "%02dh %02dm %02ds".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
}

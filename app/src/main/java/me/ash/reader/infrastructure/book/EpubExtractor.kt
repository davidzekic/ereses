package me.ash.reader.infrastructure.book

import java.io.File
import java.util.zip.ZipException
import java.util.zip.ZipFile
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

class EpubException(val reason: Reason) : Exception(reason.name) {
    enum class Reason {
        Invalid,
        Protected,
        TooLarge,
    }
}

/** Unpacks an EPUB, which is a zip, without trusting what it says about itself. */
object EpubExtractor {

    const val MAX_ENTRIES = 10_000
    const val MAX_BYTES = 500L * 1024 * 1024

    // Scrambled fonts are not copy protection; the text stays readable.
    private val fontObfuscation =
        setOf("http://www.idpf.org/2008/embedding", "http://ns.adobe.com/pdf/enc#RC")

    fun extract(epub: File, target: File, maxBytes: Long = MAX_BYTES) {
        try {
            ZipFile(epub).use { zip ->
                if (zip.size() > MAX_ENTRIES) throw EpubException(EpubException.Reason.TooLarge)
                target.mkdirs()
                var total = 0L
                val buffer = ByteArray(64 * 1024)
                for (entry in zip.entries()) {
                    val file = File(target, entry.name)
                    if (!file.isInside(target)) throw EpubException(EpubException.Reason.Invalid)
                    if (entry.isDirectory) {
                        file.mkdirs()
                        continue
                    }
                    file.parentFile?.mkdirs()
                    zip.getInputStream(entry).use { input ->
                        file.outputStream().use { output ->
                            while (true) {
                                val read = input.read(buffer)
                                if (read < 0) break
                                // Counted as unpacked, since the sizes in the header can lie.
                                total += read
                                if (total > maxBytes) {
                                    throw EpubException(EpubException.Reason.TooLarge)
                                }
                                output.write(buffer, 0, read)
                            }
                        }
                    }
                }
            }
        } catch (e: ZipException) {
            throw EpubException(EpubException.Reason.Invalid)
        }
        if (isProtected(target)) throw EpubException(EpubException.Reason.Protected)
    }

    private fun isProtected(root: File): Boolean {
        val encryption = File(root, "META-INF/encryption.xml")
        if (!encryption.isFile) return false
        return encryption
            .inputStream()
            .use { Jsoup.parse(it, null, "", Parser.xmlParser()) }
            .allElements
            .filter { it.tagName().substringAfter(':') == "EncryptionMethod" }
            .any { it.attr("Algorithm") !in fontObfuscation }
    }
}

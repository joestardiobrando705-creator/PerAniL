package com.watchlog.android.export

import android.content.Context
import android.graphics.*
import com.watchlog.android.data.local.AnimeEntryEntity
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ArchiveExporter {
    fun renderWrapCardPng(
        context: Context,
        username: String,
        periodLabel: String,
        totalTitles: Int,
        episodes: Int,
        meanScore10: Double,
        accentColorInt: Int
    ): File {
        val width = 1080
        val height = 1600
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), Color.parseColor("#0B0E14"), Color.parseColor("#151A24"), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 68f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(username, 72f, 220f, titlePaint)

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColorInt
            textSize = 148f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(totalTitles.toString(), 72f, 440f, accentPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 36f
        }
        canvas.drawText("$periodLabel · $episodes eps · Mean ${String.format("%.1f", meanScore10)}/10", 72f, 510f, subPaint)

        val outFile = File(context.cacheDir, "watchlog_wrap_card.png")
        FileOutputStream(outFile).use { fos -> bmp.compress(Bitmap.CompressFormat.PNG, 100, fos) }
        return outFile
    }

    fun writeArchiveZip(context: Context, entries: List<AnimeEntryEntity>, jsonArchive: String): File {
        val outFile = File(context.cacheDir, "My_Anime_Archive.zip")
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            zos.putNextEntry(ZipEntry("My Anime Archive/archive.json"))
            zos.write(jsonArchive.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
            val meta = "entries=${entries.size}\nexportedBy=WatchlogAndroid\n"
            zos.putNextEntry(ZipEntry("My Anime Archive/manifest.txt"))
            zos.write(meta.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return outFile
    }
}

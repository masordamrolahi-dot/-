package com.example.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.Base64
import java.io.ByteArrayOutputStream

enum class SampleImageType(val displayName: String, val farsiName: String, val promptContext: String) {
    CHEST_XRAY("Chest X-Ray", "رادیوگرافی قفسه سینه", "Chest X-Ray showing lung fields and cardiac silhouette"),
    BRAIN_MRI("Brain MRI", "ام‌آر‌آی مغز", "Brain MRI sagittal view showing cerebral cortex and ventricles"),
    KNEE_XRAY("Knee X-Ray", "رادیوگرافی مفصل زانو", "Knee joint X-Ray showing femur and tibia bone alignment"),
    SKIN_LESION("Skin Lesion", "ضایعه پوستی", "Dermatological photo of a hyperpigmented skin lesion")
}

object SampleImageGenerator {
    fun generateSampleBitmap(type: SampleImageType): Bitmap {
        val width = 300
        val height = 300
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()

        // Background
        paint.color = Color.BLACK
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Draw medical grid style (dark blue grid)
        paint.color = Color.parseColor("#0F172A")
        paint.strokeWidth = 1f
        for (i in 0..width step 25) {
            canvas.drawLine(i.toFloat(), 0f, i.toFloat(), height.toFloat(), paint)
            canvas.drawLine(0f, i.toFloat(), width.toFloat(), i.toFloat(), paint)
        }

        paint.isAntiAlias = true
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f

        when (type) {
            SampleImageType.CHEST_XRAY -> {
                // Rib cage lungs (left/right ovals)
                paint.color = Color.parseColor("#475569")
                canvas.drawOval(RectF(30f, 60f, 130f, 240f), paint)
                canvas.drawOval(RectF(170f, 60f, 270f, 240f), paint)

                // Spine column
                paint.color = Color.parseColor("#E2E8F0")
                paint.strokeWidth = 6f
                canvas.drawLine(150f, 30f, 150f, 270f, paint)

                // Rib horizontal bones
                paint.strokeWidth = 2f
                paint.color = Color.parseColor("#94A3B8")
                for (y in 90..220 step 25) {
                    canvas.drawLine(45f, y.toFloat(), 125f, (y + 12).toFloat(), paint)
                    canvas.drawLine(255f, y.toFloat(), 175f, (y + 12).toFloat(), paint)
                }

                // Heart silhouette (central left)
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#334155")
                canvas.drawOval(RectF(115f, 140f, 175f, 210f), paint)
            }
            SampleImageType.BRAIN_MRI -> {
                // Outer Skull bone
                paint.color = Color.parseColor("#F1F5F9")
                paint.strokeWidth = 4f
                canvas.drawOval(RectF(50f, 40f, 250f, 260f), paint)

                // Brain layers
                paint.color = Color.parseColor("#64748B")
                paint.strokeWidth = 3f
                paint.style = Paint.Style.STROKE
                canvas.drawOval(RectF(65f, 55f, 235f, 245f), paint)

                // Central ventricles (butterfly-like)
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#1E293B")
                canvas.drawOval(RectF(120f, 120f, 145f, 170f), paint)
                canvas.drawOval(RectF(155f, 120f, 180f, 170f), paint)

                // Brain textures
                paint.color = Color.parseColor("#475569")
                paint.strokeWidth = 2f
                paint.style = Paint.Style.STROKE
                for (i in 75..215 step 30) {
                    canvas.drawArc(RectF(80f, 70f, 220f, 230f), i.toFloat(), 15f, false, paint)
                }
            }
            SampleImageType.KNEE_XRAY -> {
                paint.style = Paint.Style.FILL
                // Femur (top bone stem)
                paint.color = Color.parseColor("#E2E8F0")
                canvas.drawRoundRect(RectF(110f, 25f, 190f, 135f), 20f, 20f, paint)

                // Tibia (bottom bone stem)
                canvas.drawRoundRect(RectF(105f, 165f, 195f, 275f), 15f, 15f, paint)

                // Patella bone (kneecap knee outline)
                paint.color = Color.parseColor("#94A3B8")
                canvas.drawCircle(210f, 150f, 220f - 200f, paint)

                // Joint lines showing cartilage spacing
                paint.color = Color.parseColor("#38BDF8") // cyan-400
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                canvas.drawLine(100f, 150f, 200f, 150f, paint)
            }
            SampleImageType.SKIN_LESION -> {
                // Healthy surrounding skin
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#FDBA74") // orange-200
                canvas.drawOval(RectF(30f, 30f, 270f, 270f), paint)

                // Irregular pigmented lesion tumor outline (dark brown/red)
                paint.color = Color.parseColor("#451A03") // brown-950
                canvas.drawOval(RectF(100f, 100f, 205f, 195f), paint)

                paint.color = Color.parseColor("#78350F") // brown-900
                canvas.drawOval(RectF(110f, 110f, 175f, 180f), paint)

                // Red inflamed border
                paint.style = Paint.Style.STROKE
                paint.color = Color.parseColor("#EF4444")
                paint.strokeWidth = 2f
                canvas.drawOval(RectF(92f, 92f, 212f, 202f), paint)
            }
        }

        // Add visual text tag overlay "SIMORGAN SCAN"
        paint.color = Color.parseColor("#F59E0B") // Golden amber
        paint.style = Paint.Style.FILL
        paint.textSize = 15f
        paint.isFakeBoldText = true
        canvas.drawText("SIMORGAN-LABS", 40f, 280f, paint)

        return bitmap
    }

    fun getBase64Image(type: SampleImageType): String {
        val bitmap = generateSampleBitmap(type)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }
}

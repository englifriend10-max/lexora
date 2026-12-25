package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StudentEntity
import com.example.ui.components.EditorialCard
import com.example.ui.components.LexoraLogoLockup
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraTopBar
import com.example.ui.theme.CertGoldDeep
import com.example.ui.theme.CertGoldLight
import com.example.ui.theme.CertGoldMid
import com.example.ui.theme.CertHairline
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraBorderLavender
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraSoftGrey
import com.example.ui.theme.LexoraWhite
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.util.PdfGenerator
import com.example.util.SecurityUtils
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CertificateScreen(
    student: StudentEntity,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val certDate = SecurityUtils.formatDate(
        if (student.examCompletedAt > 0L) student.examCompletedAt else System.currentTimeMillis()
    )
    val verifiedId = student.certificateId.ifBlank { "PENDING" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraSoftGrey)
            .navigationBarsPadding()
    ) {
        LexoraTopBar(
            title = "Achievement Certificate",
            subtitle = "Verified database record",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Landscape Achievement Certificate Canvas (White/Transparent, golden waves, gold seal, logo, digitized signature)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.414f)
                    .shadow(8.dp, RoundedCornerShape(12.dp)),
                color = LexoraWhite,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CertHairline)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val scale = (maxWidth.value / 420f).coerceIn(0.68f, 1.8f)

                    // Golden wave ribbons along left side
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val fillWave = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(w * 0.16f, 0f)
                            cubicTo(w * 0.06f, h * 0.28f, w * 0.18f, h * 0.62f, w * 0.28f, h)
                            lineTo(w * 0.15f, h)
                            cubicTo(w * 0.07f, h * 0.72f, 0f, h * 0.40f, 0f, h * 0.16f)
                            close()
                        }
                        drawPath(
                            path = fillWave,
                            brush = Brush.verticalGradient(
                                colors = listOf(CertGoldDeep.copy(alpha = 0.45f), CertGoldMid.copy(alpha = 0.42f), CertGoldLight.copy(alpha = 0.5f))
                            )
                        )
                        for (i in 0 until 6) {
                            val offset = i * (w * 0.0085f)
                            val ribbon = Path().apply {
                                moveTo(w * 0.13f - offset * 0.5f, 0f)
                                cubicTo(-w * 0.02f + offset, h * 0.30f, w * 0.22f - offset * 0.4f, h * 0.64f, w * 0.27f + offset * 0.35f, h)
                            }
                            drawPath(
                                path = ribbon,
                                color = CertGoldDeep.copy(alpha = 0.62f),
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }

                    // Gold Seal bottom right
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = (14 * scale).dp, bottom = (14 * scale).dp)
                            .size((54 * scale).dp)
                    ) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f
                        val path = Path()
                        val teeth = 32
                        for (i in 0 until teeth * 2) {
                            val rad = if (i % 2 == 0) r else r * 0.90f
                            val ang = Math.toRadians((i * 360.0) / (teeth * 2))
                            val x = cx + (rad * cos(ang)).toFloat()
                            val y = cy + (rad * sin(ang)).toFloat()
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        drawPath(
                            path = path,
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFCE79A), CertGoldMid, CertGoldDeep),
                                center = Offset(cx * 0.8f, cy * 0.8f),
                                radius = r * 1.4f
                            )
                        )
                        drawCircle(
                            color = CertGoldDeep,
                            radius = r * 0.72f,
                            style = Stroke(width = 1.2f)
                        )
                    }

                    // Main Certificate Typography Column
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .padding(
                                start = (maxWidth * 0.20f),
                                end = (16 * scale).dp,
                                top = (14 * scale).dp,
                                bottom = (14 * scale).dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Brand Logo + Wordmark
                        LexoraLogoLockup(
                            iconSize = (18 * scale).dp,
                            fontSizeSp = 13f * scale
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "CERTIFICATE",
                                fontFamily = FrauncesFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (20 * scale).sp,
                                letterSpacing = (2.8 * scale).sp,
                                color = LexoraInk
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = (2 * scale).dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.width((32 * scale).dp), color = CertHairline)
                                Text(
                                    text = "OF ACHIEVEMENT",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = (7 * scale).sp,
                                    letterSpacing = (1.6 * scale).sp,
                                    color = LexoraInk
                                )
                                HorizontalDivider(modifier = Modifier.width((32 * scale).dp), color = CertHairline)
                            }
                        }

                        // Verified Student Name
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = student.name,
                                fontFamily = FrauncesFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Medium,
                                fontSize = (21 * scale).sp,
                                color = LexoraInk,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            HorizontalDivider(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .padding(vertical = (3 * scale).dp),
                                color = CertHairline
                            )
                            Text(
                                text = "has completed the 30-Day English Grammar Course",
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = (7.2 * scale).sp,
                                color = LexoraInkMuted,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Score: ${student.examScorePercent}%  ·  ID: $verifiedId",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = (6.5 * scale).sp,
                                color = LexoraPrimaryPurple,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Date + Authorized Digitized Signature row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = (54 * scale).dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = certDate,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = (6.5 * scale).sp,
                                    color = LexoraInk
                                )
                                HorizontalDivider(modifier = Modifier.width((58 * scale).dp).padding(vertical = 2.dp), color = CertHairline)
                                Text(
                                    text = "DATE",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = (5.8 * scale).sp,
                                    letterSpacing = 1.sp,
                                    color = LexoraInkMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    painter = painterResource(R.drawable.lexora_signature),
                                    contentDescription = stringResource(R.string.signature_content_description),
                                    modifier = Modifier
                                        .width((68 * scale).dp)
                                        .height((28 * scale).dp),
                                    contentScale = ContentScale.Fit
                                )
                                HorizontalDivider(modifier = Modifier.width((78 * scale).dp).padding(vertical = 2.dp), color = CertHairline)
                                Text(
                                    text = "AUTHORIZED SIGNATURE",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = (5.5 * scale).sp,
                                    letterSpacing = 0.8.sp,
                                    color = LexoraInkMuted
                                )
                            }
                        }
                    }
                }
            }

            // Export PDF Action
            LexoraPrimaryButton(
                text = "Export Landscape PDF",
                onClick = {
                    PdfGenerator.generateAndShareCertificatePdf(
                        context = context,
                        studentName = student.name,
                        scorePercent = student.examScorePercent,
                        certificateId = verifiedId,
                        dateText = certDate
                    ).onSuccess {
                        onNotify("Landscape PDF certificate ready to save or share.")
                    }.onFailure {
                        onNotify(it.message ?: "Failed to export certificate PDF.")
                    }
                },
                icon = Icons.Filled.Download,
                modifier = Modifier.fillMaxWidth(),
                testTag = "export_certificate_pdf_button"
            )

            // Verified Record Card
            EditorialCard(containerColor = LexoraWhite, borderColor = LexoraBorder) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Verified, null, tint = LexoraPrimaryPurple, modifier = Modifier.size(18.dp))
                        Text("VERIFIED RECORD DETAILS", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    }
                    RecordRow("Recipient", student.name)
                    RecordRow("Course", "30-Day English Grammar Course")
                    RecordRow("Verified Mark", "${student.examScorePercent}%")
                    RecordRow("Certificate ID", verifiedId)
                    RecordRow("Issued On", certDate)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LexoraLavender, RoundedCornerShape(10.dp))
                            .border(1.dp, LexoraBorderLavender, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Every field above is read directly from your verified course record and embedded identically into the exported landscape PDF.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LexoraInkMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
        Text(value, style = MaterialTheme.typography.titleSmall, color = LexoraInk)
    }
}

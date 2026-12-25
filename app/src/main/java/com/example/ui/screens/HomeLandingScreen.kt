package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LessonDayEntity
import com.example.ui.components.EditorialCard
import com.example.ui.components.LexoraLogoLockup
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraSecondaryButton
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LexoraAccentLavender
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraBorderLavender
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraSecondaryPurple
import com.example.ui.theme.LexoraSoftGrey
import com.example.ui.theme.LexoraWhite
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusGreenBorder
import com.example.ui.theme.StatusGreenText
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedBorder
import com.example.ui.theme.StatusRedText

@Composable
fun HomeLandingScreen(
    lessonDays: List<LessonDayEntity>,
    onStartClick: () -> Unit,
    onGetPasswordClick: () -> Unit,
    onAdminFooterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val groupedPhases = remember(lessonDays) {
        lessonDays.groupBy { it.phaseNumber }.toSortedMap()
    }
    var expandedPhase by remember { mutableStateOf<Int?>(1) }
    var miniQuizChoice by remember { mutableIntStateOf(-1) }

    // Smooth reading progress bar linked to scroll position
    val scrollProgress by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount.coerceAtLeast(1)
            val first = listState.firstVisibleItemIndex
            val fraction = (first.toFloat() / (total - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            fraction
        }
    }
    val animatedScrollProgress by animateFloatAsState(
        targetValue = scrollProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "landing_scroll_progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LexoraWhite)
    ) {
        // Persistent Top Navigation Bar with Lexora Logo & Name + Start CTA
        Surface(
            color = LexoraWhite,
            shadowElevation = if (animatedScrollProgress > 0.02f) 2.dp else 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LexoraLogoLockup(iconSize = 28.dp, fontSizeSp = 22f)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = LexoraPrimaryPurple,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onStartClick)
                            .testTag("home_topbar_start_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.cta_start),
                                style = MaterialTheme.typography.labelLarge,
                                color = LexoraWhite
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = LexoraWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(LexoraBorder.copy(alpha = 0.7f))
                ) {
                    if (animatedScrollProgress > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedScrollProgress)
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(LexoraPrimaryPurple, LexoraSecondaryPurple)
                                    )
                                )
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            // GRAND EDITORIAL HERO — Large Logo & Course Name prominently ABOVE the Tagline
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    LexoraLavender.copy(alpha = 0.82f),
                                    LexoraWhite
                                )
                            )
                        )
                        .drawBehind {
                            // Subtle architectural radial lavender aura behind the hero logo
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        LexoraAccentLavender.copy(alpha = 0.28f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.24f),
                                    radius = size.width * 0.62f
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.24f),
                                radius = size.width * 0.62f
                            )
                            // Delicate hairline arc frame for editorial depth
                            drawCircle(
                                color = LexoraBorderLavender.copy(alpha = 0.5f),
                                radius = size.width * 0.56f,
                                center = Offset(size.width * 0.5f, -size.height * 0.16f),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Subtle edition pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(LexoraWhite)
                                .border(1.dp, LexoraBorderLavender, RoundedCornerShape(999.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "A1 → C2 · STRUCTURED MASTERY",
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 1.3.sp,
                                color = LexoraPrimaryPurple
                            )
                        }

                        Spacer(Modifier.height(26.dp))

                        // LARGE SUPPLIED LEXORA LOGO + WORDMARK (centered hero centerpiece)
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = LexoraWhite,
                            border = BorderStroke(1.dp, LexoraBorderLavender.copy(alpha = 0.85f)),
                            shadowElevation = 6.dp
                        ) {
                            Box(
                                modifier = Modifier.padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.lexora_mark),
                                    contentDescription = stringResource(R.string.logo_content_description),
                                    modifier = Modifier.size(72.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = "lexora",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            letterSpacing = (-1.4).sp,
                            color = LexoraPrimaryPurple
                        )

                        Spacer(Modifier.height(10.dp))

                        // LARGE, PROMINENT COURSE NAME — directly ABOVE the Tagline
                        Text(
                            text = stringResource(R.string.course_title),
                            fontFamily = FrauncesFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 30.sp,
                            lineHeight = 36.sp,
                            letterSpacing = (-0.6).sp,
                            color = LexoraInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(14.dp))

                        // Hairline divider separating Course Name from Tagline
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.width(36.dp),
                                thickness = 1.dp,
                                color = LexoraAccentLavender
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(LexoraPrimaryPurple)
                            )
                            HorizontalDivider(
                                modifier = Modifier.width(36.dp),
                                thickness = 1.dp,
                                color = LexoraAccentLavender
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        // TAGLINE (positioned cleanly beneath the large logo & course name)
                        Text(
                            text = stringResource(R.string.brand_tagline),
                            style = MaterialTheme.typography.headlineMedium,
                            fontStyle = FontStyle.Italic,
                            color = LexoraPrimaryPurple,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = "One disciplined lesson every 24 hours—from SVO sentence foundations to C2 syntax, pairing calm study notes, teacher-style corrections, and a verified certificate.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = LexoraInkMuted,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(28.dp))

                        LexoraPrimaryButton(
                            text = stringResource(R.string.cta_start),
                            onClick = onStartClick,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "landing_start_button"
                        )
                        Spacer(Modifier.height(12.dp))
                        LexoraSecondaryButton(
                            text = stringResource(R.string.cta_get_password),
                            onClick = onGetPasswordClick,
                            icon = Icons.Filled.Key,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "landing_get_password_button"
                        )
                    }
                }
            }

            // Metric Strip
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorialStatChip("30", "Daily Lessons", modifier = Modifier.weight(1f))
                    EditorialStatChip("5", "Core Phases", modifier = Modifier.weight(1f))
                    EditorialStatChip("A1–C2", "CEFR Span", modifier = Modifier.weight(1f))
                }
            }

            // Horizontal CEFR Mastery Track
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 6.dp)
                ) {
                    Text(
                        text = "CEFR PROGRESSION TRACK",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.4.sp,
                        color = LexoraPrimaryPurple,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    val cefrStages = listOf(
                        Triple("A1–A2", "Foundations", "SVO, Be-family & core auxiliaries"),
                        Triple("B1", "Structure", "Pronouns, adjectives & passive voice"),
                        Triple("B2", "Nuance", "Conditionals, moods & complex clauses"),
                        Triple("C1", "Precision", "Inversion, clefts & cohesion flow"),
                        Triple("C2", "Command", "Register atlas & diagnostic finish")
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(cefrStages) { (level, title, desc) ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = LexoraWhite,
                                border = BorderStroke(1.dp, LexoraBorder),
                                modifier = Modifier.width(178.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(LexoraLavender)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = level,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LexoraPrimaryPurple
                                        )
                                    }
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LexoraInk
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LexoraInkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hairline Rhythm Diagram (3-Step Editorial Method)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp)
                ) {
                    Text(
                        text = "HOW IT WORKS",
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 1.4.sp,
                        color = LexoraPrimaryPurple
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Calm, Deliberate Daily Cadence",
                        style = MaterialTheme.typography.headlineLarge,
                        color = LexoraInk
                    )
                    Spacer(Modifier.height(14.dp))

                    val steps = listOf(
                        Triple("01", "24-Hour Drip Discipline", "Day 1 opens immediately. Days 2–30 unlock every 24 hours so every grammar rule settles deeply before the next arrives."),
                        Triple("02", "Class + AI Tutor + Worksheet", "Read calm desk notes, ask the day-scoped grammar tutor, and sharpen fluency with instant teacher-style corrections."),
                        Triple("03", "Timed Exam & Certificate", "Once Day 30 finishes, pass the timed Final Exam (30% threshold) to unlock your landscape verified PDF certificate.")
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(LexoraSoftGrey)
                            .border(1.dp, LexoraBorder, RoundedCornerShape(22.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        steps.forEachIndexed { idx, (num, title, desc) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .drawBehind {
                                            if (idx < steps.lastIndex) {
                                                drawLine(
                                                    color = LexoraAccentLavender,
                                                    start = Offset(size.width / 2f, size.height),
                                                    end = Offset(size.width / 2f, size.height + 54.dp.toPx()),
                                                    strokeWidth = 1.5.dp.toPx()
                                                )
                                            }
                                        }
                                        .clip(CircleShape)
                                        .background(LexoraWhite)
                                        .border(1.2.dp, LexoraBorderLavender, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = num,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LexoraPrimaryPurple
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium, color = LexoraInk)
                                    Spacer(Modifier.height(4.dp))
                                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = LexoraInkMuted)
                                }
                            }
                        }
                    }
                }
            }

            // Interactive "Peek Inside a Lesson" Micro-Quiz Card (makes scrolling genuinely tactile!)
            item {
                val options = listOf(
                    "Despite of the rain, we began on time.",
                    "Despite the rain, we began on time.",
                    "Although the rain, we began on time."
                )
                val correctIdx = 1

                Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = LexoraLavender.copy(alpha = 0.6f),
                        border = BorderStroke(1.2.dp, LexoraBorderLavender),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = LexoraPrimaryPurple, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "TRY A 5-SECOND LESSON CHECK · DAY 10",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LexoraPrimaryPurple
                                )
                            }
                            Text(
                                text = "Which sentence is spotless, publication-ready English?",
                                style = MaterialTheme.typography.headlineMedium,
                                color = LexoraInk
                            )
                            options.forEachIndexed { idx, opt ->
                                val selected = miniQuizChoice == idx
                                val revealed = miniQuizChoice != -1
                                val isRight = revealed && idx == correctIdx
                                val isWrong = selected && idx != correctIdx

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            when {
                                                isRight -> StatusGreenBg
                                                isWrong -> StatusRedBg
                                                else -> LexoraWhite
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            when {
                                                isRight -> StatusGreenBorder
                                                isWrong -> StatusRedBorder
                                                else -> LexoraBorder
                                            },
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { miniQuizChoice = idx }
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = ('A' + idx).toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = when {
                                            isRight -> StatusGreenText
                                            isWrong -> StatusRedText
                                            else -> LexoraPrimaryPurple
                                        }
                                    )
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LexoraInk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isRight) {
                                        Icon(Icons.Filled.CheckCircle, "Correct", tint = StatusGreenText, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            AnimatedVisibility(visible = miniQuizChoice != -1) {
                                Text(
                                    text = if (miniQuizChoice == correctIdx) {
                                        "Spot-on! 'Despite' takes a noun phrase directly with no 'of', while 'although' introduces a full clause."
                                    } else {
                                        "Close! Remember the golden rule from Day 10: 'Despite' never takes 'of', and 'although' requires a subject + verb. Option B is clean."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LexoraInkMuted
                                )
                            }
                        }
                    }
                }
            }

            // Inside the Studio — Asymmetric Feature Highlights
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("INSIDE LEXORA", style = MaterialTheme.typography.labelSmall, letterSpacing = 1.4.sp, color = LexoraPrimaryPurple)
                    Text("Built Like a Private Grammar Studio", style = MaterialTheme.typography.headlineLarge, color = LexoraInk)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StudioHighlightCard(
                            icon = Icons.Filled.School,
                            title = "Veteran AI Tutor",
                            body = "Day-scoped guidance modeled on a calm 50-year grammar teacher.",
                            modifier = Modifier.weight(1f)
                        )
                        StudioHighlightCard(
                            icon = Icons.Filled.Schedule,
                            title = "Structured Pace",
                            body = "Automatic 24h drip unlocks keep retention steady without overwhelm.",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Interactive 5-Phase / 30-Day Curriculum Preview
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 6.dp, bottom = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = LexoraPrimaryPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "CURRICULUM PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                            color = LexoraPrimaryPurple
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Five Phases to Fluent Precision",
                        style = MaterialTheme.typography.headlineLarge,
                        color = LexoraInk
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tap any phase below to explore its exact daily syllabus and CEFR span.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LexoraInkMuted
                    )
                }
            }

            groupedPhases.forEach { (phaseNum, days) ->
                item(key = "phase_$phaseNum") {
                    val isExpanded = expandedPhase == phaseNum
                    val phaseTitle = days.firstOrNull()?.phaseTitle.orEmpty()
                    val firstDay = days.minOfOrNull { it.dayNumber } ?: 1
                    val lastDay = days.maxOfOrNull { it.dayNumber } ?: 30

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isExpanded) LexoraLavender.copy(alpha = 0.55f) else LexoraWhite,
                        border = BorderStroke(
                            if (isExpanded) 1.3.dp else 1.dp,
                            if (isExpanded) LexoraBorderLavender else LexoraBorder
                        )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedPhase = if (isExpanded) null else phaseNum
                                    }
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                                    .testTag("curriculum_phase_$phaseNum"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isExpanded) LexoraPrimaryPurple else LexoraLavender)
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "P$phaseNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isExpanded) LexoraWhite else LexoraPrimaryPurple
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = phaseTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LexoraInk
                                    )
                                    Text(
                                        text = "Days $firstDay–$lastDay · ${days.size} lessons",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LexoraInkMuted
                                    )
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (isExpanded) "Collapse phase" else "Expand phase",
                                    tint = LexoraPrimaryPurple
                                )
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 18.dp, end = 18.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    HorizontalDivider(color = LexoraBorderLavender.copy(alpha = 0.7f))
                                    days.forEach { d ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = "D${d.dayNumber.toString().padStart(2, '0')}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LexoraPrimaryPurple,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(LexoraWhite)
                                                    .border(1.dp, LexoraBorderLavender, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = d.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = LexoraInk
                                                )
                                                Text(
                                                    text = "[${d.cefrRange}] ${d.summary}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = LexoraInkMuted,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Closing Certificate Showcase Band (Miniature Preview of Real Landscape Golden-Wave Certificate)
            item {
                Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)) {
                    EditorialCard(
                        containerColor = LexoraLavender,
                        borderColor = LexoraBorderLavender,
                        padding = PaddingValues(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Verified, null, tint = LexoraPrimaryPurple, modifier = Modifier.size(22.dp))
                                Text(
                                    text = "VERIFIED ACHIEVEMENT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LexoraPrimaryPurple
                                )
                            }
                            Text(
                                text = "Earn a Certificate Worth Framing",
                                style = MaterialTheme.typography.headlineMedium,
                                color = LexoraInk
                            )
                            Text(
                                text = "Every landscape PDF pulls your verified Name, Final Exam score, Certificate ID, and date straight from course records—sealed with your authorized signature.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LexoraInkMuted
                            )
                            LexoraPrimaryButton(
                                text = "Begin Your 30 Days",
                                onClick = onStartClick,
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "closing_start_button"
                            )
                        }
                    }
                }
            }

            // Subtle Footer & Low-Visibility Admin Trigger
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = LexoraBorder)
                    Spacer(Modifier.height(8.dp))
                    LexoraLogoLockup(iconSize = 24.dp, fontSizeSp = 19f)
                    Text(
                        text = stringResource(R.string.course_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = LexoraInk
                    )
                    Text(
                        text = stringResource(R.string.brand_sub_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = LexoraInkMuted
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onAdminFooterClick)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("footer_admin_trigger"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = "Admin portal",
                            tint = LexoraInkMuted.copy(alpha = 0.65f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.footer_admin),
                            style = MaterialTheme.typography.labelMedium,
                            color = LexoraInkMuted.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioHighlightCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = LexoraWhite,
        border = BorderStroke(1.dp, LexoraBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LexoraLavender),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = LexoraPrimaryPurple, modifier = Modifier.size(20.dp))
            }
            Text(title, style = MaterialTheme.typography.titleSmall, color = LexoraInk)
            Text(body, style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
        }
    }
}

@Composable
private fun EditorialStatChip(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(LexoraWhite)
            .border(1.dp, LexoraBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = LexoraPrimaryPurple
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = LexoraInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

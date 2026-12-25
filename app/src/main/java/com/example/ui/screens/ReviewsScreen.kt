package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ReviewEntity
import com.example.data.repository.LexoraRepository
import com.example.ui.components.EditorialCard
import com.example.ui.components.LexoraPrimaryButton
import com.example.ui.components.LexoraSecondaryButton
import com.example.ui.theme.CertGoldMid
import com.example.ui.theme.LexoraBorder
import com.example.ui.theme.LexoraBorderLavender
import com.example.ui.theme.LexoraInk
import com.example.ui.theme.LexoraInkMuted
import com.example.ui.theme.LexoraLavender
import com.example.ui.theme.LexoraPrimaryPurple
import com.example.ui.theme.LexoraSoftGrey
import com.example.ui.theme.LexoraWhite
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.StatusRedBorder
import com.example.ui.theme.StatusRedText
import com.example.util.SecurityUtils

@Composable
fun ReviewsScreen(
    reviews: List<ReviewEntity>,
    userReviewCount: Int,
    defaultAuthorName: String,
    onSubmitReview: (String, Int, String, Uri?, String, (Result<Unit>) -> Unit) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var authorName by remember(defaultAuthorName) { mutableStateOf(defaultAuthorName) }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var selectedMediaType by remember { mutableStateOf("NONE") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    val remaining = (LexoraRepository.MAX_REVIEWS_PER_ACCOUNT - userReviewCount).coerceAtLeast(0)
    val quotaReached = remaining <= 0

    // Zero-permission Android Photo Picker supporting image and video
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            selectedMediaUri = uri
            selectedMediaType = if (mime.startsWith("video")) "VIDEO" else "IMAGE"
        }
    }

    val averageRating = remember(reviews) {
        if (reviews.isEmpty()) 0.0 else reviews.map { it.rating }.average()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LexoraWhite)
            .statusBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("COMMUNITY", style = MaterialTheme.typography.labelSmall, color = LexoraPrimaryPurple)
                    Text("Reviews & Comments", style = MaterialTheme.typography.headlineLarge, color = LexoraInk)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(LexoraLavender)
                        .border(1.dp, LexoraBorderLavender, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Star, null, tint = CertGoldMid, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (reviews.isEmpty()) "—" else "%.1f".format(averageRating),
                            style = MaterialTheme.typography.titleSmall,
                            color = LexoraInk
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Verified learner stories from the 30-Day English Grammar Course. Quota: $userReviewCount / ${LexoraRepository.MAX_REVIEWS_PER_ACCOUNT} reviews submitted on this account.",
                style = MaterialTheme.typography.bodySmall,
                color = LexoraInkMuted
            )
        }

        // Composer Card
        item {
            EditorialCard(
                containerColor = LexoraLavender.copy(alpha = 0.4f),
                borderColor = LexoraBorderLavender
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Share Your Experience", style = MaterialTheme.typography.titleMedium, color = LexoraInk)
                        Text(
                            text = "$remaining left",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (quotaReached) StatusRedText else LexoraPrimaryPurple
                        )
                    }

                    // 1–5 Star Rating Selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            IconButton(
                                onClick = { if (!quotaReached) rating = star },
                                modifier = Modifier.testTag("review_star_$star")
                            ) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "Rate $star stars",
                                    tint = if (star <= rating) CertGoldMid else LexoraInkMuted,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        Text("$rating / 5", style = MaterialTheme.typography.labelLarge, color = LexoraInk)
                    }

                    OutlinedTextField(
                        value = authorName,
                        onValueChange = { authorName = it },
                        label = { Text("Your Name") },
                        enabled = !quotaReached,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_author_input")
                    )

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it; errorMsg = null },
                        label = { Text("Comment") },
                        placeholder = { Text("What improved most in your English grammar?") },
                        enabled = !quotaReached,
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        colors = lexoraFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("review_comment_input")
                    )

                    // Optional Video / Image Upload via Photo Picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LexoraSecondaryButton(
                            text = if (selectedMediaUri == null) "Attach Video / Photo" else "Change Media",
                            onClick = {
                                mediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            enabled = !quotaReached,
                            icon = if (selectedMediaType == "VIDEO") Icons.Filled.VideoLibrary else Icons.Filled.AttachFile,
                            modifier = Modifier.weight(1f),
                            testTag = "review_media_picker_button"
                        )
                        if (selectedMediaUri != null) {
                            IconButton(
                                onClick = {
                                    selectedMediaUri = null
                                    selectedMediaType = "NONE"
                                }
                            ) {
                                Icon(Icons.Filled.Close, "Remove attachment", tint = LexoraInkMuted)
                            }
                        }
                    }

                    if (selectedMediaUri != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(LexoraWhite)
                                .border(1.dp, LexoraBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedMediaType == "VIDEO") Icons.Filled.PlayCircle else Icons.Filled.AttachFile,
                                contentDescription = null,
                                tint = LexoraPrimaryPurple
                            )
                            Text(
                                text = "Attached $selectedMediaType ready to publish",
                                style = MaterialTheme.typography.bodySmall,
                                color = LexoraInk
                            )
                        }
                    }

                    if (errorMsg != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(StatusRedBg)
                                .border(1.dp, StatusRedBorder, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = StatusRedText)
                        }
                    }

                    LexoraPrimaryButton(
                        text = if (quotaReached) "5-Review Limit Reached" else "Publish Review",
                        onClick = {
                            submitting = true
                            errorMsg = null
                            onSubmitReview(authorName, rating, comment, selectedMediaUri, selectedMediaType) { res ->
                                submitting = false
                                res.onSuccess {
                                    comment = ""
                                    rating = 5
                                    selectedMediaUri = null
                                    selectedMediaType = "NONE"
                                    onNotify("Thank you! Your review is now live.")
                                }.onFailure {
                                    errorMsg = it.message ?: "Unable to submit review."
                                }
                            }
                        },
                        enabled = !quotaReached,
                        loading = submitting,
                        icon = Icons.Filled.RateReview,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "submit_review_button"
                    )
                }
            }
        }

        // Public Feed
        item {
            Text(
                text = "PUBLIC FEED (${reviews.size})",
                style = MaterialTheme.typography.labelSmall,
                color = LexoraPrimaryPurple
            )
        }

        items(reviews, key = { it.id }) { rev ->
            EditorialCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(LexoraLavender),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = rev.authorName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                color = LexoraPrimaryPurple
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rev.authorName, style = MaterialTheme.typography.titleSmall, color = LexoraInk)
                            Text(SecurityUtils.formatDate(rev.createdAt), style = MaterialTheme.typography.bodySmall, color = LexoraInkMuted)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(rev.rating.coerceIn(1, 5)) {
                                Icon(Icons.Filled.Star, null, tint = CertGoldMid, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Text(
                        text = rev.comment,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LexoraInk
                    )

                    if (rev.mediaUri.isNotBlank()) {
                        if (rev.mediaType == "VIDEO") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(LexoraSoftGrey)
                                    .border(1.dp, LexoraBorder, RoundedCornerShape(12.dp))
                                    .clickable {
                                        SecurityUtils.openSafeUrl(context, rev.mediaUri)
                                    }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.PlayCircle, "Play video review", tint = LexoraPrimaryPurple, modifier = Modifier.size(28.dp))
                                Text("Watch attached video review", style = MaterialTheme.typography.titleSmall, color = LexoraPrimaryPurple)
                            }
                        } else {
                            AsyncImage(
                                model = rev.mediaUri,
                                contentDescription = "Review attachment",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}

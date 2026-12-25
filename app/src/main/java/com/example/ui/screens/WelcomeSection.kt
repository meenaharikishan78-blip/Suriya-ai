package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.SaffronBorder
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SolarAmber

private data class QuickPromptChip(
    val titleRes: Int,
    val subtitleRes: Int,
    val promptRes: Int,
    val icon: ImageVector,
    val tag: String,
)

private val indianQuickPrompts = listOf(
    QuickPromptChip(
        titleRes = R.string.chip_shayari_title,
        subtitleRes = R.string.chip_shayari_subtitle,
        promptRes = R.string.chip_shayari_prompt,
        icon = Icons.Outlined.AutoStories,
        tag = "chip_shayari",
    ),
    QuickPromptChip(
        titleRes = R.string.chip_study_title,
        subtitleRes = R.string.chip_study_subtitle,
        promptRes = R.string.chip_study_prompt,
        icon = Icons.Outlined.School,
        tag = "chip_study",
    ),
    QuickPromptChip(
        titleRes = R.string.chip_reels_title,
        subtitleRes = R.string.chip_reels_subtitle,
        promptRes = R.string.chip_reels_prompt,
        icon = Icons.Outlined.PlayCircleOutline,
        tag = "chip_reels",
    ),
    QuickPromptChip(
        titleRes = R.string.chip_business_title,
        subtitleRes = R.string.chip_business_subtitle,
        promptRes = R.string.chip_business_prompt,
        icon = Icons.Outlined.Lightbulb,
        tag = "chip_business",
    ),
)

@Composable
fun WelcomeSection(
    onQuickPromptSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "halo_breathe")
    val haloScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "halo_scale",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_surya_halo_1798201361501)
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Luminous solar hero emblem loaded smoothly via Coil
        Box(
            modifier = Modifier
                .size(164.dp)
                .scale(haloScale),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                SaffronPrimary.copy(alpha = 0.28f),
                                SaffronGold.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            AsyncImage(
                model = R.drawable.img_surya_halo_1798201361501,
                contentDescription = stringResource(R.string.cd_surya_logo),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(144.dp)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .alpha(0.95f),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Warm saffron-tinted greeting
        Text(
            text = stringResource(R.string.welcome_greeting),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                brush = Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.onBackground,
                        SolarAmber,
                        SaffronPrimary,
                    ),
                ),
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .testTag("welcome_greeting_text"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Subtle section label
        Text(
            text = stringResource(R.string.welcome_quick_prompts_label),
            style = MaterialTheme.typography.labelSmall,
            color = SaffronGold.copy(alpha = 0.85f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, bottom = 10.dp),
        )

        // 2x2 Quick Action Prompt Cards tailored for Indian users
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            indianQuickPrompts.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    rowItems.forEach { chip ->
                        val promptText = stringResource(chip.promptRes)
                        QuickPromptCard(
                            chip = chip,
                            onClick = { onQuickPromptSelected(promptText) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun QuickPromptCard(
    chip: QuickPromptChip,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .heightIn(min = 108.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(chip.tag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SaffronPrimary.copy(alpha = 0.14f))
                    .border(
                        width = 0.8.dp,
                        color = SaffronBorder.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = chip.icon,
                    contentDescription = null,
                    tint = SaffronGold,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = stringResource(chip.titleRes),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NotoSansDevanagari,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(chip.subtitleRes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.1.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

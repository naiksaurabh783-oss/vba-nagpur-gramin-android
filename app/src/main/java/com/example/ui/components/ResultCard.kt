package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Division
import com.example.data.Gan
import com.example.data.GramPanchayat
import com.example.data.Taluka
import com.example.data.Village
import com.example.ui.HierarchyUiState
import com.example.ui.theme.VbaBorder
import com.example.ui.theme.VbaChipBg
import com.example.ui.theme.VbaChipBorder
import com.example.ui.theme.VbaChipText
import com.example.ui.theme.VbaGreen
import com.example.ui.theme.VbaGreenLight
import com.example.ui.theme.VbaNavy
import com.example.ui.theme.VbaOrange
import com.example.ui.theme.VbaPlaceholder
import com.example.ui.theme.VbaShadowBlue
import com.example.ui.theme.VbaStatBg
import com.example.ui.theme.VbaTextPrimary
import com.example.ui.theme.VbaTextSecondary
import com.example.ui.theme.VbaWhite

@Composable
fun ResultCard(
    uiState: HierarchyUiState,
    onSelectTaluka: (Taluka) -> Unit,
    onSelectDivision: (Division) -> Unit,
    onSelectGan: (Gan) -> Unit,
    onSelectGp: (GramPanchayat) -> Unit,
    onSelectVillage: (Village) -> Unit,
    onClearToTaluka: () -> Unit,
    onClearToDivision: () -> Unit,
    onClearToGan: () -> Unit,
    onClearToGp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = VbaWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = VbaShadowBlue.copy(alpha = 0.14f),
                spotColor = VbaShadowBlue.copy(alpha = 0.18f)
            )
            .border(1.dp, VbaBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!uiState.hasAnySelection) {
                // Nothing selected: 4 stat boxes + tappable list of all talukas with GP count
                StatBoxesGrid(
                    items = listOf(
                        StatItem("तालुके", "Talukas", uiState.overallStats.totalTalukas.toString()),
                        StatItem("पं.स. सर्कल", "P.S. Circles", uiState.overallStats.totalGans.toString()),
                        StatItem("ग्रामपंचायती", "GPs", uiState.overallStats.totalGps.toString()),
                        StatItem("गावे", "Villages", uiState.overallStats.totalVillages.toString())
                    )
                )

                SectionHeader(
                    title = "सर्व तालुके",
                    subtitle = "All Talukas",
                    badge = "${uiState.talukas.size} तालुके"
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.talukas.forEachIndexed { index, taluka ->
                        HierarchyListItem(
                            title = taluka.name,
                            detail = "${taluka.gpCount} ग्रामपंचायती",
                            isSelected = false,
                            accentColor = VbaOrange,
                            onClick = { onSelectTaluka(taluka) },
                            testTag = "taluka_item_$index"
                        )
                    }
                }
            } else {
                // Breadcrumb chips of the current selection
                BreadcrumbsWrap(
                    uiState = uiState,
                    onClearToTaluka = onClearToTaluka,
                    onClearToDivision = onClearToDivision,
                    onClearToGan = onClearToGan,
                    onClearToGp = onClearToGp
                )

                when {
                    uiState.selectedVillage != null -> {
                        val selectedVillage = uiState.selectedVillage
                        val gp = uiState.selectedGp

                        SectionHeader(
                            title = "निवडलेले गाव",
                            subtitle = "Selected Village",
                            badge = "निवडलेले",
                            badgeColor = VbaGreen
                        )

                        HierarchyListItem(
                            title = selectedVillage.strippedName,
                            detail = gp?.let { "ग्रामपंचायत: ${it.strippedName}" } ?: "",
                            isSelected = true,
                            accentColor = VbaGreen,
                            containerColor = VbaGreenLight,
                            onClick = {},
                            testTag = "selected_village_display"
                        )

                        val otherVillages = gp?.villages?.filter { it != selectedVillage } ?: emptyList()
                        SectionHeader(
                            title = "याच ग्रामपंचायतीतील इतर गावे",
                            subtitle = "Other Villages in GP",
                            badge = "${otherVillages.size} गावे",
                            badgeColor = VbaNavy
                        )

                        if (otherVillages.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VbaStatBg)
                                    .border(1.dp, VbaBorder, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "या ग्रामपंचायतीमध्ये हे एकमेव गाव आहे.",
                                    color = VbaTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                otherVillages.forEachIndexed { index, village ->
                                    HierarchyListItem(
                                        title = village.strippedName,
                                        detail = "",
                                        isSelected = false,
                                        accentColor = VbaOrange,
                                        onClick = { onSelectVillage(village) },
                                        testTag = "same_gp_village_$index"
                                    )
                                }
                            }
                        }
                    }

                    uiState.selectedGp != null -> {
                        val gp = uiState.selectedGp
                        StatBoxesGrid(
                            items = listOf(
                                StatItem("समाविष्ट गावे", "Villages", gp.villageCount.toString())
                            )
                        )

                        SectionHeader(
                            title = "गावे / वस्त्या",
                            subtitle = "Villages",
                            badge = "${gp.villageCount} गावे"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.availableVillages.forEachIndexed { index, village ->
                                HierarchyListItem(
                                    title = village.strippedName,
                                    detail = "",
                                    isSelected = false,
                                    accentColor = VbaOrange,
                                    onClick = { onSelectVillage(village) },
                                    testTag = "next_village_$index"
                                )
                            }
                        }
                    }

                    uiState.selectedGan != null -> {
                        val gan = uiState.selectedGan
                        StatBoxesGrid(
                            items = listOf(
                                StatItem("ग्रामपंचायती", "GPs", gan.gpCount.toString()),
                                StatItem("एकूण गावे", "Villages", gan.villageCount.toString())
                            )
                        )

                        SectionHeader(
                            title = "ग्रामपंचायती",
                            subtitle = "Gram Panchayats",
                            badge = "${gan.gpCount} ग्रामपंचायती"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.availableGps.forEachIndexed { index, gp ->
                                HierarchyListItem(
                                    title = gp.strippedName,
                                    detail = "${gp.villageCount} गावे",
                                    isSelected = false,
                                    accentColor = VbaOrange,
                                    onClick = { onSelectGp(gp) },
                                    testTag = "next_gp_$index"
                                )
                            }
                        }
                    }

                    uiState.selectedDivision != null -> {
                        val div = uiState.selectedDivision
                        StatBoxesGrid(
                            items = listOf(
                                StatItem("पं.स. सर्कल", "P.S. Circles", div.gansCount.toString()),
                                StatItem("ग्रामपंचायती", "GPs", div.gpCount.toString()),
                                StatItem("एकूण गावे", "Villages", div.villageCount.toString())
                            )
                        )

                        SectionHeader(
                            title = "पंचायत समिती सर्कल",
                            subtitle = "P.S. Circles",
                            badge = "${div.gansCount} पं.स. सर्कल"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.availableGans.forEachIndexed { index, gan ->
                                HierarchyListItem(
                                    title = gan.name,
                                    detail = "${gan.gpCount} ग्रामपंचायती • ${gan.villageCount} गावे",
                                    isSelected = false,
                                    accentColor = VbaOrange,
                                    onClick = { onSelectGan(gan) },
                                    testTag = "next_gan_$index"
                                )
                            }
                        }
                    }

                    uiState.selectedTaluka != null -> {
                        val taluka = uiState.selectedTaluka
                        StatBoxesGrid(
                            items = listOf(
                                StatItem("जि.प. सर्कल", "Z.P. Circles", taluka.divisionsCount.toString()),
                                StatItem("पं.स. सर्कल", "P.S. Circles", taluka.gansCount.toString()),
                                StatItem("ग्रामपंचायती", "GPs", taluka.gpCount.toString()),
                                StatItem("गावे", "Villages", taluka.villageCount.toString())
                            )
                        )

                        SectionHeader(
                            title = "जिल्हा परिषद सर्कल",
                            subtitle = "Z.P. Circles",
                            badge = "${taluka.divisionsCount} जि.प. सर्कल"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.availableDivisions.forEachIndexed { index, div ->
                                HierarchyListItem(
                                    title = div.name,
                                    detail = "${div.gansCount} पं.स. सर्कल • ${div.gpCount} ग्रामपंचायती",
                                    isSelected = false,
                                    accentColor = VbaOrange,
                                    onClick = { onSelectDivision(div) },
                                    testTag = "next_div_$index"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class StatItem(
    val marathiLabel: String,
    val englishLabel: String,
    val value: String
)

@Composable
private fun StatBoxesGrid(items: List<StatItem>, modifier: Modifier = Modifier) {
    if (items.size == 1) {
        SingleStatBox(item = items.first(), modifier = modifier.fillMaxWidth())
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { item ->
                Box(modifier = Modifier.weight(1f)) {
                    SingleStatBox(item = item, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun SingleStatBox(item: StatItem, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(VbaStatBg)
            .border(1.dp, VbaBorder, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = item.value,
                color = VbaNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.marathiLabel,
                color = VbaTextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.englishLabel,
                color = VbaTextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BreadcrumbsWrap(
    uiState: HierarchyUiState,
    onClearToTaluka: () -> Unit,
    onClearToDivision: () -> Unit,
    onClearToGan: () -> Unit,
    onClearToGp: () -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        uiState.selectedTaluka?.let { taluka ->
            BreadcrumbChip(
                label = taluka.name,
                onClick = onClearToTaluka,
                testTag = "breadcrumb_taluka"
            )
        }

        uiState.selectedDivision?.let { div ->
            BreadcrumbChip(
                label = div.name,
                onClick = onClearToDivision,
                testTag = "breadcrumb_division"
            )
        }

        uiState.selectedGan?.let { gan ->
            BreadcrumbChip(
                label = gan.name,
                onClick = onClearToGan,
                testTag = "breadcrumb_gan"
            )
        }

        uiState.selectedGp?.let { gp ->
            BreadcrumbChip(
                label = gp.strippedName,
                onClick = onClearToGp,
                testTag = "breadcrumb_gp"
            )
        }

        uiState.selectedVillage?.let { village ->
            BreadcrumbChip(
                label = village.strippedName,
                isVillageHighlight = true,
                onClick = {},
                testTag = "breadcrumb_village"
            )
        }
    }
}

@Composable
private fun BreadcrumbChip(
    label: String,
    isVillageHighlight: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isVillageHighlight) VbaGreenLight else VbaChipBg
    val borderColor = if (isVillageHighlight) VbaGreen else VbaChipBorder
    val textColor = if (isVillageHighlight) VbaGreen else VbaChipText

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    badge: String,
    badgeColor: Color = VbaNavy,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (badgeColor == VbaGreen) VbaGreen else VbaNavy,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = VbaTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(badgeColor.copy(alpha = 0.11f))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                text = badge,
                color = badgeColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HierarchyListItem(
    title: String,
    detail: String,
    isSelected: Boolean,
    accentColor: Color,
    containerColor: Color = VbaWhite,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "list_item"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (isSelected) accentColor else VbaBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(enabled = !isSelected, onClick = onClick)
            .padding(end = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 4dp left accent border (orange #F47B20 by default, green #1E8E3E when selected)
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(if (detail.isNotBlank()) 52.dp else 46.dp)
                .background(accentColor)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
        ) {
            Text(
                text = title,
                color = if (isSelected) VbaGreen else VbaTextPrimary,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
            )
            if (detail.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = detail,
                    color = VbaTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected village",
                tint = VbaGreen,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Select $title",
                tint = VbaPlaceholder,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

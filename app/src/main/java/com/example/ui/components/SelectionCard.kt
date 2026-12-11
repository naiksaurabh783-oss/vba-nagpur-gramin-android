package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.HierarchyUiState
import com.example.ui.theme.VbaBorder
import com.example.ui.theme.VbaNavy
import com.example.ui.theme.VbaOrange
import com.example.ui.theme.VbaOrangeDark
import com.example.ui.theme.VbaShadowBlue
import com.example.ui.theme.VbaWhite

@Composable
fun SelectionCard(
    uiState: HierarchyUiState,
    onSelectTaluka: (Int?) -> Unit,
    onSelectDivision: (Int?) -> Unit,
    onSelectGan: (Int?) -> Unit,
    onSelectGp: (Int?) -> Unit,
    onSelectVillage: (Int?) -> Unit,
    onReset: () -> Unit,
    onShare: () -> Unit,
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // 1 तालुका / Taluka
            CascadingDropdownItem(
                stepNumber = "1",
                marathiLabel = stringResource(R.string.label_taluka_mr),
                englishLabel = stringResource(R.string.label_taluka_en),
                placeholder = stringResource(R.string.placeholder_taluka),
                selectedText = uiState.selectedTaluka?.name,
                options = uiState.talukas.map { it.name },
                isEnabled = true,
                onOptionSelected = onSelectTaluka,
                testTagPrefix = "taluka_dropdown"
            )

            // 2 निवडणूक विभाग / Election Division
            CascadingDropdownItem(
                stepNumber = "2",
                marathiLabel = stringResource(R.string.label_division_mr),
                englishLabel = stringResource(R.string.label_division_en),
                placeholder = stringResource(R.string.placeholder_division),
                selectedText = uiState.selectedDivision?.name,
                options = uiState.availableDivisions.map { it.name },
                isEnabled = uiState.selectedTaluka != null,
                onOptionSelected = onSelectDivision,
                testTagPrefix = "division_dropdown"
            )

            // 3 निर्वाचक गण / Election Gan
            CascadingDropdownItem(
                stepNumber = "3",
                marathiLabel = stringResource(R.string.label_gan_mr),
                englishLabel = stringResource(R.string.label_gan_en),
                placeholder = stringResource(R.string.placeholder_gan),
                selectedText = uiState.selectedGan?.name,
                options = uiState.availableGans.map { it.name },
                isEnabled = uiState.selectedDivision != null,
                onOptionSelected = onSelectGan,
                testTagPrefix = "gan_dropdown"
            )

            // 4 ग्रामपंचायत / Gram Panchayat
            CascadingDropdownItem(
                stepNumber = "4",
                marathiLabel = stringResource(R.string.label_gp_mr),
                englishLabel = stringResource(R.string.label_gp_en),
                placeholder = stringResource(R.string.placeholder_gp),
                selectedText = uiState.selectedGp?.name,
                options = uiState.availableGps.map { it.name },
                isEnabled = uiState.selectedGan != null,
                onOptionSelected = onSelectGp,
                testTagPrefix = "gp_dropdown"
            )

            // 5 गाव / वस्ती / Village
            CascadingDropdownItem(
                stepNumber = "5",
                marathiLabel = stringResource(R.string.label_village_mr),
                englishLabel = stringResource(R.string.label_village_en),
                placeholder = stringResource(R.string.placeholder_village),
                selectedText = uiState.selectedVillage?.fullName,
                options = uiState.availableVillages.map { it.fullName },
                isEnabled = uiState.selectedGp != null,
                onOptionSelected = onSelectVillage,
                testTagPrefix = "village_dropdown"
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Two action buttons: Reset (outlined navy) and Share (orange gradient #F47B20 -> #E0680F)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reset_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, VbaNavy),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = VbaNavy,
                        containerColor = VbaWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.action_reset),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_reset),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(VbaOrange, VbaOrangeDark)
                            )
                        )
                        .clickable(onClick = onShare)
                        .testTag("share_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.action_share),
                            tint = VbaWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_share),
                            color = VbaWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

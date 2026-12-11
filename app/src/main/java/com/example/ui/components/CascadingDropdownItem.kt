package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VbaBlue
import com.example.ui.theme.VbaBorder
import com.example.ui.theme.VbaChipBg
import com.example.ui.theme.VbaChipText
import com.example.ui.theme.VbaDisabledBg
import com.example.ui.theme.VbaNavy
import com.example.ui.theme.VbaPlaceholder
import com.example.ui.theme.VbaTextPrimary
import com.example.ui.theme.VbaTextSecondary
import com.example.ui.theme.VbaWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CascadingDropdownItem(
    stepNumber: String,
    marathiLabel: String,
    englishLabel: String,
    placeholder: String,
    selectedText: String?,
    options: List<String>,
    isEnabled: Boolean,
    onOptionSelected: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "dropdown"
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label row with numbered blue circle badge
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isEnabled) VbaBlue else VbaBorder),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    color = VbaWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = marathiLabel,
                color = if (isEnabled) VbaTextPrimary else VbaTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.width(5.dp))

            Text(
                text = "/ $englishLabel",
                color = VbaTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }

        // 12dp-radius dropdown trigger with navy chevron and blue focus ring
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isEnabled) VbaWhite else VbaDisabledBg)
                .border(
                    width = if (expanded) 2.dp else 1.2.dp,
                    color = when {
                        !isEnabled -> VbaBorder
                        expanded -> VbaBlue
                        selectedText != null -> VbaBlue.copy(alpha = 0.65f)
                        else -> VbaBorder
                    },
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = isEnabled) { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("${testTagPrefix}_trigger"),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedText ?: placeholder,
                    color = when {
                        !isEnabled -> VbaPlaceholder
                        selectedText != null -> VbaTextPrimary
                        else -> VbaPlaceholder
                    },
                    fontSize = 14.sp,
                    fontWeight = if (selectedText != null) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "$marathiLabel dropdown",
                    tint = if (isEnabled) VbaNavy else VbaPlaceholder,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    if (expanded && isEnabled) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { expanded = false },
            sheetState = sheetState,
            containerColor = VbaWhite,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) {
                // Sheet header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(VbaBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stepNumber,
                                color = VbaWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = marathiLabel,
                                color = VbaNavy,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = englishLabel,
                                color = VbaTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (selectedText != null) {
                        TextButton(
                            onClick = {
                                expanded = false
                                onOptionSelected(null)
                            },
                            modifier = Modifier.testTag("${testTagPrefix}_clear")
                        ) {
                            Text(
                                text = "निवड काढा / Clear",
                                color = VbaBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = VbaBorder, thickness = 1.dp)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    itemsIndexed(options) { index, option ->
                        val isSelected = option == selectedText
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .background(if (isSelected) VbaChipBg else Color.Transparent)
                                .clickable {
                                    expanded = false
                                    onOptionSelected(index)
                                }
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                                .testTag("${testTagPrefix}_option_$index"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                color = if (isSelected) VbaChipText else VbaTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = VbaBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(
                            color = VbaBorder.copy(alpha = 0.55f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }
            }
        }
    }
}

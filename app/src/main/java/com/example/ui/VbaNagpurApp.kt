package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.HeaderView
import com.example.ui.components.ResultCard
import com.example.ui.components.SelectionCard
import com.example.ui.theme.VbaNavy
import com.example.ui.theme.VbaPageBackground
import com.example.ui.theme.VbaTextSecondary
import kotlinx.coroutines.launch

@Composable
fun VbaNagpurApp(
    viewModel: HierarchyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val shareSubject = stringResource(R.string.header_title)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)
    val copiedMessage = stringResource(R.string.snackbar_copied)
    val resetMessage = stringResource(R.string.snackbar_reset)

    val onShareClicked: () -> Unit = {
        val shareText = viewModel.buildShareText()
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_TEXT, shareText)
                putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, shareChooserTitle)
            context.startActivity(shareIntent)
        } catch (_: Exception) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText(shareSubject, shareText)
            clipboard.setPrimaryClip(clip)
            coroutineScope.launch {
                snackbarHostState.showSnackbar(copiedMessage)
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        },
        containerColor = VbaPageBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(VbaPageBackground)
        ) {
            // 1. Header with 54dp circular VBA logo, dual title, and 6dp navy/orange/green stripe
            HeaderView()

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = VbaNavy,
                        modifier = Modifier.size(40.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // 2. Cascading Dropdown Card with Reset & Share buttons
                        SelectionCard(
                            uiState = uiState,
                            onSelectTaluka = { index ->
                                val taluka = index?.let { uiState.talukas.getOrNull(it) }
                                viewModel.selectTaluka(taluka)
                            },
                            onSelectDivision = { index ->
                                val division = index?.let { uiState.availableDivisions.getOrNull(it) }
                                viewModel.selectDivision(division)
                            },
                            onSelectGan = { index ->
                                val gan = index?.let { uiState.availableGans.getOrNull(it) }
                                viewModel.selectGan(gan)
                            },
                            onSelectGp = { index ->
                                val gp = index?.let { uiState.availableGps.getOrNull(it) }
                                viewModel.selectGp(gp)
                            },
                            onSelectVillage = { index ->
                                val village = index?.let { uiState.availableVillages.getOrNull(it) }
                                viewModel.selectVillage(village)
                            },
                            onReset = {
                                viewModel.resetAll()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(resetMessage)
                                }
                            },
                            onShare = onShareClicked,
                            modifier = Modifier.testTag("selection_card")
                        )

                        // 3. Live Result Card
                        ResultCard(
                            uiState = uiState,
                            onSelectTaluka = { viewModel.selectTaluka(it) },
                            onSelectDivision = { viewModel.selectDivision(it) },
                            onSelectGan = { viewModel.selectGan(it) },
                            onSelectGp = { viewModel.selectGp(it) },
                            onSelectVillage = { viewModel.selectVillage(it) },
                            onClearToTaluka = { viewModel.clearToTaluka() },
                            onClearToDivision = { viewModel.clearToDivision() },
                            onClearToGan = { viewModel.clearToGan() },
                            onClearToGp = { viewModel.clearToGp() },
                            modifier = Modifier.testTag("result_card")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // 4. Footer
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.footer_text),
                                color = VbaNavy,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("app_footer_text")
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(R.string.footer_subtext),
                                color = VbaTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

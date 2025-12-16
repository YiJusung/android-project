package com.roomifyai.presentation.style

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.roomifyai.presentation.style.model.StyleUiModel
import com.roomifyai.presentation.theme.Accent
import com.roomifyai.presentation.theme.Background
import com.roomifyai.presentation.theme.TextOnAccent
import com.roomifyai.presentation.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleSelectionScreen(
    navController: NavController,
    viewModel: StyleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is StyleSelectionEvent.NavigateToResultFlow -> {
                    navController.navigate("result_flow/${event.encodedImageUri}/${event.encodedStyleNames}")
                }
            }
        }
    }

    StyleSelectionContent(
        state = uiState,
        onBackClick = { navController.popBackStack() },
        onStyleToggled = viewModel::onStyleToggled,
        onGenerateClick = viewModel::onGenerateClicked,
        onRetry = viewModel::retryLoadStyles
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StyleSelectionContent(
    state: StyleSelectionState,
    onBackClick: () -> Unit,
    onStyleToggled: (String) -> Unit,
    onGenerateClick: () -> Unit,
    onRetry: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "세계관 선택",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로 가기",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Text(
                text = "내 방을 어떤 세계로 변환할까요?",
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Start
            )

            Spacer(modifier = Modifier.height(24.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        ) {
                            Text(
                                text = state.errorMessage ?: "오류가 발생했습니다",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Red,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Accent,
                                    contentColor = TextOnAccent
                                )
                            ) {
                                Text("다시 시도")
                            }
                        }
                    }
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(state.styles) { style ->
                            StyleCard(
                                style = style,
                                isSelected = state.selectedStyleIds.contains(style.id),
                                onClick = { onStyleToggled(style.id) }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onGenerateClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = TextOnAccent
                ),
                enabled = state.selectedStyleIds.isNotEmpty() && !state.isLoading && state.errorMessage == null
            ) {
                Text(
                    text = "멀티버스 변환하기",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun StyleCard(
    style: StyleUiModel,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val cardModifier = Modifier
        .fillMaxWidth()
        .clip(shape)
        .border(
            if (isSelected) BorderStroke(2.dp, Accent) else BorderStroke(1.dp, Color(0xFFE0E0E0)),
            shape
        )
        .background(if (isSelected) Accent.copy(alpha = 0.1f) else Color.White)
        .clickable { onClick() }

    Card(
        modifier = cardModifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            AsyncImage(
                model = style.imageUrl,
                contentDescription = style.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = style.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StyleCardPreview() {
    StyleCard(
        style = StyleUiModel("1", "모던", "https://picsum.photos/seed/preview/400/400"),
        isSelected = true,
        onClick = {}
    )
}

@Preview(showBackground = true)
@Composable
private fun StyleSelectionPreview() {
    StyleSelectionContent(
        state = StyleSelectionState(
            isLoading = false,
            styles = listOf(
                StyleUiModel("1", "모던", "https://picsum.photos/seed/a/400/400"),
                StyleUiModel("2", "클래식", "https://picsum.photos/seed/b/400/400")
            ),
            selectedStyleIds = setOf("1")
        ),
        onBackClick = {},
        onStyleToggled = {},
        onGenerateClick = {},
        onRetry = {}
    )
}



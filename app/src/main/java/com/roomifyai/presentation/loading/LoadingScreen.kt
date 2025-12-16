package com.roomifyai.presentation.loading

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.roomifyai.R
import com.roomifyai.presentation.result.ResultEvent
import com.roomifyai.presentation.result.ResultViewModel
import com.roomifyai.presentation.result.model.ResultStatus
import com.roomifyai.presentation.theme.Accent
import com.roomifyai.presentation.theme.Background
import com.roomifyai.presentation.theme.TextPrimary

@Composable
fun LoadingScreen(
    navController: NavController,
    viewModel: ResultViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.status) {
        if (uiState.status is ResultStatus.Success) {
            navController.navigate("result") {
                popUpTo("loading") { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is ResultEvent.NavigateToDetail -> Unit
            }
        }
    }

    LoadingScreenContent(
        status = uiState.status,
        errorMessage = uiState.errorMessage,
        onRetry = viewModel::onRetry,
        onBack = { navController.popBackStack() }
    )
}

@Composable
private fun LoadingScreenContent(
    status: ResultStatus,
    errorMessage: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    tipTitle: String = "멀티버스 팁",
    tipDescription: String = "여러 세계관을 선택하면 더 독특한 결과를 얻을 수 있어요!"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loadingPulse")
    val imageScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "imageScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.anim_loading_graphic),
                contentDescription = "AI 디자인 로딩 중",
                modifier = Modifier
                    .size(200.dp)
                    .scale(if (status is ResultStatus.Loading) imageScale else 1f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = when (status) {
                    ResultStatus.Loading -> "다른 세계로 변환 중..."
                    ResultStatus.Success -> "멀티버스가 준비되었어요!"
                    ResultStatus.Error -> errorMessage ?: "오류가 발생했습니다"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            if (status is ResultStatus.Error) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Text(text = "재시도")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onBack) {
                    Text(text = "뒤로가기")
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            shape = MaterialTheme.shapes.medium,
            shadowElevation = 6.dp,
            tonalElevation = 2.dp,
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Text(
                    text = tipTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = Accent,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = tipDescription,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = TextPrimary
                )
            }
        }
    }
}

@Preview(
    showBackground = true,
    device = "id:pixel_6",
    backgroundColor = 0xFFF7F7F7
)
@Composable
private fun LoadingScreenPreview() {
    com.roomifyai.presentation.theme.RoomifyAiTheme {
        LoadingScreenContent(
            status = ResultStatus.Loading,
            errorMessage = null,
            onRetry = {},
            onBack = {}
        )
    }
}

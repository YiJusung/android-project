package com.roomifyai.presentation.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.roomifyai.data.util.Base64ImageHelper
import com.roomifyai.presentation.result.model.ImageResultUiModel
import com.roomifyai.presentation.theme.Accent
import com.roomifyai.presentation.theme.InactiveGray
import com.roomifyai.presentation.theme.TextOnAccent

@Composable
fun ResultScreen(
    navController: NavController,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is ResultEvent.NavigateToDetail -> navController.navigate("detail/${event.index}")
            }
        }
    }

    ResultScreenContent(
        snackbarHostState = snackbarHostState,
        images = uiState.generatedImages,
        onBackClick = { navController.navigateUp() },
        onImageSelected = { index -> viewModel.onImageClicked(index) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResultScreenContent(
    snackbarHostState: SnackbarHostState,
    images: List<ImageResultUiModel>,
    onBackClick: () -> Unit,
    onImageSelected: (Int) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { images.size.coerceAtLeast(1) }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "멀티버스 결과",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로 가기"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            if (images.isEmpty()) {
                Text(
                    text = "생성된 이미지가 없습니다.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) { page ->
                    val image = images[page]
                    Base64Image(
                        dataUri = image.imageUrl,
                        contentDescription = "생성된 이미지 ${image.id}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PagerDotIndicator(
                        pageCount = images.size,
                        currentPage = pagerState.currentPage
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { /* TODO: share */ },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                painter = androidx.compose.ui.res.painterResource(id = com.roomifyai.R.drawable.ic_share),
                                contentDescription = "공유하기",
                                tint = Color.Black
                            )
                        }

                        Button(
                            onClick = { onImageSelected(pagerState.currentPage) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Accent,
                                contentColor = TextOnAccent
                            )
                        ) {
                            Text(
                                text = "자세히 보기",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Base64Image(
    dataUri: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    var bitmap by remember(dataUri) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var isLoading by remember(dataUri) { mutableStateOf(true) }
    var error by remember(dataUri) { mutableStateOf<String?>(null) }

    LaunchedEffect(dataUri) {
        isLoading = true
        error = null
        bitmap = null
        
        try {
            val decodedBitmap = Base64ImageHelper.decodeBase64ToBitmap(dataUri)
            if (decodedBitmap != null) {
                bitmap = decodedBitmap
                isLoading = false
            } else {
                error = "이미지 디코딩 실패"
                isLoading = false
            }
        } catch (e: Exception) {
            error = "이미지 로딩 오류: ${e.message}"
            isLoading = false
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            isLoading -> {
                Text(
                    text = "이미지 로딩 중...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            error != null -> {
                Text(
                    text = error ?: "이미지를 불러올 수 없습니다",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Red
                )
            }
            bitmap != null -> {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
            else -> {
                Text(
                    text = "이미지를 불러올 수 없습니다",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun PagerDotIndicator(pageCount: Int, currentPage: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val color = if (index == currentPage) Accent else InactiveGray
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResultScreenPreview() {
    val navController = rememberNavController()
    ResultScreenContent(
        snackbarHostState = SnackbarHostState(),
        images = listOf(
            ImageResultUiModel("1", "https://picsum.photos/seed/result1/900/600"),
            ImageResultUiModel("2", "https://picsum.photos/seed/result2/900/600")
        ),
        onBackClick = {},
        onImageSelected = {}
    )
}


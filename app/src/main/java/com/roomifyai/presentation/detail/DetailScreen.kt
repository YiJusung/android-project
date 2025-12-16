package com.roomifyai.presentation.detail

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
import androidx.compose.foundation.layout.width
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
import android.util.Log
import com.roomifyai.data.util.Base64ImageHelper
import com.roomifyai.presentation.result.ResultViewModel
import com.roomifyai.presentation.result.model.ImageResultUiModel
import com.roomifyai.presentation.theme.Accent
import com.roomifyai.presentation.theme.TextOnAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    navController: NavController,
    imageIndex: Int,
    viewModel: ResultViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val image = uiState.generatedImages.getOrNull(imageIndex)

    LaunchedEffect(imageIndex, uiState.generatedImages.size) {
        Log.d("DetailScreen", "이미지 인덱스: $imageIndex, 전체 이미지 수: ${uiState.generatedImages.size}")
        Log.d("DetailScreen", "선택된 이미지: ${image?.id}, URL 길이: ${image?.imageUrl?.length}")
    }

    DetailScreenContent(
        image = image,
        onBackClick = { navController.popBackStack() },
        onShareClick = { /* TODO */ },
        onSaveClick = { /* TODO */ }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreenContent(
    image: ImageResultUiModel?,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "상세 보기",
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
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (image == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "이미지를 불러올 수 없습니다.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )
                }
            } else {
                Base64Image(
                    dataUri = image.imageUrl,
                    contentDescription = "생성된 이미지 상세",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onShareClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Accent
                    )
                ) {
                    Text(text = "공유하기")
                }

                Button(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent,
                        contentColor = TextOnAccent
                    )
                ) {
                    Text(text = "저장하기")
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

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview() {
    DetailScreenContent(
        image = ImageResultUiModel("1", "https://picsum.photos/seed/detail/900/600"),
        onBackClick = {},
        onShareClick = {},
        onSaveClick = {}
    )
}



package com.example.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.model.EmotionCategory
import com.example.style.component.AppButton
import com.example.style.icon.AppIcons
import com.example.style.theme.AppTheme
import com.example.style.theme.backgroundBlue
import com.example.style.theme.negativeGrey
import com.example.style.theme.neutralYellow
import com.example.style.theme.outLineGrey
import com.example.style.theme.positiveRed
import com.example.ui.CollapsibleBar
import com.example.ui.EmotionItem
import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmotionBottomSheet(
    uiState: EmotionUiState,
    selectDate: String,
    isFolded: Boolean,
    onDismiss: () -> Unit,
    onUpdateSearchQuery: (String) -> Unit,
    onCreateDiaryCard: (String, String) -> Unit,
    onFilter: (EmotionCategory?) -> Unit,
    onShowAddEmotionDialog: () -> Unit,
    onShowDeActiveEmotionDialog: (Int) -> Unit,
    onResetEmotionState: () -> Unit,
    onToggleFold: () -> Unit,
    currentCategory: EmotionCategory? = null
){
    val sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
    )
    var currentEmotion by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = backgroundBlue
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.6f)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ){
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                ){
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        //새 감정 버튼
                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .combinedClickable(onClick = onShowAddEmotionDialog)
                                            .size(52.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, outLineGrey, RoundedCornerShape(8.dp))
                                            .background(Color.White)
                                ) {
                                    Icon(
                                        painter = painterResource(AppIcons.add),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Text(text = "새 감정", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        //감정 버튼
                        items(uiState.filteredEmotions) { item ->
                            EmotionItem(
                                emotion = item.emotion,
                                onClick = { currentEmotion = item.emotion.emotionName },
                                onLongClick = { onShowDeActiveEmotionDialog(item.emotion.emotionId) },
                                selected = currentEmotion == item.emotion.emotionName
                            )
                        }
                    }
                }

                //카드 생성 버튼
                AppButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    enabled = currentEmotion.isNotEmpty(),
                    onClick = {
                        onCreateDiaryCard(
                            currentEmotion,
                            selectDate
                        )
                        currentEmotion = ""
                        onDismiss()
                        onResetEmotionState()
                    }
                ) {
                    Text(text = "카드 만들기", style = MaterialTheme.typography.bodyLarge)
                }
            }

            //접이식 막대
            CollapsibleBar(
                isFolded = isFolded,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 72.dp),
                onClick = onToggleFold,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ){
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(40.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp)
                            .border(1.dp, Color.Black),
                        contentAlignment = Alignment.CenterStart
                    ) {

                        //검색 필드
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = {
                                if (it.length <= 10) {
                                    onUpdateSearchQuery(it)
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(4.dp)
                        )
                    }

                    //카테고리 필터 버튼
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ){
                        Button(
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(0.dp),
                            onClick = { onFilter(null) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentCategory == null) backgroundBlue else backgroundBlue.copy(alpha = 0.5f),
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f),
                            elevation = ButtonDefaults.buttonElevation(
                               if(currentCategory == null) 0.dp else 1.dp,
                            )
                        ) { Text(text = "전체", style = MaterialTheme.typography.bodySmall) }
                        Button(
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentCategory == EmotionCategory.Positive) positiveRed else positiveRed.copy(alpha = 0.5f),
                                contentColor = Color.Black
                            ),
                            onClick = { onFilter(EmotionCategory.Positive) },
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f),
                            elevation = ButtonDefaults.buttonElevation(
                                if(currentCategory == EmotionCategory.Positive) 0.dp else 1.dp,
                            )
                        ) { Text(text = "긍정", style = MaterialTheme.typography.bodySmall) }
                        Button(
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if(currentCategory == EmotionCategory.Neutral) neutralYellow else neutralYellow.copy(alpha = 0.5f),
                                contentColor = Color.Black
                            ),
                            onClick = { onFilter(EmotionCategory.Neutral) },
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f),
                            elevation = ButtonDefaults.buttonElevation(
                                if(currentCategory == EmotionCategory.Neutral) 0.dp else 1.dp,
                            )
                        ) { Text(text = "중립", style = MaterialTheme.typography.bodySmall) }
                        Button(
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if(currentCategory == EmotionCategory.Negative) negativeGrey else negativeGrey.copy(alpha = 0.5f),
                                contentColor = Color.Black
                            ),
                            onClick = { onFilter(EmotionCategory.Negative) },
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f),
                            elevation = ButtonDefaults.buttonElevation(
                                if(currentCategory == EmotionCategory.Negative) 0.dp else 1.dp,
                            )
                        ) { Text(text = "부정", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}

@Composable
fun AddEmotionDialog(
    onDismiss: () -> Unit,
    onAddEmotion: (String, EmotionCategory, String?) -> Unit
) {
    var emotionName by remember { mutableStateOf("") }
    var emotionCategory: EmotionCategory? by remember { mutableStateOf(null) }
    var emotionImage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val image = emotionImage
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val savedPath = copyEmotionImageToInternalStorage(context, uri)
            emotionImage = "file:$savedPath"
        }
    }

    val textBoxWidth = 64.dp
    val textBoxHeight = 32.dp
    val imageButtonSize = 44.dp


    Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //감정 이름 입력 상자
                    Box(
                        modifier = Modifier
                            .size(width = textBoxWidth, height = textBoxHeight)
                            .padding(4.dp),
                        contentAlignment = Alignment.CenterStart
                    ){
                        Text(text = "감정 이름", style = MaterialTheme.typography.bodySmall)
                    }
                    BasicTextField(
                        modifier = Modifier
                            .border(BorderStroke(1.dp, Color.Black))
                            .height(textBoxHeight)
                            .fillMaxWidth()
                            .padding(4.dp),
                        textStyle = MaterialTheme.typography.bodySmall,
                        value = emotionName,
                        onValueChange = { if (it.length <= 10) emotionName = it },
                        singleLine = true,
                    )
                }

                //카테고리 설정 버튼
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (emotionCategory == EmotionCategory.Positive) positiveRed else positiveRed.copy(alpha = 0.5f),
                            contentColor = Color.Black
                        ),
                        onClick = { emotionCategory = EmotionCategory.Positive },
                        modifier = Modifier
                            .height(36.dp)
                            .weight(1f),
                        elevation = ButtonDefaults.buttonElevation(
                            if(emotionCategory == EmotionCategory.Positive) 0.dp else 1.dp,
                        )
                    ) { Text(text = "긍정", style = MaterialTheme.typography.bodySmall) }
                    Button(
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if(emotionCategory == EmotionCategory.Neutral) neutralYellow else neutralYellow.copy(alpha = 0.5f),
                            contentColor = Color.Black
                        ),
                        onClick = { emotionCategory = EmotionCategory.Neutral },
                        modifier = Modifier
                            .height(36.dp)
                            .weight(1f),
                        elevation = ButtonDefaults.buttonElevation(
                            if(emotionCategory == EmotionCategory.Neutral) 0.dp else 1.dp,
                        )
                    ) { Text(text = "중립", style = MaterialTheme.typography.bodySmall) }

                    Button(
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if(emotionCategory == EmotionCategory.Negative) negativeGrey else negativeGrey.copy(alpha = 0.5f),
                            contentColor = Color.Black
                        ),
                        onClick = { emotionCategory = EmotionCategory.Negative },
                        modifier = Modifier
                            .height(36.dp)
                            .weight(1f),
                        elevation = ButtonDefaults.buttonElevation(
                            if(emotionCategory == EmotionCategory.Negative) 0.dp else 1.dp,
                        )
                    ) { Text(text = "부정", style = MaterialTheme.typography.bodySmall) }
                }

                //이미지 선택
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ){
                    Box(
                        modifier = Modifier
                            .size(width = textBoxWidth, height = textBoxHeight)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "이미지", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Box(
                            modifier = Modifier
                                .size(imageButtonSize)
                                .border(1.dp, Color.Black),
                            contentAlignment = Alignment.Center
                        ) {

                            if (image != null) {
                                AsyncImage(
                                    model = File(context.filesDir, image.removePrefix("file:")),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = "이미지 없음",
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
//                        IconButton(
//                            onClick = {},
//                            modifier = Modifier.size(imageButtonSize),
//                        ) {
//                            Icon(
//                                painter = painterResource(AppIcons.selectEmotionImage),
//                                contentDescription = null,
//                                modifier = Modifier.fillMaxSize()
//                            )
//                        }
                        IconButton(
                            onClick = {
                                imagePickerLauncher.launch("image/*")
                            },
                            modifier = Modifier
                                .size(imageButtonSize),
                            shape = RoundedCornerShape(2.dp)
                        ) {
                            Icon(
                                painter = painterResource(AppIcons.selectCameraImage),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .combinedClickable(onClick = { emotionImage = null })
                                .size(width = imageButtonSize, height = 24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .border(1.dp, Color.Black, RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text(text = "초기화", style = MaterialTheme.typography.bodySmall) }
                    }
                }

                //감정 추가 버튼
                AppButton(
                    enabled = emotionName.isNotBlank() && emotionCategory != null,
                    onClick = {
                        onAddEmotion(
                            emotionName,
                            emotionCategory!!,
                            emotionImage
                        )
                        onDismiss()
                    }
                ) { Text(text = "추가하기", style = MaterialTheme.typography.bodyLarge) }
            }
        }
    }
}

@Preview
@Composable
private fun EmotionBottomSheetPreview(){
    AppTheme {
        EmotionBottomSheet(
            uiState = EmotionUiState(),
            selectDate = "",
            onDismiss = {},
            onUpdateSearchQuery = {},
            onCreateDiaryCard = { _, _ -> },
            onFilter = {},
            onShowAddEmotionDialog = {},
            onShowDeActiveEmotionDialog = {},
            onResetEmotionState = {},
            isFolded = false,
            onToggleFold = {}
        )
    }
}

//@Preview
//@Composable
//private fun AddEmotionDialogPreview(){
//    AppTheme {
//        AddEmotionDialog(
//            onDismiss = {},
//            onAddEmotion = { _, _ -> }
//        )
//    }
//}
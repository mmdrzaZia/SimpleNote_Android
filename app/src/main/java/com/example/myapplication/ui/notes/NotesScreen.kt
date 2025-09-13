package com.example.myapplication.ui.notes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.myapplication.data.local.NoteEntity
import com.example.myapplication.ui.viewmodels.NotesViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.cos
import kotlin.math.sin

private val PurpleFab = Color(0xFF5B4DFF)
private val DarkText = Color(0xFF1C1C1C)
private val CardYellow = Color(0xFFFFF4CC)
private val SearchBg = Color(0xFFF2F2F7)
private val UnselectedText = Color(0xFF666666)

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun NotesScreen(
    onOpen: (Int) -> Unit,
    onCreate: () -> Unit,
    onProfile: () -> Unit,
    vm: NotesViewModel = hiltViewModel()
) {
    val notes = vm.notes.collectAsLazyPagingItems()
    var search by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        snapshotFlow { search }
            .debounce(300)
            .distinctUntilChanged()
            .collect { vm.setQuery(it) }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
                    label = {
                        Text(
                            "Home",
                            color = if (selectedTab == 0) PurpleFab else UnselectedText,
                            fontSize = 13.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurpleFab,
                        unselectedIconColor = UnselectedText,
                        indicatorColor = Color.Transparent
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; onProfile() },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = {
                        Text(
                            "Settings",
                            color = if (selectedTab == 1) PurpleFab else UnselectedText,
                            fontSize = 13.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurpleFab,
                        unselectedIconColor = UnselectedText,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreate,
                containerColor = PurpleFab,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add", tint = Color.White)
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(pad)
                .padding(horizontal = 16.dp)
        ) {
            val isLoading = notes.loadState.refresh is LoadState.Loading
            val isEmpty = !isLoading && notes.itemCount == 0

            if (isLoading) {
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Column
            }

            if (!isEmpty) {
                Spacer(Modifier.height(12.dp))

                SearchField(
                    value = search,
                    onValueChange = { search = it },
                    showIcon = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Notes",
                        color = DarkText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 96.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = notes.itemSnapshotList.items,
                        key = { it.id }
                    ) { note ->
                        NoteCard(
                            note = note,
                            onClick = { onOpen(note.id) }
                        )
                    }
                }
            } else {
                EmptyNotesHint(
                    title = "Start Your Journey",
                    subtitle = "Every big step start with small step.\nNotes your first idea and start your journey!",
                    arrowColor = PurpleFab,
                    bottomPadding = 96.dp
                )
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    showIcon: Boolean,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                "Search...",
                color = Color(0xFF999999),
                fontSize = 14.sp
            )
        },
        singleLine = true,
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SearchBg),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = SearchBg,
            unfocusedContainerColor = SearchBg,
            disabledContainerColor = SearchBg,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = DarkText,
            focusedTextColor = DarkText,
            unfocusedTextColor = DarkText
        ),
        leadingIcon = if (showIcon) {
            { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color(0xFF999999)) }
        } else null
    )
}

@Composable
private fun NoteCard(
    note: NoteEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = CardYellow,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = note.title,
                color = DarkText,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = note.description,
                color = DarkText.copy(alpha = 0.8f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
private fun EmptyNotesHint(
    title: String,
    subtitle: String,
    arrowColor: Color,
    bottomPadding: Dp
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = bottomPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Text(
                text = title,
                color = DarkText,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = DarkText.copy(alpha = 0.7f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 24.dp)
        ) {
            CurvedArrowToFab(color = arrowColor, strokeWidth = 3.dp, alpha = 0.45f)
        }
    }
}

@Composable
private fun CurvedArrowToFab(
    color: Color,
    strokeWidth: Dp,
    alpha: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val start = Offset(w * 0.78f, h * 0.65f)
        val ctrl1 = Offset(w * 0.90f, h * 0.85f)
        val ctrl2 = Offset(w * 0.62f, h * 0.90f)
        val end = Offset(w * 0.55f, h * 1.0f)

        val path = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, end.x, end.y)
        }

        drawPath(
            path = path,
            color = color.copy(alpha = alpha),
            style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        )

        val headLen = 16.dp.toPx()
        val angle = kotlin.math.atan2(
            (end.y - ctrl2.y).toDouble(),
            (end.x - ctrl2.x).toDouble()
        ).toFloat()

        val left = Offset(
            x = end.x - headLen * cos(angle - 0.6f),
            y = end.y - headLen * sin(angle - 0.6f)
        )
        val right = Offset(
            x = end.x - headLen * cos(angle + 0.6f),
            y = end.y - headLen * sin(angle + 0.6f)
        )

        drawLine(
            color = color.copy(alpha = alpha),
            start = end,
            end = left,
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color.copy(alpha = alpha),
            start = end,
            end = right,
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round
        )
    }
}

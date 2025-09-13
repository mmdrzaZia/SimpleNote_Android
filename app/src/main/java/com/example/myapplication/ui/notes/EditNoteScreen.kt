package com.example.myapplication.ui.notes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.ui.viewmodels.NotesViewModel
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Purple = Color(0xFF5B4DFF)
private val DarkText = Color(0xFF1C1C1C)
private val Hint = Color(0xFF5F6368)
private val Danger = Color(0xFFD32F2F)

private fun formatUpdatedAtToLocal(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    val inputs = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss"
    )
    for (pattern in inputs) {
        try {
            val inFmt = SimpleDateFormat(pattern, Locale.US)
            if (!pattern.endsWith("X")) inFmt.timeZone = TimeZone.getTimeZone("UTC")
            val date: Date = inFmt.parse(iso) ?: continue
            val outFmt = SimpleDateFormat("HH:mm, dd MMM yyyy", Locale.getDefault())
            outFmt.timeZone = TimeZone.getDefault()
            return outFmt.format(date)
        } catch (_: ParseException) {
        } catch (_: IllegalArgumentException) {
        }
    }
    return iso
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditNoteScreen(
    noteId: Int?,
    onDone: () -> Unit,
    vm: NotesViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var prefillingDone by remember { mutableStateOf(false) }

    var existingNote by remember { mutableStateOf<com.example.myapplication.data.local.NoteEntity?>(null) }

    LaunchedEffect(noteId) {
        if (noteId != null) {
            vm.noteFlow(noteId).collect { note ->
                existingNote = note
            }
        }
    }

    LaunchedEffect(existingNote, noteId) {
        if (noteId != null && !prefillingDone && existingNote != null) {
            title = existingNote!!.title
            description = existingNote!!.description
            prefillingDone = true
        }
    }

    val formattedLastEdited by remember(existingNote?.updated_at) {
        mutableStateOf(formatUpdatedAtToLocal(existingNote?.updated_at))
    }

    var showDeleteSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(start = 12.dp, top = 32.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        if (title.isNotBlank() || description.isNotBlank()) {
                            if (noteId == null) vm.add(title, description)
                            else vm.update(noteId, title, description)
                        }
                        onDone()
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = Purple)
                    Spacer(Modifier.width(6.dp))
                    Text("Back", color = Purple, fontSize = 14.sp)
                }
            }
        },
        bottomBar = {
            Surface(color = Color.White) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (formattedLastEdited.isNotEmpty())
                            "Last edited on $formattedLastEdited" else "",
                        color = DarkText.copy(alpha = 0.55f),
                        fontSize = 12.sp
                    )
                    if (noteId != null) {
                        FilledIconButton(
                            onClick = { showDeleteSheet = true }, // ← open bottom sheet
                            shape = RoundedCornerShape(8.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = Purple,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                        }
                    } else {
                        Spacer(Modifier.size(40.dp))
                    }
                }
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .imePadding()
                .padding(pad)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Title
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = {
                    Text(
                        "Title",
                        color = DarkText.copy(alpha = 0.8f),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                ),
                visualTransformation = VisualTransformation.None,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Purple,
                    focusedTextColor = DarkText,
                    unfocusedTextColor = DarkText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp)
            )

            TextField(
                value = description,
                onValueChange = { description = it },
                placeholder = {
                    Text("Feel Free to Write Here…", color = Hint, fontSize = 15.sp)
                },
                textStyle = LocalTextStyle.current.copy(
                    fontSize = 15.sp,
                    color = DarkText,
                    lineHeight = 22.sp
                ),
                minLines = 12,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Purple,
                    focusedTextColor = DarkText,
                    unfocusedTextColor = DarkText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
            )
        }
    }

    if (showDeleteSheet && noteId != null) {
        ModalBottomSheet(
            onDismissRequest = { showDeleteSheet = false },
            sheetState = sheetState,
            dragHandle = {},
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Want to Delete this Note?",
                        color = DarkText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showDeleteSheet = false }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close")
                    }
                }

                Divider(Modifier.padding(top = 8.dp, bottom = 4.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showDeleteSheet = false
                            vm.delete(noteId)
                            onDone()
                        }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = Danger
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Delete Note",
                        color = Danger,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

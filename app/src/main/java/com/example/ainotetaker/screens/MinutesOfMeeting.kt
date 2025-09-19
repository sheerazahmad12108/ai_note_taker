package com.example.ainotetaker.screens

import android.view.MotionEvent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ainotetaker.R
import com.github.skydoves.colorpicker.compose.AlphaSlider
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import com.mohamedrejeb.richeditor.model.RichTextState
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditor
import com.mohamedrejeb.richeditor.ui.material3.RichTextEditorDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MinutesOfMeeting(navController: NavController) {

    val richTextState = rememberRichTextState()
    var isFocused by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var currentTextSize by remember { mutableStateOf(16.sp) } // default size

    // custom selection colors
    val customSelectionColors = TextSelectionColors(
        handleColor = Color.White,                       // the draggable handles
        backgroundColor = Color.White.copy(alpha = 0.3f) // selection highlight background
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = {
                    navController.popBackStack()
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.back_icon),
                        modifier = Modifier.size(20.dp),
                        tint = Color.White,
                        contentDescription = "Back",
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Minutes of Meeting",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
//                    .graphicsLayer(
//                        scaleX = scale,
//                        scaleY = scale,
//                        shape = RoundedCornerShape(20.dp),
//                        clip = true
//                    )
                    .background(
                        brush = Brush.horizontalGradient( // glass gradient
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ),
//                    .pointerInteropFilter { motionEvent ->
//                        when (motionEvent.action) {
//                            MotionEvent.ACTION_DOWN -> pressed = true
//                            MotionEvent.ACTION_UP -> {
//                                pressed = false
//                            }
//
//                            MotionEvent.ACTION_CANCEL -> pressed = false
//                        }
//                        true
//                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Start, // equal spacing
                    verticalAlignment = Alignment.CenterVertically

                ) {

                    ScalableIconButton(R.drawable.font_decrease_icon, "Decrease") {
                        val newSize = (currentTextSize.value - 2).coerceAtLeast(8f) // min 8sp
                        currentTextSize = newSize.sp
                        richTextState.addSpanStyle(
                            SpanStyle(fontSize = currentTextSize)
                        )
                    }

                    ScalableIconButton(R.drawable.fon_increase_icon, "Decrease") {
                        val newSize = (currentTextSize.value + 2).coerceAtLeast(8f) // min 8sp
                        currentTextSize = newSize.sp
                        richTextState.addSpanStyle(
                            SpanStyle(fontSize = currentTextSize)
                        )
                    }

                    ScalableIconButton(R.drawable.font_color_icon, "Bold") {
                        showColorPicker = true
                    }

                    ScalableIconButton(R.drawable.bold_icon, "Bold") {
                        richTextState.toggleSpanStyle(SpanStyle(fontWeight = FontWeight.Bold))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ScalableIconButton(R.drawable.italic_icon, "Italic") {
                        richTextState.toggleSpanStyle(SpanStyle(fontStyle = FontStyle.Italic))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ScalableIconButton(R.drawable.bullet_icon, "Bullet") {
                        richTextState.toggleUnorderedList()
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ScalableIconButton(R.drawable.underline_icon, "Underline") {
                        richTextState.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ScalableIconButton(R.drawable.stroke_icon, "Stroke") {
                        richTextState.toggleSpanStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        brush = Brush.verticalGradient( // glass gradient
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 0.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.Transparent
                ),
            ) {

                Box(modifier = Modifier.fillMaxSize()) {
                    // 👇 show placeholder only when editor is empty
                    if (!isFocused && richTextState.annotatedString.text.isEmpty()) {
                        Text(
                            text = "Type your text here...",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = Color.White.copy(alpha = 0.5f)
                            ),
                            textAlign = TextAlign.Start,
                            modifier = Modifier
                                .wrapContentSize()
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }

                    CompositionLocalProvider(
                        LocalContentColor provides Color.White,
                        LocalTextStyle provides MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        LocalTextSelectionColors provides customSelectionColors
                    ) {
                        RichTextEditor(
                            state = richTextState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .padding(
                                    horizontal = 6.dp,
                                    vertical = 0.dp
                                ) // 👈 internal padding for text
                                .focusable(true) // 👈 important
                                .onFocusChanged { focusState ->
                                    isFocused = focusState.isFocused
                                },
                            colors = RichTextEditorDefaults.richTextEditorColors(
                                containerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Color.White // 👈 makes caret white
                            )
                        )
                    }
                }
            }

            if (showColorPicker) {

                HsvColorPickerPopup(
                    richTextState = richTextState,
                    onDismiss = { showColorPicker = false }
                )

            }

        }
    }

}

@Composable
fun ScalableIconButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        label = "iconScale"
    )

    IconButton(
        onClick = onClick,
        modifier = Modifier
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                shape = RoundedCornerShape(20.dp),
                clip = true
            )
            .pointerInteropFilter { motionEvent ->
                when (motionEvent.action) {
                    MotionEvent.ACTION_DOWN -> pressed = true
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> pressed = false
                }
                false
            }
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(28.dp)
        )
    }
}


@Composable
fun ColorPickerPopup(
    richTextState: RichTextState,
    onDismiss: () -> Unit
) {
    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.White)

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Pick a color") },
        text = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                colors.forEach { c ->
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(c, CircleShape)
                            .clickable {
                                richTextState.addSpanStyle(
                                    SpanStyle(color = c) // 👈 apply selected color
                                )
                                onDismiss()
                            }
                    )
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun HsvColorPickerPopup(
    richTextState: RichTextState,
    onDismiss: () -> Unit
) {
    // Controller handles color selection state
    val controller = rememberColorPickerController()
    var pickedColor by remember { mutableStateOf(Color.White) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pick a color") },
        text = {
            Column {
                HsvColorPicker(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(10.dp),
                    controller = controller,
                    onColorChanged = { envelope: ColorEnvelope ->
                        pickedColor = envelope.color
                    }
                )
                AlphaSlider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(35.dp)
                        .padding(horizontal = 10.dp),
                    controller = controller
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                richTextState.addSpanStyle(SpanStyle(color = pickedColor))
                onDismiss()
            }) {
                Text("Apply")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}




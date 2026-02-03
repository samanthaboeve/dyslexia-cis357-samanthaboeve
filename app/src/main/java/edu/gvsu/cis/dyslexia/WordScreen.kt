package edu.gvsu.cis.dyslexia

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.gvsu.cis.dyslexia.ui.theme.DyslexiaTheme
import kotlin.math.roundToInt

@Composable
fun WordScreen(modifier: Modifier = Modifier, viewModel: AppViewModel) {
    val letters by viewModel.letters.collectAsState()
    val removedLetter by viewModel.removedLetter.collectAsState()

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val letterSize = remember<Int>(letters) {
        (0.8 * screenWidth / letters.size).roundToInt()
    }

    // UI variables and logic for drag control
    var textBoxSize by remember { mutableStateOf(IntSize.Zero) }
    var dragDistance by remember { mutableStateOf(Offset.Zero) }
    var dragBeginAt by remember { mutableStateOf(Offset.Zero) }
    // Index of the current blank box
    var blankBoxIndex by remember { mutableStateOf<Int?>(null) }
    // relative index of the pointer with respect to the Row of LetterBox
    var pointerIndex by remember { mutableStateOf<Int?>(null) }

    // Convert x-offset to zero-based index of letter box in the Row of LetterBox
    fun offsetToTextBoxIndex(xOffset: Float): Int {
        val xPercentage = (xOffset / textBoxSize.width).coerceIn(0f, 1f)
        return (xPercentage * letters.size).toInt()
    }

    val dragNDrop = Modifier.pointerInput(Unit) {
        detectDragGestures(
            onDragStart = {
                dragBeginAt = it
                dragDistance = Offset.Zero
                blankBoxIndex = offsetToTextBoxIndex(it.x)
                viewModel.removeLetterAt(blankBoxIndex!!)
            },
            onDragEnd = {
                blankBoxIndex = null
                pointerIndex = null
                dragBeginAt = Offset.Zero
                dragDistance = Offset.Zero
                viewModel.unremoveLetter()
            },
            onDrag = { change, dragAmount ->
                change.consume()
                dragDistance += dragAmount
                val currentOffsetX = dragBeginAt.x + dragDistance.x
                pointerIndex = offsetToTextBoxIndex(currentOffsetX)
                if (pointerIndex != blankBoxIndex && pointerIndex != null && blankBoxIndex != null) {
                    viewModel.swapLetters(pointerIndex!!, blankBoxIndex!!)
                    blankBoxIndex = pointerIndex
                }
            }
        )
    }
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.Companion.CenterHorizontally
    ) {
        Button(onClick = { viewModel.selectNewWord() }) {
            Text("New Word")
        }
        Box(
            contentAlignment = Alignment.Center, modifier = Modifier
                .fillMaxSize()
        ) {
            // Use an extra letter "hidden" behind the letter box for dragging effect
            if (removedLetter != null) {
                // The Box Alignment.Center will place the hidden BigLetter at the center
                // of the Row of BigLetters
                BigLetter(
                    letter = removedLetter!!, size = letterSize.dp,
                    modifier = Modifier.offset {
                        // Determine the relative drag starting point w.r.t to the
                        // center of the rectangle. The value offCenter will be positive
                        // when the drag gesture begins at the right half of the letter box
                        val offCenter = dragBeginAt.x - textBoxSize.width / 2
                        if (blankBoxIndex == null)
                            IntOffset.Zero
                        else IntOffset(
                            x = (dragDistance.x + offCenter).roundToInt(),
                            y = dragDistance.y.roundToInt()
                        )
                    })
            }
            Row(modifier = dragNDrop
                .onGloballyPositioned {
                    // Remember the overall size of the rectangle holding random letters
                    textBoxSize = it.size
                }
                .background(Color.Gray)) {
                letters.forEach {
                    BigLetter(letter = it, size = letterSize.dp)
                }

            }
        }
    }
}


@Composable
fun BigLetter(
    modifier: Modifier = Modifier,
    size: Dp,
    letter: Char?
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(if (letter != null) Color.Green else Color.White)
            .size(size)
            .border(1.dp, Color.Black, shape = RoundedCornerShape(4.dp))
    ) {
        Text(letter?.toString() ?: "", fontSize = (0.60 * size.value).sp)
    }
}

@Preview(showBackground = true)
@Composable
fun WordScreenPreview() {
    DyslexiaTheme {
        WordScreen(viewModel = AppViewModel())
    }
}
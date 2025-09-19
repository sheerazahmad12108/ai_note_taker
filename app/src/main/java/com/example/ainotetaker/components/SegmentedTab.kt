package com.example.ainotetaker.components

import android.content.Context
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ainotetaker.R
import kotlinx.coroutines.launch

@Composable
fun SegmentedTab(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<String>
) {
//    val tabs = listOf(context.resources.getString(R.string.original), context.resources.getString(R.string.summary))
    val backgroundColor = Color(0xFF1E2A38)

    BoxWithConstraints(
        modifier = modifier
            .height(50.dp)
            .padding(horizontal = 32.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color.Transparent)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient( // you can also use radialGradient or sweepGradient
//                    colors = listOf(Color(0xFFff7e5f), Color(0xFFfeb47b)) // gradient colors
                    colors = listOf(
                        Color.White.copy(alpha = 0.5f),
                        Color.White.copy(alpha = 0.1f)
                    ) // gradient colors
                ),
                shape = RoundedCornerShape(30.dp) // optional: rounded border
            )
    ) {

        val tabWidth = maxWidth / tabs.size

        // Indicator offset animation
        val indicatorOffset by animateDpAsState(
//            targetValue = with(LocalDensity.current) { (selectedIndex * (1f / tabs.size)).dp * 325 }, // flexible for any count
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ), label = "indicator"
        )

        // Animated Indicator Background
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(1f / tabs.size) // 👈 each tab equal width
                .padding(6.dp)
                .offset(x = indicatorOffset)
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
        )

        Row(Modifier.fillMaxSize()) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(30.dp))
                        .clickable { onTabSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) backgroundColor else Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

//@Composable
//fun SegmentedSubTab(
//    modifier: Modifier = Modifier,
//    selectedIndex: Int,
//    onTabSelected: (Int) -> Unit,
//    context: Context,
//    tabs: List<String>
//) {
////    val tabs = listOf(context.resources.getString(R.string.original), context.resources.getString(R.string.summary))
//    val backgroundColor = Color(0xFF1E2A38)
//
//    BoxWithConstraints(
//        modifier = modifier
//            .height(50.dp)
//            .padding(horizontal = 2.dp)
//            .background(Color.Transparent)
//    ) {
//
//        // Scroll state for horizontal scroll
//        val scrollState = rememberScrollState()
//
//        val tabWidth = maxWidth / tabs.size
//
//        // Indicator offset animation
//        val indicatorOffset by animateDpAsState(
////            targetValue = with(LocalDensity.current) { (selectedIndex * (1f / tabs.size)).dp * 325 }, // flexible for any count
//            targetValue = tabWidth * selectedIndex,
//            animationSpec = spring(
//                dampingRatio = Spring.DampingRatioMediumBouncy,
//                stiffness = Spring.StiffnessLow
//            ), label = "indicator"
//        )
//
//        // Animated Indicator Background
//        Box(
//            modifier = Modifier
//                .fillMaxHeight()
//                .fillMaxWidth(1f / tabs.size) // 👈 each tab equal width
//                .padding(6.dp)
//                .offset(x = indicatorOffset)
//                .clip(RoundedCornerShape(30.dp))
//                .background(Color.White)
//        )
//
//        Row(Modifier.fillMaxSize()) {
//            tabs.forEachIndexed { index, tab ->
//                val isSelected = index == selectedIndex
//                Box(
//                    modifier = Modifier
//                        .weight(1f)
//                        .fillMaxHeight()
//                        .clip(RoundedCornerShape(30.dp))
//                        .clickable { onTabSelected(index) },
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(
//                        text = tab,
//                        color = if (isSelected) backgroundColor else Color.White,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                }
//            }
//        }
//    }
//}

@Composable
fun SegmentedSubTab(
    modifier: Modifier = Modifier,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<String>
) {
    val backgroundColor = Color(0xFF1E2A38)

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // store tab positions and widths
    val tabPositions = remember { mutableStateListOf<Pair<Int, Int>>() }

    // store parent (Row) width
    var parentWidth by remember { mutableStateOf(0) }

    Box(
        modifier = modifier
            .height(50.dp)
            .background(Color.Transparent)
            .onGloballyPositioned { coords ->
                parentWidth = coords.size.width
            }
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .fillMaxHeight()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == selectedIndex

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .onGloballyPositioned { coords ->
                            val x = coords.positionInParent().x.toInt()
                            val width = coords.size.width
                            if (tabPositions.size > index) {
                                tabPositions[index] = x to width
                            } else {
                                tabPositions.add(x to width)
                            }
                        }
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (isSelected) Color.White else backgroundColor)
                        .clickable {
                            onTabSelected(index)
                            coroutineScope.launch {
                                if (parentWidth > 0 && tabPositions.size > index) {
                                    val (x, width) = tabPositions[index]
                                    val target = x + width / 2 - parentWidth / 2
                                    scrollState.animateScrollTo(
                                        target.coerceIn(0, scrollState.maxValue)
                                    )
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        color = if (isSelected) backgroundColor else Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun SegmentedSubTabPreview() {
    SegmentedSubTab(
        modifier = Modifier,
        selectedIndex = 0,
        onTabSelected = {},
        tabs = listOf(
            "all",
            "Audio to Text",
            "Video to Text",
            "Minutes of Meetings",
            "AI Summarizer"
        )
    )
}

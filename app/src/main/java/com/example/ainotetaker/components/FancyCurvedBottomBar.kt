package com.example.ainotetaker.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ainotetaker.R

@Composable
fun FancyCurvedBottomBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    barHeight: Dp = 110.dp,
    curveWidth: Dp = 110.dp,
    curveHeight: Dp = 50.dp,
    iconRise: Dp = 30.dp,
    circleRadius: Dp = 24.dp,
    circleExtraLift: Dp = 0.dp, // Extra lift for gradient circle
    onItemSelected: (Int) -> Unit
) {
//    var selectedIndex by remember { mutableIntStateOf(0) }
    val itemPositions = remember { mutableStateListOf<Float>() }
    var barWidthPx by remember { mutableFloatStateOf(0f) }

    // Animate curve position
    val targetCenterX = if (itemPositions.size > selectedIndex) {
        itemPositions[selectedIndex] + barWidthPx / items.size / 2f
    } else 0f

    val animatedCenterX by animateFloatAsState(
        targetValue = targetCenterX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    Box(
        modifier = modifier
            .height(barHeight)
            .fillMaxWidth()
            .padding(horizontal = 80.dp, vertical = 20.dp)
            .background(Color.Transparent)
            .onGloballyPositioned { coords ->
                barWidthPx = coords.size.width.toFloat()
            }
    ) {

        // Draw curved background
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 36.dp, bottomEnd = 36.dp))
        ) {
            val curveW = curveWidth.toPx()
            val curveH = curveHeight.toPx()

            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(animatedCenterX - curveW / 2f, 0f)

                cubicTo(
                    animatedCenterX - curveW / 4f, 0f,
                    animatedCenterX - curveW / 4f, curveH,
                    animatedCenterX, curveH
                )
                cubicTo(
                    animatedCenterX + curveW / 4f, curveH,
                    animatedCenterX + curveW / 4f, 0f,
                    animatedCenterX + curveW / 2f, 0f
                )

                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

//            // 🔥 Shadow for the curve
//            drawPath(
//                path = path,
//                color = Color.Black.copy(alpha = 0.4f),
//                style = Fill,
//                // blur effect for shadow
//                alpha = 1f,
//                blendMode = BlendMode.SrcOver
//            )

            drawPath(path = path, color = Color(0x15FFFFFF)) // Shadow layer
            translate(top = -4f) {
                drawPath(path = path, color = Color(0x15FFFFFF)) // Foreground layer
            }
        }

        // Nav items
        Row(modifier = Modifier.fillMaxSize()) {
            items.forEachIndexed { index, item ->
                val isSelected = selectedIndex == index

                val rise by animateDpAsState(
                    targetValue = if (isSelected) iconRise else 0.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onGloballyPositioned { coords ->
                            val x = coords.positionInParent().x
                            if (itemPositions.size <= index) itemPositions.add(x)
                            else itemPositions[index] = x
                        }
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            onItemSelected(index)
                        }
                ) {
                    if (isSelected) {
                        // Gradient circle behind the icon
                        Canvas(
                            modifier = Modifier
                                .size(circleRadius * 2)
                                .offset(y = -rise - circleExtraLift)
                        ) {

                            drawCircle(
                                brush = Brush.radialGradient(
//                                    colors = listOf(Color(0xFF007BFF), Color(0xFF007BFF)),
                                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
                                    center = Offset(size.width / 2, size.height / 2),
                                    radius = size.minDimension / 2f
                                )
                            )
                        }
                    }

                    // Icon
                    Icon(
                        painter = painterResource(if (isSelected) item.selectedIcon else item.icon),
                        contentDescription = item.label,
                        tint = if (isSelected) Color.Black else Color.White,
                        modifier = Modifier
                            .offset(y = -rise)
                            .size(28.dp)
                    )
                }
            }
        }
    }
}

data class BottomNavItem(
    val label: String,
    val icon: Int,
    val selectedIcon: Int,
    val route: String
)

@Preview(showBackground = true)
@Composable
fun PreviewFancyCurvedBottomBar(){
    val items = listOf(
        BottomNavItem("Home", R.drawable.home_bottom_icon, R.drawable.home_bottom_icon, "home"),
        BottomNavItem(
            "Voice",
            R.drawable.mic_bottom_nav_icon,
            R.drawable.mic_bottom_nav_icon,
            "record_voice"
        ),
        BottomNavItem("AI Chat", R.drawable.ai_chat_icon, R.drawable.ai_chat_icon, "ai_chat")
    )
    FancyCurvedBottomBar(items = items,1) {

    }
}






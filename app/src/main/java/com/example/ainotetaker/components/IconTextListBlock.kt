package com.example.ainotetaker.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.ainotetaker.R

@Composable
fun IconTextListBlock(
    modifier: Modifier,
    items: List<TextObject>,
    version: String = "",
    onItemClick: (TextObject) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
//            .height(350.dp) // Optional: set min height for vertical centering
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center // Center column vertically
    ) {
        Column(
            verticalArrangement = Arrangement.Center // Center items vertically
        ) {
            items.forEachIndexed { index, item ->
                if (index == 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if(index == items.lastIndex){
                    IconTextRow(modifier = Modifier.graphicsLayer(alpha = 1f), item = item, onClick = { onItemClick(item) }, version = version)
                } else {
                    IconTextRow(modifier = Modifier.graphicsLayer(alpha = 0f), item = item, onClick = { onItemClick(item) }, version = version)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Show divider except after the last item
                if (index != items.lastIndex) {
                    Divider(
                        color = Color.LightGray,
                        thickness = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun IconTextRow(modifier: Modifier, item: TextObject, onClick: () -> Unit, version:String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .background(Color.Transparent)
    ) {
        Icon(
            painter = painterResource(id = item.icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = item.name,
            style = TextStyle(color = Color.White)
        )
        Spacer(Modifier.weight(1f))
        Text(
            modifier = modifier,
            text = version,
            style = TextStyle(color = Color.White)
        )

    }
}


//@Preview(showBackground = true)
//@Composable
//fun IconTextListBlockPreview() {
//    MaterialTheme {
//        val items = listOf(
//            TextObject("Language", R.drawable.settings_language_icon),
//            TextObject("Email Support", R.drawable.settings_email_icon),
//            TextObject("Privacy Policy", R.drawable.settings_privacy_icon),
//            TextObject("Terms of Service", R.drawable.settings_terms_icon),
//            TextObject("Like us, Rate us", R.drawable.settings_rate_icon),
//            TextObject("Version", R.drawable.settings_version_icon)
//        )
//        IconTextListBlock(modifier = Modifier, items) {
//            Log.d("ItemClicked", "Item clicked: ${it.name}")
//        }
//    }
//}

data class TextObject(
    val name: String,
    val icon: Int
)
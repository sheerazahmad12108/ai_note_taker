import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import com.example.ainotetaker.utils.AppPreferences


@Composable
fun TypingTextScreen(
    navController: NavController, appPreferences: AppPreferences
) {

//    val hasSeenWalkthrough by appPreferences.hasSeenWalkthrough.collectAsState(initial = false)

    val context = LocalContext.current
    val preferenceManager = remember { AppPreferences(context) }
    val fullText = "Get started with AI Note Taker.\n\n" + " Create your first note\n" +
            "explore a seamless \n" +
            "note-taking experience."
    var displayedText by remember { mutableStateOf("") }
    var typingFinished by remember { mutableStateOf(false) }

    // Typing animation
    LaunchedEffect(Unit) {
        displayedText = ""
        for (char in fullText) {
            displayedText += char
            delay(50)
        }
        typingFinished = true
    }

//     Wait 2 seconds after typing, then navigate
    LaunchedEffect(typingFinished) {
        if (typingFinished) {
            preferenceManager.onboardingCompleted = true
            delay(1000L)
            navController.navigate("main") {
                popUpTo("typingTextScreen") { inclusive = true }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        Column(modifier = Modifier.padding(16.dp).align(Alignment.Center)) {
//            Text(text = "Ai Note Taker", fontSize = 24.sp, color = Color.White)
//
//            Spacer(modifier = Modifier.height(32.dp))

            Text(text = displayedText, fontSize = 32.sp, color = Color.White)
        }

    }
}


package com.example.flashhack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashhack.ui.theme.FlashHackTheme

sealed class Screen {
    data object Welcome : Screen()
    data object Quiz : Screen()
    data object Score : Screen()
    data object Review : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlashHackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        LifeHacksQuizApp()
                    }
                }
            }
        }
    }
}

@Composable
fun LifeHacksQuizApp() {
    val hacksList = remember {
        listOf(
            HackItem("Freezing your phone in the freezer makes it charge faster", false, "Extreme cold can damage your battery and reduce its capacity."),
            HackItem("Reheating pizza with a glass of water in the microwave keeps it crispy", true, "The water absorbs excess microwave energy, preventing the crust from becoming rubbery."),
            HackItem("Swallowing gum takes 7 years to digest", false, "While gum isn't fully digested, it passes through your system at the same rate as other food."),
            HackItem("Using baking soda and vinegar can unclog drains effectively", true, "The chemical reaction creates pressure and foam that can help dislodge minor clogs."),
            HackItem("Humans only use 10% of their brain", false, "Brain imaging shows that humans use virtually every part of their brain active almost all the time."),
            HackItem("Adding salt to water makes it boil faster", false, "Salt actually increases the boiling point. The amount used in cooking makes a negligible difference."),
            HackItem("Placing bananas in a paper bag speeds up ripening", true, "The bag traps ethylene gas, which bananas produce to ripen."),
            HackItem("Eating carrots improves night vision", false, "Carrots are healthy, but they won't give you superhuman night vision. This was WWII propaganda."),
            HackItem("Copper bracelets can relieve arthritis pain", false, "Studies show copper bracelets have no more effect on pain than a placebo."),
            HackItem("Old dogs cannot learn new tricks", false, "Dogs can learn at any age; it just might take a bit more patience.")
        )
    }

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Welcome) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var showFeedback by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF667eea),
                        Color(0xFF764ba2)
                    )
                )
            )
    ) {
        when (currentScreen) {
            is Screen.Welcome -> WelcomeScreen(
                onStartClick = { currentScreen = Screen.Quiz }
            )
            is Screen.Quiz -> QuizScreen(
                hacksList = hacksList,
                currentQuestionIndex = currentQuestionIndex,
                score = score,
                showFeedback = showFeedback,
                isCorrect = isCorrect,
                onAnswerClick = { userAnswer ->
                    val correctAnswer = hacksList[currentQuestionIndex].isHack
                    isCorrect = userAnswer == correctAnswer

                    if (isCorrect) {
                        score++
                    }
                    showFeedback = true
                },
                onNextClick = {
                    if (currentQuestionIndex < hacksList.size - 1) {
                        currentQuestionIndex++
                        showFeedback = false
                    } else {
                        currentScreen = Screen.Score
                    }
                }
            )
            is Screen.Score -> ScoreScreen(
                score = score,
                totalQuestions = hacksList.size,
                onReviewClick = { currentScreen = Screen.Review },
                onRetakeClick = {
                    currentQuestionIndex = 0
                    score = 0
                    showFeedback = false
                    currentScreen = Screen.Quiz
                }
            )
            is Screen.Review -> ReviewScreen(
                hacksList = hacksList,
                onBackClick = {
                    currentQuestionIndex = 0
                    score = 0
                    showFeedback = false
                    currentScreen = Screen.Welcome
                }
            )
        }
    }
}

@Composable
fun WelcomeScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Life Hacks Quiz",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Spot the Real Hacks from Urban Myths!",
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Test your knowledge about popular life hacks and internet myths. Can you tell the difference between what actually works and what's just folklore? Answer 10 questions and find out!",
                fontSize = 16.sp,
                color = Color(0xFF333333),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onStartClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Start Quiz",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF667eea)
            )
        }
    }
}

@Composable
fun QuizScreen(
    hacksList: List<HackItem>,
    currentQuestionIndex: Int,
    score: Int,
    showFeedback: Boolean,
    isCorrect: Boolean,
    onAnswerClick: (Boolean) -> Unit,
    onNextClick: () -> Unit
) {
    val currentHack = hacksList[currentQuestionIndex]
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Progress and Score
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentQuestionIndex + 1}/${hacksList.size}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = "Score: $score",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1) / hacksList.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Question Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentHack.statement,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center
                )

                if (showFeedback) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isCorrect) "Correct! ✓" else "Wrong! ✗",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentHack.explanation,
                                fontSize = 14.sp,
                                color = Color(0xFF333333),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Answer Buttons
        if (!showFeedback) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onAnswerClick(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "✓ HACK (True)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = { onAnswerClick(false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF44336)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "✗ MYTH (False)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        } else {
            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (currentQuestionIndex < hacksList.size - 1) "Next Question" else "See Results",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF667eea)
                )
            }
        }
    }
}

@Composable
fun ScoreScreen(
    score: Int,
    totalQuestions: Int,
    onReviewClick: () -> Unit,
    onRetakeClick: () -> Unit
) {
    val percentage = if (totalQuestions > 0) (score * 100) / totalQuestions else 0
    val feedbackTitle = when {
        percentage >= 80 -> "Master Hacker! 🎯"
        percentage >= 60 -> "Great job! 👍"
        else -> "Keep practicing! 💪"
    }

    val feedbackMessage = when {
        percentage >= 80 -> "You're a life hack expert! Outstanding performance!"
        percentage >= 60 -> "Good work! You know your facts from fiction!"
        else -> "Don't worry, knowledge comes with practice. Try again!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Quiz Complete!",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$score / $totalQuestions",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF667eea)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$percentage%",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF764ba2)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = feedbackTitle,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = feedbackMessage,
                    fontSize = 16.sp,
                    color = Color(0xFF666666),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onReviewClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Review Answers",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF667eea)
                )
            }
            // button

            Button(
                onClick = onRetakeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFD54F)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Retake Quiz",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
            }
        }
    }
}

@Composable
fun ReviewScreen(
    hacksList: List<HackItem>,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Review All Answers",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            hacksList.forEachIndexed { index, hack ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "${index + 1}. ${hack.statement}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF333333)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Answer: ${if (hack.isHack) "✓ HACK (True)" else "✗ MYTH (False)"}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hack.isHack) Color(0xFF4CAF50) else Color(0xFFF44336)
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = hack.explanation,
                            fontSize = 12.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }
            }
        }
        // back button

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Back to Home",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF667eea)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LifeHacksQuizAppPreview() {
    FlashHackTheme {
        LifeHacksQuizApp()
    }
}

package com.show.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.show.quiz.ui.theme.QuizTheme

data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

val quizQuestions = listOf(
    Question(
        text = "What is the capital of France?",
        options = listOf("Berlin", "Madrid", "Paris", "Rome"),
        correctIndex = 2
    ),
    Question(
        text = "Which language is Jetpack Compose written in?",
        options = listOf("Java", "Kotlin", "Dart", "Swift"),
        correctIndex = 1
    ),
    Question(
        text = "What does CPU stand for?",
        options = listOf(
            "Central Processing Unit",
            "Computer Personal Unit",
            "Central Process Utility",
            "Control Processing Unit"
        ),
        correctIndex = 0
    ),
    Question(
        text = "Which planet is known as the Red Planet?",
        options = listOf("Venus", "Mars", "Jupiter", "Saturn"),
        correctIndex = 1
    ),
    Question(
        text = "What is 9 x 7?",
        options = listOf("56", "63", "72", "81"),
        correctIndex = 1
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    QuizScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun QuizScreen(modifier: Modifier = Modifier) {
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf(-1) }
    var answerLocked by rememberSaveable { mutableStateOf(false) }

    fun restart() {
        currentIndex = 0
        score = 0
        selectedOption = -1
        answerLocked = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (currentIndex >= quizQuestions.size) {
            ResultView(score = score, total = quizQuestions.size, onRestart = ::restart)
        } else {
            val question = quizQuestions[currentIndex]
            QuestionView(
                question = question,
                questionNumber = currentIndex + 1,
                totalQuestions = quizQuestions.size,
                selectedOption = selectedOption,
                answerLocked = answerLocked,
                onOptionSelected = { index ->
                    if (!answerLocked) selectedOption = index
                },
                onNext = {
                    if (!answerLocked) {
                        if (selectedOption == question.correctIndex) score++
                        answerLocked = true
                    } else {
                        currentIndex++
                        selectedOption = -1
                        answerLocked = false
                    }
                }
            )
        }
    }
}

@Composable
fun QuestionView(
    question: Question,
    questionNumber: Int,
    totalQuestions: Int,
    selectedOption: Int,
    answerLocked: Boolean,
    onOptionSelected: (Int) -> Unit,
    onNext: () -> Unit
) {
    Text(
        text = "Question $questionNumber/$totalQuestions",
        style = MaterialTheme.typography.labelLarge
    )
    LinearProgressIndicator(
        progress = { questionNumber / totalQuestions.toFloat() },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
    Text(
        text = question.text,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 16.dp)
    )

    question.options.forEachIndexed { index, option ->
        val isSelected = selectedOption == index
        val isCorrect = index == question.correctIndex
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .selectable(
                    selected = isSelected,
                    enabled = !answerLocked,
                    onClick = { onOptionSelected(index) }
                ),
            colors = if (answerLocked) {
                when {
                    isCorrect -> androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    isSelected -> androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                    else -> androidx.compose.material3.CardDefaults.cardColors()
                }
            } else {
                androidx.compose.material3.CardDefaults.cardColors()
            }
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                RadioButton(
                    selected = isSelected,
                    enabled = !answerLocked,
                    onClick = { onOptionSelected(index) }
                )
                Text(text = option, modifier = Modifier.padding(start = 4.dp))
            }
        }
    }

    Button(
        onClick = onNext,
        enabled = answerLocked || selectedOption != -1,
        modifier = Modifier.padding(top = 16.dp)
    ) {
        val isLastQuestion = questionNumber == totalQuestions
        Text(
            text = when {
                !answerLocked -> "Submit"
                isLastQuestion -> "See Result"
                else -> "Next"
            }
        )
    }
}

@Composable
fun ResultView(score: Int, total: Int, onRestart: () -> Unit) {
    Text(
        text = "Quiz Complete!",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )
    Text(
        text = "Your score: $score / $total",
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(vertical = 16.dp)
    )
    Button(onClick = onRestart) {
        Text("Restart Quiz")
    }
}

@Preview(showBackground = true)
@Composable
fun QuizScreenPreview() {
    QuizTheme {
        QuizScreen()
    }
}

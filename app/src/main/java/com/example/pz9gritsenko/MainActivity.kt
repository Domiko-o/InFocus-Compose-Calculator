package com.example.pz9gritsenko

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.pz9gritsenko.ui.theme.Pz9GritsenkoTheme

private enum class ButtonKind { DIGIT, OPERATION, ACTION, RESULT }

private data class CalcButton(val label: String, val kind: ButtonKind, val weight: Float = 1f)

/** Раскладка кнопок, максимально похожая на встроенный калькулятор смартфона. */
private val keyboard = listOf(
    listOf(
        CalcButton("7", ButtonKind.DIGIT), CalcButton("8", ButtonKind.DIGIT),
        CalcButton("9", ButtonKind.DIGIT), CalcButton("÷", ButtonKind.OPERATION)
    ),
    listOf(
        CalcButton("4", ButtonKind.DIGIT), CalcButton("5", ButtonKind.DIGIT),
        CalcButton("6", ButtonKind.DIGIT), CalcButton("×", ButtonKind.OPERATION)
    ),
    listOf(
        CalcButton("1", ButtonKind.DIGIT), CalcButton("2", ButtonKind.DIGIT),
        CalcButton("3", ButtonKind.DIGIT), CalcButton("−", ButtonKind.OPERATION)
    ),
    listOf(
        CalcButton("C", ButtonKind.ACTION), CalcButton("0", ButtonKind.DIGIT),
        CalcButton(".", ButtonKind.DIGIT), CalcButton("+", ButtonKind.OPERATION)
    ),
    listOf(
        CalcButton("%", ButtonKind.ACTION), CalcButton("⌫", ButtonKind.ACTION),
        CalcButton("=", ButtonKind.RESULT, 2f)
    )
)

private val internalToken = mapOf("÷" to "/", "×" to "*", "−" to "-")

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var justEvaluated by remember { mutableStateOf(false) }

    fun onButtonClick(label: String) {
        when (label) {
            "C" -> {
                expression = ""
                result = ""
                isError = false
                justEvaluated = false
            }

            "⌫" -> {
                expression = expression.dropLast(1)
                result = ""
                isError = false
                justEvaluated = false
            }

            "=" -> {
                when (val evaluation = Calculator.evaluate(expression)) {
                    is EvalResult.Success -> {
                        result = Calculator.format(evaluation.value)
                        isError = false
                        justEvaluated = true
                    }
                    is EvalResult.Error -> {
                        result = evaluation.message
                        isError = true
                    }
                }
            }

            "%" -> {
                // Особая функция: процент от введённого выражения.
                when (val evaluation = Calculator.evaluate(expression)) {
                    is EvalResult.Success -> {
                        expression = Calculator.format(evaluation.value / 100.0)
                        result = ""
                        isError = false
                        justEvaluated = false
                    }
                    is EvalResult.Error -> {
                        result = evaluation.message
                        isError = true
                    }
                }
            }

            else -> {
                val token = internalToken[label] ?: label
                if (justEvaluated) {
                    expression = token
                    result = ""
                    isError = false
                    justEvaluated = false
                } else if (token in listOf("+", "-", "*", "/") &&
                    expression.isNotEmpty() && expression.last() in "+-*/"
                ) {
                    expression = expression.dropLast(1) + token
                } else {
                    expression += token
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { "0" },
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = result,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.End,
                color = if (isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            keyboard.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { button ->
                        val colors = when (button.kind) {
                            ButtonKind.OPERATION -> ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                            ButtonKind.RESULT -> ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                            ButtonKind.ACTION -> ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            ButtonKind.DIGIT -> ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onButtonClick(button.label) },
                            colors = colors,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(button.weight)
                                .height(64.dp)
                        ) {
                            Text(button.label, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Pz9GritsenkoTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Preview(name = "Light theme", showBackground = true)
@Preview(
    name = "Dark theme",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun CalculatorScreenPreview() {
    Pz9GritsenkoTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CalculatorScreen()
        }
    }
}

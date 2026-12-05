package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily
import java.text.DecimalFormat
import kotlin.math.PI
import kotlin.math.sqrt

@Composable
fun CalculatorWindow() {
    var display by remember { mutableStateOf("0") }
    var expressionPreview by remember { mutableStateOf("") }
    var storedOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    val formatter = remember { DecimalFormat("#.##########") }

    fun evaluate(a: Double, op: String, b: Double): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b != 0.0) a / b else Double.NaN
        else -> b
    }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                expressionPreview = ""
                storedOperand = null
                pendingOp = null
                resetOnNextDigit = false
            }
            "⌫" -> {
                if (!resetOnNextDigit && display.isNotEmpty()) {
                    display = if (display.length <= 1) "0" else display.dropLast(1)
                }
            }
            "±" -> {
                val value = display.toDoubleOrNull() ?: return
                display = formatter.format(-value)
            }
            "%" -> {
                val value = display.toDoubleOrNull() ?: return
                display = formatter.format(value / 100.0)
            }
            "√" -> {
                val value = display.toDoubleOrNull() ?: return
                expressionPreview = "√(${formatter.format(value)})"
                display = if (value < 0) "Error" else formatter.format(sqrt(value))
                resetOnNextDigit = true
            }
            "x²" -> {
                val value = display.toDoubleOrNull() ?: return
                expressionPreview = "sqr(${formatter.format(value)})"
                display = formatter.format(value * value)
                resetOnNextDigit = true
            }
            "1/x" -> {
                val value = display.toDoubleOrNull() ?: return
                expressionPreview = "1/(${formatter.format(value)})"
                display = if (value == 0.0) "Error" else formatter.format(1.0 / value)
                resetOnNextDigit = true
            }
            "π" -> {
                display = formatter.format(PI)
                resetOnNextDigit = true
            }
            ".", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> {
                if (resetOnNextDigit) {
                    display = if (key == ".") "0." else key
                    resetOnNextDigit = false
                } else {
                    if (key == "." && display.contains(".")) return
                    display = if (display == "0" && key != ".") key else display + key
                }
            }
            "+", "−", "×", "÷" -> {
                val current = display.toDoubleOrNull() ?: 0.0
                if (storedOperand != null && pendingOp != null && !resetOnNextDigit) {
                    val result = evaluate(storedOperand!!, pendingOp!!, current)
                    storedOperand = result
                    display = if (result.isNaN()) "Error" else formatter.format(result)
                } else {
                    storedOperand = current
                }
                pendingOp = key
                expressionPreview = "${formatter.format(storedOperand ?: 0.0)} $key"
                resetOnNextDigit = true
            }
            "=" -> {
                val current = display.toDoubleOrNull() ?: return
                val op = pendingOp ?: return
                val left = storedOperand ?: return
                val result = evaluate(left, op, current)
                expressionPreview = "${formatter.format(left)} $op ${formatter.format(current)} ="
                display = if (result.isNaN()) "Error" else formatter.format(result)
                storedOperand = null
                pendingOp = null
                resetOnNextDigit = true
            }
        }
    }

    val rows = listOf(
        listOf("√", "x²", "1/x", "π", "C"),
        listOf("7", "8", "9", "÷", "⌫"),
        listOf("4", "5", "6", "×", "%"),
        listOf("1", "2", "3", "−", "±"),
        listOf("0", ".", "=", "+", "+")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp)
    ) {
        // Display Panel
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = expressionPreview,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = display,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("calculator_display")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 5-Column Landscape Scientific Keypad Grid
        val keyRows = listOf(
            listOf("√", "x²", "1/x", "π", "C"),
            listOf("7", "8", "9", "÷", "⌫"),
            listOf("4", "5", "6", "×", "%"),
            listOf("1", "2", "3", "−", "±"),
            listOf("0", ".", "+", "=")
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            keyRows.forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    row.forEach { label ->
                        val isEquals = label == "="
                        val isOp = label in setOf("÷", "×", "−", "+", "C", "⌫", "%", "√", "x²", "1/x", "π", "±")
                        val bg = when {
                            isEquals -> MaterialTheme.colorScheme.primary
                            isOp -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                        }
                        val fg = when {
                            isEquals -> MaterialTheme.colorScheme.onPrimary
                            isOp -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(if (isEquals) 2f else 1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .clickable { onKey(label) }
                                .testTag("calc_btn_$label")
                        ) {
                            Text(
                                text = label,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = fg
                            )
                        }
                    }
                }
            }
        }
    }
}

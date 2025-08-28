package com.ewqeqw.myapplds
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

@Composable
fun MyAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = Color(0xFF00796B),
            secondary = Color(0xFFFFA000),
            background = Color(0xFFECEFF1),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.Black,
            onBackground = Color.Black,
            onSurface = Color.Black,
        ),
        typography = Typography(
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
            labelLarge = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp)
        ),
        content = content
    )
}

enum class MovementType { INCREMENT, DECREMENT }
data class HistoryEntry(val id: Int, val value: Int, val type: MovementType)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen(initialHistoryForPreview: List<HistoryEntry>? = null) {
    var count by remember { mutableIntStateOf(0) }
    var increments by remember { mutableIntStateOf(0) }
    var decrements by remember { mutableIntStateOf(0) }

    var history by remember {
        mutableStateOf(initialHistoryForPreview ?: emptyList())
    }
    var nextHistoryId by remember {
        mutableIntStateOf(initialHistoryForPreview?.maxOfOrNull { it.id }?.plus(1) ?: 0)
    }

    var maxValue by remember {
        mutableStateOf(initialHistoryForPreview?.map { it.value }?.maxOrNull())
    }
    var minValue by remember {
        mutableStateOf(initialHistoryForPreview?.map { it.value }?.minOrNull())
    }

    LaunchedEffect(initialHistoryForPreview) {
        if (initialHistoryForPreview != null) {
            increments = initialHistoryForPreview.count { it.type == MovementType.INCREMENT }
            decrements = initialHistoryForPreview.count { it.type == MovementType.DECREMENT }
            if (initialHistoryForPreview.isNotEmpty()) {
                count = initialHistoryForPreview.last().value
            }
        }
    }


    val totalChanges = increments + decrements

    fun handleCounterChange(newCount: Int, type: MovementType) {
        maxValue = if (maxValue == null) newCount else max(maxValue!!, newCount)
        minValue = if (minValue == null) newCount else min(minValue!!, newCount)
        history = history + HistoryEntry(nextHistoryId++, newCount, type)
    }

    fun resetAll() {
        count = 0
        increments = 0
        decrements = 0
        history = emptyList()
        nextHistoryId = 0
        maxValue = null
        minValue = null
    }

    Scaffold(
        bottomBar = {
            Button(
                onClick = { resetAll() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Reiniciar", color = MaterialTheme.colorScheme.onSecondary, style = MaterialTheme.typography.labelLarge)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Roberto Camposeco",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SectionTitle("Contador")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                CounterButton(onClick = {
                    count--
                    decrements++
                    handleCounterChange(count, MovementType.DECREMENT)
                }, icon = Icons.Filled.Clear, contentDescription = "Decrementar")

                Text(
                    text = "$count",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 36.sp),
                    modifier = Modifier.widthIn(min = 70.dp),
                    textAlign = TextAlign.Center
                )
                CounterButton(onClick = {
                    count++
                    increments++
                    handleCounterChange(count, MovementType.INCREMENT)
                }, icon = Icons.Filled.Add, contentDescription = "Incrementar")
            }

            SectionTitle("Estadísticas")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    StatisticRow("Incrementos:", "$increments")
                    StatisticRow("Decrementos:", "$decrements")
                    StatisticRow("Total de Cambios:", "$totalChanges")
                    StatisticRow("Valor Máximo:", maxValue?.toString() ?: "N/A")
                    StatisticRow("Valor Mínimo:", minValue?.toString() ?: "N/A")
                }
            }

            SectionTitle("Historial")
            if (history.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history, key = { it.id }) { entry ->
                        HistoryItem(entry)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay movimientos registrados.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
    )
}

@Composable
fun CounterButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String
) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Icon(icon, contentDescription)
    }
}

@Composable
fun StatisticRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HistoryItem(entry: HistoryEntry) {
    val backgroundColor = if (entry.type == MovementType.INCREMENT) Color(0xFFC8E6C9) else Color(0xFFFFCDD2)
    val textColor = if (entry.type == MovementType.INCREMENT) Color(0xFF2E7D32) else Color(0xFFC62828)

    Box(
        modifier = Modifier
            .aspectRatio(1.5f)
            .background(backgroundColor, shape = MaterialTheme.shapes.small)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${entry.value}",
            color = textColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, widthDp = 380, heightDp = 700)
@Composable
fun MainScreenPreview() {
    MyAppTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            val previewHistoryList = remember {
                (1..50).map { i ->
                    val value = if (i % 3 == 0) i / 2 else i * (if (i % 2 == 0) 1 else -1)
                    HistoryEntry(
                        id = i,
                        value = value,
                        type = if (value > (initialValueForPreview(i-1, 0))) MovementType.INCREMENT else MovementType.DECREMENT
                    )
                }.toMutableList()
            }
            MainScreen(initialHistoryForPreview = previewHistoryList)
        }
    }
}

fun initialValueForPreview(index: Int, defaultValue: Int): Int {
    if (index < 1) return defaultValue
    return 0
}





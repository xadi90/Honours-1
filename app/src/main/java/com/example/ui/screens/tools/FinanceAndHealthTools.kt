package com.example.ui.screens.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BmiResult
import com.example.data.model.EmiCalculationResult
import com.example.data.model.ExpenseEntry
import com.example.data.model.ExpenseType
import com.example.data.model.LandConversionResult
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.Emerald600
import java.util.Locale
import kotlin.math.pow

object FinanceAndHealthCalculator {

    private const val SQFT_PER_DECIMAL = 435.6
    private const val SQFT_PER_KATHA = 720.0
    private const val SQFT_PER_BIGHA = 14400.0
    private const val SQFT_PER_ACRE = 43560.0

    fun convertLandArea(value: Double, unitKey: String): LandConversionResult {
        val safeVal = value.coerceAtLeast(0.0)
        val sqFeet = when (unitKey) {
            "decimal" -> safeVal * SQFT_PER_DECIMAL
            "katha" -> safeVal * SQFT_PER_KATHA
            "bigha" -> safeVal * SQFT_PER_BIGHA
            "acre" -> safeVal * SQFT_PER_ACRE
            else -> safeVal
        }
        return LandConversionResult(
            sqFeet = sqFeet,
            decimalShotangsho = sqFeet / SQFT_PER_DECIMAL,
            katha = sqFeet / SQFT_PER_KATHA,
            bigha = sqFeet / SQFT_PER_BIGHA,
            acre = sqFeet / SQFT_PER_ACRE
        )
    }

    fun calculateLoanEmi(principal: Double, annualRatePercent: Double, months: Int): EmiCalculationResult {
        val p = principal.coerceAtLeast(0.0)
        val n = months.coerceAtLeast(1)
        val r = (annualRatePercent.coerceAtLeast(0.0) / 12.0) / 100.0
        if (p == 0.0) return EmiCalculationResult(0.0, 0.0, 0.0)
        val emi = if (r == 0.0) {
            p / n
        } else {
            val factor = (1.0 + r).pow(n.toDouble())
            (p * r * factor) / (factor - 1.0)
        }
        val total = emi * n
        return EmiCalculationResult(
            monthlyEmi = emi,
            totalPayment = total,
            totalInterest = (total - p).coerceAtLeast(0.0)
        )
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult {
        val safeHeightCm = heightCm.coerceIn(80.0, 250.0)
        val safeWeight = weightKg.coerceIn(15.0, 250.0)
        val hMeters = safeHeightCm / 100.0
        val bmi = safeWeight / (hMeters * hMeters)
        val category = when {
            bmi < 18.5 -> "ওজন কম (Underweight)"
            bmi < 25.0 -> "স্বাভাবিক ওজন (Normal)"
            bmi < 30.0 -> "অতিরিক্ত ওজন (Overweight)"
            else -> "স্থূলতা (Obese)"
        }
        return BmiResult(
            bmi = bmi,
            categoryBn = category,
            idealMinKg = 18.5 * hMeters * hMeters,
            idealMaxKg = 24.9 * hMeters * hMeters,
            dailyWaterLiters = (safeWeight * 0.035).coerceIn(1.5, 5.0)
        )
    }
}

@Composable
fun FinanceLandAndHealthTabContent(
    expenses: List<ExpenseEntry>,
    onAddExpense: (title: String, category: String, amount: Double, type: ExpenseType) -> Unit,
    onDeleteExpense: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ExpenseLedgerCard(
            expenses = expenses,
            onAddExpense = onAddExpense,
            onDeleteExpense = onDeleteExpense
        )
        LoanEmiAndDpsCard()
        LandAndUnitConverterCard()
        BmiHealthCalculatorCard()
    }
}

@Composable
private fun ExpenseLedgerCard(
    expenses: List<ExpenseEntry>,
    onAddExpense: (title: String, category: String, amount: Double, type: ExpenseType) -> Unit,
    onDeleteExpense: (String) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("খাবার/মেস") }
    var selectedType by remember { mutableStateOf(ExpenseType.EXPENSE) }

    val totalIncome = remember(expenses) {
        expenses.filter { it.type == ExpenseType.INCOME }.sumOf { it.amount }
    }
    val totalExpense = remember(expenses) {
        expenses.filter { it.type == ExpenseType.EXPENSE }.sumOf { it.amount }
    }
    val balance = totalIncome - totalExpense

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("expense_ledger_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Emerald600)
                Text("দৈনন্দিন খরচ ও মেস হিসাব খাতা", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("মোট জমা", style = MaterialTheme.typography.labelSmall)
                        Text("৳ ${String.format(Locale.US, "%.0f", totalIncome)}", fontWeight = FontWeight.Bold, color = Emerald600)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("মোট খরচ", style = MaterialTheme.typography.labelSmall)
                        Text("৳ ${String.format(Locale.US, "%.0f", totalExpense)}", fontWeight = FontWeight.Bold, color = CrimsonError)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("অবশিষ্ট ব্যালেন্স", style = MaterialTheme.typography.labelSmall)
                        Text(
                            "৳ ${String.format(Locale.US, "%.0f", balance)}",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (balance >= 0) Emerald600 else CrimsonError
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpenseType.entries.forEach { t ->
                    FilterChip(
                        selected = selectedType == t,
                        onClick = { selectedType = t },
                        label = { Text(t.labelBn) }
                    )
                }
            }

            val categories = listOf("খাবার/মেস", "বাসা/ভাড়া", "বই ও খাতা", "যাতায়াত", "বেতন/টিউশন", "অন্যান্য")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = categoryInput == cat,
                        onClick = { categoryInput = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("বিবরণ (যেমন: দুপুরের খাবার)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f).testTag("expense_title_input")
                )
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("টাকা") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(0.8f).testTag("expense_amount_input")
                )
            }

            Button(
                onClick = {
                    val amt = amountInput.trim().toDoubleOrNull() ?: 0.0
                    if (titleInput.isNotBlank() && amt > 0.0) {
                        onAddExpense(titleInput, categoryInput, amt, selectedType)
                        titleInput = ""
                        amountInput = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("add_expense_btn")
            ) {
                Text("হিসাবে যোগ করুন")
            }

            if (expenses.isEmpty()) {
                Text(
                    "এখনো কোনো আয় বা খরচের হিসাব যোগ করা হয়নি।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                expenses.take(10).forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${entry.category} • ${entry.type.labelBn}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = "${if (entry.type == ExpenseType.INCOME) "+" else "-"}৳ ${String.format(Locale.US, "%.0f", entry.amount)}",
                            fontWeight = FontWeight.Bold,
                            color = if (entry.type == ExpenseType.INCOME) Emerald600 else CrimsonError
                        )
                        IconButton(onClick = { onDeleteExpense(entry.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonError)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                }
            }
        }
    }
}

@Composable
private fun LoanEmiAndDpsCard() {
    var principalText by remember { mutableStateOf("100000") }
    var rateText by remember { mutableStateOf("9.5") }
    var monthsText by remember { mutableStateOf("24") }

    val principal = principalText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val months = (monthsText.toIntOrNull() ?: 12).coerceIn(1, 360)
    val result = remember(principal, rate, months) {
        FinanceAndHealthCalculator.calculateLoanEmi(principal, rate, months)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("emi_calculator_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("ব্যাংক ঋণ EMI ও সুদ ক্যালকুলেটর", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = principalText,
                    onValueChange = { principalText = it },
                    label = { Text("আসল (টাকা)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("সুদ (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(0.65f)
                )
                OutlinedTextField(
                    value = monthsText,
                    onValueChange = { monthsText = it },
                    label = { Text("মাস") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.6f)
                )
            }
            Surface(
                color = Emerald600.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "মাসিক কিস্তি (EMI): ৳ ${String.format(Locale.US, "%.2f", result.monthlyEmi)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Emerald600
                    )
                    Text(
                        text = "মোট সুদ: ৳ ${String.format(Locale.US, "%.0f", result.totalInterest)} • মোট পরিশোধ: ৳ ${String.format(Locale.US, "%.0f", result.totalPayment)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
private fun LandAndUnitConverterCard() {
    var inputVal by remember { mutableStateOf("10") }
    var selectedUnit by remember { mutableStateOf("decimal") }
    val units = listOf(
        "decimal" to "শতাংশ (Decimal)",
        "katha" to "কাঠা (Katha)",
        "bigha" to "বিঘা (Bigha)",
        "acre" to "একর (Acre)",
        "sqft" to "বর্গফুট (Sq Ft)"
    )

    val landRes = remember(inputVal, selectedUnit) {
        FinanceAndHealthCalculator.convertLandArea(inputVal.toDoubleOrNull() ?: 0.0, selectedUnit)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("land_converter_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Landscape, contentDescription = null, tint = Emerald600)
                Text("বাংলাদেশ জমি মাপ কনভার্টার (শতাংশ / কাঠা / বিঘা)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(units) { (key, label) ->
                    FilterChip(
                        selected = selectedUnit == key,
                        onClick = { selectedUnit = key },
                        label = { Text(label) }
                    )
                }
            }
            OutlinedTextField(
                value = inputVal,
                onValueChange = { inputVal = it },
                label = { Text("জমির পরিমাণ লিখুন") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("land_input_field")
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("বর্গফুট (Sq.ft): ${String.format(Locale.US, "%.2f", landRes.sqFeet)}", fontWeight = FontWeight.Bold)
                    Text("শতাংশ (Decimal): ${String.format(Locale.US, "%.3f", landRes.decimalShotangsho)}")
                    Text("কাঠা (Katha): ${String.format(Locale.US, "%.3f", landRes.katha)}")
                    Text("বিঘা (Bigha): ${String.format(Locale.US, "%.4f", landRes.bigha)} • একর: ${String.format(Locale.US, "%.4f", landRes.acre)}")
                }
            }
        }
    }
}

@Composable
private fun BmiHealthCalculatorCard() {
    var weightText by remember { mutableStateOf("65") }
    var heightText by remember { mutableStateOf("170") }

    val bmiResult = remember(weightText, heightText) {
        FinanceAndHealthCalculator.calculateBmi(
            weightKg = weightText.toDoubleOrNull() ?: 65.0,
            heightCm = heightText.toDoubleOrNull() ?: 170.0
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("bmi_calculator_card")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = CrimsonError)
                Text("স্বাস্থ্য BMI, আদর্শ ওজন ও দৈনিক পানি", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("ওজন (কেজি)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = heightText,
                    onValueChange = { heightText = it },
                    label = { Text("উচ্চতা (সে.মি.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "BMI: ${String.format(Locale.US, "%.1f", bmiResult.bmi)} • ${bmiResult.categoryBn}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "আদর্শ ওজন সীমা: ${String.format(Locale.US, "%.0f", bmiResult.idealMinKg)} – ${String.format(Locale.US, "%.0f", bmiResult.idealMaxKg)} কেজি",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "দৈনিক পানির চাহিদা: ${String.format(Locale.US, "%.1f", bmiResult.dailyWaterLiters)} লিটার",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

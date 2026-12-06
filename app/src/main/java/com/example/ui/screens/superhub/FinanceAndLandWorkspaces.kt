package com.example.ui.screens.superhub

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.SuperToolsEngine
import com.example.ui.screens.tools.FinanceAndHealthCalculator
import com.example.ui.screens.tools.LandAndUnitConverterCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.pow

@Composable
fun FinanceBdToolWorkspace(toolId: String) {
    when (toolId) {
        "loan_emi" -> {
            var pStr by remember { mutableStateOf("300000") }
            var rStr by remember { mutableStateOf("9.5") }
            var mStr by remember { mutableStateOf("36") }
            val emi = FinanceAndHealthCalculator.calculateLoanEmi(pStr.toDoubleOrNull() ?: 0.0, rStr.toDoubleOrNull() ?: 0.0, mStr.toIntOrNull() ?: 12)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "মাসিক কিস্তি (EMI): ৳ %.0f টাকা", emi.monthlyEmi),
                    subtitle = String.format(Locale.US, "মোট পরিশোধ: ৳ %.0f • মোট সুদ: ৳ %.0f", emi.totalPayment, emi.totalInterest)
                )
                OutlinedTextField(value = pStr, onValueChange = { pStr = it }, label = { Text("লোনের পরিমাণ (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rStr, onValueChange = { rStr = it }, label = { Text("বার্ষিক সুদ (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mStr, onValueChange = { mStr = it }, label = { Text("মেয়াদ (মাস)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "dps_calc" -> {
            var mDepStr by remember { mutableStateOf("5000") }
            var rateStr by remember { mutableStateOf("8.5") }
            var monthsStr by remember { mutableStateOf("60") }
            val (deposited, profit, maturity) = SuperToolsEngine.calculateDpsMaturity(mDepStr.toDoubleOrNull() ?: 0.0, rateStr.toDoubleOrNull() ?: 0.0, monthsStr.toIntOrNull() ?: 12)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "মেয়াদ শেষে পাবেন: ৳ %.0f টাকা", maturity),
                    subtitle = String.format(Locale.US, "মোট জমা: ৳ %.0f • আনুমানিক মুনাফা: ৳ %.0f", deposited, profit)
                )
                OutlinedTextField(value = mDepStr, onValueChange = { mDepStr = it }, label = { Text("মাসিক জমা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("মুনাফা হার (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = monthsStr, onValueChange = { monthsStr = it }, label = { Text("মাস (যেমন ৬০)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "fdr_calc" -> {
            var pStr by remember { mutableStateOf("500000") }
            var rateStr by remember { mutableStateOf("9.0") }
            var mStr by remember { mutableStateOf("12") }
            var tinTaxPct by remember { mutableStateOf(10.0) }
            val (gross, tax, total) = SuperToolsEngine.calculateFdrReturn(pStr.toDoubleOrNull() ?: 0.0, rateStr.toDoubleOrNull() ?: 0.0, mStr.toIntOrNull() ?: 12, tinTaxPct)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "নিট প্রাপ্য (আসল+লাভ): ৳ %.0f", total),
                    subtitle = String.format(Locale.US, "মোট লাভ ৳%.0f • উৎস কর ৳%.0f বাদে নিট লাভ ৳%.0f", gross, tax, gross - tax)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tinTaxPct == 10.0, onClick = { tinTaxPct = 10.0 }, label = { Text("TIN আছে (১০% কর)") })
                    FilterChip(selected = tinTaxPct == 15.0, onClick = { tinTaxPct = 15.0 }, label = { Text("TIN নেই (১৫% কর)") })
                }
                OutlinedTextField(value = pStr, onValueChange = { pStr = it }, label = { Text("স্থায়ী আমানত / FDR (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("বার্ষিক সুদ (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mStr, onValueChange = { mStr = it }, label = { Text("মেয়াদ (মাস)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "compound_interest" -> {
            var pStr by remember { mutableStateOf("100000") }
            var rStr by remember { mutableStateOf("10") }
            var yStr by remember { mutableStateOf("5") }
            val p = pStr.toDoubleOrNull() ?: 0.0
            val r = (rStr.toDoubleOrNull() ?: 0.0) / 100.0
            val y = (yStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.5)
            val simpleTotal = p + (p * r * y)
            val compoundTotal = p * (1.0 + r).pow(y)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "চক্রবৃদ্ধি: ৳ %.0f | সরল: ৳ %.0f", compoundTotal, simpleTotal),
                    subtitle = String.format(Locale.US, "চক্রবৃদ্ধিতে বাড়তি লাভ: ৳ %.0f টাকা", compoundTotal - simpleTotal)
                )
                OutlinedTextField(value = pStr, onValueChange = { pStr = it }, label = { Text("মূল টাকা (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = rStr, onValueChange = { rStr = it }, label = { Text("হার (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = yStr, onValueChange = { yStr = it }, label = { Text("সময় (বছর)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "zakat_calc" -> {
            var cashStr by remember { mutableStateOf("150000") }
            var goldStr by remember { mutableStateOf("120000") }
            var bizStr by remember { mutableStateOf("50000") }
            var debtStr by remember { mutableStateOf("20000") }
            val (net, zakat) = SuperToolsEngine.calculateZakat(
                cashStr.toDoubleOrNull() ?: 0.0,
                goldStr.toDoubleOrNull() ?: 0.0,
                bizStr.toDoubleOrNull() ?: 0.0,
                debtStr.toDoubleOrNull() ?: 0.0
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "প্রদেয় যাকাত (২.৫%%): ৳ %.0f টাকা", zakat),
                    subtitle = String.format(Locale.US, "ঋণ বাদে নিট সম্পদ: ৳ %.0f (নিসাব ~৳৯৫,০০০ হলে যাকাত ফরজ)", net)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cashStr, onValueChange = { cashStr = it }, label = { Text("নগদ ও ব্যাংক (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = goldStr, onValueChange = { goldStr = it }, label = { Text("সোনা/রুপার মূল্য") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bizStr, onValueChange = { bizStr = it }, label = { Text("ব্যবসায়িক পণ্য (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = debtStr, onValueChange = { debtStr = it }, label = { Text("দেনা / ঋণ (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "mfs_cashout_fee" -> {
            val providers = listOf(
                "bkash_app" to "bKash অ্যাপ (১.৮৫%)",
                "bkash_priyo" to "bKash প্রিয় (১.৪৯%)",
                "nagad_app" to "Nagad অ্যাপ (১.১৪৯%)",
                "nagad_ussd" to "Nagad *167# (১.৪৯%)",
                "rocket_agent" to "Rocket এজেন্ট (১.৮০%)",
                "rocket_dbbl" to "Rocket ATM (০.৯০%)"
            )
            var provider by remember { mutableStateOf("bkash_app") }
            var amtStr by remember { mutableStateOf("5000") }
            val res = SuperToolsEngine.calculateMfsCashOutFee(amtStr.toDoubleOrNull() ?: 0.0, provider)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "চার্জ: ৳ %.2f • মোট ব্যালেন্স লাগবে: ৳ %.2f", res.fee, res.totalNeeded),
                    subtitle = String.format(Locale.US, "%s • চার্জ কেটে নিলে হাতে পাবেন ৳ %.2f", res.providerLabel, res.netReceivedIfDeducted)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(providers) { (code, label) ->
                        FilterChip(selected = provider == code, onClick = { provider = code }, label = { Text(label) })
                    }
                }
                OutlinedTextField(value = amtStr, onValueChange = { amtStr = it }, label = { Text("ক্যাশ-আউট পরিমাণ (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "bd_income_tax" -> {
            var annualStr by remember { mutableStateOf("650000") }
            var isFemaleOrSenior by remember { mutableStateOf(false) }
            val (taxable, annualTax, monthlyTax) = SuperToolsEngine.estimateBdAnnualTax(annualStr.toDoubleOrNull() ?: 0.0, isFemaleOrSenior)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "বার্ষিক আয়কর: ৳ %.0f (মাসে ৳ %.0f)", annualTax, monthlyTax),
                    subtitle = String.format(Locale.US, "করমুক্ত সীমা বাদে করযোগ্য আয়: ৳ %.0f", taxable.coerceAtLeast(0.0))
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("মহিলা / ৬৫+ বয়স (করমুক্ত সীমা ৪ লক্ষ)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = isFemaleOrSenior, onCheckedChange = { isFemaleOrSenior = it })
                }
                OutlinedTextField(value = annualStr, onValueChange = { annualStr = it }, label = { Text("বার্ষিক মোট আয় (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "freelancer_bdt" -> {
            var usdStr by remember { mutableStateOf("250") }
            var rateStr by remember { mutableStateOf("120") }
            var includeBonus by remember { mutableStateOf(true) }
            val usd = usdStr.toDoubleOrNull() ?: 0.0
            val rate = rateStr.toDoubleOrNull() ?: 120.0
            val baseBdt = usd * rate
            val bonus = if (includeBonus) baseBdt * 0.025 else 0.0
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "মোট পাবেন: ৳ %.2f টাকা", baseBdt + bonus),
                    subtitle = String.format(Locale.US, "মূল টাকা: ৳ %.0f + ২.৫%% সরকারি প্রণোদনা: ৳ %.0f", baseBdt, bonus)
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("২.৫% সরকারি রেমিট্যান্স প্রণোদনা যোগ করুন", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = includeBonus, onCheckedChange = { includeBonus = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = usdStr, onValueChange = { usdStr = it }, label = { Text("পরিমাণ (USD $)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rateStr, onValueChange = { rateStr = it }, label = { Text("১ ডলার রেট (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "bd_gold_calc" -> {
            var voriStr by remember { mutableStateOf("1") }
            var anaStr by remember { mutableStateOf("4") }
            var rottiStr by remember { mutableStateOf("2") }
            var pricePerVoriStr by remember { mutableStateOf("138000") }
            val res = SuperToolsEngine.convertBdGoldWeight(
                voriStr.toDoubleOrNull() ?: 0.0,
                anaStr.toDoubleOrNull() ?: 0.0,
                rottiStr.toDoubleOrNull() ?: 0.0,
                pricePerVoriStr.toDoubleOrNull() ?: 0.0
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "%.2f গ্রাম • মোট ৳ %.0f টাকা", res.grams, res.totalPriceBdt),
                    subtitle = String.format(Locale.US, "%.3f ভরি (%.1f আনা) • ১ ভরি = ১১.৬৬ গ্রাম", res.vori, res.ana)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = voriStr, onValueChange = { voriStr = it }, label = { Text("ভরি") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = anaStr, onValueChange = { anaStr = it }, label = { Text("আনা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rottiStr, onValueChange = { rottiStr = it }, label = { Text("রতি") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = pricePerVoriStr, onValueChange = { pricePerVoriStr = it }, label = { Text("প্রতি ভরি দাম (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "roi_breakeven" -> {
            var fixedCostStr by remember { mutableStateOf("40000") }
            var unitCostStr by remember { mutableStateOf("250") }
            var unitSellStr by remember { mutableStateOf("450") }
            val fixed = fixedCostStr.toDoubleOrNull() ?: 0.0
            val uc = unitCostStr.toDoubleOrNull() ?: 0.0
            val us = unitSellStr.toDoubleOrNull() ?: 0.0
            val margin = (us - uc).coerceAtLeast(0.01)
            val units = kotlin.math.ceil(fixed / margin).toInt()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = if (us > uc) "ব্রেক-ইভেন: $units টি পণ্য বিক্রি" else "বিক্রয়মূল্য খরচের বেশি হতে হবে",
                    subtitle = String.format(Locale.US, "প্রতি পণ্যে লাভ: ৳ %.0f • মোট টার্গেট বিক্রি: ৳ %.0f", us - uc, units * us)
                )
                OutlinedTextField(value = fixedCostStr, onValueChange = { fixedCostStr = it }, label = { Text("শুরুর স্থায়ী খরচ / পুঁজি (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = unitCostStr, onValueChange = { unitCostStr = it }, label = { Text("প্রতি পণ্যে খরচ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unitSellStr, onValueChange = { unitSellStr = it }, label = { Text("বিক্রয়মূল্য") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "budget_50_30_20" -> {
            var incomeStr by remember { mutableStateOf("25000") }
            val inc = incomeStr.toDoubleOrNull() ?: 0.0
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "সঞ্চয় (২০%%): ৳ %.0f টাকা", inc * 0.20),
                    subtitle = String.format(Locale.US, "প্রয়োজনীয় খরচ (৫০%%): ৳ %.0f • শখ/ব্যক্তিগত (৩০%%): ৳ %.0f", inc * 0.50, inc * 0.30)
                )
                OutlinedTextField(value = incomeStr, onValueChange = { incomeStr = it }, label = { Text("মাসিক মোট আয় (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "inflation_calc" -> {
            var amtStr by remember { mutableStateOf("100000") }
            var infStr by remember { mutableStateOf("9") }
            var yrStr by remember { mutableStateOf("5") }
            val amt = amtStr.toDoubleOrNull() ?: 0.0
            val inf = (infStr.toDoubleOrNull() ?: 0.0) / 100.0
            val yr = (yrStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(1.0)
            val futureNeed = amt * (1.0 + inf).pow(yr)
            val realVal = amt / (1.0 + inf).pow(yr)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "প্রকৃত মূল্যমান থাকবে: ৳ %.0f", realVal),
                    subtitle = String.format(Locale.US, "আজকের ৳%.0f সমান জিনিস কিনতে %.0f বছর পর ৳%.0f লাগবে", amt, yr, futureNeed)
                )
                OutlinedTextField(value = amtStr, onValueChange = { amtStr = it }, label = { Text("টাকার পরিমাণ (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = infStr, onValueChange = { infStr = it }, label = { Text("মূল্যস্ফীতি (%/বছর)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = yrStr, onValueChange = { yrStr = it }, label = { Text("বছর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun LandAndUnitToolWorkspace(toolId: String) {
    when (toolId) {
        "land_basic" -> {
            LandAndUnitConverterCard()
        }

        "land_irregular" -> {
            var modeTriangle by remember { mutableStateOf(false) }
            var nStr by remember { mutableStateOf("65") }
            var sStr by remember { mutableStateOf("60") }
            var eStr by remember { mutableStateOf("35") }
            var wStr by remember { mutableStateOf("32") }
            val res = if (!modeTriangle) {
                SuperToolsEngine.calculateIrregularFourSideLand(nStr.toDoubleOrNull() ?: 0.0, sStr.toDoubleOrNull() ?: 0.0, eStr.toDoubleOrNull() ?: 0.0, wStr.toDoubleOrNull() ?: 0.0)
            } else {
                SuperToolsEngine.calculateTriangleLand(nStr.toDoubleOrNull() ?: 0.0, sStr.toDoubleOrNull() ?: 0.0, eStr.toDoubleOrNull() ?: 0.0)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !modeTriangle, onClick = { modeTriangle = false }, label = { Text("৪ বাহু (উত্তর-দক্ষিণ-পূর্ব-পশ্চিম)") })
                    FilterChip(selected = modeTriangle, onClick = { modeTriangle = true }, label = { Text("৩ বাহু (ত্রিভুজ)") })
                }
                ToolResultBanner(
                    headline = if (res != null) String.format(Locale.US, "%.2f শতাংশ • %.2f কাঠা", res.decimalShotangsho, res.katha) else "বৈধ ৩ বাহু দিন (দুই বাহুর যোগফল ৩য় বাহুর বড় হতে হবে)",
                    subtitle = if (res != null) String.format(Locale.US, "%.1f বর্গফুট (%.1f বর্গমিটার) • %.3f বিঘা", res.sqFeet, res.sqMeters, res.bigha) else ""
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nStr, onValueChange = { nStr = it }, label = { Text(if (modeTriangle) "১ম বাহু (ফুট)" else "উত্তর (ফুট)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sStr, onValueChange = { sStr = it }, label = { Text(if (modeTriangle) "২য় বাহু (ফুট)" else "দক্ষিণ (ফুট)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = eStr, onValueChange = { eStr = it }, label = { Text(if (modeTriangle) "৩য় বাহু (ফুট)" else "পূর্ব (ফুট)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    if (!modeTriangle) {
                        OutlinedTextField(value = wStr, onValueChange = { wStr = it }, label = { Text("পশ্চিম (ফুট)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        "unit_temp" -> {
            var valStr by remember { mutableStateOf("98.6") }
            var fromUnit by remember { mutableStateOf("F") }
            val v = valStr.toDoubleOrNull() ?: 0.0
            val c = SuperToolsEngine.convertTemperature(v, fromUnit, "C")
            val f = SuperToolsEngine.convertTemperature(v, fromUnit, "F")
            val k = SuperToolsEngine.convertTemperature(v, fromUnit, "K")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = String.format(Locale.US, "%.2f °C  =  %.2f °F  =  %.2f K", c, f, k),
                    subtitle = "স্বাভাবিক মানবদেহের তাপমাত্রা: ৯৮.৪°F / ৩৬.৯°C"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("C" to "সেলসিয়াস (°C)", "F" to "ফারেনহাইট (°F)", "K" to "কেলভিন (K)").forEach { (u, lbl) ->
                        FilterChip(selected = fromUnit == u, onClick = { fromUnit = u }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = valStr, onValueChange = { valStr = it }, label = { Text("তাপমাত্রা ($fromUnit)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }

        "download_time" -> {
            var sizeMbStr by remember { mutableStateOf("1024") }
            var mbpsStr by remember { mutableStateOf("20") }
            val mb = (sizeMbStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
            val mbps = (mbpsStr.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
            val seconds = (mb * 8.0) / mbps
            val mins = (seconds / 60.0).toInt()
            val remSec = (seconds % 60.0).toInt()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ToolResultBanner(
                    headline = "সময় লাগবে: $mins মিনিট $remSec সেকেন্ড",
                    subtitle = String.format(Locale.US, "সর্বোচ্চ গতি: %.2f MB/s (%s Mbps)", mbps / 8.0, mbpsStr)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sizeMbStr, onValueChange = { sizeMbStr = it }, label = { Text("ফাইল সাইজ (MB)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mbpsStr, onValueChange = { mbpsStr = it }, label = { Text("ইন্টারনেট স্পিড (Mbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        }

        "world_clock" -> {
            val zones = listOf(
                "ঢাকা (বাংলাদেশ)" to "Asia/Dhaka",
                "মক্কা / রিয়াদ (সৌদি)" to "Asia/Riyadh",
                "দুবাই (UAE)" to "Asia/Dubai",
                "কুয়ালালামপুর (মালয়েশিয়া)" to "Asia/Kuala_Lumpur",
                "সিঙ্গাপুর" to "Asia/Singapore",
                "লন্ডন (UK)" to "Europe/London",
                "নিউইয়র্ক (USA)" to "America/New_York",
                "কলকাতা (ভারত)" to "Asia/Kolkata"
            )
            val nowMs = System.currentTimeMillis()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                zones.forEach { (city, tzId) ->
                    val fmt = SimpleDateFormat("hh:mm a • dd MMM (EEE)", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone(tzId)
                    }
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(city, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            Text(fmt.format(Calendar.getInstance().apply { timeInMillis = nowMs }.time), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        "size_guide" -> {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolResultBanner(headline = "আন্তর্জাতিক জুতা ও পোশাক সাইজ চার্ট", subtitle = "অনলাইন অর্ডারের আগে মিলিয়ে নিন")
                listOf(
                    "জুতা EU 39 = UK 6 = US 7 (২৪.৫ সেমি)",
                    "জুতা EU 40 = UK 6.5 = US 7.5 (২৫.০ সেমি)",
                    "জুতা EU 41 = UK 7.5 = US 8.5 (২৬.০ সেমি)",
                    "জুতা EU 42 = UK 8 = US 9 (২৬.৫ সেমি)",
                    "জুতা EU 43 = UK 9 = US 10 (২৭.৫ সেমি)",
                    "শার্ট S (বুক ৩৬-৩৮\") • M (৩৮-৪০\") • L (৪০-৪২\") • XL (৪২-৪৪\")"
                ).forEach {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }

        else -> {
            // Factor-based converters: length, weight, speed, volume, data, pressure, energy, angle
            val units: List<Pair<String, Double>> = when (toolId) {
                "unit_length" -> listOf("মিটার (m)" to 1.0, "কিলোমিটার (km)" to 1000.0, "ফুট (ft)" to 0.3048, "ইঞ্চি (in)" to 0.0254, "গজ (yd)" to 0.9144, "মাইল (mi)" to 1609.344, "সেমি (cm)" to 0.01)
                "unit_weight" -> listOf("কেজি (kg)" to 1.0, "গ্রাম (g)" to 0.001, "মণ (BD 40kg)" to 40.0, "সের (0.933kg)" to 0.9331, "পাউন্ড (lb)" to 0.453592, "টন (Ton)" to 1000.0)
                "unit_speed" -> listOf("km/h" to 1.0, "m/s" to 3.6, "mph" to 1.60934, "Knots" to 1.852)
                "unit_volume" -> listOf("লিটার (L)" to 1.0, "মিলিলিটার (mL)" to 0.001, "গ্যালন (US)" to 3.78541, "কাপ (250mL)" to 0.25)
                "unit_data" -> listOf("MB" to 1.0, "GB" to 1024.0, "TB" to 1048576.0, "KB" to 1.0 / 1024.0, "Byte" to 1.0 / (1024.0 * 1024.0))
                "unit_pressure" -> listOf("PSI" to 6894.76, "Bar" to 100000.0, "Pascal (Pa)" to 1.0, "ATM" to 101325.0)
                "unit_energy" -> listOf("kWh (ইউনিট)" to 3_600_000.0, "Kilocalorie (kcal)" to 4184.0, "Joule (J)" to 1.0, "Horsepower-hr" to 2_684_520.0)
                else -> listOf("Degree (°)" to 1.0, "Radian (rad)" to 57.2957795, "Gradian" to 0.9)
            }
            var inputStr by remember(toolId) { mutableStateOf("10") }
            var selectedFrom by remember(toolId) { mutableStateOf(units.first()) }
            val inputVal = inputStr.toDoubleOrNull() ?: 0.0
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(units) { u ->
                        FilterChip(selected = selectedFrom.first == u.first, onClick = { selectedFrom = u }, label = { Text(u.first) })
                    }
                }
                OutlinedTextField(value = inputStr, onValueChange = { inputStr = it }, label = { Text("মান লিখুন (${selectedFrom.first})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                units.forEach { target ->
                    val converted = SuperToolsEngine.convertGenericUnit(inputVal, selectedFrom.second, target.second)
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(target.first, style = MaterialTheme.typography.bodySmall)
                            Text(String.format(Locale.US, "%.4f", converted).trimEnd('0').trimEnd('.'), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

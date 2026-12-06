package com.example.ui.screens.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.CollegeImage

fun toBanglaDigits(input: String): String {
    val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString(input.length) {
        input.forEach { ch ->
            if (ch in '0'..'9') {
                append(banglaDigits[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

fun ordinalYearLabel(year: Int): String = when (year) {
    1 -> "1st Year"
    2 -> "2nd Year"
    3 -> "3rd Year"
    4 -> "4th Year"
    else -> "All Years"
}

@Composable
fun NuBookMiniEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(width = 34.dp, height = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF0C4A6E),
                topLeft = Offset(w * 0.14f, h * 0.10f),
                size = Size(w * 0.80f, h * 0.84f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color(0xFFF8FAFC),
                topLeft = Offset(w * 0.10f, h * 0.74f),
                size = Size(w * 0.82f, h * 0.20f),
                cornerRadius = CornerRadius(5f, 5f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0284C7), Color(0xFF0369A1))
                ),
                topLeft = Offset(w * 0.06f, h * 0.04f),
                size = Size(w * 0.84f, h * 0.76f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRect(
                color = Color(0xFF38BDF8),
                topLeft = Offset(w * 0.06f, h * 0.04f),
                size = Size(w * 0.12f, h * 0.76f)
            )
        }
        Text(
            text = "N.U.",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 6.dp)
        )
    }
}

@Composable
fun NuDepartmentBookCoverBadge(
    deptNameBn: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp, topEnd = 6.dp, bottomEnd = 6.dp),
        color = Color(0xFFF8FAFC),
        shadowElevation = 2.dp,
        modifier = modifier
            .width(102.dp)
            .height(148.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val topPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.92f, 0f)
                    lineTo(0f, h * 0.28f)
                    close()
                }
                drawPath(topPath, color = Color(0xFF1E3A5F))

                val topStripe = Path().apply {
                    moveTo(0f, h * 0.14f)
                    lineTo(w * 0.65f, 0f)
                    lineTo(w * 0.76f, h * 0.04f)
                    lineTo(0f, h * 0.22f)
                    close()
                }
                drawPath(topStripe, color = accentColor.copy(alpha = 0.75f))

                val bottomPath = Path().apply {
                    moveTo(w, h)
                    lineTo(0f, h)
                    lineTo(0f, h * 0.76f)
                    lineTo(w, h * 0.92f)
                    close()
                }
                drawPath(bottomPath, color = accentColor)

                val bottomNavy = Path().apply {
                    moveTo(w, h)
                    lineTo(w * 0.35f, h)
                    lineTo(w, h * 0.74f)
                    close()
                }
                drawPath(bottomNavy, color = Color(0xFF155E75))

                for (i in 0..5) {
                    val offset = i * 9f
                    drawLine(
                        color = Color.White.copy(alpha = 0.28f),
                        start = Offset(0f, h * 0.76f + offset),
                        end = Offset(w, h * 0.96f - offset * 0.45f),
                        strokeWidth = 2f
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "জাতীয় বিশ্ববিদ্যালয়",
                    color = accentColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                NuBookMiniEmblem()
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = deptNameBn,
                    color = Color(0xFF0F172A),
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CircularYearButton(
    yearNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val yearLine = when (yearNumber) {
        1 -> "1st"
        2 -> "2nd"
        3 -> "3rd"
        else -> "4th"
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(50.dp)
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0369A1), Color(0xFF1D4ED8), Color(0xFF0E7490))
                )
            )
            .border(width = 2.5.dp, color = Color(0xFF0B1F3A), shape = CircleShape)
            .clickable(onClick = onClick)
            .testTag("dept_year_circle_$yearNumber"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = yearLine,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 11.sp
            )
            Text(
                text = "Year",
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 11.sp
            )
        }
    }
}

@Composable
fun NuSubjectBookCover(
    titleBn: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    coverImageUrl: String = ""
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFDFBF7),
        shadowElevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp)
            .shadow(4.dp, RoundedCornerShape(10.dp))
    ) {
        if (coverImageUrl.isNotBlank()) {
            Box(modifier = Modifier.fillMaxSize()) {
                CollegeImage(
                    imageSource = coverImageUrl,
                    contentDescription = titleBn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
                NuBookMiniEmblem(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 6.dp, end = 6.dp)
                )
                Text(
                    text = titleBn,
                    color = Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
        } else {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cell = w * 0.145f
                val deepBlue = Color(0xFF1E3A8A)
                val brightGold = Color(0xFFF59E0B)
                val paleGold = Color(0xFFFBBF24)
                val skyTeal = accentColor

                drawRect(color = deepBlue, topLeft = Offset(0f, 0f), size = Size(cell, cell))
                drawCircle(color = paleGold, radius = cell * 0.36f, center = Offset(cell * 0.5f, cell * 1.5f))
                drawCircle(color = brightGold, radius = cell * 0.36f, center = Offset(cell * 0.5f, cell * 2.45f))

                drawPath(
                    Path().apply {
                        moveTo(cell, 0f); lineTo(cell * 2f, 0f); lineTo(cell, cell); close()
                    },
                    color = skyTeal
                )
                drawPath(
                    Path().apply {
                        moveTo(cell * 2f, 0f); lineTo(cell * 2f, cell); lineTo(cell, cell); close()
                    },
                    color = deepBlue
                )
                drawRect(color = brightGold, topLeft = Offset(cell, cell), size = Size(cell, cell))
                drawCircle(
                    color = deepBlue,
                    radius = cell * 0.30f,
                    center = Offset(cell * 1.5f, cell * 2.45f),
                    style = Stroke(width = 3.5f)
                )

                drawCircle(color = skyTeal, radius = cell * 0.38f, center = Offset(cell * 2.5f, cell * 0.5f))
                drawRect(color = skyTeal, topLeft = Offset(cell * 2f, cell), size = Size(cell, cell))
                drawCircle(color = Color.White, radius = cell * 0.28f, center = Offset(cell * 2.5f, cell * 1.5f))
                drawCircle(
                    color = skyTeal,
                    radius = cell * 0.30f,
                    center = Offset(cell * 2.5f, cell * 2.45f),
                    style = Stroke(width = 3.5f)
                )
                drawCircle(color = deepBlue, radius = cell * 0.25f, center = Offset(cell * 3.4f, cell * 0.5f))

                val bx = w - cell
                val by = h - cell
                drawRect(color = skyTeal, topLeft = Offset(bx, by), size = Size(cell, cell))
                drawRect(color = deepBlue, topLeft = Offset(bx - cell, by), size = Size(cell, cell))
                drawPath(
                    Path().apply {
                        moveTo(bx, by); lineTo(w, by - cell); lineTo(w, by); close()
                    },
                    color = paleGold
                )
                drawRect(color = brightGold, topLeft = Offset(bx - cell, by - cell), size = Size(cell, cell))
                drawCircle(color = Color.White, radius = cell * 0.26f, center = Offset(bx - cell * 0.5f, by - cell * 0.5f))
                drawCircle(
                    color = deepBlue,
                    radius = cell * 0.28f,
                    center = Offset(bx - cell * 1.5f, by + cell * 0.5f),
                    style = Stroke(width = 3.5f)
                )
                drawCircle(color = skyTeal, radius = cell * 0.34f, center = Offset(bx - cell * 2.45f, by + cell * 0.5f))
                drawCircle(color = brightGold, radius = cell * 0.26f, center = Offset(bx - cell * 3.35f, by + cell * 0.5f))
            }

            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxSize()
                    .align(Alignment.CenterStart)
                    .background(
                        Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.14f), Color.Transparent))
                    )
            )

            NuBookMiniEmblem(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
            )

            Text(
                text = titleBn,
                color = Color(0xFF0F172A),
                fontSize = if (titleBn.length > 40) 11.5.sp else if (titleBn.length > 26) 12.5.sp else 14.sp,
                lineHeight = if (titleBn.length > 40) 15.sp else 17.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 12.dp, vertical = 28.dp)
            )

            Text(
                text = "Honours Library",
                color = Color(0xFF1E3A8A),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = 7.dp)
            )
        }
        }
    }
}

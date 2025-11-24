package com.tanuh.phq9.presentation.result

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tanuh.phq9.presentation.navigation.Screen
import com.tanuh.phq9.presentation.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ResultScreen(
    navController: NavController,
    score: Int,
    category: String
) {
    var animationPlayed by remember { mutableStateOf(false) }
    val animatedScore by animateFloatAsState(
        targetValue = if (animationPlayed) score.toFloat() else 0f,
        animationSpec = tween(1000),
        label = "score_animation"
    )
    
    LaunchedEffect(key1 = true) {
        animationPlayed = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        getCategoryColor(category).copy(alpha = 0.1f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .verticalScroll(rememberScrollState())
    ) {
        // Header section
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            color = getCategoryColor(category).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(50.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        modifier = Modifier.size(64.dp),
                        tint = getCategoryColor(category)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Assessment Complete",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "PHQ-9 Depression Screening Results",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Score visualization card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular progress indicator for score
                Box(
                    modifier = Modifier.size(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularScoreIndicator(
                        score = animatedScore,
                        maxScore = 27f,
                        color = getCategoryColor(category)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${animatedScore.toInt()}",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.Bold,
                            color = getCategoryColor(category)
                        )
                        Text(
                            text = "/ 27",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Category badge
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = getCategoryColor(category).copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = getCategoryIcon(category),
                            contentDescription = category,
                            tint = getCategoryColor(category),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = getCategoryColor(category)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Score interpretation card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Info",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Score Interpretation",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                ScoreRangeIndicator(currentScore = score)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = getScoreDescription(category),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Action buttons
        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Button(
                onClick = {
                    navController.navigate(Screen.History.route) {
                        popUpTo(Screen.Phq9.route) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "View History",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            OutlinedButton(
                onClick = {
                    navController.navigate(Screen.Phq9.route) {
                        popUpTo(Screen.Result.route) { inclusive = true }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Take Another Assessment",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun CircularScoreIndicator(
    score: Float,
    maxScore: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = (score / maxScore).coerceIn(0f, 1f)
    
    Canvas(
        modifier = modifier.size(200.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2 - 20.dp.toPx()
        
        // Background circle
        drawCircle(
            color = color.copy(alpha = 0.1f),
            radius = radius,
            center = center,
            style = Stroke(width = 16.dp.toPx())
        )
        
        // Progress arc
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            style = Stroke(
                width = 16.dp.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}

@Composable
fun ScoreRangeIndicator(currentScore: Int) {
    data class ScoreRange(val range: IntRange, val label: String, val color: Color)
    
    val ranges = listOf(
        ScoreRange(0..4, "Minimal or none", ScoreMinimal),
        ScoreRange(5..9, "Mild", ScoreMild),
        ScoreRange(10..14, "Moderate", ScoreModerate),
        ScoreRange(15..19, "Moderately severe", ScoreModeratelySevere),
        ScoreRange(20..27, "Severe", ScoreSevere)
    )
    
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        ranges.forEach { scoreRange ->
            val isCurrentRange = currentScore in scoreRange.range
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = if (isCurrentRange) scoreRange.color else scoreRange.color.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp)
                        )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "${scoreRange.range.first}-${scoreRange.range.last}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isCurrentRange) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.width(40.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = scoreRange.label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isCurrentRange) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrentRange) scoreRange.color else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun getCategoryColor(category: String): Color {
    return when (category) {
        "Minimal or none" -> ScoreMinimal
        "Mild" -> ScoreMild
        "Moderate" -> ScoreModerate
        "Moderately severe" -> ScoreModeratelySevere
        "Severe" -> ScoreSevere
        else -> MaterialTheme.colorScheme.primary
    }
}

@Composable
private fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category) {
        "Minimal or none" -> Icons.Default.CheckCircle
        "Mild" -> Icons.Default.Info
        "Moderate" -> Icons.Default.Warning
        "Moderately severe" -> Icons.Default.ErrorOutline
        "Severe" -> Icons.Default.Cancel
        else -> Icons.Default.HealthAndSafety
    }
}

private fun getScoreDescription(category: String): String {
    return when (category) {
        "Minimal or none" -> "Your responses indicate minimal or no depression symptoms. Continue to maintain your mental wellness with healthy habits."
        "Mild" -> "Your responses suggest mild depression symptoms. Consider speaking with a healthcare provider for guidance and support."
        "Moderate" -> "Your responses indicate moderate depression symptoms. It's recommended to consult with a mental health professional."
        "Moderately severe" -> "Your responses suggest moderately severe depression symptoms. Please consider seeking professional help promptly."
        "Severe" -> "Your responses indicate severe depression symptoms. It's important to seek immediate professional mental health care."
        else -> "Please consult with a healthcare provider to discuss your assessment results."
    }
}

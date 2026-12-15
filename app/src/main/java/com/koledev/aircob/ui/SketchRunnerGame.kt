package com.koledev.aircob.ui

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.game.AircobGameActivity
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

private enum class RunnerDifficulty(val label: String, val speed: Float, val gap: Float, val jump: Float) {
    EASY("Easy", 255f, 1.42f, 1.12f), MEDIUM("Medium", 325f, 1.12f, 1f), HARD("Difficult", 405f, .88f, .91f)
}
private data class RunnerObstacle(var x: Float, val kind: Int, val width: Float, val height: Float, val seed: Float)

@Composable
fun SketchRunnerGame(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("aircob_sketch_runner", Context.MODE_PRIVATE) }
    var difficulty by remember { mutableStateOf(RunnerDifficulty.MEDIUM) }
    var playing by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var newRecord by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var highScore by remember { mutableIntStateOf(prefs.getInt("high_score", 0)) }
    var runnerY by remember { mutableFloatStateOf(0f) }
    var velocityY by remember { mutableFloatStateOf(0f) }
    var runPhase by remember { mutableFloatStateOf(0f) }
    var worldOffset by remember { mutableFloatStateOf(0f) }
    var elapsed by remember { mutableFloatStateOf(0f) }
    var obstacles = remember { mutableStateListOf<RunnerObstacle>() }
    var screenWidth by remember { mutableFloatStateOf(360f) }
    var screenHeight by remember { mutableFloatStateOf(430f) }
    val groundY = screenHeight * .79f
    val runnerX = screenWidth * .22f

    fun startRun() {
        score = 0; runnerY = 0f; velocityY = 0f; elapsed = 0f; worldOffset = 0f
        obstacles.clear()
        obstacles.add(RunnerObstacle(screenWidth + 90f, Random.nextInt(3), 34f, 44f, Random.nextFloat() * 8f))
        playing = true; gameOver = false; newRecord = false
    }
    fun jump() {
        if (playing && runnerY <= 1f) velocityY = -difficulty.jump * 720f
        else if (gameOver) startRun()
    }

    LaunchedEffect(playing, difficulty) {
        var spawnTimer = 1.0f
        while (playing) {
            delay(16)
            val dt = .016f
            elapsed += dt
            val speed = difficulty.speed + (elapsed * 2.8f).coerceAtMost(135f)
            runPhase += dt * 12f
            worldOffset = (worldOffset + speed * dt) % 80f
            velocityY += 1850f * dt
            runnerY = (runnerY + velocityY * dt).coerceAtMost(0f)
            if (runnerY == 0f) velocityY = 0f
            obstacles.forEach { it.x -= speed * dt }
            obstacles.removeAll { it.x < -80f }
            spawnTimer -= dt
            if (spawnTimer <= 0f) {
                val gapFactor = (difficulty.gap - elapsed * .001f).coerceAtLeast(.72f)
                val gap = screenWidth * gapFactor * Random.nextFloat().let { .82f + it * .48f }
                val kind = Random.nextInt(4)
                obstacles.add(RunnerObstacle(screenWidth + gap, kind, if (kind == 2) 52f else 34f, when(kind) { 0 -> 43f; 1 -> 58f; 2 -> 35f; else -> 48f }, Random.nextFloat() * 8f))
                spawnTimer = gap / speed
            }
            score = (elapsed * (if (difficulty == RunnerDifficulty.EASY) 8 else if (difficulty == RunnerDifficulty.MEDIUM) 10 else 12)).toInt()
            val playerLeft = runnerX - 20f
            val playerRight = runnerX + 20f
            val playerBottom = groundY + runnerY
            val playerTop = playerBottom - 66f
            val hit = obstacles.any { obstacle ->
                val ox = obstacle.x
                val oy = groundY - obstacle.height
                playerRight - 7f > ox + 4f && playerLeft + 7f < ox + obstacle.width - 4f && playerBottom - 7f > oy + 5f && playerTop + 8f < groundY - 2f
            }
            if (hit) {
                playing = false; gameOver = true
                if (score > highScore) { newRecord = true; highScore = score; prefs.edit().putInt("high_score", highScore).apply() }
            }
        }
    }

    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Ink) }
            Column(Modifier.weight(1f)) {
                Text("SKETCH RUN", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope, letterSpacing = 1.sp)
                Text("A little doodle. A very long run.", color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
            }
            Surface(shape = RoundedCornerShape(13.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalAlignment = Alignment.End) {
                    Text("BEST", fontSize = 8.sp, color = MutedInk, fontWeight = FontWeight.Bold)
                    Text(highScore.toString().padStart(5, '0'), fontSize = 15.sp, color = Ink, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                }
            }
        }
        Button(
            onClick = { context.startActivity(Intent(context, AircobGameActivity::class.java)) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF245B4F), contentColor = Color.White)
        ) {
            Text("PLAY AIRCOB: THE BUILDER RUN", fontWeight = FontWeight.ExtraBold, letterSpacing = .6.sp)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            RunnerDifficulty.values().forEach { mode ->
                val selected = difficulty == mode
                FilterChip(selected = selected, onClick = { if (!playing) difficulty = mode }, label = { Text(mode.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) })
            }
            Spacer(Modifier.weight(1f))
            Text("SCORE  ${score.toString().padStart(5, '0')}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, fontFamily = AircobFonts.manrope)
        }
        Box(Modifier.fillMaxWidth().weight(1f).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)).background(Color(0xFFFFFDF6), RoundedCornerShape(24.dp))) {
            Canvas(Modifier.fillMaxSize().onSizeChanged { screenWidth = it.width.toFloat(); screenHeight = it.height.toFloat() }) {
                val w = size.width; val h = size.height; val ground = h * .79f
                // Warm paper, faint notebook grid and hand-drawn horizon.
                drawRect(Color(0xFFFFFDF6))
                for (x in 0..(w / 34).toInt()) drawLine(Color(0xFFEDE8D9), Offset(x * 34f, 0f), Offset(x * 34f, h), 1f)
                for (y in 0..(h / 34).toInt()) drawLine(Color(0xFFEDE8D9), Offset(0f, y * 34f), Offset(w, y * 34f), 1f)
                drawCircle(Color(0xFFFFD978).copy(alpha = .7f), radius = 35f, center = Offset(w * .78f, h * .17f))
                // Layered distant hills with loose pencil outlines.
                val hill = Path().apply { moveTo(0f, ground - 88f); cubicTo(w*.18f, ground-150f, w*.27f, ground-44f, w*.48f, ground-92f); cubicTo(w*.69f, ground-145f, w*.79f, ground-65f, w, ground-115f); lineTo(w, ground); lineTo(0f, ground); close() }
                drawPath(hill, Color(0xFFE6EBD8))
                val hillLine = Path().apply { moveTo(0f, ground - 88f); cubicTo(w*.18f, ground-150f, w*.27f, ground-44f, w*.48f, ground-92f); cubicTo(w*.69f, ground-145f, w*.79f, ground-65f, w, ground-115f) }
                drawPath(hillLine, Color(0xFF667A61), style = Stroke(2.2f, cap = StrokeCap.Round))
                // Distant tiny trees and birds, offset for a sense of forward travel.
                for (i in 0..5) {
                    val tx = ((i * 113f - worldOffset * .24f) % (w + 80f) + w + 80f) % (w + 80f) - 35f
                    drawLine(Color(0xFF657B62), Offset(tx, ground - 65f), Offset(tx, ground - 91f), 2f)
                    drawLine(Color(0xFF657B62), Offset(tx, ground - 85f), Offset(tx-9f, ground-94f), 2f)
                    drawLine(Color(0xFF657B62), Offset(tx, ground - 85f), Offset(tx+9f, ground-94f), 2f)
                }
                drawLine(Color(0xFF37483C), Offset(0f, ground), Offset(w, ground), 3f, cap = StrokeCap.Round)
                // Sketchy ground hatching scrolls in the opposite direction.
                for (i in 0..14) {
                    val x = ((i * 58f - worldOffset) % (w + 58f) + w + 58f) % (w + 58f) - 30f
                    drawLine(Color(0xFF9B927C), Offset(x, ground + 12f), Offset(x - 17f, ground + 21f), 1.4f)
                    drawLine(Color(0xFF9B927C), Offset(x + 19f, ground + 27f), Offset(x + 4f, ground + 34f), 1.1f)
                }
                // Obstacles: hand-inked crates, thorny cacti, puddles and little stone stacks.
                obstacles.forEach { o ->
                    val x = o.x; val y = ground
                    when (o.kind) {
                        0 -> {
                            drawRect(Color(0xFFD99A60), Offset(x, y-o.height), Size(o.width, o.height))
                            drawRect(Color(0xFF654A37), Offset(x, y-o.height), Size(o.width, o.height), style = Stroke(2.8f))
                            drawLine(Color(0xFF654A37), Offset(x+4f,y-o.height+5f), Offset(x+o.width-4f,y-5f), 2f)
                            drawLine(Color(0xFF654A37), Offset(x+o.width-4f,y-o.height+5f), Offset(x+4f,y-5f), 2f)
                        }
                        1 -> {
                            drawRoundRect(Color(0xFF83A77D), Offset(x+9f,y-o.height), Size(17f,o.height), CornerRadius(8f))
                            drawRoundRect(Color(0xFF83A77D), Offset(x,y-o.height+18f), Size(14f,25f), CornerRadius(7f))
                            drawRoundRect(Color(0xFF83A77D), Offset(x+21f,y-o.height+28f), Size(14f,23f), CornerRadius(7f))
                            drawRoundRect(Color(0xFF395C45), Offset(x+9f,y-o.height), Size(17f,o.height), CornerRadius(8f), style = Stroke(2.3f))
                            drawLine(Color(0xFF395C45), Offset(x+2f,y-o.height+19f), Offset(x+2f,y-o.height+7f), 2f)
                            drawLine(Color(0xFF395C45), Offset(x+32f,y-o.height+30f), Offset(x+32f,y-o.height+17f), 2f)
                        }
                        2 -> {
                            val p = Path().apply { moveTo(x,y-8f); quadraticTo(x+o.width*.5f,y-44f,x+o.width,y-8f); lineTo(x+o.width-5f,y); lineTo(x+5f,y); close() }
                            drawPath(p, Color(0xFFB5B9C0)); drawPath(p, Color(0xFF525A68), style = Stroke(2.4f))
                            drawLine(Color.White.copy(alpha=.8f), Offset(x+13f,y-13f), Offset(x+28f,y-18f), 2f)
                        }
                        else -> {
                            for (k in 0..2) {
                                val bx=x+k*12f; val by=y-(k%2)*9f
                                drawCircle(Color(0xFFB4A18A), 13f-k*2f, Offset(bx+7f,by-9f))
                                drawCircle(Color(0xFF6F6254), 13f-k*2f, Offset(bx+7f,by-9f), style=Stroke(2f))
                            }
                        }
                    }
                }
                // Runner: original ink-doodle character with expressive scarf and animated limbs.
                val px = w*.22f; val py = ground + runnerY
                val bob = if (playing && runnerY == 0f) sin(runPhase*2f)*2.6f else 0f
                val bodyY = py - 38f + bob
                drawOval(Color(0x332D3540), Offset(px-21f,ground-5f), Size(43f,8f))
                // legs swing in opposite phases while grounded
                val swing = if (runnerY == 0f) sin(runPhase)*11f else 4f
                drawLine(Color(0xFF25384A), Offset(px-4f,bodyY+18f), Offset(px-11f+swing,py-2f), 5f, cap=StrokeCap.Round)
                drawLine(Color(0xFF25384A), Offset(px+5f,bodyY+18f), Offset(px+12f-swing,py-2f), 5f, cap=StrokeCap.Round)
                drawLine(Color(0xFF25384A), Offset(px-14f+swing,py-2f), Offset(px-5f+swing,py-2f), 3f, cap=StrokeCap.Round)
                drawLine(Color(0xFF25384A), Offset(px+8f-swing,py-2f), Offset(px+18f-swing,py-2f), 3f, cap=StrokeCap.Round)
                drawRoundRect(Color(0xFF4C83B7), Offset(px-13f,bodyY-2f), Size(27f,30f), CornerRadius(8f))
                drawRoundRect(Color(0xFF263C55), Offset(px-13f,bodyY-2f), Size(27f,30f), CornerRadius(8f), style=Stroke(2.6f))
                // scarf flutter
                val scarf = Path().apply { moveTo(px-8f,bodyY+5f); quadraticTo(px-28f,bodyY-1f,px-37f,bodyY+9f); quadraticTo(px-26f,bodyY+12f,px-34f,bodyY+22f); quadraticTo(px-16f,bodyY+17f,px-7f,bodyY+14f); close() }
                drawPath(scarf, Color(0xFFE16F58)); drawPath(scarf, Color(0xFF8D453C), style=Stroke(1.7f))
                // head, hair, face
                drawCircle(Color(0xFFF1C7A3), 15f, Offset(px+1f,bodyY-12f))
                drawCircle(Color(0xFF263C55), 15f, Offset(px+1f,bodyY-13f), style=Stroke(2.3f))
                drawArc(Color(0xFF493B36), 180f, 180f, false, Offset(px-14f,bodyY-28f), Size(30f,21f), style=Stroke(5f,cap=StrokeCap.Round))
                drawCircle(Color(0xFF273747), 1.8f, Offset(px+7f,bodyY-13f))
                drawLine(Color(0xFF9C6255), Offset(px+8f,bodyY-5f), Offset(px+13f,bodyY-6f), 1.4f, cap=StrokeCap.Round)
                // one arm pumps forward
                drawLine(Color(0xFF263C55), Offset(px+10f,bodyY+5f), Offset(px+21f,bodyY+14f-swing*.3f), 4f, cap=StrokeCap.Round)
                drawCircle(Color(0xFFF1C7A3), 3.5f, Offset(px+22f,bodyY+14f-swing*.3f))
            }
            if (!playing && !gameOver) {
                Column(Modifier.align(Alignment.Center).background(Color(0xEFFFFDF6), RoundedCornerShape(22.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("READY, DOODLER?", color = Color(0xFF263C55), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                    Text("Tap RUN to set off. Jump over whatever\nthe sketchbook throws at you.", color = Color(0xFF5F665E), fontSize = 11.sp, lineHeight = 17.sp)
                    Button(onClick = { startRun() }, shape = RoundedCornerShape(15.dp)) { Text("START RUN", fontWeight = FontWeight.Bold) }
                }
            }
            if (gameOver) {
                Column(Modifier.align(Alignment.Center).background(Color(0xF7FFFDF6), RoundedCornerShape(22.dp)).border(1.dp, Color(0xFFB7B09E), RoundedCornerShape(22.dp)).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("WIPEOUT!", color = Color(0xFFB85B4C), fontSize = 23.sp, fontWeight = FontWeight.Black, fontFamily = AircobFonts.manrope)
                    Text("${score} points", color = Color(0xFF263C55), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(if (newRecord) "NEW PERSONAL BEST!" else "The sketchbook is not done with you.", color = Color(0xFF687064), fontSize = 10.sp)
                    Button(onClick = { startRun() }, shape = RoundedCornerShape(15.dp)) { Text("RUN AGAIN") }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { if (!playing && !gameOver) startRun() else if (gameOver) startRun() }, modifier = Modifier.weight(1f).height(58.dp), shape = RoundedCornerShape(18.dp)) {
                Icon(Icons.Outlined.ArrowForward, null); Spacer(Modifier.width(8.dp)); Text(if (playing) "RUNNING" else "RUN", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
            Button(onClick = { jump() }, modifier = Modifier.weight(1f).height(58.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE16F58), contentColor = Color.White)) {
                Icon(Icons.Outlined.KeyboardArrowUp, null); Spacer(Modifier.width(8.dp)); Text("JUMP", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
            }
        }
        Text("RUN keeps your doodler moving · JUMP clears obstacles · Best score is saved on this device", Modifier.fillMaxWidth().padding(bottom = 4.dp), color = MutedInk, fontSize = 9.sp, lineHeight = 13.sp)
    }
}

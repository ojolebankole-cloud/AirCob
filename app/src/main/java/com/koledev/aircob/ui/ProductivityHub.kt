package com.koledev.aircob.ui

import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.IntSize
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.content.ContentValues
import android.provider.MediaStore
import android.net.Uri

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import com.koledev.aircob.data.AircobPersonalisationStore
import com.koledev.aircob.data.AircobAiGateway
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class Utility(val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    GAME("Sketch Run", "Endless doodle runner", Icons.Outlined.DirectionsRun),
    PAINT("Paint Studio", "Draw, doodle and create", Icons.Outlined.Brush),
    CALCULATOR("Calculator", "Quick calculations", Icons.Outlined.Calculate),
    CALENDAR("Calendar", "Plan your days", Icons.Outlined.CalendarMonth),
    CLOCK("World Clock", "Time around the world", Icons.Outlined.Public),
    NOTES("Notepad", "Keep your thoughts", Icons.Outlined.EditNote),
    FOCUS("Focus Timer", "Make time count", Icons.Outlined.Timer),
    CURRENCY("Currency", "Live exchange rates", Icons.Outlined.CurrencyExchange),
    TRANSLATE("Translate", "Bridge language gaps", Icons.Outlined.Translate),
    BRAIN("Brain Teasers", "Give your mind a workout", Icons.Outlined.Psychology),
    CHALLENGE("Daily Challenge", "One small win a day", Icons.Outlined.EmojiEvents),
    REMINDERS("Reminders", "Things worth remembering", Icons.Outlined.NotificationsActive)
}

@Composable
fun ProductivityHub(onBack: () -> Unit, onOpenGame: () -> Unit, startTool: String? = null) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("aircob_productivity", Context.MODE_PRIVATE) }
    var selected by remember(startTool) { mutableStateOf(Utility.values().firstOrNull { it.name == startTool && it != Utility.GAME }) }
    var editUtilities by remember { mutableStateOf(false) }
    BackHandler { if (editUtilities) editUtilities = false else if (selected != null) selected = null else onBack() }
    var hidden by remember { mutableStateOf(prefs.getStringSet("hidden_tools", emptySet()) ?: emptySet()) }
    val visibleUtilities = Utility.values().filterNot { it.name in hidden }
    if (selected == Utility.PAINT) {
        PaintingStudio(onBack = { selected = null })
        return
    }
    if (selected != null) {
        UtilityDetail(selected!!, prefs, onBack = { selected = null })
        return
    }
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Ink) }
            Column(Modifier.weight(1f)) {
                Text("Your everyday toolkit", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, fontFamily = AircobFonts.manrope)
                Text("A little more life between conversations.", color = MutedInk, fontSize = 10.sp, fontFamily = AircobFonts.dmSans)
            }
            IconButton(onClick = { editUtilities = true }) { Icon(Icons.Outlined.Tune, "Customise utilities", tint = MaterialTheme.colorScheme.primary) }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            item {
                Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Surface(Modifier.fillMaxWidth().height(176.dp).clickable { selected = Utility.GAME }, shape = RoundedCornerShape(27.dp), color = Color(0xFF263C55)) {
                        Box(Modifier.fillMaxSize()) {
                            Canvas(Modifier.fillMaxSize()) {
                                val w=size.width; val h=size.height
                                drawCircle(Color(0xFFFFD978), 31f, Offset(w*.83f,h*.28f))
                                val hill=Path().apply { moveTo(0f,h*.78f); quadraticTo(w*.25f,h*.32f,w*.48f,h*.75f); quadraticTo(w*.75f,h*.42f,w,h*.68f); lineTo(w,h); lineTo(0f,h); close() }
                                drawPath(hill,Color(0xFF506E65))
                                drawLine(Color(0xFFEFE8D7),Offset(0f,h*.79f),Offset(w,h*.79f),3f)
                                for(i in 0..12) { val x=i*48f; drawLine(Color(0xFFDBD2BD),Offset(x,h*.85f),Offset(x-15f,h*.91f),1.5f) }
                                // Miniature hand-sketched runner silhouette.
                                val x=w*.76f; val y=h*.7f
                                drawCircle(Color(0xFFF1C7A3),9f,Offset(x,y-43f)); drawRoundRect(Color(0xFF4C83B7),Offset(x-9f,y-34f),androidx.compose.ui.geometry.Size(19f,25f),androidx.compose.ui.geometry.CornerRadius(6f))
                                drawLine(Color.White,Offset(x-3f,y-11f),Offset(x-14f,y),4f,cap=StrokeCap.Round); drawLine(Color.White,Offset(x+4f,y-11f),Offset(x+15f,y-3f),4f,cap=StrokeCap.Round)
                            }
                            Column(Modifier.align(Alignment.CenterStart).padding(19.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text("FEATURED GAME", color = Color(0xFFFFD978), fontSize = 8.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.ExtraBold)
                                Text("SKETCH RUN", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, fontFamily = AircobFonts.manrope)
                                Text("Run. Jump. Beat your best.", color = Color.White.copy(alpha=.85f), fontSize = 10.sp)
                                Surface(shape=RoundedCornerShape(20.dp),color=Color.White) { Text("PLAY NOW  →",Modifier.padding(horizontal=13.dp,vertical=7.dp),color=Color(0xFF263C55),fontSize=9.sp,fontWeight=FontWeight.ExtraBold) }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) { Text("Utility carousel", color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope); Text("Swipe through your tools",color=MutedInk,fontSize=10.sp) }
                        Text("${visibleUtilities.size} TOOLS",color=MaterialTheme.colorScheme.primary,fontSize=9.sp,fontWeight=FontWeight.Bold)
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        visibleUtilities.forEach { utility ->
                            Surface(Modifier.width(118.dp).height(111.dp).clickable { if (utility == Utility.GAME) onOpenGame() else selected = utility }, shape=RoundedCornerShape(19.dp), color=MaterialTheme.colorScheme.surface, border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)) {
                                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.SpaceBetween) {
                                    Surface(Modifier.size(34.dp),shape=RoundedCornerShape(12.dp),color=MaterialTheme.colorScheme.primary.copy(alpha=.12f)) { Box(contentAlignment=Alignment.Center) { Icon(utility.icon,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(19.dp)) } }
                                    Column(verticalArrangement=Arrangement.spacedBy(2.dp)) { Text(utility.title,color=Ink,fontSize=11.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope,maxLines=1); Text(utility.subtitle,color=MutedInk,fontSize=8.sp,maxLines=2,lineHeight=11.sp) }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal=18.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text("Explore all utilities",color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope)
                    Utility.values().filterNot { it.name in hidden }.chunked(2).forEach { row ->
                        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            row.forEach { utility -> UtilityTile(utility, Modifier.weight(1f)) { if (utility == Utility.GAME) onOpenGame() else selected = utility } }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
    if (editUtilities) {
        AlertDialog(onDismissRequest={editUtilities=false},title={Text("Customise your carousel")},text={
            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Text("Choose which tools appear in your carousel and utility grid.",fontSize=12.sp,color=MutedInk)
                Utility.values().forEach { utility ->
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Icon(utility.icon,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(19.dp)); Text(utility.title,Modifier.weight(1f).padding(start=9.dp),fontSize=12.sp); Switch(checked=utility.name !in hidden,onCheckedChange={show -> hidden=if(show) hidden-utility.name else hidden+utility.name; prefs.edit().putStringSet("hidden_tools",hidden).apply()}) }
                }
            }
        },confirmButton={TextButton(onClick={editUtilities=false}){Text("Done")}})
    }
}

@Composable
fun ProductivityPreviewCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth().padding(horizontal = 18.dp).clickable(onClick = onOpen), shape = RoundedCornerShape(23.dp), color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(Modifier.size(48.dp), shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .12f)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Widgets, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp)) }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Your everyday toolkit", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("Sketch Run · Paint · Notes · Focus · Translate and more", color = MutedInk, fontSize = 9.sp, lineHeight = 14.sp)
            }
            Icon(Icons.Outlined.ArrowForward, null, tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable private fun UtilityTile(utility: Utility, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(modifier.height(78.dp).clickable(onClick=onClick),shape=RoundedCornerShape(17.dp),color=MaterialTheme.colorScheme.surface,border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Surface(Modifier.size(37.dp),shape=RoundedCornerShape(12.dp),color=MaterialTheme.colorScheme.primary.copy(alpha=.11f)){Box(contentAlignment=Alignment.Center){Icon(utility.icon,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(20.dp))}}
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){Text(utility.title,color=Ink,fontSize=11.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);Text(utility.subtitle,color=MutedInk,fontSize=8.sp,lineHeight=11.sp,maxLines=2)}
        }
    }
}

@Composable private fun UtilityDetail(utility: Utility, prefs: android.content.SharedPreferences, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(8.dp),verticalAlignment=Alignment.CenterVertically){IconButton(onClick=onBack){Icon(Icons.Outlined.ArrowBack,"Back",tint=Ink)};Text(utility.title,color=Ink,fontSize=19.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope)}
        when(utility) {
            Utility.CALCULATOR -> CalculatorTool()
            Utility.CALENDAR -> CalendarTool(prefs)
            Utility.CLOCK -> WorldClockTool()
            Utility.NOTES -> NotesTool(prefs)
            Utility.FOCUS -> FocusTool()
            Utility.CURRENCY -> CurrencyTool()
            Utility.TRANSLATE -> TranslationTool()
            Utility.BRAIN -> BrainTool()
            Utility.CHALLENGE -> ChallengeTool(prefs)
            Utility.REMINDERS -> RemindersTool(prefs)
            else -> Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text("Open this tool from the carousel.",color=MutedInk)}
        }
    }
}

@Composable private fun ToolContent(content: @Composable ColumnScope.() -> Unit) { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(13.dp),content=content) }
@Composable private fun ToolHeading(title:String,desc:String){Text(title,color=Ink,fontSize=19.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);Text(desc,color=MutedInk,fontSize=11.sp,lineHeight=16.sp)}

@Composable private fun CalculatorTool() {
    var expression by remember { mutableStateOf("0") }; var result by remember { mutableStateOf("0") }
    val rows=listOf(listOf("AC","⌫","%","÷"),listOf("7","8","9","×"),listOf("4","5","6","−"),listOf("1","2","3","+"),listOf("±","0",".","="))
    ToolContent {
        ToolHeading("A clear little calculator","Quick arithmetic without leaving Aircob.")
        Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp),color=MaterialTheme.colorScheme.surfaceVariant){Column(Modifier.fillMaxWidth().padding(20.dp),horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(10.dp)){Text(expression,color=MutedInk,fontSize=19.sp);Text(result,color=Ink,fontSize=34.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope)}}
        rows.forEach { row -> Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach { key -> val accent=key in listOf("÷","×","−","+","="); Surface(Modifier.weight(1f).height(61.dp).clickable {
            when(key){"AC"->{expression="0";result="0"};"⌫"->{expression=expression.dropLast(1).ifBlank{"0"}};"="->{result=calculateExpression(expression)};"±"->{expression=if(expression.startsWith("-"))expression.drop(1)else "-$expression"};else->{expression=if(expression=="0"&&key !in listOf(".","+","−","×","÷","%"))key else expression+key}}
        },shape=RoundedCornerShape(17.dp),color=if(accent)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface){Box(contentAlignment=Alignment.Center){Text(key,color=if(accent)Color.White else Ink,fontSize=18.sp,fontWeight=FontWeight.Bold)}} }}}
    }
}
private fun calculateExpression(raw: String): String = try {
    class Parser(private val source: String) {
        private var index = 0
        private fun spaces() { while (index < source.length && source[index].isWhitespace()) index++ }
        fun parse(): Double { val value = expression(); spaces(); require(index == source.length); return value }
        private fun expression(): Double { var v = term(); while (true) { spaces(); if (index >= source.length) return v; when(source[index]) { '+' -> { index++; v += term() }; '-' -> { index++; v -= term() }; else -> return v } } }
        private fun term(): Double { var v = factor(); while (true) { spaces(); if (index >= source.length) return v; when(source[index]) { '*' -> { index++; v *= factor() }; '/' -> { index++; val d=factor(); require(d != 0.0); v /= d }; else -> return v } } }
        private fun factor(): Double { spaces(); if(index < source.length && (source[index]=='+' || source[index]=='-')) { val sign=source[index++]; val v=factor(); return if(sign=='-') -v else v }; if(index < source.length && source[index]=='(') { index++; val v=expression(); spaces(); require(index < source.length && source[index]==')'); index++; return v }; val start=index; while(index < source.length && (source[index].isDigit() || source[index]=='.')) index++; require(index>start); return source.substring(start,index).toDouble() }
    }
    val cleaned = raw.replace("×", "*").replace("÷", "/").replace("−", "-").replace("%", "/100")
    val value = Parser(cleaned).parse()
    if (!value.isFinite()) "Error" else String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
} catch (_: Exception) { "Check expression" }


@Composable private fun CalendarTool(prefs:android.content.SharedPreferences) {
    var month by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }; var day by remember { mutableStateOf(LocalDate.now()) }
    var eventText by remember { mutableStateOf("") }; var events by remember { mutableStateOf(prefs.getString("calendar_events","")!!.split("\n").filter{it.isNotBlank()}) }
    ToolContent {
        ToolHeading("Your calendar","A lightweight local calendar for dates and personal plans.")
        Row(verticalAlignment=Alignment.CenterVertically){IconButton(onClick={month=month.minusMonths(1)}){Icon(Icons.Outlined.ChevronLeft,null)};Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),Modifier.weight(1f),color=Ink,fontWeight=FontWeight.Bold,fontSize=17.sp);IconButton(onClick={month=month.plusMonths(1)}){Icon(Icons.Outlined.ChevronRight,null)}}
        val first=month.dayOfWeek.value%7; val count=month.lengthOfMonth()
        for(week in 0..5){Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){for(col in 0..6){val n=week*7+col-first+1;if(n in 1..count){val date=month.withDayOfMonth(n);Surface(Modifier.weight(1f).height(43.dp).clickable{day=date},shape=RoundedCornerShape(11.dp),color=if(day==date)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant){Box(contentAlignment=Alignment.Center){Text("$n",color=if(day==date)Color.White else Ink,fontWeight=if(date==LocalDate.now())FontWeight.Black else FontWeight.Medium)}}}else Spacer(Modifier.weight(1f).height(43.dp))}}}
        Text(day.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
        OutlinedTextField(eventText,{eventText=it},Modifier.fillMaxWidth(),label={Text("Add an event for this date")},singleLine=true)
        Button(onClick={if(eventText.isNotBlank()){events=events+"${day}|$eventText";prefs.edit().putString("calendar_events",events.joinToString("\n")).apply();eventText=""}},enabled=eventText.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Save event")}
        events.filter{it.startsWith("$day|")}.forEach{Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(13.dp),color=MaterialTheme.colorScheme.surfaceVariant){Text(it.substringAfter('|'),Modifier.padding(13.dp),color=Ink,fontSize=12.sp)}}
        Text("UPCOMING EVENTS",color=MaterialTheme.colorScheme.primary,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp)
        val upcoming=events.filter{runCatching{LocalDate.parse(it.substringBefore('|'))}.getOrNull()?.let{d->!d.isBefore(LocalDate.now())}==true}.sortedBy{it.substringBefore('|')}
        if(upcoming.isEmpty())Text("No upcoming events saved yet.",color=MutedInk,fontSize=10.sp)
        upcoming.forEach{entry->val date=LocalDate.parse(entry.substringBefore('|'));Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Surface(shape=RoundedCornerShape(10.dp),color=MaterialTheme.colorScheme.primary.copy(alpha=.10f)){Text(date.format(DateTimeFormatter.ofPattern("d MMM")),Modifier.padding(horizontal=10.dp,vertical=7.dp),color=MaterialTheme.colorScheme.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)};Text(entry.substringAfter('|'),Modifier.padding(start=10.dp),color=Ink,fontSize=11.sp)}}
        Text("Events are stored on this device. They are not synced to an external calendar.",color=MutedInk,fontSize=9.sp)
    }
}

@Composable private fun WorldClockTool() {
    val zones=listOf("Africa/Lagos" to "Lagos","Europe/London" to "London","America/New_York" to "New York","America/Los_Angeles" to "Los Angeles","Asia/Tokyo" to "Tokyo","Asia/Dubai" to "Dubai","Australia/Sydney" to "Sydney")
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit){while(true){delay(1000);tick=System.currentTimeMillis()}}
    ToolContent { ToolHeading("World clock","Local time in places around the world."); zones.forEach{(zone,name)->val time=java.time.Instant.ofEpochMilli(tick).atZone(ZoneId.of(zone));Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(17.dp),color=MaterialTheme.colorScheme.surface,border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text(name,color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold);Text(zone.replace('_',' '),color=MutedInk,fontSize=9.sp)};Text(time.format(DateTimeFormatter.ofPattern("HH:mm:ss")),color=MaterialTheme.colorScheme.primary,fontSize=19.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);Text(time.format(DateTimeFormatter.ofPattern("EEE, d MMM")),Modifier.padding(start=8.dp),color=MutedInk,fontSize=9.sp)}}} }
}

private data class PersonalNote(val id: String, val title: String, val body: String, val updatedAt: Long)

@Composable private fun NotesTool(prefs: android.content.SharedPreferences) {
    val context = LocalContext.current
    val aiStore = remember(context) { AircobPersonalisationStore(context) }
    val scope = rememberCoroutineScope()
    val endpoint = remember(context) { aiStore.loadAiEndpoint() }
    fun loadNotes(): List<PersonalNote> = runCatching {
        val raw = prefs.getString("notes_v2", null)
        if (raw != null) {
            val array = org.json.JSONArray(raw)
            (0 until array.length()).map { i ->
                val item = array.getJSONObject(i)
                PersonalNote(item.optString("id"), item.optString("title"), item.optString("body"), item.optLong("updatedAt"))
            }
        } else {
            val oldTitle = prefs.getString("note_title", "").orEmpty()
            val oldBody = prefs.getString("note_body", "").orEmpty()
            if (oldTitle.isNotBlank() || oldBody.isNotBlank()) listOf(PersonalNote("legacy-note", oldTitle, oldBody, System.currentTimeMillis())) else emptyList()
        }
    }.getOrDefault(emptyList())
    fun persistNotes(items: List<PersonalNote>) {
        val array = org.json.JSONArray()
        items.forEach { note ->
            array.put(org.json.JSONObject().put("id", note.id).put("title", note.title)
                .put("body", note.body).put("updatedAt", note.updatedAt))
        }
        prefs.edit().putString("notes_v2", array.toString()).apply()
    }
    var notes by remember { mutableStateOf(loadNotes()) }
    var search by remember { mutableStateOf("") }
    var editorOpen by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var assistant by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf("") }
    fun openEditor(note: PersonalNote? = null) {
        editingId = note?.id
        title = note?.title.orEmpty()
        body = note?.body.orEmpty()
        assistant = ""
        aiError = ""
        editorOpen = true
    }
    fun saveCurrentNote() {
        if (title.isBlank() && body.isBlank()) return
        val id = editingId ?: java.util.UUID.randomUUID().toString()
        val updated = PersonalNote(id, title.trim().ifBlank { "Untitled note" }, body, System.currentTimeMillis())
        notes = (listOf(updated) + notes.filterNot { it.id == id }).sortedByDescending { it.updatedAt }
        persistNotes(notes)
        // Keep the previous single-note keys populated for older Home previews and app versions.
        prefs.edit().putString("note_title", updated.title).putString("note_body", updated.body).apply()
        editorOpen = false
    }
    ToolContent {
        ToolHeading("Your notepad", "A private notebook for ideas, plans and quick thoughts. Notes save on this device.")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("${notes.size} ${if (notes.size == 1) "note" else "notes"}", color = MutedInk, fontSize = 10.sp, modifier = Modifier.weight(1f))
            Button(onClick = { openEditor() }) { Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(5.dp)); Text("New note") }
        }
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, null) }, label = { Text("Search your notes") })
        val filtered = notes.filter { search.isBlank() || it.title.contains(search, true) || it.body.contains(search, true) }
        if (filtered.isEmpty()) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.MenuBook, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                    Text(if (search.isBlank()) "Your notebook starts here" else "No matching notes", color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(if (search.isBlank()) "Capture an idea before it disappears." else "Try another word or phrase.", color = MutedInk, fontSize = 10.sp)
                }
            }
        }
        filtered.forEach { note ->
            Surface(Modifier.fillMaxWidth().clickable { openEditor(note) }, shape = RoundedCornerShape(17.dp),
                color = MaterialTheme.colorScheme.surface, border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(Modifier.size(38.dp), shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .10f)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Outlined.EditNote, null, tint = MaterialTheme.colorScheme.primary) }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(note.title.ifBlank { "Untitled note" }, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(note.body.ifBlank { "No writing yet" }, color = MutedInk, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(runCatching { java.time.Instant.ofEpochMilli(note.updatedAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("d MMM · h:mm a")) }.getOrDefault("Saved"), color = MaterialTheme.colorScheme.primary, fontSize = 8.sp)
                    }
                    IconButton(onClick = { notes = notes.filterNot { it.id == note.id }; persistNotes(notes); prefs.edit().putString("note_title", notes.firstOrNull()?.title.orEmpty()).putString("note_body", notes.firstOrNull()?.body.orEmpty()).apply() }) {
                        Icon(Icons.Outlined.DeleteOutline, "Delete note", tint = MutedInk)
                    }
                }
            }
        }
        if (editorOpen) {
            Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (editingId == null) "New note" else "Edit note", Modifier.weight(1f), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                        TextButton(onClick = { editorOpen = false }) { Text("Close") }
                    }
                    OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Note title") }, singleLine = true)
                    OutlinedTextField(body, { body = it }, Modifier.fillMaxWidth().heightIn(min = 190.dp), label = { Text("Start writing...") }, minLines = 7)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { assistant = body.trim().split(Regex("(?<=[.!?])\\s+")).take(2).joinToString(" ") }, enabled = body.isNotBlank()) { Text("Quick summary", fontSize = 9.sp) }
                        OutlinedButton(onClick = { assistant = body.lines().filter { it.isNotBlank() }.joinToString("\n") { "☐ ${it.trim().removePrefix("-").trim()}" } }, enabled = body.isNotBlank()) { Text("Make checklist", fontSize = 9.sp) }
                    }
                    Button(onClick = {
                        aiBusy = true; aiError = ""; assistant = ""
                        scope.launch {
                            val prompt = "Help me improve this note. First identify its purpose, then provide a clear, useful rewrite and practical next steps. Title: $title\n\nNote: $body"
                            val response = runCatching { AircobAiGateway.ask(endpoint, prompt, "The user is using Aircob's personal notepad. Treat the note as user-provided private content and do not invent missing facts.") }
                            assistant = response.getOrElse { aiError = it.message ?: "AI request failed."; "" }
                            aiBusy = false
                        }
                    }, enabled = endpoint.isNotBlank() && body.isNotBlank() && !aiBusy, modifier = Modifier.fillMaxWidth()) {
                        Text(if (aiBusy) "Aircob is working…" else "Ask connected AI to improve this note")
                    }
                    if (endpoint.isBlank()) Text("AI STATUS · NOT CONNECTED. Configure a private HTTPS endpoint in Settings → AI Connection.", color = MutedInk, fontSize = 9.sp)
                    if (aiError.isNotBlank()) Text(aiError, color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                    if (assistant.isNotBlank()) Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                        Text(assistant, Modifier.padding(13.dp), color = Ink, fontSize = 11.sp, lineHeight = 17.sp)
                    }
                    Button(onClick = { saveCurrentNote() }, enabled = title.isNotBlank() || body.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Save note") }
                }
            }
        }
        Text("Your notes remain on this device unless you explicitly send note content to a connected AI service.", color = MutedInk, fontSize = 9.sp, lineHeight = 13.sp)
    }
}

@Composable private fun FocusTool() {
    var minutes by remember { mutableIntStateOf(25) }; var seconds by remember { mutableIntStateOf(0) }; var running by remember { mutableStateOf(false) }; var completed by remember { mutableIntStateOf(0) }
    LaunchedEffect(running){while(running){delay(1000);if(seconds==0){if(minutes==0){running=false;completed++}else{minutes--;seconds=59}}else seconds--}}
    ToolContent {
        ToolHeading("Focus, gently","A simple focus timer. Choose a session and protect your attention.")
        Surface(Modifier.fillMaxWidth().padding(vertical=12.dp),shape=RoundedCornerShape(30.dp),color=MaterialTheme.colorScheme.surfaceVariant){Column(Modifier.fillMaxWidth().padding(28.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(13.dp)){Text("${minutes.toString().padStart(2,'0')}:${seconds.toString().padStart(2,'0')}",color=Ink,fontSize=53.sp,fontWeight=FontWeight.ExtraBold,fontFamily=AircobFonts.manrope);Text(if(running)"YOU'RE IN A FOCUS SESSION" else "READY WHEN YOU ARE",color=MutedInk,fontSize=9.sp,letterSpacing=1.sp,fontWeight=FontWeight.Bold);Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){listOf(15,25,45,60).forEach{m->FilterChip(selected=minutes==m&&seconds==0&&!running,onClick={minutes=m;seconds=0},label={Text("${m}m")},enabled=!running)}};Button(onClick={if(minutes==0&&seconds==0){minutes=25};running=!running},modifier=Modifier.fillMaxWidth()){Text(if(running)"Pause" else "Start focus")};TextButton(onClick={running=false;minutes=25;seconds=0}){Text("Reset session")}}}
        Text("Completed sessions: $completed",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
    }
}

@Composable private fun CurrencyTool() {
    var amount by remember { mutableStateOf("1") }; var base by remember { mutableStateOf("USD") }; var target by remember { mutableStateOf("NGN") }; var result by remember { mutableStateOf("") }; var loading by remember { mutableStateOf(false) }; var error by remember { mutableStateOf("") }; val scope= rememberCoroutineScope()
    ToolContent {
        ToolHeading("Currency converter","Fetches indicative exchange rates from the free ExchangeRate-API open endpoint. Rates can differ from bank or cash rates.")
        OutlinedTextField(amount,{amount=it},Modifier.fillMaxWidth(),label={Text("Amount")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),singleLine=true)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(base,{base=it.uppercase().take(3)},Modifier.weight(1f),label={Text("From (ISO code)")},singleLine=true);OutlinedTextField(target,{target=it.uppercase().take(3)},Modifier.weight(1f),label={Text("To (ISO code)")},singleLine=true)}
        Button(onClick={scope.launch{loading=true;error="";result="";try{val value=amount.toDouble();val rate=withContext(Dispatchers.IO){val c=(URL("https://open.er-api.com/v6/latest/${base.uppercase()}").openConnection() as HttpURLConnection).apply{connectTimeout=10000;readTimeout=12000};try{JSONObject(c.inputStream.bufferedReader().use{it.readText()}).getJSONObject("rates").getDouble(target.uppercase())}finally{c.disconnect()}};result="${"%.2f".format(value*rate)} ${target.uppercase()}  ·  1 ${base.uppercase()} = ${"%.4f".format(rate)} ${target.uppercase()}"}catch(e:Exception){error="Could not get this rate. Check the currency codes and internet connection."};loading=false}},modifier=Modifier.fillMaxWidth(),enabled=!loading){if(loading)CircularProgressIndicator(Modifier.size(18.dp),strokeWidth=2.dp)else Text("Convert currency")}
        if(result.isNotBlank())Text(result,color=MaterialTheme.colorScheme.primary,fontSize=18.sp,fontWeight=FontWeight.Bold);if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,fontSize=11.sp)
    }
}

@Composable private fun TranslationTool() {
    var input by remember { mutableStateOf("") }; var source by remember { mutableStateOf("en") }; var target by remember { mutableStateOf("fr") }; var output by remember { mutableStateOf("") }; var loading by remember { mutableStateOf(false) }; var error by remember { mutableStateOf("") }; val scope= rememberCoroutineScope()
    ToolContent {
        ToolHeading("Translate a phrase","Uses the MyMemory public translation endpoint. Avoid sending confidential text.")
        OutlinedTextField(input,{input=it},Modifier.fillMaxWidth().heightIn(min=130.dp),label={Text("Text to translate")},minLines=4)
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(source,{source=it.lowercase().take(5)},Modifier.weight(1f),label={Text("From · e.g. en")},singleLine=true);OutlinedTextField(target,{target=it.lowercase().take(5)},Modifier.weight(1f),label={Text("To · e.g. yo")},singleLine=true)}
        Button(onClick={scope.launch{loading=true;error="";output="";try{output=withContext(Dispatchers.IO){val q=URLEncoder.encode(input,"UTF-8");val pair=URLEncoder.encode("$source|$target","UTF-8");val c=(URL("https://api.mymemory.translated.net/get?q=$q&langpair=$pair").openConnection() as HttpURLConnection).apply{connectTimeout=10000;readTimeout=12000};try{JSONObject(c.inputStream.bufferedReader().use{it.readText()}).getJSONObject("responseData").getString("translatedText")}finally{c.disconnect()}}}catch(e:Exception){error="Translation is unavailable right now. Please try again."};loading=false}},enabled=input.isNotBlank()&&!loading,modifier=Modifier.fillMaxWidth()){Text(if(loading)"Translating…" else "Translate")}
        if(output.isNotBlank())Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(17.dp),color=MaterialTheme.colorScheme.surfaceVariant){Text(output,Modifier.padding(15.dp),color=Ink,fontSize=14.sp,lineHeight=21.sp)};if(error.isNotBlank())Text(error,color=MaterialTheme.colorScheme.error,fontSize=11.sp)
    }
}

private data class Riddle(val question: String, val answer: String, val hint: String, val explanation: String)
private val riddles = listOf(
    Riddle("I have keys but no locks, space but no room. You can enter, but you cannot go outside. What am I?", "keyboard", "You use it to type.", "A keyboard has keys, a space bar and an Enter key."),
    Riddle("The more you take, the more you leave behind. What are they?", "footsteps", "Think about walking.", "Every step you take can leave a footprint behind."),
    Riddle("What has a face and two hands but no arms or legs?", "clock", "It helps you tell the time.", "A clock has a face and two hands that show the time."),
    Riddle("What gets wetter the more it dries?", "towel", "You use it after a bath.", "A towel absorbs water while drying something else."),
    Riddle("I speak without a mouth and hear without ears. What am I?", "echo", "You hear it bounce back.", "An echo repeats a sound without having a voice of its own.")
)

@Composable private fun BrainTool() {
    var index by rememberSaveable { mutableIntStateOf((LocalDate.now().dayOfYear - 1) % riddles.size) }
    var guess by rememberSaveable { mutableStateOf("") }
    var hintVisible by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    var correct by remember { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    val riddle = riddles[index]
    ToolContent {
        ToolHeading("Brain teasers", "Take a moment, think it through and reveal the explanation when you're ready.")
        Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(Modifier.padding(21.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("DAILY THINKING BREAK", color = MaterialTheme.colorScheme.primary, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                        Text("RIDDLE ${(index + 1).toString().padStart(2, '0')} / ${riddles.size}", color = MutedInk, fontSize = 9.sp)
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = .10f)) {
                        Text("$score solved", Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = MaterialTheme.colorScheme.primary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(riddle.question, color = Ink, fontSize = 19.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                OutlinedTextField(guess, { guess = it; checked = false }, Modifier.fillMaxWidth(),
                    label = { Text("Your answer") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = {
                        val normalized = guess.lowercase().filter { it.isLetterOrDigit() }
                        correct = normalized == riddle.answer.filter { it.isLetterOrDigit() }
                        checked = true
                        revealed = false
                        if (correct) score++
                    }, enabled = guess.isNotBlank() && !checked, modifier = Modifier.weight(1f)) { Text("Check answer") }
                    OutlinedButton(onClick = { hintVisible = !hintVisible }) { Text(if (hintVisible) "Hide hint" else "Hint") }
                }
                if (hintVisible) Text("HINT · ${riddle.hint}", color = MutedInk, fontSize = 10.sp)
                if (checked) {
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = if (correct) Color(0xFFDBF2E5) else MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (revealed) "Here is the answer" else if (correct) "That's right!" else "Not quite — keep learning.", color = if (correct && !revealed) Color(0xFF176B45) else Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Answer: ${riddle.answer.replaceFirstChar { it.uppercase() }}", color = Ink, fontSize = 11.sp)
                            Text(riddle.explanation, color = MutedInk, fontSize = 10.sp, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { hintVisible = true; checked = true; revealed = true; correct = false; guess = riddle.answer }, modifier = Modifier.weight(1f)) { Text("Reveal answer") }
            Button(onClick = { index = (index + 1) % riddles.size; guess = ""; hintVisible = false; checked = false; revealed = false; correct = false }, modifier = Modifier.weight(1f)) { Text("Next riddle  →") }
        }
        Text("Your score counts correct answers in this session. No account or external service is involved.", color = MutedInk, fontSize = 9.sp)
    }
}

@Composable private fun ChallengeTool(prefs:android.content.SharedPreferences) {
    val today=LocalDate.now().toString();var done by remember { mutableStateOf(prefs.getString("challenge_done","")==today) };val challenges=listOf("Take a 10-minute walk without checking your phone.","Write down three things you want to finish today.","Learn one new word in another language.","Tidy one small space around you.","Spend 15 minutes learning something useful.","Send someone a thoughtful message.","Take five slow breaths and reset your focus.")
    val challenge=challenges[(LocalDate.now().dayOfYear-1)%challenges.size]
    ToolContent { ToolHeading("One good thing today","A small daily challenge. A fresh prompt every calendar day.");Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(26.dp),color=MaterialTheme.colorScheme.surfaceVariant){Column(Modifier.padding(23.dp),verticalArrangement=Arrangement.spacedBy(15.dp)){Text("TODAY'S CHALLENGE",color=MaterialTheme.colorScheme.primary,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.2.sp);Text(challenge,color=Ink,fontSize=21.sp,lineHeight=29.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);Text(if(done)"You showed up today. Nice work." else "No streak pressure. Just one small win.",color=MutedInk,fontSize=11.sp);Button(onClick={done=!done;prefs.edit().putString("challenge_done",if(done)today else "").apply()},modifier=Modifier.fillMaxWidth()){Text(if(done)"Completed ✓" else "Mark challenge complete")}}}}
}

@Composable private fun RemindersTool(prefs:android.content.SharedPreferences) {
    var text by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var reminders by remember { mutableStateOf(prefs.getString("reminders","")!!.split("\n").filter{it.isNotBlank()}) }
    var dateError by remember { mutableStateOf(false) }
    ToolContent {
        ToolHeading("Things to remember","Create a dated personal reminder list. These reminders stay inside Aircob and do not trigger Android notifications.")
        OutlinedTextField(text,{text=it},Modifier.fillMaxWidth(),label={Text("What should you remember?")},singleLine=true)
        OutlinedTextField(dueDate,{dueDate=it;dateError=false},Modifier.fillMaxWidth(),label={Text("Due date · YYYY-MM-DD")},singleLine=true,isError=dateError)
        Button(onClick={val valid=runCatching{LocalDate.parse(dueDate)}.getOrNull();if(text.isNotBlank()&&valid!=null){reminders=reminders+"$valid|${text.trim()}";prefs.edit().putString("reminders",reminders.joinToString("\n")).apply();text=""}else dateError=true},enabled=text.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("Add reminder")}
        if(dateError)Text("Enter a valid date in YYYY-MM-DD format.",color=MaterialTheme.colorScheme.error,fontSize=10.sp)
        val sorted=reminders.sortedBy{item->runCatching{LocalDate.parse(item.substringBefore('|'))}.getOrNull()?:LocalDate.MAX}
        if(sorted.isEmpty())Text("Nothing here yet. Add a reminder above.",color=MutedInk,fontSize=11.sp)
        sorted.forEach{item->val date=item.substringBefore('|').takeIf{it.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))};val label=date?.let{runCatching{LocalDate.parse(it).format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))}.getOrNull()}?:"No date";val reminderText=if(date!=null)item.substringAfter('|')else item
            Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),color=MaterialTheme.colorScheme.surface){Row(Modifier.padding(12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Outlined.NotificationsNone,null,tint=MaterialTheme.colorScheme.primary);Column(Modifier.weight(1f).padding(horizontal=9.dp)){Text(reminderText,color=Ink,fontSize=12.sp);Text(label,color=MutedInk,fontSize=9.sp)};IconButton(onClick={reminders=reminders.filterNot{it==item};prefs.edit().putString("reminders",reminders.joinToString("\n")).apply()}){Icon(Icons.Outlined.Close,"Delete",tint=MutedInk)}}}
        }
    }
}

private data class PaintStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
    val tool: String = "Pen",
    val layer: Int = 0,
    val text: String = ""
)

@Composable private fun PaintingStudio(onBack: () -> Unit) {
    val context = LocalContext.current
    val paintPrefs = remember(context) { context.getSharedPreferences("aircob_paint_studio", Context.MODE_PRIVATE) }
    val backgroundFile = remember(context) { java.io.File(context.filesDir, "paint_studio_background.png") }

    fun loadPaintStrokes(): List<PaintStroke> = runCatching {
        val array = org.json.JSONArray(paintPrefs.getString("strokes", "[]"))
        (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            val pts = obj.getJSONArray("points")
            PaintStroke(
                (0 until pts.length()).map { j -> val point = pts.getJSONObject(j); Offset(point.getDouble("x").toFloat(), point.getDouble("y").toFloat()) },
                Color(obj.getInt("color")), obj.getDouble("width").toFloat(), obj.optString("tool", "Pen"), obj.optInt("layer", 0), obj.optString("text", "")
            )
        }
    }.getOrDefault(emptyList())

    fun savePaintStrokes(items: List<PaintStroke>) {
        val array = org.json.JSONArray()
        items.forEach { stroke ->
            val obj = org.json.JSONObject().put("color", stroke.color.toArgb()).put("width", stroke.width)
                .put("tool", stroke.tool).put("layer", stroke.layer).put("text", stroke.text)
            val points = org.json.JSONArray()
            stroke.points.forEach { point -> points.put(org.json.JSONObject().put("x", point.x).put("y", point.y)) }
            obj.put("points", points); array.put(obj)
        }
        paintPrefs.edit().putString("strokes", array.toString()).apply()
    }

    var strokes by remember { mutableStateOf(loadPaintStrokes()) }
    var redoStrokes by remember { mutableStateOf(emptyList<PaintStroke>()) }
    var current by remember { mutableStateOf<PaintStroke?>(null) }
    var selectedColor by remember { mutableStateOf(Color(0xFF263C55)) }
    var brushSize by remember { mutableFloatStateOf(5f) }
    var selectedTool by rememberSaveable { mutableStateOf("Pen") }
    var selectedLayer by rememberSaveable { mutableIntStateOf(0) }
    var layerCount by rememberSaveable { mutableIntStateOf((loadPaintStrokes().maxOfOrNull { it.layer } ?: 0) + 1) }
    var canvasFormat by rememberSaveable { mutableStateOf("Square") }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var importedBitmap by remember { mutableStateOf(if (backgroundFile.exists()) BitmapFactory.decodeFile(backgroundFile.absolutePath) else null) }
    var textDraft by remember { mutableStateOf("") }
    var textPosition by remember { mutableStateOf(Offset.Zero) }
    var showTextDialog by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }
    var customRed by remember { mutableFloatStateOf(selectedColor.red) }
    var customGreen by remember { mutableFloatStateOf(selectedColor.green) }
    var customBlue by remember { mutableFloatStateOf(selectedColor.blue) }
    var exportMessage by remember { mutableStateOf("") }

    val palette = listOf(Color(0xFF263C55), Color(0xFFE16F58), Color(0xFF2E9D75), Color(0xFFE2B84B), Color(0xFF8C70B5), Color(0xFF242424), Color(0xFFEF9BB4), Color.White)
    val tools = listOf("Pencil", "Pen", "Marker", "Eraser", "Line", "Rectangle", "Circle", "Text")
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Unsupported image" }
            var sample = 1
            while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
            val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                ?: error("Image could not be decoded")
            backgroundFile.outputStream().use { output ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) error("Image could not be saved")
            }
            importedBitmap = bitmap
            exportMessage = "Reference image added to your canvas."
        }.onFailure { exportMessage = "That image couldn't be opened: ${it.message ?: "unsupported image"}" }
    }

    fun undo() {
        if (strokes.isNotEmpty()) { redoStrokes = redoStrokes + strokes.last(); strokes = strokes.dropLast(1); savePaintStrokes(strokes) }
    }
    fun redo() {
        if (redoStrokes.isNotEmpty()) { strokes = strokes + redoStrokes.last(); redoStrokes = redoStrokes.dropLast(1); savePaintStrokes(strokes) }
    }
    fun exportArtwork() {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) { exportMessage = "Canvas is not ready yet."; return }
        var bitmap: Bitmap? = null
        var insertedUri: Uri? = null
        runCatching {
            val outWidth = 1080
            val outHeight = (outWidth.toFloat() * canvasSize.height / canvasSize.width).toInt().coerceAtLeast(1)
            bitmap = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
            val native = android.graphics.Canvas(bitmap!!)
            native.drawColor(android.graphics.Color.WHITE)
            importedBitmap?.let { native.drawBitmap(it, null, Rect(0, 0, outWidth, outHeight), android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG)) }
            native.save()
            native.scale(outWidth.toFloat() / canvasSize.width, outHeight.toFloat() / canvasSize.height)
            (strokes + listOfNotNull(current)).forEach { stroke ->
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = stroke.color.toArgb(); style = android.graphics.Paint.Style.STROKE
                    strokeCap = android.graphics.Paint.Cap.ROUND; strokeJoin = android.graphics.Paint.Join.ROUND
                    strokeWidth = stroke.width; alpha = if (stroke.tool == "Marker") 115 else 255
                }
                val points = stroke.points
                if (stroke.tool == "Text") {
                    paint.style = android.graphics.Paint.Style.FILL; paint.textSize = 24f
                    paint.typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
                    points.firstOrNull()?.let { native.drawText(stroke.text, it.x, it.y, paint) }
                } else if (points.isNotEmpty()) {
                    val first = points.first(); val last = points.last()
                    when (stroke.tool) {
                        "Line" -> native.drawLine(first.x, first.y, last.x, last.y, paint)
                        "Rectangle" -> native.drawRect(minOf(first.x, last.x), minOf(first.y, last.y), maxOf(first.x, last.x), maxOf(first.y, last.y), paint)
                        "Circle" -> native.drawCircle((first.x + last.x) / 2f, (first.y + last.y) / 2f,
                            kotlin.math.sqrt((last.x - first.x) * (last.x - first.x) + (last.y - first.y) * (last.y - first.y)) / 2f, paint)
                        else -> {
                            if (points.size == 1) native.drawCircle(first.x, first.y, stroke.width / 2f, paint)
                            else { val path = android.graphics.Path().apply { moveTo(first.x, first.y); points.drop(1).forEach { lineTo(it.x, it.y) } }; native.drawPath(path, paint) }
                        }
                    }
                }
            }
            native.restore()
            val fileName = "Aircob-Art-${System.currentTimeMillis()}.png"
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Aircob")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                insertedUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Gallery could not create the image")
                context.contentResolver.openOutputStream(insertedUri!!)?.use { output ->
                    if (!bitmap!!.compress(Bitmap.CompressFormat.PNG, 100, output)) error("Image export failed")
                } ?: error("Gallery output stream is unavailable")
                val published = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
                context.contentResolver.update(insertedUri!!, published, null, null)
                exportMessage = "Artwork exported to Pictures/Aircob."
            } else {
                val folder = java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), "Aircob")
                if (!folder.exists() && !folder.mkdirs()) error("Aircob could not create its picture folder")
                val file = java.io.File(folder, fileName)
                java.io.FileOutputStream(file).use { output ->
                    if (!bitmap!!.compress(Bitmap.CompressFormat.PNG, 100, output)) error("Image export failed")
                }
                exportMessage = "Artwork saved in Aircob's app Pictures folder."
            }
        }.onFailure {
            insertedUri?.let { runCatching { context.contentResolver.delete(it, null, null) } }
            exportMessage = "Export failed: ${it.message ?: "please try again"}"
        }
        bitmap?.recycle()
    }

    val canvasHeight = when (canvasFormat) { "Landscape" -> 230.dp; "Portrait" -> 390.dp; else -> 310.dp }
    Column(Modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = Ink) }
            Column(Modifier.weight(1f)) {
                Text("Paint Studio", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = AircobFonts.manrope)
                Text("A little creative space, with room to experiment.", color = MutedInk, fontSize = 9.sp)
            }
            IconButton(onClick = ::undo, enabled = strokes.isNotEmpty()) { Icon(Icons.Outlined.Undo, "Undo", tint = Ink) }
            IconButton(onClick = ::redo, enabled = redoStrokes.isNotEmpty()) { Icon(Icons.Outlined.Redo, "Redo", tint = Ink) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            OutlinedButton(onClick = { importLauncher.launch("image/*") }, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.Image, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text("Import", fontSize = 10.sp) }
            OutlinedButton(onClick = { strokes = emptyList(); redoStrokes = emptyList(); current = null; importedBitmap = null; runCatching { backgroundFile.delete() }; savePaintStrokes(strokes) }, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.DeleteOutline, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text("Clear", fontSize = 10.sp) }
            Button(onClick = ::exportArtwork, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.FileDownload, null, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(4.dp)); Text("Export", fontSize = 10.sp) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("CANVAS", color = MutedInk, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.weight(1f))
            listOf("Square", "Landscape", "Portrait").forEach { format ->
                FilterChip(selected = canvasFormat == format, onClick = { canvasFormat = format }, label = { Text(format, fontSize = 8.sp) })
            }
        }
        Surface(Modifier.fillMaxWidth().height(canvasHeight), shape = RoundedCornerShape(20.dp), color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
            Box(Modifier.fillMaxSize().onSizeChanged { canvasSize = it }) {
                importedBitmap?.let { image -> Image(image.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds) }
                Canvas(Modifier.fillMaxSize()
                    .pointerInput(selectedTool, selectedColor, brushSize, selectedLayer) {
                        if (selectedTool != "Text") detectDragGestures(
                            onDragStart = { point ->
                                val color = if (selectedTool == "Eraser") Color.White else selectedColor
                                val width = when (selectedTool) { "Pencil" -> brushSize * .55f; "Marker" -> brushSize * 2.4f; else -> brushSize }
                                current = PaintStroke(listOf(point), color, width, selectedTool, selectedLayer)
                            },
                            onDrag = { change, _ -> change.consume(); current = current?.copy(points = current!!.points + change.position) },
                            onDragEnd = { current?.let { strokes = strokes + it; savePaintStrokes(strokes); redoStrokes = emptyList() }; current = null },
                            onDragCancel = { current = null }
                        )
                    }
                    .pointerInput(selectedTool) {
                        if (selectedTool == "Text") detectTapGestures { point -> textPosition = point; textDraft = ""; showTextDialog = true }
                    }
                ) {
                    (strokes.filter { it.layer < layerCount } + listOfNotNull(current)).forEach { stroke ->
                        val points = stroke.points
                        if (points.isEmpty()) return@forEach
                        val drawColor = stroke.color.copy(alpha = if (stroke.tool == "Marker") .42f else 1f)
                        val style = Stroke(width = stroke.width, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
                        val first = points.first(); val last = points.last()
                        when (stroke.tool) {
                            "Text" -> {
                                val nativePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                    color = stroke.color.toArgb(); textSize = 23f; typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
                                }
                                drawContext.canvas.nativeCanvas.drawText(stroke.text, first.x, first.y, nativePaint)
                            }
                            "Line" -> drawLine(drawColor, first, last, stroke.width, cap = StrokeCap.Round)
                            "Rectangle" -> drawRect(drawColor, topLeft = Offset(minOf(first.x, last.x), minOf(first.y, last.y)),
                                size = androidx.compose.ui.geometry.Size(kotlin.math.abs(last.x - first.x), kotlin.math.abs(last.y - first.y)), style = style)
                            "Circle" -> drawCircle(drawColor, kotlin.math.sqrt((last.x - first.x) * (last.x - first.x) + (last.y - first.y) * (last.y - first.y)) / 2f,
                                center = Offset((first.x + last.x) / 2f, (first.y + last.y) / 2f), style = style)
                            else -> {
                                if (points.size == 1) drawCircle(drawColor, stroke.width / 2f, first)
                                else { val path = Path().apply { moveTo(first.x, first.y); points.drop(1).forEach { lineTo(it.x, it.y) } }; drawPath(path, drawColor, style = style) }
                            }
                        }
                    }
                }
                if (strokes.isEmpty() && current == null && importedBitmap == null) {
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Brush, null, tint = Color(0xFFB9C0C8), modifier = Modifier.size(29.dp))
                        Text("Your canvas is ready", color = Color(0xFF9AA3AC), fontSize = 10.sp)
                        Text("Choose a tool below and start creating", color = Color(0xFFB0B7BE), fontSize = 8.sp)
                    }
                }
            }
        }
        if (exportMessage.isNotBlank()) Text(exportMessage, color = MaterialTheme.colorScheme.primary, fontSize = 9.sp)
        Text("TOOLS", color = MutedInk, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tools.forEach { tool -> FilterChip(selected = selectedTool == tool, onClick = { selectedTool = tool }, label = { Text(tool, fontSize = 9.sp) }) }
        }
        if (selectedTool == "Text") Text("Tap anywhere on the canvas to place a text label.", color = MutedInk, fontSize = 9.sp)
        Text("LAYERS", color = MutedInk, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            (0 until layerCount).forEach { layer ->
                FilterChip(selected = selectedLayer == layer, onClick = { selectedLayer = layer }, label = { Text("Layer ${layer + 1}", fontSize = 9.sp) })
            }
            if (layerCount < 4) OutlinedButton(onClick = { layerCount++; selectedLayer = layerCount - 1 }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("+ Layer", fontSize = 9.sp) }
        }
        Text("COLOUR", color = MutedInk, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            palette.forEach { color ->
                Surface(Modifier.size(28.dp).clickable { selectedColor = color; if (selectedTool == "Eraser") selectedTool = "Pen" }, shape = CircleShape, color = color,
                    border = androidx.compose.foundation.BorderStroke(if (selectedColor == color) 3.dp else 1.dp, if (selectedColor == color) MaterialTheme.colorScheme.primary else Color.LightGray)) {}
            }
            OutlinedButton(onClick = { customRed = selectedColor.red; customGreen = selectedColor.green; customBlue = selectedColor.blue; showColorDialog = true }, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                Icon(Icons.Outlined.Colorize, null, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(3.dp)); Text("Custom", fontSize = 8.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Size", color = MutedInk, fontSize = 9.sp)
            Slider(value = brushSize, onValueChange = { brushSize = it }, valueRange = 2f..18f, modifier = Modifier.weight(1f))
            Text("${brushSize.toInt()} px", color = Ink, fontSize = 9.sp)
        }
        Text("Your drawing is saved locally as you work. Export saves a PNG to Pictures/Aircob on Android 10+, or Aircob’s app Pictures folder on earlier Android versions.", color = MutedInk, fontSize = 8.sp, lineHeight = 12.sp)
    }

    if (showColorDialog) {
        AlertDialog(
            onDismissRequest = { showColorDialog = false },
            title = { Text("Custom colour") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Surface(Modifier.fillMaxWidth().height(36.dp), shape = RoundedCornerShape(10.dp), color = Color(customRed, customGreen, customBlue)) {}
                    listOf("Red" to customRed, "Green" to customGreen, "Blue" to customBlue).forEach { (label, value) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, Modifier.width(48.dp), color = Ink, fontSize = 10.sp)
                            Slider(value, onValueChange = { changed -> when (label) { "Red" -> customRed = changed; "Green" -> customGreen = changed; else -> customBlue = changed } }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedColor = Color(customRed, customGreen, customBlue); if (selectedTool == "Eraser") selectedTool = "Pen"; showColorDialog = false }) { Text("Use colour") } },
            dismissButton = { TextButton(onClick = { showColorDialog = false }) { Text("Cancel") } }
        )
    }

    if (showTextDialog) {
        AlertDialog(
            onDismissRequest = { showTextDialog = false },
            title = { Text("Add text to canvas") },
            text = { OutlinedTextField(textDraft, { textDraft = it }, label = { Text("Your text") }, singleLine = true) },
            confirmButton = { TextButton(onClick = {
                if (textDraft.isNotBlank()) {
                    strokes = strokes + PaintStroke(listOf(textPosition), selectedColor, 22f, "Text", selectedLayer, textDraft.trim())
                    savePaintStrokes(strokes); redoStrokes = emptyList()
                }
                showTextDialog = false
            }) { Text("Add text") } },
            dismissButton = { TextButton(onClick = { showTextDialog = false }) { Text("Cancel") } }
        )
    }
}


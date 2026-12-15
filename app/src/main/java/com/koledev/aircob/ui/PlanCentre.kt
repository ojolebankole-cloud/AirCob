@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.koledev.aircob.ui

import androidx.compose.foundation.verticalScroll

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.koledev.aircob.data.AircobAiGateway
import com.koledev.aircob.data.AircobPersonalisationStore
import com.koledev.aircob.data.OnboardingProfile
import com.koledev.aircob.ui.theme.AircobFonts
import com.koledev.aircob.ui.theme.Ink
import com.koledev.aircob.ui.theme.MutedInk
import com.koledev.aircob.ui.theme.Paper
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class PlanTask(val id: String, val title: String, val due: String, val priority: String, val done: Boolean, val minutes: Int, val completedAt: String = "")
private data class PlanEvent(val id: String, val title: String, val dateTime: String, val note: String)
private data class PlanGoal(val id: String, val title: String, val target: String, val progress: Int)
private data class PlanHabit(val id: String, val title: String, val doneDates: Set<String>)

private class PlanStore(context: Context) {
    private val prefs = context.getSharedPreferences("aircob_plan_centre_v1", Context.MODE_PRIVATE)
    fun tasks(): List<PlanTask> = readArray("tasks").mapNotNull { o -> runCatching { PlanTask(o.getString("id"),o.getString("title"),o.optString("due"),o.optString("priority","Medium"),o.optBoolean("done"),o.optInt("minutes",30),o.optString("completedAt")) }.getOrNull() }
    fun saveTasks(items: List<PlanTask>) = writeArray("tasks", items.map { JSONObject().put("id",it.id).put("title",it.title).put("due",it.due).put("priority",it.priority).put("done",it.done).put("minutes",it.minutes).put("completedAt",it.completedAt) })
    fun events(): List<PlanEvent> = readArray("events").mapNotNull { o -> runCatching { PlanEvent(o.getString("id"),o.getString("title"),o.getString("dateTime"),o.optString("note")) }.getOrNull() }
    fun saveEvents(items: List<PlanEvent>) = writeArray("events", items.map { JSONObject().put("id",it.id).put("title",it.title).put("dateTime",it.dateTime).put("note",it.note) })
    fun goals(): List<PlanGoal> = readArray("goals").mapNotNull { o -> runCatching { PlanGoal(o.getString("id"),o.getString("title"),o.optString("target"),o.optInt("progress").coerceIn(0,100)) }.getOrNull() }
    fun saveGoals(items: List<PlanGoal>) = writeArray("goals", items.map { JSONObject().put("id",it.id).put("title",it.title).put("target",it.target).put("progress",it.progress) })
    fun habits(): List<PlanHabit> = readArray("habits").mapNotNull { o -> runCatching { val a=o.optJSONArray("done")?:JSONArray(); PlanHabit(o.getString("id"),o.getString("title"),(0 until a.length()).map{a.optString(it)}.toSet()) }.getOrNull() }
    fun saveHabits(items: List<PlanHabit>) = writeArray("habits", items.map { h -> JSONObject().put("id",h.id).put("title",h.title).put("done",JSONArray().apply{h.doneDates.forEach(::put)}) })
    fun pressureEnabled(defaultValue: Boolean = false): Boolean {
        if (!prefs.contains("pressure_enabled")) prefs.edit().putBoolean("pressure_enabled", defaultValue).apply()
        return prefs.getBoolean("pressure_enabled", defaultValue)
    }
    fun setPressureEnabled(v:Boolean) { prefs.edit().putBoolean("pressure_enabled",v).apply() }
    fun pressureTone(): String = prefs.getString("pressure_tone","day_one").orEmpty()
    fun setPressureTone(v:String) { prefs.edit().putString("pressure_tone",v).apply() }
    fun pressureTimes(): List<String> = listOf(prefs.getString("pressure_morning","08:00")!!,prefs.getString("pressure_noon","13:00")!!,prefs.getString("pressure_evening","19:00")!!)
    fun setPressureTime(slot:String,value:String) { prefs.edit().putString("pressure_$slot",value).apply() }
    fun pushIndex(): Int = prefs.getInt("pressure_index",0)
    fun nextPushIndex(): Int = pushIndex().also { prefs.edit().putInt("pressure_index",it+1).apply() }
    private fun readArray(key:String): List<JSONObject> = runCatching { val a=JSONArray(prefs.getString(key,"[]")); (0 until a.length()).mapNotNull{a.optJSONObject(it)} }.getOrDefault(emptyList())
    private fun writeArray(key:String, values:List<JSONObject>) { prefs.edit().putString(key,JSONArray().apply{values.forEach(::put)}.toString()).apply() }
}

private data class PlanAiAction(val title:String,val detail:String,val prompt:String,val icon:androidx.compose.ui.graphics.vector.ImageVector)
private val planAiActions = listOf(
    PlanAiAction("AI Daily Planner","Build a realistic plan for today","Create a realistic daily schedule from the user's tasks, availability and priorities. Show time blocks, breaks and a short rationale.",Icons.Outlined.Today),
    PlanAiAction("AI Weekly Planner","Organise the whole week","Create a balanced seven-day plan using tasks, events, goals and available time. Avoid overloading any day.",Icons.Outlined.DateRange),
    PlanAiAction("Smart Scheduling","Find suitable time slots","Suggest the best available time slots for unscheduled tasks, respecting existing events and focus preferences.",Icons.Outlined.EventAvailable),
    PlanAiAction("Priority Intelligence","Find what matters most","Rank the tasks by impact, urgency, effort and deadline risk. Explain the top three priorities.",Icons.Outlined.PriorityHigh),
    PlanAiAction("Task Breakdown","Turn a big task into steps","Break the selected project or task into clear, actionable subtasks with sensible order and estimated durations.",Icons.Outlined.AccountTree),
    PlanAiAction("Schedule Optimiser","Make the schedule work better","Review the current plan and suggest a more realistic sequence, sensible breaks and fewer context switches.",Icons.Outlined.AutoFixHigh),
    PlanAiAction("Conflict Detection","Spot overlapping commitments","Find time conflicts, impossible travel or preparation gaps, and propose options to resolve them.",Icons.Outlined.EventBusy),
    PlanAiAction("Deadline Intelligence","Catch deadlines before they bite","Identify deadlines at risk, calculate remaining time from the supplied dates and recommend next actions.",Icons.Outlined.Alarm),
    PlanAiAction("Time Estimation","Estimate effort realistically","Estimate task duration using the task description, complexity and constraints. Give a range and assumptions.",Icons.Outlined.HourglassTop),
    PlanAiAction("Smart Rescheduling","Recover unfinished tasks","Suggest new time slots for unfinished tasks without silently changing existing commitments.",Icons.Outlined.Update),
    PlanAiAction("AI Daily Briefing","Know what matters today","Write a concise daily briefing covering priorities, events, deadlines, focus blocks and one encouraging next step.",Icons.Outlined.WbSunny),
    PlanAiAction("AI Weekly Review","Reflect on the week","Review completed and unfinished work, goals and habits. Highlight wins, blockers and three improvements for next week.",Icons.Outlined.Insights),
    PlanAiAction("Goal Coach","Turn ambitions into a plan","Help define a measurable goal, milestones, a realistic deadline and weekly actions. Ask for missing information rather than inventing it.",Icons.Outlined.Flag),
    PlanAiAction("Habit Coach","Build a routine that sticks","Design a small habit plan with cues, minimum viable actions, tracking and a gentle recovery approach after missed days.",Icons.Outlined.Repeat),
    PlanAiAction("Meeting Preparation","Walk in prepared","Create a meeting preparation checklist, agenda, questions and follow-up actions from the meeting details supplied.",Icons.Outlined.Groups),
    PlanAiAction("Natural Language Planning","Turn a brain dump into plans","Extract distinct tasks, events, dates, durations and priorities from the user's text. Flag uncertain dates and ask before assuming.",Icons.Outlined.RecordVoiceOver),
    PlanAiAction("AI Task Assistant","Improve one task","Clarify the task, define its done-state, suggest a next action and identify blockers.",Icons.Outlined.TaskAlt),
    PlanAiAction("Productivity Insights","Understand your work patterns","Analyse the supplied activity data for focus patterns, completion trends and overload signals. Do not infer data that is absent.",Icons.Outlined.QueryStats),
    PlanAiAction("Plan Recovery","Reset when the day slips","Create a calm recovery plan for the remaining day. Preserve essential commitments and move lower-priority work transparently.",Icons.Outlined.RestartAlt),
    PlanAiAction("Personal Recommendations","Choose the next best move","Recommend one useful next action based on tasks, goals, time available and energy level. Explain why.",Icons.Outlined.Lightbulb)
)

@Composable
fun PlanCentre(profile: OnboardingProfile, onBack:()->Unit) {
    val context= LocalContext.current
    val store= remember(context){PlanStore(context)}
    val personalisation= remember(context){AircobPersonalisationStore(context)}
    val scope= rememberCoroutineScope()
    val today= LocalDate.now()
    var selectedDate by remember { mutableStateOf(today) }
    var journalText by remember(selectedDate) { mutableStateOf(context.getSharedPreferences("aircob_plan_centre_v1",Context.MODE_PRIVATE).getString("journal_${selectedDate}","").orEmpty()) }
    var tasks by remember { mutableStateOf(store.tasks()) }
    var events by remember { mutableStateOf(store.events()) }
    var goals by remember { mutableStateOf(store.goals()) }
    var habits by remember { mutableStateOf(store.habits()) }
    var showTaskDialog by remember { mutableStateOf(false) }
    var showEventDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showHabitDialog by remember { mutableStateOf(false) }
    var showAiSheet by remember { mutableStateOf(false) }
    var selectedAi by remember { mutableStateOf<PlanAiAction?>(null) }
    var aiInput by remember { mutableStateOf("") }
    var aiResult by remember { mutableStateOf<String?>(null) }
    var aiBusy by remember { mutableStateOf(false) }
    var pressureSettings by remember { mutableStateOf(false) }
    var pressureEnabled by remember { mutableStateOf(store.pressureEnabled(profile.pressurePushFrequencyId == "every_day")) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            if (pressureEnabled) schedulePressurePushes(context, store.pressureTimes())
            events.forEach { schedulePlanEventReminder(context, it) }
        } else { pressureEnabled = false; store.setPressureEnabled(false) }
    }
    var pressureTone by remember { mutableStateOf(store.pressureTone()) }
    var pressureTimes by remember { mutableStateOf(store.pressureTimes()) }
    var brainDump by remember { mutableStateOf(context.getSharedPreferences("aircob_plan_centre_v1",Context.MODE_PRIVATE).getString("brain_dump","").orEmpty()) }
    var pressureMessageText by remember { mutableStateOf(pressureMessage(store.pressureTone(),store.pushIndex())) }
    var showPressureFull by remember { mutableStateOf(false) }
    var focusRunning by remember { mutableStateOf(false) }
    var focusSeconds by remember { mutableIntStateOf(25*60) }
    val todayKey=today.toString()
    val completed=tasks.count{it.done}
    val pending=tasks.count{!it.done}
    val focusMinutes= context.getSharedPreferences("aircob_plan_centre_v1",Context.MODE_PRIVATE).getInt("focus_minutes_$todayKey",0)
    val dueSoon=events.count { runCatching{LocalDateTime.parse(it.dateTime)}.getOrNull()?.toLocalDate()?.let{d->!d.isBefore(today)&&d.isBefore(today.plusDays(2))}==true }
    BackHandler { if(selectedAi!=null) selectedAi=null else if(showAiSheet) showAiSheet=false else if(showTaskDialog||showEventDialog||showGoalDialog||showHabitDialog||pressureSettings||showPressureFull) { showTaskDialog=false;showEventDialog=false;showGoalDialog=false;showHabitDialog=false;pressureSettings=false;showPressureFull=false } else onBack() }
    LaunchedEffect(Unit) {
        events.forEach { schedulePlanEventReminder(context, it) }
        if (pressureEnabled) {
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else schedulePressurePushes(context, store.pressureTimes())
        }
    }
    LaunchedEffect(pressureEnabled) {
        if (!pressureEnabled) cancelPressurePushes(context)
        else if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) schedulePressurePushes(context, store.pressureTimes())
    }
    LaunchedEffect(focusRunning) { while(focusRunning&&focusSeconds>0){ kotlinx.coroutines.delay(1000);focusSeconds-- }; if(focusSeconds==0) focusRunning=false }

    Column(Modifier.fillMaxSize().background(Paper).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start=8.dp,end=16.dp,top=8.dp,bottom=10.dp),verticalAlignment=Alignment.CenterVertically){
            IconButton(onClick=onBack){Icon(Icons.Outlined.ArrowBack,"Back",tint=Ink)}
            Column(Modifier.weight(1f)){Text("Plan",color=Ink,fontSize=23.sp,fontWeight=FontWeight.ExtraBold,fontFamily=AircobFonts.manrope);Text("Your life, organised with Aircob",color=MutedInk,fontSize=10.sp)}
            IconButton(onClick={showAiSheet=true}){Icon(Icons.Outlined.AutoAwesome,"AI planning tools",tint=MaterialTheme.colorScheme.primary)}
            IconButton(onClick={pressureSettings=true}){Icon(Icons.Outlined.Tune,"Plan settings",tint=Ink)}
        }
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(start=16.dp,end=16.dp,bottom=30.dp),verticalArrangement=Arrangement.spacedBy(15.dp)) {
            item {
                Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    val hour=LocalTime.now().hour
                    val greeting=when(hour){in 5..11->"Good morning";in 12..16->"Good afternoon";else->"Good evening"}
                    Text("$greeting${profile.preferredName?.takeIf{it.isNotBlank()}?.let{", $it"}.orEmpty()}.",color=Ink,fontSize=20.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope)
                    Text("${today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM",Locale.getDefault()))}  ·  Let's make today count.",color=MutedInk,fontSize=11.sp)
                }
            }
            item {
                Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                    PlanMetric("$completed/${tasks.size}","Tasks done",Icons.Outlined.TaskAlt,MaterialTheme.colorScheme.primary,Modifier.weight(1f))
                    PlanMetric("${focusMinutes/60}h ${focusMinutes%60}m","Focus today",Icons.Outlined.Timer,MaterialTheme.colorScheme.secondary,Modifier.weight(1f))
                }
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                    PlanMetric("${goals.size}","Active goals",Icons.Outlined.Flag,MaterialTheme.colorScheme.tertiary,Modifier.weight(1f))
                    PlanMetric("$dueSoon","Coming up",Icons.Outlined.Event,MaterialTheme.colorScheme.primary.copy(alpha=.78f),Modifier.weight(1f))
                }
            }
            item {
                PlanCard {
                    Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("WEEKLY MOMENTUM",color=MutedInk,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.2.sp);Text("Your productivity",color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope)};Text("${if(tasks.isEmpty()) 0 else completed*100/tasks.size}%",color=MaterialTheme.colorScheme.primary,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)}
                    WeeklyBars(tasks=tasks, accent=MaterialTheme.colorScheme.primary)
                    Text("Completed tasks are counted from your saved task list. Add more activity to build your weekly picture.",color=MutedInk,fontSize=9.sp,lineHeight=13.sp)
                }
            }
            item {
                Row(verticalAlignment=Alignment.CenterVertically){Text("Pressure Push",Modifier.weight(1f),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);TextButton(onClick={pressureSettings=true}){Text("Customise",fontSize=10.sp)}}
                PlanCard {
                    Row(verticalAlignment=Alignment.CenterVertically){Surface(shape=CircleShape,color=MaterialTheme.colorScheme.primary.copy(alpha=.13f)){Icon(Icons.Outlined.LocalFireDepartment,null,Modifier.padding(9.dp),tint=MaterialTheme.colorScheme.primary)};Column(Modifier.weight(1f).padding(start=10.dp)){Text("YOUR DAILY GRIND PARTNER",color=MaterialTheme.colorScheme.primary,fontSize=8.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp);Text("A nudge from your day-one",color=Ink,fontWeight=FontWeight.Bold,fontSize=14.sp)};Switch(pressureEnabled,{enabled -> pressureEnabled=enabled;store.setPressureEnabled(enabled);if(enabled){if(Build.VERSION.SDK_INT>=33 && ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else schedulePressurePushes(context,pressureTimes)}else cancelPressurePushes(context)})}
                    Text(pressureMessageText,color=Ink,fontSize=13.sp,lineHeight=19.sp,fontWeight=FontWeight.Medium)
                    Row(horizontalArrangement=Arrangement.spacedBy(7.dp),verticalAlignment=Alignment.CenterVertically){TextButton(onClick={pressureMessageText=pressureMessage(pressureTone,store.nextPushIndex())}){Icon(Icons.Outlined.Refresh,null,Modifier.size(15.dp));Text("Another push",fontSize=10.sp)};TextButton(onClick={showPressureFull=true}){Text("Open Pressure Push",fontSize=10.sp)};Spacer(Modifier.weight(1f));Text(if(pressureEnabled)"ON" else "PAUSED",color=MutedInk,fontSize=9.sp,fontWeight=FontWeight.Bold)}
                }
            }
            item {
                Row(verticalAlignment=Alignment.CenterVertically){Text("Your schedule",Modifier.weight(1f),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);TextButton(onClick={showEventDialog=true}){Icon(Icons.Outlined.Add,null);Text("Event",fontSize=10.sp)}}
                val weekStart=selectedDate.minusDays((selectedDate.dayOfWeek.value-1).toLong())
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    (0..6).forEach { offset -> val date=weekStart.plusDays(offset.toLong());Surface(Modifier.width(43.dp).height(61.dp).clickable{selectedDate=date},shape=RoundedCornerShape(14.dp),color=if(date==selectedDate)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Column(Modifier.fillMaxSize(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text(date.dayOfWeek.name.take(1),color=if(date==selectedDate)MaterialTheme.colorScheme.onPrimary else MutedInk,fontSize=9.sp);Text("${date.dayOfMonth}",color=if(date==selectedDate)MaterialTheme.colorScheme.onPrimary else Ink,fontSize=16.sp,fontWeight=FontWeight.Bold)}} }
                }
                val dayEvents=events.filter{it.dateTime.startsWith(selectedDate.toString())}.sortedBy{it.dateTime}
                if(dayEvents.isEmpty()) PlanCard { Text(if(selectedDate==today)"Nothing scheduled yet" else "No events on this date",color=Ink,fontWeight=FontWeight.Bold,fontSize=13.sp);Text("Add an event or ask Aircob to organise your day.",color=MutedInk,fontSize=10.sp);TextButton(onClick={showEventDialog=true}){Text("Add an event")}} else PlanCard { dayEvents.forEach{e->Row(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically){Text(runCatching{LocalDateTime.parse(e.dateTime).format(DateTimeFormatter.ofPattern("HH:mm"))}.getOrDefault("—"),color=MaterialTheme.colorScheme.primary,fontSize=12.sp,fontWeight=FontWeight.Bold,modifier=Modifier.width(55.dp));Column(Modifier.weight(1f)){Text(e.title,color=Ink,fontSize=12.sp,fontWeight=FontWeight.SemiBold);if(e.note.isNotBlank())Text(e.note,color=MutedInk,fontSize=9.sp)};IconButton(onClick={cancelPlanEventReminder(context,e.id);events=events.filterNot{it.id==e.id};store.saveEvents(events)}){Icon(Icons.Outlined.Close,"Delete event",tint=MutedInk)}}} }
                val upcoming=events.filter{runCatching{LocalDateTime.parse(it.dateTime)}.getOrNull()?.isAfter(LocalDateTime.now())==true}.sortedBy{it.dateTime}.take(3)
                if(upcoming.isNotEmpty()) { Spacer(Modifier.height(7.dp));Text("UP NEXT",color=MutedInk,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp);upcoming.forEach{e->Text("${runCatching{LocalDateTime.parse(e.dateTime).format(DateTimeFormatter.ofPattern("EEE · d MMM, HH:mm"))}.getOrDefault("")}  ·  ${e.title}",color=Ink,fontSize=10.sp,maxLines=1,overflow=TextOverflow.Ellipsis)} }
            }
            item {
                Row(verticalAlignment=Alignment.CenterVertically){Text("My tasks",Modifier.weight(1f),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);TextButton(onClick={showTaskDialog=true}){Icon(Icons.Outlined.Add,null);Text("Add task",fontSize=10.sp)}}
                if(tasks.isEmpty()) PlanCard { Text("Start with one meaningful task.",color=Ink,fontWeight=FontWeight.SemiBold,fontSize=13.sp);Text("Your tasks and priorities will appear here.",color=MutedInk,fontSize=10.sp) }
                else PlanCard { tasks.sortedWith(compareBy<PlanTask>{it.done}.thenBy{priorityRank(it.priority)}).take(6).forEach{task->Row(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalAlignment=Alignment.CenterVertically){Checkbox(task.done,{v->tasks=tasks.map{if(it.id==task.id)it.copy(done=v,completedAt=if(v)todayKey else "")else it};store.saveTasks(tasks)},modifier=Modifier.size(34.dp));Column(Modifier.weight(1f).padding(start=5.dp)){Text(task.title,color=if(task.done)MutedInk else Ink,fontSize=12.sp,fontWeight=FontWeight.SemiBold,maxLines=1,overflow=TextOverflow.Ellipsis);Text("${task.priority} priority · ${task.minutes} min${if(task.due.isNotBlank())" · ${task.due}" else ""}",color=MutedInk,fontSize=9.sp)};IconButton(onClick={tasks=tasks.filterNot{it.id==task.id};store.saveTasks(tasks)}){Icon(Icons.Outlined.DeleteOutline,"Delete task",tint=MutedInk)}}} }
            }
            item {
                Row(verticalAlignment=Alignment.CenterVertically){Text("Goals & habits",Modifier.weight(1f),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);TextButton(onClick={showGoalDialog=true}){Text("Add goal",fontSize=10.sp)};TextButton(onClick={showHabitDialog=true}){Text("Add habit",fontSize=10.sp)}}
                PlanCard {
                    if(goals.isEmpty()&&habits.isEmpty()) Text("Give your effort somewhere to go. Add a goal or a habit.",color=MutedInk,fontSize=11.sp)
                    goals.forEach{g->Column(Modifier.fillMaxWidth().padding(vertical=5.dp)){Row{Text(g.title,Modifier.weight(1f),color=Ink,fontSize=11.sp,fontWeight=FontWeight.SemiBold);Text("${g.progress}%",color=MaterialTheme.colorScheme.primary,fontSize=10.sp,fontWeight=FontWeight.Bold)};LinearProgressIndicator(progress={g.progress/100f},modifier=Modifier.fillMaxWidth().height(6.dp),color=MaterialTheme.colorScheme.primary,trackColor=MaterialTheme.colorScheme.surfaceVariant);if(g.target.isNotBlank())Text(g.target,color=MutedInk,fontSize=9.sp)}}
                    habits.forEach{h->val done=todayKey in h.doneDates;Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){Checkbox(done,{v->habits=habits.map{if(it.id==h.id)it.copy(doneDates=if(v)it.doneDates+todayKey else it.doneDates-todayKey)else it};store.saveHabits(habits)});Text(h.title,Modifier.weight(1f),color=Ink,fontSize=11.sp);Text(if(done)"Done today" else "Today",color=MutedInk,fontSize=9.sp)}}
                }
            }
            item {
                PlanCard {
                    Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("FOCUS SESSION",color=MutedInk,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp);Text("Make room for deep work",color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold)};Text(String.format(Locale.US,"%02d:%02d",focusSeconds/60,focusSeconds%60),color=MaterialTheme.colorScheme.primary,fontSize=24.sp,fontWeight=FontWeight.ExtraBold)}
                    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Button(onClick={focusRunning=!focusRunning},modifier=Modifier.weight(1f)){Icon(if(focusRunning)Icons.Outlined.Pause else Icons.Outlined.PlayArrow,null);Text(if(focusRunning)"Pause" else "Start 25 min")};OutlinedButton(onClick={focusRunning=false;focusSeconds=25*60}){Text("Reset")}}
                    if(focusSeconds==0){Text("Session complete. Nice work — take a short break.",color=MaterialTheme.colorScheme.primary,fontSize=10.sp);LaunchedEffect(focusSeconds){val p=context.getSharedPreferences("aircob_plan_centre_v1",Context.MODE_PRIVATE);p.edit().putInt("focus_minutes_$todayKey",p.getInt("focus_minutes_$todayKey",0)+25).apply()}}
                }
            }
            item {
                PlanCard {
                    Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Outlined.MenuBook,null,tint=MaterialTheme.colorScheme.primary);Text("Daily journal",Modifier.weight(1f).padding(start=8.dp),color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold)}
                    OutlinedTextField(journalText,{journalText=it;context.getSharedPreferences("aircob_plan_centre_v1",Context.MODE_PRIVATE).edit().putString("journal_${selectedDate}",it).apply()},modifier=Modifier.fillMaxWidth(),placeholder={Text("What happened? What did you learn? What matters next?")},minLines=2)
                    Text("Saved on this device for ${selectedDate.format(DateTimeFormatter.ofPattern("d MMM"))}.",color=MutedInk,fontSize=9.sp)
                }
            }
            item {
                PlanCard {
                    Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Outlined.Inbox,null,tint=MaterialTheme.colorScheme.primary);Text("Brain Dump / Smart Inbox",Modifier.weight(1f).padding(start=8.dp),color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold)}
                    Text("Get everything out of your head. Aircob can sort it into possible tasks, events and ideas.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)
                    OutlinedTextField(brainDump,{brainDump=it;context.getSharedPreferences("aircob_plan_centre_v1",Context.MODE_PRIVATE).edit().putString("brain_dump",it).apply()},modifier=Modifier.fillMaxWidth(),placeholder={Text("I need to finish the app, call my friend, study…")},minLines=2)
                    OutlinedButton(onClick={selectedAi=planAiActions.first{it.title=="Natural Language Planning"};aiInput=brainDump;showAiSheet=false},modifier=Modifier.fillMaxWidth(),enabled=brainDump.isNotBlank()){Text("Organise this with AI")}
                }
            }
            item {
                Row(verticalAlignment=Alignment.CenterVertically){Text("Aircob AI planner",Modifier.weight(1f),color=Ink,fontSize=17.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);Text("20 tools",color=MaterialTheme.colorScheme.primary,fontSize=9.sp,fontWeight=FontWeight.Bold)}
                PlanCard {
                    Row(verticalAlignment=Alignment.CenterVertically){Surface(shape=CircleShape,color=MaterialTheme.colorScheme.primary.copy(alpha=.12f)){Icon(Icons.Outlined.AutoAwesome,null,Modifier.padding(10.dp),tint=MaterialTheme.colorScheme.primary)};Column(Modifier.weight(1f).padding(start=10.dp)){Text("Your planning co-pilot",color=Ink,fontSize=13.sp,fontWeight=FontWeight.Bold);Text("Turn a brain dump into a plan, or ask what to do next.",color=MutedInk,fontSize=10.sp,lineHeight=14.sp)} }
                    Button(onClick={showAiSheet=true},modifier=Modifier.fillMaxWidth()){Text("Open AI planning studio")}
                }
            }
        }
    }

    if(showTaskDialog) PlanInputDialog("New task",listOf("Task name","Due date (optional)","Estimated minutes","Priority: Low / Medium / High / Urgent"),onDismiss={showTaskDialog=false}){values->tasks=tasks+PlanTask(java.util.UUID.randomUUID().toString(),values[0],values.getOrElse(1){""},values.getOrElse(3){"Medium"}.ifBlank{"Medium"}.replaceFirstChar{it.uppercase()},false,values.getOrElse(2){"30"}.toIntOrNull()?.coerceIn(5,600)?:30);store.saveTasks(tasks);showTaskDialog=false}
    if(showEventDialog) PlanInputDialog("New event",listOf("Event title","Date and time (yyyy-MM-dd HH:mm)","Notes (optional)"),onDismiss={showEventDialog=false}){v->val parsed=runCatching{LocalDateTime.parse(v[1],DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))}.getOrNull();if(parsed!=null){val newEvent=PlanEvent(java.util.UUID.randomUUID().toString(),v[0],parsed.toString(),v.getOrElse(2){""});events=events+newEvent;store.saveEvents(events);if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)else schedulePlanEventReminder(context,newEvent)};showEventDialog=false}
    if(showGoalDialog) PlanInputDialog("New goal",listOf("Goal title","Target or deadline (optional)"),onDismiss={showGoalDialog=false}){v->goals=goals+PlanGoal(java.util.UUID.randomUUID().toString(),v[0],v.getOrElse(1){""},0);store.saveGoals(goals);showGoalDialog=false}
    if(showHabitDialog) PlanInputDialog("New habit",listOf("Habit name"),onDismiss={showHabitDialog=false}){v->habits=habits+PlanHabit(java.util.UUID.randomUUID().toString(),v[0],emptySet());store.saveHabits(habits);showHabitDialog=false}
    if(showAiSheet) ModalBottomSheet(onDismissRequest={showAiSheet=false}) { Column(Modifier.fillMaxWidth().padding(horizontal=18.dp).padding(bottom=28.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){Text("Aircob Planning Intelligence",color=Ink,fontSize=19.sp,fontWeight=FontWeight.Bold,fontFamily=AircobFonts.manrope);Text("Choose an AI capability. Aircob uses your saved plan context and asks the connected AI service for recommendations.",color=MutedInk,fontSize=11.sp);planAiActions.chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){row.forEach{a->Surface(Modifier.weight(1f).clickable{selectedAi=a;aiInput="";showAiSheet=false},shape=RoundedCornerShape(15.dp),color=MaterialTheme.colorScheme.surfaceVariant){Column(Modifier.padding(11.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){Icon(a.icon,null,tint=MaterialTheme.colorScheme.primary);Text(a.title,color=Ink,fontSize=10.sp,fontWeight=FontWeight.Bold);Text(a.detail,color=MutedInk,fontSize=9.sp,lineHeight=12.sp)}}};if(row.size==1)Spacer(Modifier.weight(1f))}}} }
    val activeAiAction = selectedAi
    if(activeAiAction!=null) AlertDialog(onDismissRequest={if(!aiBusy)selectedAi=null},title={Text(activeAiAction.title,fontFamily=AircobFonts.manrope)},text={Column(verticalArrangement=Arrangement.spacedBy(9.dp)){Text(activeAiAction.detail,color=MutedInk,fontSize=12.sp);OutlinedTextField(aiInput,{aiInput=it},modifier=Modifier.fillMaxWidth(),label={Text("Add context or instructions")},minLines=3);if(aiBusy)LinearProgressIndicator(Modifier.fillMaxWidth());Text("AI needs a connected HTTPS endpoint. It will suggest changes; it won't silently edit your saved schedule.",color=MutedInk,fontSize=9.sp)}},confirmButton={TextButton(enabled=!aiBusy,onClick={scope.launch{aiBusy=true;val contextText=buildString{append("User name: ${profile.preferredName.orEmpty()}\nDate: $today\nFocus minutes today: $focusMinutes\nTask summary: ${completed} completed, ${pending} pending\nTasks:\n");tasks.forEach{append("- ${it.title}; priority=${it.priority}; due=${it.due}; done=${it.done}; completedAt=${it.completedAt}; estimate=${it.minutes}min\n")};append("Events:\n");events.forEach{append("- ${it.title} at ${it.dateTime}\n")};append("Goals:\n");goals.forEach{append("- ${it.title}, progress=${it.progress}%\n")};append("Habits:\n");habits.forEach{append("- ${it.title}\n")}};val prompt="${activeAiAction.prompt}\nAdditional user request: $aiInput\nReturn practical, structured suggestions. Do not claim to have changed saved data.";aiResult=runCatching{AircobAiGateway.ask(personalisation.loadAiEndpoint(),prompt,contextText)}.getOrElse{ "AI connection unavailable: ${it.message}\n\nConnect a compatible HTTPS AI endpoint in Personalisation Studio, then try again." };aiBusy=false}}){Text(if(aiBusy)"Working…" else "Ask Aircob")}},dismissButton={TextButton(onClick={selectedAi=null}){Text("Cancel")}})
    val currentAiResult = aiResult
    if(currentAiResult!=null) AlertDialog(onDismissRequest={aiResult=null},title={Text("Aircob's recommendation",fontFamily=AircobFonts.manrope)},text={Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState())){Text(currentAiResult,color=Ink,fontSize=12.sp,lineHeight=18.sp)}},confirmButton={TextButton(onClick={aiResult=null}){Text("Done")}})
    if(showPressureFull) AlertDialog(onDismissRequest={showPressureFull=false},title={Text("Pressure Push 🫸",fontFamily=AircobFonts.manrope)},text={Column(verticalArrangement=Arrangement.spacedBy(9.dp)){Text("Your day-one energy, delivered with love and accountability.",color=MutedInk,fontSize=11.sp);Text(pressureMessageText,color=Ink,fontSize=15.sp,lineHeight=22.sp,fontWeight=FontWeight.SemiBold);Text("No shame. No toxic grind culture. Rest is part of the work. Small moves count.",color=MutedInk,fontSize=10.sp)}},confirmButton={TextButton(onClick={pressureMessageText=pressureMessage(pressureTone,store.nextPushIndex())}){Text("Give me another")}},dismissButton={TextButton(onClick={showPressureFull=false}){Text("Close")}})
    if(pressureSettings) AlertDialog(onDismissRequest={pressureSettings=false},title={Text("Pressure Push settings",fontFamily=AircobFonts.manrope)},text={Column(verticalArrangement=Arrangement.spacedBy(9.dp)){Text("Choose the voice that keeps you moving. The language rotates naturally; slang is seasoning, not a stereotype.",color=MutedInk,fontSize=10.sp);listOf("day_one" to "Day-one friend","naija" to "Naija energy","global" to "Global mix","calm" to "Quiet discipline").forEach{(id,label)->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(pressureTone==id,{pressureTone=id;store.setPressureTone(id)});Text(label,color=Ink,fontSize=11.sp)}};Text("Daily delivery",color=Ink,fontSize=12.sp,fontWeight=FontWeight.Bold);pressureTimes.forEachIndexed{index,time->OutlinedTextField(time,{value->pressureTimes=pressureTimes.toMutableList().also{it[index]=value}},modifier=Modifier.fillMaxWidth(),label={Text("${listOf("Morning","Noon","Evening")[index]} time (HH:mm)")},singleLine=true)};Text("Notifications are scheduled locally when permission is granted. Android may delay inexact alarms to save battery.",color=MutedInk,fontSize=9.sp)}},confirmButton={TextButton(onClick={pressureTimes.forEachIndexed{index,time->if(runCatching{LocalTime.parse(time)}.isSuccess)store.setPressureTime(listOf("morning","noon","evening")[index],time)};if(pressureEnabled)schedulePressurePushes(context,pressureTimes);pressureSettings=false}){Text("Save")}})
}

@Composable private fun PlanMetric(value:String,label:String,icon:androidx.compose.ui.graphics.vector.ImageVector,accent:Color,modifier:Modifier=Modifier){Surface(modifier.height(87.dp),shape=RoundedCornerShape(18.dp),color=MaterialTheme.colorScheme.surface,border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween){Row(verticalAlignment=Alignment.CenterVertically){Icon(icon,null,tint=accent,modifier=Modifier.size(16.dp));Spacer(Modifier.width(6.dp));Text(label,color=MutedInk,fontSize=9.sp,fontWeight=FontWeight.SemiBold)};Text(value,color=Ink,fontSize=21.sp,fontWeight=FontWeight.ExtraBold,fontFamily=AircobFonts.manrope)}}}
@Composable private fun PlanCard(content:@Composable ColumnScope.()->Unit){Surface(Modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),color=MaterialTheme.colorScheme.surface,border=androidx.compose.foundation.BorderStroke(1.dp,MaterialTheme.colorScheme.outlineVariant)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(9.dp),content=content)}}
@Composable private fun WeeklyBars(tasks:List<PlanTask>,accent:Color){
    val weekStart=LocalDate.now().minusDays((LocalDate.now().dayOfWeek.value-1).toLong())
    val bars=(0..6).map { index -> tasks.count { it.completedAt==weekStart.plusDays(index.toLong()).toString() } }
    val maxValue=(bars.maxOrNull()?:0).coerceAtLeast(1).toFloat()
    val labels=listOf("M","T","W","T","F","S","S")
    Row(Modifier.fillMaxWidth().height(112.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.Bottom){
        bars.forEachIndexed { index,value ->
            Column(Modifier.weight(1f).fillMaxHeight(),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Bottom){
                Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.BottomCenter){
                    Box(Modifier.fillMaxWidth(.72f).fillMaxHeight(if(value==0) .04f else (value/maxValue).coerceIn(.12f,1f)).background(if(index==LocalDate.now().dayOfWeek.value-1) accent else MaterialTheme.colorScheme.onSurface.copy(alpha=.14f),RoundedCornerShape(topStart=7.dp,topEnd=7.dp)))
                }
                Spacer(Modifier.height(5.dp));Text(labels[index],color=MutedInk,fontSize=9.sp)
            }
        }
    }
}

@Composable private fun PlanInputDialog(title:String,fields:List<String>,onDismiss:()->Unit,onSave:(List<String>)->Unit){var values by remember(title){mutableStateOf(List(fields.size){""})};AlertDialog(onDismissRequest=onDismiss,title={Text(title,fontFamily=AircobFonts.manrope)},text={Column(verticalArrangement=Arrangement.spacedBy(7.dp)){fields.forEachIndexed{i,label->OutlinedTextField(values[i],{v->values=values.toMutableList().also{it[i]=v}},modifier=Modifier.fillMaxWidth(),label={Text(label)},singleLine=true,keyboardOptions=if(label.contains("minute",true))KeyboardOptions(keyboardType=KeyboardType.Number)else KeyboardOptions.Default)}}},confirmButton={TextButton(enabled=values.firstOrNull()?.isNotBlank()==true,onClick={onSave(values)}){Text("Save")}},dismissButton={TextButton(onClick=onDismiss){Text("Cancel")}})}

private fun priorityRank(value:String)=when(value){"Urgent"->0;"High"->1;"Medium"->2;else->3}
private fun pressureMessage(tone:String,index:Int):String {
    val lines=when(tone){
        "naija"->listOf(
            "Oya, my person — small small, but make you move. Pick the one task that shifts the needle and handle am. No pressure to be perfect; consistency na the sauce. 🇳🇬",
            "My gee, no let the whole mountain scare you. Carry one stone today. One focused hour fit change the story. Abeg, start.",
            "Omo, no dulling — but no burnout either. Pick your main mission, do the next right thing, then chop small rest. You dey build.",
            "Wahala no dey finish, my guy, but your progress no need wait for perfect conditions. Clear one small win before you log off.",
            "How far, boss? Your future self no need one dramatic comeback; e need the small promise you fit keep today. Make we move.",
            "No be every day you go feel 100%. Show up with the energy you get, do the honest work, and protect your peace. Na so e dey go."
        )
        "global"->listOf(
            "Dawg, let's get after it. One clear priority, one honest effort. ¡Vamos! Allez! 行こう — let's move with purpose.",
            "Big energy, calm execution. Choose the next right move, do it properly, then stack another. You got this, mate.",
            "Oi, legend — time for a bit of proper graft. Keep it realistic, take your break, and get one meaningful thing over the line.",
            "Dale, my friend. No need to sprint the whole marathon. Pick your next step, give it your focus, and keep the momentum alive.",
            "Courage! Ganbatte! You've got a fresh chance to make progress. Start with ten focused minutes; momentum can meet you there.",
            "You're not behind, you're in progress. Stay sharp, mate. One task sorted, then the next. Poco a poco."
        )
        "calm"->listOf(
            "You don't need to conquer everything today. Choose one meaningful thing and give it your attention. Steady progress is still progress.",
            "Pause. Breathe. Re-enter the day with intention. One task at a time; your pace is allowed to be human.",
            "A quiet reminder: discipline is returning to what matters, not punishing yourself for being tired. Make the next step small.",
            "On y va, gently. Choose one thing that matters, give it a little space, and let enough be enough for today.",
            "Ganbatte — keep going, but keep it kind. A sustainable pace beats a perfect plan you cannot live with.",
            "You are allowed to rest and still be ambitious. Take a breath, choose one next step, and begin when you're ready."
        )
        else->listOf(
            "Yo, day-one! 🫸 You said you wanted the upgrade, so let's put one brick down today. Pick the priority, lock in for 25 minutes, and make future-you proud. No cap.",
            "Ayy, my guy — quick check-in. Don't let the day run you. Choose one move, mute the noise and get it done. You are not behind; you're building. Let's cook. 🔥",
            "Oi, legend. Chin up, shoulders back. One proper win before the day ends. Poco a poco, step by step — keep showing up. Your day ones are rooting for you.",
            "My G, the vision is big but today's move can be small. Lock in, do the work in front of you, and leave the comparison game alone. Sorted.",
            "What's good, homie? Your goals called — they said stop negotiating with the first five minutes. Start now, build momentum, and take your breaks like a pro.",
            "Rise up, mate. No fake hustle, no all-nighter heroics. Just a proper plan, focused graft and one win you can point to tonight. Vamos!"
        )
    }
    return lines[Math.floorMod(index,lines.size)]
}

private fun schedulePressurePushes(context:Context,times:List<String>){
    val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    listOf("morning","noon","evening").forEachIndexed{index,slot->val parts=times[index].split(":");val hour=parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0,23)?:listOf(8,13,19)[index];val minute=parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0,59)?:0;val now=java.util.Calendar.getInstance();val target=now.clone() as java.util.Calendar;target.set(java.util.Calendar.HOUR_OF_DAY,hour);target.set(java.util.Calendar.MINUTE,minute);target.set(java.util.Calendar.SECOND,0);target.set(java.util.Calendar.MILLISECOND,0);if(target.timeInMillis<=now.timeInMillis)target.add(java.util.Calendar.DAY_OF_YEAR,1);val intent=Intent(context,PressurePushReceiver::class.java).putExtra("slot",slot);val pi=PendingIntent.getBroadcast(context,4100+index,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP,target.timeInMillis,AlarmManager.INTERVAL_DAY,pi)}
}
private fun cancelPressurePushes(context:Context){val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager;listOf(0,1,2).forEach{index->val pi=PendingIntent.getBroadcast(context,4100+index,Intent(context,PressurePushReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);alarm.cancel(pi)}}

private fun schedulePlanEventReminder(context:Context,event:PlanEvent){
    val whenMillis=runCatching{LocalDateTime.parse(event.dateTime).minusMinutes(15).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()}.getOrNull()?:return
    if(whenMillis<=System.currentTimeMillis())return
    val intent=Intent(context,PlanEventReminderReceiver::class.java).putExtra("event_id",event.id).putExtra("title",event.title).putExtra("note",event.note)
    val pending=PendingIntent.getBroadcast(context,event.id.hashCode(),intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).set(AlarmManager.RTC_WAKEUP,whenMillis,pending)
}
private fun cancelPlanEventReminder(context:Context,id:String){val pending=PendingIntent.getBroadcast(context,id.hashCode(),Intent(context,PlanEventReminderReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);(context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)}

class PlanEventReminderReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent?){
        if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
        val manager=context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        if(Build.VERSION.SDK_INT>=26)manager.createNotificationChannel(android.app.NotificationChannel("aircob_plan_events","Plan reminders",android.app.NotificationManager.IMPORTANCE_DEFAULT))
        @Suppress("DEPRECATION") val builder=if(Build.VERSION.SDK_INT>=26)android.app.Notification.Builder(context,"aircob_plan_events") else android.app.Notification.Builder(context)
        val title=intent?.getStringExtra("title")?:"Upcoming event"
        val note=intent?.getStringExtra("note").orEmpty()
        manager.notify((intent?.getStringExtra("event_id")?.hashCode()?:4400),builder.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Coming up in 15 minutes · $title").setContentText(note.ifBlank{"Your Aircob plan is coming up."}).setAutoCancel(true).build())
    }
}

class PressurePushReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val prefs = context.getSharedPreferences("aircob_plan_centre_v1", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("pressure_enabled", false)) return
        val tone = prefs.getString("pressure_tone", "day_one").orEmpty()
        val index = prefs.getInt("pressure_index", 0)
        prefs.edit().putInt("pressure_index", index + 1).apply()
        val slot = intent?.getStringExtra("slot").orEmpty()
        val message = pressureMessage(tone, index)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(android.app.NotificationChannel("aircob_pressure_push", "Aircob Pressure Push", android.app.NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Friendly daily motivation from Aircob"
            })
        }
        @Suppress("DEPRECATION")
        val builder = if (Build.VERSION.SDK_INT >= 26) android.app.Notification.Builder(context, "aircob_pressure_push") else android.app.Notification.Builder(context)
        val notification = builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pressure Push · ${slot.replaceFirstChar { it.uppercase() }} 🫸")
            .setContentText(message)
            .setStyle(android.app.Notification.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()
        manager.notify(4200 + slot.hashCode().mod(100), notification)
    }
}

class PressurePushBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("aircob_plan_centre_v1", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("pressure_enabled", false)) return
        val times = listOf("morning", "noon", "evening").mapIndexed { index, slot ->
            prefs.getString("pressure_$slot", listOf("08:00", "13:00", "19:00")[index]).orEmpty()
        }
        schedulePressurePushes(context, times)
    }
}

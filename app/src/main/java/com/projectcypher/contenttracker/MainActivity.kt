package com.projectcypher.contenttracker

import android.os.Bundle
import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.core.app.NotificationCompat
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Vibration
import androidx.activity.compose.setContent
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.material3.Typography
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private data class CypherPalette(
    val background:Color,val panel:Color,val panel2:Color,val accent:Color,
    val cyan:Color,val muted:Color,val good:Color
)
private val palettes=mapOf(
    "midnight" to CypherPalette(Color(0xFF080A12),Color(0xFF151A28),Color(0xFF1C2230),Color(0xFFA59BCF),Color(0xFF8DB9C1),Color(0xFFA0A8B7),Color(0xFF8FBEA6)),
    "graphite" to CypherPalette(Color(0xFF0B0E13),Color(0xFF171D26),Color(0xFF242D39),Color(0xFF9EB2D2),Color(0xFF83B5C2),Color(0xFFA9B2BF),Color(0xFF91B9A6)),
    "aurora" to CypherPalette(Color(0xFF07110F),Color(0xFF12201D),Color(0xFF1C302A),Color(0xFFB1C69E),Color(0xFF83BBC0),Color(0xFFA6B7AE),Color(0xFFA2C99A))
)
private var activePalette by mutableStateOf(palettes.getValue("midnight"))
private val Bg get()=activePalette.background
private val Panel get()=activePalette.panel
private val Panel2 get()=activePalette.panel2
private val Accent get()=activePalette.accent
private val Cyan get()=activePalette.cyan
private val Muted get()=activePalette.muted
private val Good get()=activePalette.good
private fun setPalette(id:String){activePalette=palettes[id]?:palettes.getValue("midnight")}
private val Months=listOf("January","February","March","April","May","June","July","August","September","October","November","December")
private val Channels=listOf("YouTube","International TikTok","Ethiopian TikTok")
private val Statuses=listOf("Planned","In Progress","Recorded","Edited / Ready","Published","Skipped")

// System keeps the phone's active Samsung/Android typeface. Other families are optional.
private fun typographyFor(style: String): Typography {
    val family = when (style) {
        "sans" -> FontFamily.SansSerif
        "serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        "cursive" -> FontFamily.Cursive
        else -> FontFamily.Default
    }
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = family),
        displayMedium = base.displayMedium.copy(fontFamily = family),
        displaySmall = base.displaySmall.copy(fontFamily = family),
        headlineLarge = base.headlineLarge.copy(fontFamily = family),
        headlineMedium = base.headlineMedium.copy(fontFamily = family),
        headlineSmall = base.headlineSmall.copy(fontFamily = family),
        titleLarge = base.titleLarge.copy(fontFamily = family),
        titleMedium = base.titleMedium.copy(fontFamily = family),
        titleSmall = base.titleSmall.copy(fontFamily = family),
        bodyLarge = base.bodyLarge.copy(fontFamily = family),
        bodyMedium = base.bodyMedium.copy(fontFamily = family),
        bodySmall = base.bodySmall.copy(fontFamily = family),
        labelLarge = base.labelLarge.copy(fontFamily = family),
        labelMedium = base.labelMedium.copy(fontFamily = family),
        labelSmall = base.labelSmall.copy(fontFamily = family)
    )
}

private val LocalMotionEnabled = staticCompositionLocalOf { true }
private val LocalHapticsEnabled = staticCompositionLocalOf { true }

private const val REMINDER_CHANNEL_ID = "project_cypher_daily"
private const val REMINDER_REQUEST_CODE = 2701

data class DayBrief(val date:String,val day:String,val weekday:String,val month:String,val mission:String,val challenge:String,val hook:String,val youtubeTitle:String,val youtubeAction:String,val ethiopianAction:String,val ethiopianTopic:String,val fitness:String)
data class ContentItem(val key:String,val channel:String,val date:String,val label:String,val title:String,val hook:String,val brief:String,val production:String)
data class Progress(val status:String="Planned",val notes:String="",val url:String="",val views:String="")
data class DailyTask(val id:String,val title:String,val original:String,val what:String,val how:String,val result:String)
data class AppData(val days:List<DayBrief>,val items:List<ContentItem>,val instructions:Map<String,List<DailyTask>>)

class MainActivity:FragmentActivity(){
    var backgroundLockCallback:(()->Unit)?=null
    @Volatile var biometricPromptActive:Boolean=false
        private set

    fun biometricAvailable():Boolean=
        BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)==BiometricManager.BIOMETRIC_SUCCESS

    fun requestBiometric(onSuccess:()->Unit,onFallback:()->Unit,onError:(String)->Unit){
        val availability=BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        if(availability!=BiometricManager.BIOMETRIC_SUCCESS){
            biometricPromptActive=false
            onError(when(availability){
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED->"No fingerprint is enrolled. Use your backup pattern, then add a fingerprint in Android Settings."
                BiometricManager.BIOMETRIC_ERROR_HW_NOT_PRESENT->"This device does not report a fingerprint sensor."
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE->"The fingerprint sensor is temporarily unavailable. Try again or use your pattern."
                else->"Fingerprint authentication is unavailable. Use your backup pattern."
            })
            return
        }
        biometricPromptActive=true
        try{
            val prompt=BiometricPrompt(this,ContextCompat.getMainExecutor(this),object:BiometricPrompt.AuthenticationCallback(){
                override fun onAuthenticationSucceeded(result:BiometricPrompt.AuthenticationResult){
                    biometricPromptActive=false
                    onSuccess()
                }
                override fun onAuthenticationError(errorCode:Int,errString:CharSequence){
                    biometricPromptActive=false
                    if(errorCode==BiometricPrompt.ERROR_NEGATIVE_BUTTON)onFallback()else onError(errString.toString())
                }
                override fun onAuthenticationFailed(){
                    // A mismatch is not terminal. Android keeps the fingerprint sheet open for another scan.
                }
            })
            val info=BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock Project Cypher")
                .setSubtitle("Touch the fingerprint sensor")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButtonText("Use pattern")
                .build()
            prompt.authenticate(info)
        }catch(error:Exception){
            biometricPromptActive=false
            onError(error.message ?: "Could not open the fingerprint prompt.")
        }
    }

    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        val prefs=getSharedPreferences("project_cypher_progress",MODE_PRIVATE)
        setPalette(prefs.getString("theme_style","midnight")?:"midnight")
        if(prefs.getBoolean("hide_screen_previews",true)){
            window.setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE,android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }else{
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
        createDailyReminderChannel(this)
        setContent{
            MaterialTheme(
                colorScheme=darkColorScheme(
                    background=Bg,surface=Panel,primary=Accent,secondary=Cyan,
                    onBackground=Color.White,onSurface=Color.White
                ),
                typography=typographyFor("system")
            ){
                val data=remember{loadAppData(this@MainActivity)}
                var progress by remember{mutableStateOf(readProgress(prefs.getString("items","[]")?:"[]"))}
                var ticks by remember{mutableStateOf(readDailyTicks(prefs.getString("daily_ticks","[]")?:"[]"))}
                var configured by remember{mutableStateOf(prefs.getString("pattern_hash",null)!=null)}
                var unlocked by remember{mutableStateOf(false)}

                val saveProgress:(String,Progress)->Unit={key,value->
                    progress=progress.toMutableMap().apply{put(key,value)}
                    prefs.edit().putString("items",writeProgress(progress)).apply()
                }
                val toggleDaily:(String,String)->Unit={date,task->
                    val next=ticks.toMutableMap()
                    val checks=(next[date]?:emptySet()).toMutableSet()
                    if(checks.contains(task))checks.remove(task)else checks.add(task)
                    next[date]=checks
                    ticks=next
                    prefs.edit().putString("daily_ticks",writeDailyTicks(ticks)).apply()
                }
                val restoreData:(String,String)->Unit={itemsJson,ticksJson->
                    progress=readProgress(itemsJson)
                    ticks=readDailyTicks(ticksJson)
                    prefs.edit().putString("items",itemsJson).putString("daily_ticks",ticksJson).apply()
                }
                val changePattern={
                    prefs.edit().remove("pattern_hash").remove("pattern_salt").apply()
                    configured=false
                    unlocked=false
                }
                DisposableEffect(this@MainActivity){
                    backgroundLockCallback={
                        if(prefs.getBoolean("lock_on_background",true))unlocked=false
                    }
                    onDispose{backgroundLockCallback=null}
                }
                when{
                    !configured->SecuritySetupScreen(this@MainActivity,prefs){configured=true;unlocked=true}
                    !unlocked->SecurityUnlockScreen(this@MainActivity,prefs){unlocked=true}
                    else->ProjectWorkspace(
                        data,progress,ticks,saveProgress,toggleDaily,prefs,
                        restoreData,changePattern,{unlocked=false}
                    )
                }
            }
        }
    }

    override fun onStop(){
        // Android can stop this Activity while showing its system biometric sheet.
        if(!biometricPromptActive)backgroundLockCallback?.invoke()
        super.onStop()
    }
}

private fun createDailyReminderChannel(context:Context){
    if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){
        val manager=context.getSystemService(NotificationManager::class.java)
        val channel=NotificationChannel(
            REMINDER_CHANNEL_ID,"Daily plan reminder",NotificationManager.IMPORTANCE_DEFAULT
        ).apply{description="A gentle reminder to open today's Project Cypher plan."}
        manager.createNotificationChannel(channel)
    }
}

private fun scheduleDailyReminder(context:Context,enabled:Boolean,hour:Int,minute:Int){
    val alarm=context.getSystemService(AlarmManager::class.java)
    val intent=Intent(context,DailyReminderReceiver::class.java)
    val pending=PendingIntent.getBroadcast(
        context,REMINDER_REQUEST_CODE,intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    if(!enabled){
        alarm.cancel(pending)
        return
    }
    val next=Calendar.getInstance().apply{
        set(Calendar.HOUR_OF_DAY,hour)
        set(Calendar.MINUTE,minute)
        set(Calendar.SECOND,0)
        set(Calendar.MILLISECOND,0)
        if(timeInMillis<=System.currentTimeMillis())add(Calendar.DAY_OF_YEAR,1)
    }
    alarm.setInexactRepeating(
        AlarmManager.RTC_WAKEUP,next.timeInMillis,AlarmManager.INTERVAL_DAY,pending
    )
}

class DailyReminderReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent?){
        val prefs=context.getSharedPreferences("project_cypher_progress",Context.MODE_PRIVATE)
        if(!prefs.getBoolean("daily_reminder_enabled",false))return
        val launch=Intent(context,MainActivity::class.java)
        val contentIntent=PendingIntent.getActivity(
            context,REMINDER_REQUEST_CODE,launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification=NotificationCompat.Builder(context,REMINDER_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Your Project Cypher plan is ready")
            .setContentText("Open today's calendar and take the next small step.")
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        val manager=context.getSystemService(NotificationManager::class.java)
        manager.notify(REMINDER_REQUEST_CODE,notification)
    }
}

private fun loadAppData(activity:MainActivity):AppData{
    val yt=readCsv(activity,"content_plan/01_YouTube_2027_Content_Calendar.csv")
    val et=readCsv(activity,"content_plan/02_Ethiopian_TikTok_2027_Content_Calendar.csv")
    val intl=readCsv(activity,"content_plan/03_International_TikTok_365_Day_Calendar.csv")
    val master=readCsv(activity,"content_plan/04_Project_Cypher_Integrated_Master_Calendar_2027.csv")
    val all=mutableListOf<ContentItem>()
    yt.forEach{r->
        val date=r["Publish_Date"].orEmpty()
        all.add(ContentItem("youtube:"+date,"YouTube",date,"WEEKLY DOCUMENTARY",r["Video_Title_Working"].orEmpty(),r["Central_Story_Question"].orEmpty(),r["Story_Angle_and_Outline"].orEmpty(),listOf("English_Footage_to_Capture","Fitness_Footage_to_Capture","AI_and_Communication_Thread","Production_Note").mapNotNull{r[it]}.filter{it.isNotBlank()}.joinToString("\n\n")))
    }
    intl.forEach{r->
        val label=r["Day_Label"].orEmpty();val date=r["Publish_Date"].orEmpty()
        all.add(ContentItem("international:"+label,"International TikTok",date,label,r["Original_Challenge_Prompt"].orEmpty(),r["Public_Episode_Hook"].orEmpty(),r["Documentary_Angle"].orEmpty(),listOf("Post_Attempt_Reflection","Suggested_Audience_Engagement","Editing_and_Production","YouTube_Master_Episode_Title").mapNotNull{r[it]}.filter{it.isNotBlank()}.joinToString("\n\n")))
    }
    et.forEach{r->
        val date=r["Publish_Date"].orEmpty()
        all.add(ContentItem("ethiopian:"+date,"Ethiopian TikTok",date,"WEEKLY AMHARIC ADAPTATION",r["Working_Post_Title_English"].orEmpty(),r["English_Hook_or_Open"].orEmpty(),r["Main_Story_Angle_English"].orEmpty(),listOf("Audience_Connection_English","Footage_to_Reuse_English","Positioning_Guardrail_English").mapNotNull{r[it]}.filter{it.isNotBlank()}.joinToString("\n\n")))
    }
    val days=master.map{r->DayBrief(r["Date"].orEmpty(),r["Day_of_Year"].orEmpty(),r["Weekday"].orEmpty(),r["Month"].orEmpty(),r["Project_Cypher_Monthly_English_Mission"].orEmpty(),r["International_TikTok_Challenge"].orEmpty(),r["International_TikTok_Hook"].orEmpty(),r["YouTube_Master_Episode_Title"].orEmpty(),r["YouTube_Action_Today"].orEmpty(),r["Ethiopian_TikTok_Action"].orEmpty(),r["Ethiopian_TikTok_Topic_if_Publish_Day"].orEmpty(),r["Fitness_Footage_or_Archive_Action"].orEmpty())}
    val instructions=readTaskInstructions(activity,"content_plan/05_Daily_Task_Instructions_2027.json")
    return AppData(days,all.sortedWith(compareBy<ContentItem>{it.date}.thenBy{it.channel}),instructions)
}
private fun readCsv(activity:MainActivity,path:String):List<Map<String,String>> = try{
    val raw=activity.assets.open(path).bufferedReader(Charsets.UTF_8).use{it.readText()}.removePrefix("\uFEFF")
    val rows=parseCsv(raw)
    if(rows.isEmpty())emptyList()else{val headers=rows.first();rows.drop(1).filter{row->row.any{it.isNotBlank()}}.map{row->headers.mapIndexedNotNull{i,name->if(name.isBlank())null else name to row.getOrElse(i){""}}.toMap()}}
}catch(_:Exception){emptyList()}
private fun parseCsv(text:String):List<List<String>>{
    val out=mutableListOf<List<String>>();var row=mutableListOf<String>();val cell=StringBuilder();var quote=false;var i=0
    while(i<text.length){val c=text[i];when{c=='"'&&quote&&i+1<text.length&&text[i+1]=='"'->{cell.append('"');i++};c=='"'->quote=!quote;c==','&&!quote->{row.add(cell.toString());cell.setLength(0)};(c=='\n'||c=='\r')&&!quote->{row.add(cell.toString());cell.setLength(0);if(row.any{it.isNotBlank()})out.add(row);row=mutableListOf();if(c=='\r'&&i+1<text.length&&text[i+1]=='\n')i++};else->cell.append(c)};i++}
    if(cell.isNotEmpty()||row.isNotEmpty()){row.add(cell.toString());if(row.any{it.isNotBlank()})out.add(row)}
    return out
}
private fun readTaskInstructions(activity:MainActivity,path:String):Map<String,List<DailyTask>> = try{
    val raw=activity.assets.open(path).bufferedReader(Charsets.UTF_8).use{it.readText()}
    val root=JSONObject(raw)
    val days=root.getJSONArray("days")
    buildMap{
        for(i in 0 until days.length()){
            val day=days.getJSONObject(i)
            val date=day.getString("date")
            val array=day.getJSONArray("tasks")
            val tasks=buildList{
                for(j in 0 until array.length()){
                    val item=array.getJSONObject(j)
                    add(DailyTask(
                        item.getString("id"),
                        item.getString("title"),
                        item.optString("original"),
                        item.optString("what"),
                        item.optString("how"),
                        item.optString("result")
                    ))
                }
            }
            put(date,tasks)
        }
    }
}catch(_:Exception){emptyMap()}

private fun readProgress(raw:String):Map<String,Progress> = try{val a=JSONArray(raw);(0 until a.length()).associate{i->val o=a.getJSONObject(i);o.getString("key") to Progress(o.optString("status","Planned"),o.optString("notes"),o.optString("url"),o.optString("views"))}}catch(_:Exception){emptyMap()}
private fun writeProgress(map:Map<String,Progress>):String=JSONArray().apply{map.forEach{(k,p)->put(JSONObject().apply{put("key",k);put("status",p.status);put("notes",p.notes);put("url",p.url);put("views",p.views)})}}.toString()
private fun readDailyTicks(raw:String):Map<String,Set<String>> = try{val a=JSONArray(raw);(0 until a.length()).associate{i->val o=a.getJSONObject(i);val c=o.optJSONArray("checks")?:JSONArray();o.getString("date") to (0 until c.length()).map{c.getString(it)}.toSet()}}catch(_:Exception){emptyMap()}
private fun writeDailyTicks(map:Map<String,Set<String>>):String {
    return JSONArray().apply {
        map.forEach { (date, checks) ->
            put(JSONObject().apply {
                put("date", date)
                put("checks", JSONArray().apply {
                    checks.forEach { put(it) }
                })
            })
        }
    }.toString()
}
private fun hashPattern(pattern:List<Int>,salt:ByteArray):ByteArray{val spec=PBEKeySpec(pattern.joinToString("-").toCharArray(),salt,120000,256);return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded}
private fun enc(bytes:ByteArray)=android.util.Base64.encodeToString(bytes,android.util.Base64.NO_WRAP)
private fun dec(text:String)=android.util.Base64.decode(text,android.util.Base64.NO_WRAP)
private fun storePattern(prefs:android.content.SharedPreferences,pattern:List<Int>){
    val salt=ByteArray(16).also{SecureRandom().nextBytes(it)}
    prefs.edit().putString("pattern_salt",enc(salt)).putString("pattern_hash",enc(hashPattern(pattern,salt))).apply()
}
private fun checkPattern(prefs:android.content.SharedPreferences,pattern:List<Int>):Boolean {
    return try {
        val saltText=prefs.getString("pattern_salt","") ?: ""
        val hashText=prefs.getString("pattern_hash","") ?: ""
        if(saltText.isBlank() || hashText.isBlank()) false
        else MessageDigest.isEqual(dec(hashText),hashPattern(pattern,dec(saltText)))
    } catch(_:Exception) { false }
}
private fun todayString():String{val c=Calendar.getInstance();return String.format(Locale.US,"%04d-%02d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH))}
private fun tasksFor(day:DayBrief,data:AppData):List<DailyTask> =
    data.instructions[day.date].orEmpty()


@Composable
private fun AmbientBackground(
    motionEnabled:Boolean=LocalMotionEnabled.current,
    content:@Composable BoxScope.()->Unit
){
    val transition=rememberInfiniteTransition(label="ambient-motion")
    val drift by transition.animateFloat(
        initialValue=0f,
        targetValue=1f,
        animationSpec=infiniteRepeatable(tween(8500,easing=FastOutSlowInEasing),RepeatMode.Reverse),
        label="ambient-drift"
    )
    val shift=if(motionEnabled)drift else 0f
    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(
                colors=listOf(Color(0xFF0A0D18),Panel.copy(alpha=.92f),Bg,Color(0xFF141A2B)),
                start=Offset(shift*700f,0f),
                end=Offset(1000f,900f-shift*500f)
            )
        ),
        content=content
    )
}
@Composable
private fun BrandMark(){
    val pulse=rememberInfiniteTransition(label="brand-pulse")
    val alpha by pulse.animateFloat(.72f,1f,infiniteRepeatable(tween(1900),RepeatMode.Reverse),label="brand-glow")
    Box(Modifier.size(76.dp).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Accent.copy(alpha=.24f),Panel2,Cyan.copy(alpha=.10f)))),contentAlignment=Alignment.Center){
        Text("C",color=Accent.copy(alpha=alpha),fontSize=46.sp,fontWeight=FontWeight.Black)
    }
}
@Composable
private fun SecurityPanel(content:@Composable ColumnScope.()->Unit){
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Panel.copy(alpha=.98f),Panel2.copy(alpha=.92f)))).padding(20.dp),horizontalAlignment=Alignment.CenterHorizontally,content=content)
}
@Composable
private fun SecuritySetupScreen(activity:MainActivity,prefs:android.content.SharedPreferences,done:()->Unit){
    var step by remember{mutableStateOf("Create")}
    var first by remember{mutableStateOf<List<Int>?>(null)}
    var message by remember{mutableStateOf("Draw a pattern with at least four dots. This is your backup if fingerprint unlock is unavailable.")}
    var canvasKey by remember{mutableIntStateOf(0)}
    AmbientBackground{
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(26.dp),
            horizontalAlignment=Alignment.CenterHorizontally,
            verticalArrangement=Arrangement.Center
        ){
            BrandMark()
            Spacer(Modifier.height(24.dp))
            Text("PRIVATE WORKSPACE",color=Muted,fontSize=12.sp,letterSpacing=1.8.sp)
            Spacer(Modifier.height(8.dp))
            Text("Create your backup pattern",color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Fingerprint will be requested automatically whenever you open the app. Your pattern is the fallback.",color=Muted,fontSize=15.sp,lineHeight=21.sp,textAlign=TextAlign.Center)
            Spacer(Modifier.height(22.dp))
            SecurityPanel{
                Text(if(step=="Create")"CREATE PATTERN" else "CONFIRM PATTERN",color=Accent,fontSize=13.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                Spacer(Modifier.height(8.dp))
                Text(message,color=Color.White,fontSize=15.sp,lineHeight=21.sp,textAlign=TextAlign.Center)
                PatternCanvas(canvasKey){pattern->
                    if(pattern.size<4){
                        message="Use at least four dots."
                        canvasKey++
                    }else if(step=="Create"){
                        first=pattern
                        step="Confirm"
                        message="Now draw the same pattern again."
                        canvasKey++
                    }else if(first==pattern){
                        storePattern(prefs,pattern)
                        done()
                    }else{
                        first=null
                        step="Create"
                        message="The patterns did not match. Please start again."
                        canvasKey++
                    }
                }
            }
            Text("Your pattern is stored as a salted hash in private app storage.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=14.dp),textAlign=TextAlign.Center)
        }
    }
}
@Composable
private fun SecurityUnlockScreen(activity:MainActivity,prefs:android.content.SharedPreferences,unlock:()->Unit){
    var patternVisible by remember{mutableStateOf(!activity.biometricAvailable())}
    var message by remember{mutableStateOf("Verifying your fingerprint…")}
    var canvasKey by remember{mutableIntStateOf(0)}

    LaunchedEffect(Unit){
        if(activity.biometricAvailable()){
            activity.requestBiometric(
                onSuccess=unlock,
                onFallback={
                    patternVisible=true
                    message="Use your backup pattern to unlock."
                },
                onError={
                    patternVisible=true
                    message="Fingerprint unlock was unavailable. Draw your backup pattern."
                }
            )
        }else{
            patternVisible=true
            message="Fingerprint is unavailable on this device. Draw your backup pattern."
        }
    }

    AmbientBackground{
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(26.dp),
            horizontalAlignment=Alignment.CenterHorizontally,
            verticalArrangement=Arrangement.Center
        ){
            BrandMark()
            Spacer(Modifier.height(24.dp))
            Text("PROJECT CYPHER",color=Accent,fontSize=12.sp,letterSpacing=1.8.sp)
            Spacer(Modifier.height(8.dp))
            Text("Welcome back",color=Color.White,fontSize=29.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            if(!patternVisible){
                SecurityPanel{
                    Icon(Icons.Default.Fingerprint,contentDescription=null,tint=Accent,modifier=Modifier.size(64.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Confirm with fingerprint",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.SemiBold)
                    Text("The fingerprint prompt appears automatically. Use your pattern if it does not work.",color=Muted,fontSize=14.sp,lineHeight=20.sp,textAlign=TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick={
                        patternVisible=true
                        message="Draw your backup pattern."
                    }){Text("Use pattern instead",color=Accent,fontSize=15.sp)}
                }
            }else{
                SecurityPanel{
                    Text("BACKUP PATTERN",color=Accent,fontSize=13.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(message,color=Muted,fontSize=14.sp,lineHeight=20.sp,textAlign=TextAlign.Center)
                    PatternCanvas(canvasKey){pattern->
                        if(pattern.size<4){
                            message="Connect at least four dots."
                            canvasKey++
                        }else if(checkPattern(prefs,pattern)){
                            unlock()
                        }else{
                            message="That pattern did not match. Try again."
                            canvasKey++
                        }
                    }
                    if(activity.biometricAvailable()){
                        TextButton(onClick={
                            patternVisible=false
                            message="Verifying your fingerprint…"
                            activity.requestBiometric(unlock,{patternVisible=true;message="Use your backup pattern to unlock."},{patternVisible=true;message="Fingerprint unavailable. Use your pattern."})
                        }){Text("Try fingerprint again",color=Accent,fontSize=14.sp)}
                    }
                }
            }
            Text("The app locks when you leave it.",color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=14.dp))
        }
    }
}
@Composable
private fun PatternCanvas(key:Int,onComplete:(List<Int>)->Unit){
    val selected=remember(key){mutableStateListOf<Int>()}
    Canvas(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(20.dp)).background(Color(0xFF0D1220)).pointerInput(key){
        detectDragGestures(
            onDragStart={p->hitDot(p,size.width.toFloat(),size.height.toFloat())?.let{if(!selected.contains(it))selected.add(it)}},
            onDrag={change,_->hitDot(change.position,size.width.toFloat(),size.height.toFloat())?.let{if(!selected.contains(it))selected.add(it)};change.consume()},
            onDragEnd={onComplete(selected.toList())},onDragCancel={selected.clear()}
        )
    }){
        val side=minOf(size.width,size.height);val left=(size.width-side)/2f;val top=(size.height-side)/2f
        val pts=(0..8).map{i->Offset(left+side*(.2f+(i%3)*.3f),top+side*(.2f+(i/3)*.3f))}
        if(selected.size>1){val path=Path();path.moveTo(pts[selected.first()].x,pts[selected.first()].y);selected.drop(1).forEach{path.lineTo(pts[it].x,pts[it].y)};drawPath(path,Accent.copy(alpha=.9f),style=Stroke(width=7.dp.toPx(),cap=StrokeCap.Round))}
        pts.forEachIndexed{i,p->if(selected.contains(i))drawCircle(Cyan.copy(alpha=.55f),22.dp.toPx(),p,style=Stroke(width=2.dp.toPx()));drawCircle(if(selected.contains(i))Accent else Muted.copy(alpha=.7f),if(selected.contains(i))13.dp.toPx() else 9.dp.toPx(),p)}
    }
}
private fun hitDot(position:Offset,width:Float,height:Float):Int?{
    val side=minOf(width,height);val left=(width-side)/2f;val top=(height-side)/2f;var chosen:Int?=null;var best=Float.MAX_VALUE
    for(i in 0..8){val p=Offset(left+side*(.2f+(i%3)*.3f),top+side*(.2f+(i/3)*.3f));val dx=position.x-p.x;val dy=position.y-p.y;val d=dx*dx+dy*dy;if(d<best){best=d;chosen=i}}
    return if(best<(side*.15f)*(side*.15f))chosen else null
}

@Composable
private fun ProjectWorkspace(
    data:AppData,
    progress:Map<String,Progress>,
    ticks:Map<String,Set<String>>,
    saveProgress:(String,Progress)->Unit,
    toggleDaily:(String,String)->Unit,
    prefs:android.content.SharedPreferences,
    restoreData:(String,String)->Unit,
    changePattern:()->Unit,
    onLock:()->Unit
){
    val context=LocalContext.current
    var tab by remember{mutableStateOf("Calendar")}
    var selectedDate by remember{mutableStateOf<String?>(null)}
    val firstPlanDate=data.days.firstOrNull{it.date>=todayString()}?.date?:data.days.firstOrNull()?.date.orEmpty()
    var month by remember{mutableIntStateOf(((firstPlanDate.substringOrNull(5,7)?.toIntOrNull()?:1)-1).coerceIn(0,11))}
    var opened by remember{mutableStateOf<ContentItem?>(null)}

    var fontScale by remember{mutableFloatStateOf(prefs.getFloat("font_scale",1.25f).coerceIn(.9f,1.7f))}
    var fontStyle by remember{mutableStateOf(prefs.getString("font_style","system")?:"system")}
    var motionEnabled by remember{mutableStateOf(prefs.getBoolean("motion_enabled",true))}
    var hapticsEnabled by remember{mutableStateOf(prefs.getBoolean("haptics_enabled",true))}
    var themeStyle by remember{mutableStateOf(prefs.getString("theme_style","midnight")?:"midnight")}
    var weekStart by remember{mutableStateOf(prefs.getString("week_start","monday")?:"monday")}
    var reminderEnabled by remember{mutableStateOf(prefs.getBoolean("daily_reminder_enabled",false))}
    var reminderHour by remember{mutableIntStateOf(prefs.getInt("daily_reminder_hour",19))}
    var reminderMinute by remember{mutableIntStateOf(prefs.getInt("daily_reminder_minute",0))}
    var lockOnBackground by remember{mutableStateOf(prefs.getBoolean("lock_on_background",true))}
    var hidePreviews by remember{mutableStateOf(prefs.getBoolean("hide_screen_previews",true))}
    var backupMessage by remember{mutableStateOf("")}
    val systemDensity=LocalDensity.current

    val exportLauncher=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->
        if(uri!=null){
            try{
                val backup=JSONObject().apply{
                    put("format","project-cypher-backup")
                    put("version",1)
                    put("created_at",System.currentTimeMillis())
                    put("items",prefs.getString("items","[]")?:"[]")
                    put("daily_ticks",prefs.getString("daily_ticks","[]")?:"[]")
                    put("font_scale",fontScale.toDouble())
                    put("font_style",fontStyle)
                    put("motion_enabled",motionEnabled)
                    put("haptics_enabled",hapticsEnabled)
                    put("theme_style",themeStyle)
                    put("week_start",weekStart)
                    put("daily_reminder_enabled",reminderEnabled)
                    put("daily_reminder_hour",reminderHour)
                    put("daily_reminder_minute",reminderMinute)
                    put("lock_on_background",lockOnBackground)
                    put("hide_screen_previews",hidePreviews)
                }
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use{it.write(backup.toString(2))}
                backupMessage="Backup exported successfully."
            }catch(e:Exception){backupMessage="Backup failed: "+(e.message ?: "unable to write file")}
        }
    }
    val importLauncher=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri->
        if(uri!=null){
            try{
                val raw=context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use{it.readText()}
                    ?:throw IllegalStateException("Could not read the selected file.")
                val backup=JSONObject(raw)
                if(backup.optString("format")!="project-cypher-backup")throw IllegalArgumentException("This is not a Project Cypher backup.")
                val itemsJson=backup.optString("items","[]")
                val ticksJson=backup.optString("daily_ticks","[]")
                restoreData(itemsJson,ticksJson)
                fontScale=backup.optDouble("font_scale",1.25).toFloat().coerceIn(.9f,1.7f)
                fontStyle=backup.optString("font_style","system")
                motionEnabled=backup.optBoolean("motion_enabled",true)
                hapticsEnabled=backup.optBoolean("haptics_enabled",true)
                themeStyle=backup.optString("theme_style","midnight")
                weekStart=backup.optString("week_start","monday")
                reminderEnabled=backup.optBoolean("daily_reminder_enabled",false)
                reminderHour=backup.optInt("daily_reminder_hour",19).coerceIn(0,23)
                reminderMinute=backup.optInt("daily_reminder_minute",0).coerceIn(0,59)
                lockOnBackground=backup.optBoolean("lock_on_background",true)
                hidePreviews=backup.optBoolean("hide_screen_previews",true)
                setPalette(themeStyle)
                prefs.edit()
                    .putFloat("font_scale",fontScale).putString("font_style",fontStyle)
                    .putBoolean("motion_enabled",motionEnabled).putBoolean("haptics_enabled",hapticsEnabled)
                    .putString("theme_style",themeStyle).putString("week_start",weekStart)
                    .putBoolean("daily_reminder_enabled",reminderEnabled)
                    .putInt("daily_reminder_hour",reminderHour).putInt("daily_reminder_minute",reminderMinute)
                    .putBoolean("lock_on_background",lockOnBackground)
                    .putBoolean("hide_screen_previews",hidePreviews).apply()
                scheduleDailyReminder(context,reminderEnabled,reminderHour,reminderMinute)
                setScreenPrivacy(context,hidePreviews)
                backupMessage="Backup restored. Your task checkmarks and settings are back."
            }catch(e:Exception){backupMessage="Restore failed: "+(e.message ?: "invalid backup file")}
        }
    }

    MaterialTheme(typography=typographyFor(fontStyle)){
        CompositionLocalProvider(
            LocalDensity provides Density(systemDensity.density,systemDensity.fontScale*fontScale),
            LocalMotionEnabled provides motionEnabled,
            LocalHapticsEnabled provides hapticsEnabled
        ){
            Scaffold(
                containerColor=Color.Transparent,
                bottomBar={
                    NavigationBar(containerColor=Panel.copy(alpha=.98f)){
                        listOf("Calendar","Ethiopian","International","YouTube","Progress","Settings").forEach{name->
                            val icon=when(name){
                                "Calendar"->Icons.Default.CalendarMonth
                                "Ethiopian"->Icons.Default.Flag
                                "International"->Icons.Default.Public
                                "YouTube"->Icons.Default.VideoLibrary
                                "Progress"->Icons.Default.Insights
                                else->Icons.Default.Settings
                            }
                            NavigationBarItem(
                                selected=tab==name,
                                onClick={tab=name},
                                icon={Icon(icon,name)},
                                label={Text(name,fontSize=9.sp,maxLines=1,softWrap=false)},
                                colors=NavigationBarItemDefaults.colors(
                                    selectedIconColor=Accent,
                                    selectedTextColor=Accent,
                                    indicatorColor=Accent.copy(alpha=.18f),
                                    unselectedIconColor=Muted,
                                    unselectedTextColor=Muted
                                )
                            )
                        }
                    }
                }
            ){padding->
                AmbientBackground(motionEnabled){
                    Column(Modifier.fillMaxSize().padding(padding)){
                        AnimatedContent(
                            targetState=tab,
                            modifier=Modifier.weight(1f).fillMaxWidth(),
                            transitionSpec={
                                if(motionEnabled){
                                    fadeIn(tween(320))+slideInHorizontally(tween(320)){it/16} togetherWith fadeOut(tween(180))
                                }else fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                            },
                            label="main-tabs"
                        ){screen->
                            when(screen){
                                "Calendar"->CalendarScreen(
                                    data=data,
                                    progress=progress,
                                    ticks=ticks,
                                    selectedDate=selectedDate,
                                    onSelect={selectedDate=it},
                                    onBack={selectedDate=null},
                                    month=month,
                                    onMonth={month=(month+it+12)%12},
                                    weekStart=weekStart,
                                    toggle=toggleDaily,
                                    openContent={opened=it}
                                )
                                "Ethiopian"->AccountPlanScreen(
                                    data=data,progress=progress,channel="Ethiopian TikTok",
                                    title="Ethiopian content plan",subtitle="Your Amharic adaptation schedule",
                                    accent=Good,openItem={opened=it}
                                )
                                "International"->AccountPlanScreen(
                                    data=data,progress=progress,channel="International TikTok",
                                    title="International content plan",subtitle="365 daily documentary challenges",
                                    accent=Accent,openItem={opened=it}
                                )
                                "YouTube"->AccountPlanScreen(
                                    data=data,progress=progress,channel="YouTube",
                                    title="YouTube content plan",subtitle="Weekly master documentary episodes",
                                    accent=Cyan,openItem={opened=it}
                                )
                                "Progress"->ProgressScreen(data,progress)
                                else->SettingsScreen(
                                    fontScale=fontScale,
                                    fontStyle=fontStyle,
                                    motionEnabled=motionEnabled,
                                    hapticsEnabled=hapticsEnabled,
                                    themeStyle=themeStyle,
                                    weekStart=weekStart,
                                    reminderEnabled=reminderEnabled,
                                    reminderHour=reminderHour,
                                    reminderMinute=reminderMinute,
                                    lockOnBackground=lockOnBackground,
                                    hidePreviews=hidePreviews,
                                    backupMessage=backupMessage,
                                    onFontScale={value->fontScale=value;prefs.edit().putFloat("font_scale",value).apply()},
                                    onFontStyle={value->fontStyle=value;prefs.edit().putString("font_style",value).apply()},
                                    onMotion={value->motionEnabled=value;prefs.edit().putBoolean("motion_enabled",value).apply()},
                                    onHaptics={value->hapticsEnabled=value;prefs.edit().putBoolean("haptics_enabled",value).apply()},
                                    onTheme={value->themeStyle=value;setPalette(value);prefs.edit().putString("theme_style",value).apply()},
                                    onWeekStart={value->weekStart=value;prefs.edit().putString("week_start",value).apply()},
                                    onReminderEnabled={value->
                                        reminderEnabled=value
                                        prefs.edit().putBoolean("daily_reminder_enabled",value).apply()
                                        scheduleDailyReminder(context,value,reminderHour,reminderMinute)
                                    },
                                    onReminderTime={hour,minute->
                                        reminderHour=hour;reminderMinute=minute
                                        prefs.edit().putInt("daily_reminder_hour",hour).putInt("daily_reminder_minute",minute).apply()
                                        scheduleDailyReminder(context,reminderEnabled,hour,minute)
                                    },
                                    onLockOnBackground={value->lockOnBackground=value;prefs.edit().putBoolean("lock_on_background",value).apply()},
                                    onHidePreviews={value->hidePreviews=value;prefs.edit().putBoolean("hide_screen_previews",value).apply();setScreenPrivacy(context,value)},
                                    onLock=onLock,
                                    onChangePattern=changePattern,
                                    onExport={exportLauncher.launch("Project-Cypher-Backup-2027.json")},
                                    onImport={importLauncher.launch(arrayOf("application/json"))},
                                    onResetProgress={restoreData("[]","[]");backupMessage="Progress and task checkmarks have been reset."}
                                )
                            }
                        }
                    }
                }
            }
            opened?.let{item->ItemEditor(item,progress[item.key]?:Progress(),{saveProgress(item.key,it);opened=null},{opened=null})}
        }
    }
}

private fun setScreenPrivacy(context:Context,enabled:Boolean){
    val activity=context as? android.app.Activity ?: return
    if(enabled)activity.window.setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE,android.view.WindowManager.LayoutParams.FLAG_SECURE)
    else activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
}
private fun String.substringOrNull(start:Int,end:Int)=if(length>=end)substring(start,end)else null
@Composable
private fun WorkspaceHeader(onLock:()->Unit){
    val pulse=rememberInfiniteTransition(label="workspace-mark")
    val alpha by pulse.animateFloat(.75f,1f,infiniteRepeatable(tween(2200),RepeatMode.Reverse),label="workspace-mark-alpha")
    Row(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=10.dp),verticalAlignment=Alignment.CenterVertically){
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(Accent.copy(alpha=.22f),Panel2))),contentAlignment=Alignment.Center){Text("C",color=Accent.copy(alpha=alpha),fontSize=25.sp,fontWeight=FontWeight.Black)}
        Spacer(Modifier.width(10.dp));Column{Text("PROJECT CYPHER",color=Accent,fontSize=10.sp,letterSpacing=2.2.sp,fontWeight=FontWeight.Bold);Text("CONTENT WORKSPACE",color=Muted,fontSize=9.sp,letterSpacing=1.5.sp)}
        Spacer(Modifier.weight(1f));Text("2027",color=Color.White,fontWeight=FontWeight.Bold,fontSize=13.sp);IconButton(onClick=onLock){Icon(Icons.Default.Lock,contentDescription="Lock app",tint=Muted)}
    }
}
@Composable
private fun HomeScreen(data:AppData,progress:Map<String,Progress>,date:String,open:(ContentItem)->Unit){
    val day=data.days.firstOrNull{it.date==date}?:data.days.firstOrNull()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=20.dp)){
        item{Text("Your year, in motion",color=Muted,fontSize=12.sp);Text(day?.date?:"2027",color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Bold);Text("Day "+(day?.day?:"001")+" · "+day?.weekday.orEmpty()+" · "+day?.month.orEmpty(),color=Muted,fontSize=12.sp)}
        item{Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(17.dp)){Text("This month's focus",color=Muted,fontSize=12.sp);Text(day?.mission?:"Break the Silence",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.SemiBold);Text("One year of real attempts and honest progress.",color=Muted,fontSize=12.sp)}}}
        item{BriefCard("International TikTok · "+day?.day.orEmpty(),day?.challenge.orEmpty(),day?.hook.orEmpty(),Accent){data.items.firstOrNull{it.channel=="International TikTok"&&it.date==date}?.let(open)}}
        item{BriefCard("YouTube story",day?.youtubeTitle.orEmpty(),day?.youtubeAction.orEmpty(),Cyan){data.items.firstOrNull{it.channel=="YouTube"&&it.date==date}?.let(open)}}
        item{BriefCard("Ethiopian TikTok",day?.ethiopianTopic?.takeIf{it.isNotBlank()}?:"No scheduled post today",day?.ethiopianAction.orEmpty(),Good){data.items.firstOrNull{it.channel=="Ethiopian TikTok"&&it.date==date}?.let(open)}}
        item{BriefCard("Fitness & memory bank","Capture real life, not extra workouts",day?.fitness.orEmpty(),Muted){}}
        item{Text("Channel progress",color=Muted,fontSize=12.sp);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){ProgressTile("YouTube",data.items.filter{it.channel=="YouTube"},progress,Modifier.weight(1f));ProgressTile("International",data.items.filter{it.channel=="International TikTok"},progress,Modifier.weight(1f));ProgressTile("Ethiopian",data.items.filter{it.channel=="Ethiopian TikTok"},progress,Modifier.weight(1f))}}
    }
}
@Composable
private fun BriefCard(label:String,title:String,detail:String,color:Color,click:()->Unit){
    Card(Modifier.fillMaxWidth().animateContentSize().clickable{click()},colors=CardDefaults.cardColors(containerColor=Panel.copy(alpha=.96f)),shape=RoundedCornerShape(18.dp)){
        Column(Modifier.padding(horizontal=16.dp,vertical=17.dp)){Text(label,color=Muted,fontSize=11.sp,fontWeight=FontWeight.Medium);Spacer(Modifier.height(7.dp));Text(title.ifBlank{"No content scheduled"},color=Color.White,fontSize=16.sp,fontWeight=FontWeight.SemiBold);if(detail.isNotBlank()){Spacer(Modifier.height(5.dp));Text(detail,color=Muted,fontSize=12.sp,lineHeight=17.sp,maxLines=2,overflow=TextOverflow.Ellipsis)}}
    }
}
@Composable
private fun ProgressTile(label:String,items:List<ContentItem>,progress:Map<String,Progress>,modifier:Modifier){
    val done=items.count{progress[it.key]?.status=="Published"};val fraction=if(items.isEmpty())0f else done.toFloat()/items.size;val animated by animateFloatAsState(fraction,tween(650),label="progress")
    Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel2),shape=RoundedCornerShape(14.dp)){Column(Modifier.padding(9.dp)){Text(label,color=Muted,fontSize=9.sp,maxLines=1);Text(done.toString()+" / "+items.size,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold);LinearProgressIndicator(progress={animated},modifier=Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),color=Accent,trackColor=Bg)}}
}

@Composable
private fun CalendarScreen(
    data:AppData,
    progress:Map<String,Progress>,
    ticks:Map<String,Set<String>>,
    selectedDate:String?,
    onSelect:(String)->Unit,
    onBack:()->Unit,
    month:Int,
    onMonth:(Int)->Unit,
    weekStart:String,
    toggle:(String,String)->Unit,
    openContent:(ContentItem)->Unit
){
    AnimatedContent(
        targetState=selectedDate,
        transitionSpec={
            if(targetState==null){
                fadeIn(tween(260))+slideInHorizontally(tween(260)){ -it/12 } togetherWith fadeOut(tween(170))
            }else{
                fadeIn(tween(300))+slideInHorizontally(tween(300)){ it/10 } togetherWith fadeOut(tween(170))
            }
        },
        label="calendar-to-day"
    ){date->
        if(date==null){
            MonthCalendarView(data,ticks,month,weekStart,onMonth,onSelect)
        }else{
            val day=data.days.firstOrNull{it.date==date}
            if(day==null){
                Column(Modifier.fillMaxSize().padding(22.dp)){
                    TextButton(onClick=onBack){Icon(Icons.Default.ArrowBack,null);Text("Calendar")}
                    Text("No plan was found for this date.",color=Muted,fontSize=16.sp)
                }
            }else{
                DayDetailView(day,data,progress,ticks[date].orEmpty(),onBack,toggle,openContent)
            }
        }
    }
}

@Composable
private fun MonthCalendarView(
    data:AppData,
    ticks:Map<String,Set<String>>,
    month:Int,
    weekStart:String,
    onMonth:(Int)->Unit,
    onSelect:(String)->Unit
){
    val firstDay=if(weekStart=="sunday")Calendar.SUNDAY else Calendar.MONDAY
    val labels=if(weekStart=="sunday")listOf("S","M","T","W","T","F","S") else listOf("M","T","W","T","F","S","S")
    Column(Modifier.fillMaxSize().padding(horizontal=14.dp,vertical=8.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.padding(bottom=10.dp)){
            Column(Modifier.weight(1f)){
                Text("PROJECT CYPHER  /  2027",color=Muted,fontSize=11.sp,letterSpacing=1.6.sp,fontWeight=FontWeight.SemiBold)
                Text("Calendar",color=Color.White,fontSize=31.sp,fontWeight=FontWeight.Bold)
            }
            IconButton(onClick={onMonth(-1)}){Text("‹",color=Accent,fontSize=32.sp)}
            Text(Months[month],color=Color.White,fontSize=16.sp,fontWeight=FontWeight.SemiBold)
            IconButton(onClick={onMonth(1)}){Text("›",color=Accent,fontSize=32.sp)}
        }
        Row(Modifier.fillMaxWidth().padding(bottom=7.dp)){
            labels.forEach{label->
                Text(label,color=Muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f),textAlign=TextAlign.Center)
            }
        }
        AnimatedContent(
            targetState=month,
            modifier=Modifier.weight(1f).fillMaxWidth(),
            transitionSpec={fadeIn(tween(240))+slideInHorizontally(tween(240)){it/18} togetherWith fadeOut(tween(140))},
            label="month-grid"
        ){shownMonth->
            val shownCalendar=Calendar.getInstance().apply{clear();set(2027,shownMonth,1)}
            val shownCount=shownCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            val shownOffset=(shownCalendar.get(Calendar.DAY_OF_WEEK)-firstDay+7)%7
            val shownRaw=List(shownOffset){0}+List(shownCount){it+1}
            val shownCells=shownRaw+List((7-shownRaw.size%7)%7){0}
            Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(6.dp)){
                shownCells.chunked(7).forEach{week->
                    Row(Modifier.fillMaxWidth().weight(1f),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        week.forEach{number->
                            if(number==0){
                                Box(Modifier.weight(1f).fillMaxHeight())
                            }else{
                                val date=String.format(Locale.US,"2027-%02d-%02d",shownMonth+1,number)
                                val completed=ticks[date].orEmpty().isNotEmpty()
                                val hasPlan=data.days.any{it.date==date}
                                val scale by animateFloatAsState(
                                    if(completed && LocalMotionEnabled.current)1.025f else 1f,
                                    animationSpec=spring(dampingRatio=Spring.DampingRatioMediumBouncy,stiffness=Spring.StiffnessLow),
                                    label="day-tile-scale-$date"
                                )
                                Surface(
                                    modifier=Modifier.weight(1f).fillMaxHeight()
                                        .graphicsLayer{scaleX=scale;scaleY=scale}
                                        .clickable(enabled=hasPlan){onSelect(date)},
                                    shape=RoundedCornerShape(16.dp),
                                    color=if(completed)Accent.copy(alpha=.18f)else Panel,
                                    border=androidx.compose.foundation.BorderStroke(
                                        if(completed)1.5.dp else 1.dp,
                                        if(completed)Accent.copy(alpha=.55f)else Color.White.copy(alpha=.045f)
                                    )
                                ){
                                    Box(contentAlignment=Alignment.Center){
                                        if(hasPlan){
                                            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
                                                Text(number.toString(),color=Color.White,fontSize=17.sp,fontWeight=if(completed)FontWeight.Bold else FontWeight.Medium)
                                                if(completed){
                                                    Spacer(Modifier.height(5.dp))
                                                    Box(Modifier.size(5.dp).clip(CircleShape).background(Good))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Text("Select a day to open its complete plan.",color=Muted,fontSize=12.sp,modifier=Modifier.align(Alignment.CenterHorizontally).padding(top=8.dp))
    }
}
@Composable
private fun DayDetailView(
    day:DayBrief,
    data:AppData,
    progress:Map<String,Progress>,
    checked:Set<String>,
    onBack:()->Unit,
    toggle:(String,String)->Unit,
    openContent:(ContentItem)->Unit
){
    val tasks=tasksFor(day,data)
    val complete=tasks.count{checked.contains(it.id)}
    val animated by animateFloatAsState(
        targetValue=if(tasks.isEmpty())0f else complete.toFloat()/tasks.size,
        animationSpec=tween(650),
        label="selected-day-progress"
    )
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal=18.dp),
        verticalArrangement=Arrangement.spacedBy(10.dp),
        contentPadding=PaddingValues(bottom=26.dp)
    ){
        item{
            Row(verticalAlignment=Alignment.CenterVertically){
                IconButton(onClick=onBack){Icon(Icons.Default.ArrowBack,contentDescription="Back to calendar",tint=Accent)}
                Column(Modifier.weight(1f)){
                    Text(day.date,color=Muted,fontSize=12.sp,fontWeight=FontWeight.Medium)
                    Text("Day ${day.day} · ${day.weekday}",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                }
                Surface(color=Panel2,shape=RoundedCornerShape(12.dp)){
                    Text("$complete/${tasks.size}",color=Good,fontSize=14.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(horizontal=13.dp,vertical=9.dp))
                }
            }
        }
        item{
            Card(
                modifier=Modifier.fillMaxWidth(),
                shape=RoundedCornerShape(24.dp),
                colors=CardDefaults.cardColors(containerColor=Panel)
            ){
                Column(Modifier.padding(18.dp)){
                    Text(day.challenge,color=Color.White,fontSize=21.sp,fontWeight=FontWeight.SemiBold,lineHeight=28.sp)
                    if(day.hook.isNotBlank()){
                        Spacer(Modifier.height(7.dp))
                        Text(day.hook,color=Muted,fontSize=13.sp,lineHeight=19.sp)
                    }
                    if(day.mission.isNotBlank()){
                        Spacer(Modifier.height(8.dp))
                        Text(day.mission,color=Accent,fontSize=13.sp,fontWeight=FontWeight.Medium)
                    }
                    Spacer(Modifier.height(15.dp))
                    LinearProgressIndicator(
                        progress={animated},
                        modifier=Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color=Good,
                        trackColor=Panel2
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        if(complete==tasks.size && tasks.isNotEmpty())"Everything for this day is checked off."
                        else "Mark each task when it is complete.",
                        color=Muted,fontSize=12.sp
                    )
                }
            }
        }
        item{Text("Today's tasks",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=6.dp))}
        items(tasks,key={day.date+":"+it.id}){task->
            DailyTaskInstructionCard(task,checked.contains(task.id)){toggle(day.date,task.id)}
        }
        val content=data.items.filter{it.date==day.date}
        if(content.isNotEmpty()){
            item{Text("Content briefs",color=Color.White,fontSize=19.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=8.dp))}
            items(content,key={it.key}){item->
                ContentPreview(item,progress[item.key]?:Progress()){openContent(item)}
            }
        }
    }
}

@Composable
private fun DailyTaskInstructionCard(task:DailyTask,checked:Boolean,onToggle:()->Unit){
    val haptic=LocalHapticFeedback.current
    val hapticsEnabled=LocalHapticsEnabled.current
    Card(
        modifier=Modifier.fillMaxWidth().animateContentSize(),
        colors=CardDefaults.cardColors(containerColor=if(checked)Panel2 else Panel),
        shape=RoundedCornerShape(20.dp),
        border=androidx.compose.foundation.BorderStroke(
            1.dp,
            if(checked)Good.copy(alpha=.35f) else Color.White.copy(alpha=.045f)
        )
    ){
        Column(Modifier.padding(16.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                Checkbox(
                    checked=checked,
                    onCheckedChange={
                        if(hapticsEnabled)haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggle()
                    },
                    colors=CheckboxDefaults.colors(checkedColor=Good,uncheckedColor=Muted,checkmarkColor=Bg)
                )
                Spacer(Modifier.width(7.dp))
                Text(task.title,color=if(checked)Good else Color.White,fontSize=16.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
                if(checked)Icon(Icons.Default.CheckCircle,contentDescription="Completed",tint=Good)
            }
            Spacer(Modifier.height(8.dp))
            InstructionSection("ASSIGNED TASK",task.original)
            Spacer(Modifier.height(10.dp))
            InstructionSection("WHAT TO DO",task.what)
            Spacer(Modifier.height(10.dp))
            InstructionSection("HOW TO DO IT",task.how)
            Spacer(Modifier.height(10.dp))
            Surface(color=Good.copy(alpha=.09f),shape=RoundedCornerShape(13.dp)){
                Column(Modifier.fillMaxWidth().padding(12.dp)){
                    Text("EXPECTED RESULT",color=Good,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=.8.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(task.result,color=Color.White,fontSize=13.sp,lineHeight=19.sp)
                }
            }
        }
    }
}

@Composable
private fun InstructionSection(label:String,body:String){
    Column{
        Text(label,color=Muted,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=.8.sp)
        Spacer(Modifier.height(4.dp))
        Text(body,color=Color.White.copy(alpha=.92f),fontSize=14.sp,lineHeight=20.sp)
    }
}

@Composable
private fun ContentPreview(item:ContentItem,p:Progress,open:()->Unit){
    Card(
        Modifier.fillMaxWidth().clickable{open()},
        colors=CardDefaults.cardColors(containerColor=Panel2),
        shape=RoundedCornerShape(16.dp)
    ){
        Column(Modifier.padding(14.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                Text(item.channel,color=Accent,fontSize=12.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.weight(1f))
                Text(p.status,color=if(p.status=="Published")Good else Muted,fontSize=11.sp)
            }
            Spacer(Modifier.height(5.dp))
            Text(item.title,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
            if(item.hook.isNotBlank())Text(item.hook,color=Muted,fontSize=12.sp,lineHeight=17.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
            Text("Open full brief  →",color=Accent,fontSize=12.sp,modifier=Modifier.padding(top=7.dp))
        }
    }
}

@Composable
private fun ChannelScreen(data:AppData,progress:Map<String,Progress>,channel:String,select:(String)->Unit,open:(ContentItem)->Unit){
    Column(Modifier.fillMaxSize().padding(horizontal=18.dp)){
        Text("Publishing channels",color=Muted,fontSize=12.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(4.dp),modifier=Modifier.padding(vertical=8.dp)){Channels.forEach{name->FilterChip(selected=channel==name,onClick={select(name)},label={Text(when(name){"International TikTok"->"International";"Ethiopian TikTok"->"Ethiopian";else->"YouTube"},fontSize=9.sp)})}}
        val rows=data.items.filter{it.channel==channel};Text(rows.size.toString()+" planned items",color=Muted,fontSize=11.sp,modifier=Modifier.padding(bottom=6.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(bottom=18.dp)){items(rows){item->ContentCard(item,progress[item.key]?:Progress()){open(item)}}}
    }
}
@Composable
private fun LibraryScreen(data:AppData,progress:Map<String,Progress>,query:String,setQuery:(String)->Unit,open:(ContentItem)->Unit){
    Column(Modifier.fillMaxSize().padding(horizontal=18.dp)){
        Text("Content library",color=Muted,fontSize=12.sp)
        OutlinedTextField(value=query,onValueChange=setQuery,modifier=Modifier.fillMaxWidth(),label={Text("Search titles, hooks and prompts")},singleLine=true)
        val found=data.items.filter{item->query.isBlank()||listOf(item.title,item.hook,item.brief,item.production,item.channel,item.date,item.label).any{it.contains(query,true)}}
        Text(found.size.toString()+" results",color=Muted,fontSize=11.sp,modifier=Modifier.padding(vertical=7.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(bottom=18.dp)){items(found){item->ContentCard(item,progress[item.key]?:Progress()){open(item)}}}
    }
}
@Composable
private fun ContentCard(item:ContentItem,p:Progress,open:()->Unit){
    Card(Modifier.fillMaxWidth().clickable{open()},colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(14.dp)){
        Column(Modifier.padding(12.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(item.channel,color=Muted,fontSize=10.sp,modifier=Modifier.weight(1f));Text(p.status,color=if(p.status=="Published")Good else Muted,fontSize=9.sp)};Text(item.title,color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold);if(item.hook.isNotBlank())Text(item.hook,color=Muted,fontSize=12.sp,lineHeight=16.sp,maxLines=2,overflow=TextOverflow.Ellipsis);Text(item.date,color=Muted,fontSize=10.sp,modifier=Modifier.padding(top=6.dp))}
    }
}
@Composable
private fun AccountPlanScreen(
    data:AppData,
    progress:Map<String,Progress>,
    channel:String,
    title:String,
    subtitle:String,
    accent:Color,
    openItem:(ContentItem)->Unit
){
    var query by remember(channel){mutableStateOf("")}
    var statusFilter by remember(channel){mutableStateOf("All")}
    val allItems=data.items.filter{it.channel==channel}.sortedBy{it.date}
    val visible=allItems.filter{item->
        val p=progress[item.key]?:Progress()
        val matchesStatus=statusFilter=="All" || p.status==statusFilter
        val matchesQuery=query.isBlank() || listOf(item.title,item.hook,item.brief,item.production,item.date,item.label).any{it.contains(query,true)}
        matchesStatus&&matchesQuery
    }
    val published=allItems.count{progress[it.key]?.status=="Published"}
    val fraction=if(allItems.isEmpty())0f else published.toFloat()/allItems.size
    val animated by animateFloatAsState(fraction,tween(700),label="plan-progress-$channel")
    val grouped=visible.groupBy{it.date.take(7)}
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal=16.dp),
        verticalArrangement=Arrangement.spacedBy(9.dp),
        contentPadding=PaddingValues(top=12.dp,bottom=24.dp)
    ){
        item{
            Column(Modifier.fillMaxWidth().padding(bottom=5.dp)){
                Text("PROJECT CYPHER  /  2027",color=Muted,fontSize=11.sp,letterSpacing=1.5.sp,fontWeight=FontWeight.SemiBold)
                Text(title,color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Bold)
                Text(subtitle,color=Muted,fontSize=13.sp)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){
                        Text(published.toString()+" / "+allItems.size+" published",color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                        Text((allItems.size-published).toString()+" remaining in the plan",color=Muted,fontSize=11.sp)
                    }
                    Text(((fraction*100).toInt()).toString()+"%",color=accent,fontSize=20.sp,fontWeight=FontWeight.Bold)
                }
                LinearProgressIndicator(progress={animated},modifier=Modifier.fillMaxWidth().padding(top=6.dp).height(6.dp).clip(CircleShape),color=accent,trackColor=Panel2)
            }
        }
        item{
            OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Search this content plan")},leadingIcon={Icon(Icons.Default.Search,contentDescription=null)})
        }
        item{
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){
                listOf("All","Planned","In Progress","Recorded","Edited / Ready","Published","Skipped").forEach{status->
                    FilterChip(selected=statusFilter==status,onClick={statusFilter=status},label={Text(status,fontSize=11.sp)})
                }
            }
        }
        item{Text(visible.size.toString()+" items",color=Muted,fontSize=12.sp)}
        grouped.forEach{(monthKey,monthItems)->
            item(key="section:"+channel+":"+monthKey){
                Text(monthKeyToTitle(monthKey),color=accent,fontSize=16.sp,fontWeight=FontWeight.SemiBold,modifier=Modifier.padding(top=8.dp,bottom=2.dp))
            }
            items(monthItems,key={it.key}){item->
                ContentCard(item,progress[item.key]?:Progress()){openItem(item)}
            }
        }
        if(visible.isEmpty()){
            item{
                Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)){
                    Text("No items match this search or status filter.",color=Muted,fontSize=14.sp,modifier=Modifier.fillMaxWidth().padding(18.dp))
                }
            }
        }
    }
}

private fun monthKeyToTitle(key:String):String{
    val month=key.substringOrNull(5,7)?.toIntOrNull()?.minus(1)
    return if(month!=null && month in 0..11)Months[month]+" 2027" else key
}

@Composable
private fun SettingsScreen(
    fontScale:Float,
    fontStyle:String,
    motionEnabled:Boolean,
    hapticsEnabled:Boolean,
    themeStyle:String,
    weekStart:String,
    reminderEnabled:Boolean,
    reminderHour:Int,
    reminderMinute:Int,
    lockOnBackground:Boolean,
    hidePreviews:Boolean,
    backupMessage:String,
    onFontScale:(Float)->Unit,
    onFontStyle:(String)->Unit,
    onMotion:(Boolean)->Unit,
    onHaptics:(Boolean)->Unit,
    onTheme:(String)->Unit,
    onWeekStart:(String)->Unit,
    onReminderEnabled:(Boolean)->Unit,
    onReminderTime:(Int,Int)->Unit,
    onLockOnBackground:(Boolean)->Unit,
    onHidePreviews:(Boolean)->Unit,
    onLock:()->Unit,
    onChangePattern:()->Unit,
    onExport:()->Unit,
    onImport:()->Unit,
    onResetProgress:()->Unit
){
    val context=LocalContext.current
    var showResetDialog by remember{mutableStateOf(false)}
    var showPatternDialog by remember{mutableStateOf(false)}
    var reminderPermissionMessage by remember{mutableStateOf("")}
    val permissionLauncher=rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ){granted->
        if(granted){
            onReminderEnabled(true)
            reminderPermissionMessage=""
        }else{
            onReminderEnabled(false)
            reminderPermissionMessage="Notifications are disabled. Allow them in Android app settings to use reminders."
        }
    }
    val fontChoices=listOf(
        "system" to "Phone default",
        "sans" to "Sans",
        "serif" to "Serif",
        "mono" to "Mono",
        "cursive" to "Cursive"
    )
    val themeChoices=listOf(
        "midnight" to "Midnight",
        "graphite" to "Graphite",
        "aurora" to "Aurora"
    )
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal=18.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp),
        contentPadding=PaddingValues(bottom=28.dp)
    ){
        item{
            Text("Make the workspace yours",color=Muted,fontSize=14.sp)
            Text("Settings",color=Color.White,fontSize=32.sp,fontWeight=FontWeight.Bold)
            Text("Personalize how Project Cypher looks, behaves and protects your work.",color=Muted,fontSize=13.sp,lineHeight=19.sp)
        }
        item{
            SettingsCard("Appearance","Theme, colors and typography",Icons.Default.Palette){
                Text("Color theme",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    themeChoices.forEach{(id,label)->
                        FilterChip(
                            selected=themeStyle==id,
                            onClick={onTheme(id)},
                            label={Text(label,fontSize=12.sp)}
                        )
                    }
                }
                Divider(Modifier.padding(vertical=12.dp),color=Panel2)
                Row(verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){
                        Text("Text size",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.SemiBold)
                        Text("Applies throughout the app.",color=Muted,fontSize=12.sp)
                    }
                    Text(String.format(Locale.US,"%.0f%%",fontScale*100f),color=Accent,fontSize=17.sp,fontWeight=FontWeight.Bold)
                }
                Slider(
                    value=fontScale,
                    onValueChange=onFontScale,
                    valueRange=.9f..1.7f,
                    steps=7,
                    colors=SliderDefaults.colors(thumbColor=Accent,activeTrackColor=Accent,inactiveTrackColor=Panel2)
                )
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                    Text("Compact",color=Muted,fontSize=11.sp)
                    Text("Large",color=Muted,fontSize=11.sp)
                    Text("Extra large",color=Muted,fontSize=11.sp)
                }
                Surface(color=Panel2,shape=RoundedCornerShape(14.dp),modifier=Modifier.fillMaxWidth().padding(top=8.dp)){
                    Column(Modifier.padding(13.dp)){
                        Text("Aa  Preview text",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.SemiBold)
                        Text("Today's plan · your progress · next step",color=Muted,fontSize=14.sp)
                    }
                }
                Divider(Modifier.padding(vertical=12.dp),color=Panel2)
                Text("Font style",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
                Text("Phone default follows your Samsung system font.",color=Muted,fontSize=12.sp)
                Spacer(Modifier.height(7.dp))
                fontChoices.chunked(3).forEach{row->
                    Row(horizontalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.fillMaxWidth()){
                        row.forEach{(id,label)->
                            FilterChip(
                                selected=fontStyle==id,
                                onClick={onFontStyle(id)},
                                label={Text(label,fontSize=11.sp)},
                                modifier=Modifier.weight(1f)
                            )
                        }
                        repeat(3-row.size){Spacer(Modifier.weight(1f))}
                    }
                }
            }
        }
        item{
            SettingsCard("Experience","Calendar preferences and feedback",Icons.Default.CalendarMonth){
                Text("Week starts on",color=Color.White,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.padding(top=7.dp)){
                    FilterChip(selected=weekStart=="monday",onClick={onWeekStart("monday")},label={Text("Monday")})
                    FilterChip(selected=weekStart=="sunday",onClick={onWeekStart("sunday")},label={Text("Sunday")})
                }
                Divider(Modifier.padding(vertical=11.dp),color=Panel2)
                SettingSwitchRow(
                    title="Animations",
                    description="Smooth page transitions, calendar movement and progress feedback.",
                    checked=motionEnabled,
                    onChecked=onMotion
                )
                Divider(Modifier.padding(vertical=8.dp),color=Panel2)
                SettingSwitchRow(
                    title="Haptic feedback",
                    description="A light vibration when you complete a task.",
                    checked=hapticsEnabled,
                    onChecked=onHaptics
                )
            }
        }
        item{
            SettingsCard("Reminders","A gentle nudge for your daily plan",Icons.Default.Notifications){
                SettingSwitchRow(
                    title="Daily reminder",
                    description="Receive one notification at the time you choose.",
                    checked=reminderEnabled,
                    onChecked={enabled->
                        if(enabled && Build.VERSION.SDK_INT>=33 &&
                            ContextCompat.checkSelfPermission(context,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED
                        ){
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }else{
                            onReminderEnabled(enabled)
                            reminderPermissionMessage=""
                        }
                    }
                )
                Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().padding(top=8.dp)){
                    Column(Modifier.weight(1f)){
                        Text("Reminder time",color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
                        Text("Uses your phone's local time.",color=Muted,fontSize=12.sp)
                    }
                    OutlinedButton(onClick={
                        TimePickerDialog(
                            context,
                            {_,hour,minute->onReminderTime(hour,minute)},
                            reminderHour,
                            reminderMinute,
                            false
                        ).show()
                    }){
                        Text(String.format(Locale.US,"%02d:%02d",reminderHour,reminderMinute),fontSize=15.sp)
                    }
                }
                if(reminderPermissionMessage.isNotBlank()){
                    Text(reminderPermissionMessage,color=Muted,fontSize=12.sp,modifier=Modifier.padding(top=7.dp))
                }
            }
        }
        item{
            SettingsCard("Privacy & security","Control how your workspace is protected",Icons.Default.Lock){
                Text("Fingerprint is requested automatically when supported. Your saved pattern is the fallback.",color=Muted,fontSize=13.sp,lineHeight=19.sp)
                Divider(Modifier.padding(vertical=10.dp),color=Panel2)
                SettingSwitchRow(
                    title="Lock when leaving the app",
                    description="Require fingerprint or your backup pattern after you leave Project Cypher.",
                    checked=lockOnBackground,
                    onChecked=onLockOnBackground
                )
                Divider(Modifier.padding(vertical=8.dp),color=Panel2)
                SettingSwitchRow(
                    title="Hide app previews and screenshots",
                    description="Prevents screenshots and hides the app content in recent-app previews.",
                    checked=hidePreviews,
                    onChecked=onHidePreviews
                )
                OutlinedButton(onClick={showPatternDialog=true},modifier=Modifier.fillMaxWidth().padding(top=10.dp)){
                    Text("Change backup pattern")
                }
                Button(onClick=onLock,modifier=Modifier.fillMaxWidth().padding(top=5.dp),colors=ButtonDefaults.buttonColors(containerColor=Accent,contentColor=Bg)){
                    Icon(Icons.Default.Lock,contentDescription=null)
                    Spacer(Modifier.width(8.dp))
                    Text("Lock app now")
                }
            }
        }
        item{
            SettingsCard("Data & backup","Keep your progress safe when changing devices",Icons.Default.Backup){
                Text("Export your task checkmarks, publishing statuses, notes and app preferences. Your fingerprint and pattern credentials are never included.",color=Muted,fontSize=13.sp,lineHeight=19.sp)
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth().padding(top=10.dp)){
                    OutlinedButton(onClick=onExport,modifier=Modifier.weight(1f)){
                        Icon(Icons.Default.Backup,contentDescription=null)
                        Spacer(Modifier.width(5.dp))
                        Text("Export")
                    }
                    OutlinedButton(onClick=onImport,modifier=Modifier.weight(1f)){
                        Text("Restore")
                    }
                }
                if(backupMessage.isNotBlank()){
                    Text(backupMessage,color=if(backupMessage.contains("successfully")||backupMessage.contains("restored"))Good else Muted,fontSize=12.sp,modifier=Modifier.padding(top=8.dp))
                }
                TextButton(onClick={showResetDialog=true},modifier=Modifier.align(Alignment.End)){
                    Text("Reset progress and checkmarks",color=Muted,fontSize=12.sp)
                }
            }
        }
        item{
            SettingsCard("About Project Cypher","App information and privacy",Icons.Default.Info){
                SettingInfoRow("Version","1.5.0")
                SettingInfoRow("Plan","Project Cypher · 2027")
                SettingInfoRow("Storage","On this device")
                Divider(Modifier.padding(vertical=8.dp),color=Panel2)
                Text("Your plans, checkmarks and progress are stored locally on this phone. Nothing is uploaded unless you choose to export and share a backup.",color=Muted,fontSize=12.sp,lineHeight=18.sp)
            }
        }
    }

    if(showResetDialog){
        AlertDialog(
            onDismissRequest={showResetDialog=false},
            title={Text("Reset your progress?")},
            text={Text("This clears publishing statuses, notes and daily checkmarks on this phone. It does not change the 2027 plan or your app lock.")},
            confirmButton={TextButton(onClick={onResetProgress;showResetDialog=false}){Text("Reset",color=Color(0xFFE59A9A))}},
            dismissButton={TextButton(onClick={showResetDialog=false}){Text("Cancel")}},
            containerColor=Panel
        )
    }
    if(showPatternDialog){
        AlertDialog(
            onDismissRequest={showPatternDialog=false},
            title={Text("Change backup pattern?")},
            text={Text("You will create a new pattern now. Fingerprint will continue to be requested automatically after setup.")},
            confirmButton={TextButton(onClick={onChangePattern;showPatternDialog=false}){Text("Continue",color=Accent)}},
            dismissButton={TextButton(onClick={showPatternDialog=false}){Text("Cancel")}},
            containerColor=Panel
        )
    }
}

@Composable
private fun SettingsCard(title:String,subtitle:String,icon:androidx.compose.ui.graphics.vector.ImageVector,content:@Composable ColumnScope.()->Unit){
    Card(
        colors=CardDefaults.cardColors(containerColor=Panel),
        shape=RoundedCornerShape(22.dp),
        border=androidx.compose.foundation.BorderStroke(1.dp,Color.White.copy(alpha=.035f))
    ){
        Column(Modifier.fillMaxWidth().padding(17.dp)){
            Row(verticalAlignment=Alignment.CenterVertically){
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Accent.copy(alpha=.13f)),contentAlignment=Alignment.Center){
                    Icon(icon,contentDescription=null,tint=Accent)
                }
                Spacer(Modifier.width(11.dp))
                Column{
                    Text(title,color=Color.White,fontSize=17.sp,fontWeight=FontWeight.SemiBold)
                    Text(subtitle,color=Muted,fontSize=12.sp)
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(title:String,description:String,checked:Boolean,onChecked:(Boolean)->Unit){
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth()){
        Column(Modifier.weight(1f).padding(end=9.dp)){
            Text(title,color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
            Text(description,color=Muted,fontSize=12.sp,lineHeight=17.sp)
        }
        Switch(checked=checked,onCheckedChange=onChecked)
    }
}

@Composable
private fun SettingInfoRow(label:String,value:String){
    Row(Modifier.fillMaxWidth().padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically){
        Text(label,color=Muted,fontSize=13.sp,modifier=Modifier.weight(1f))
        Text(value,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Medium)
    }
}

@Composable
private fun ProgressScreen(data:AppData,progress:Map<String,Progress>){
    LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(11.dp),contentPadding=PaddingValues(bottom=20.dp)){
        item{Text("A clear view of what you've completed",color=Muted,fontSize=12.sp);Text("Your progress",color=Color.White,fontSize=25.sp,fontWeight=FontWeight.SemiBold);Text("Only information you enter is counted.",color=Muted,fontSize=12.sp)}
        items(Channels){channel->
            val rows=data.items.filter{it.channel==channel};val published=rows.count{progress[it.key]?.status=="Published"};val recorded=rows.count{progress[it.key]?.status in listOf("Recorded","Edited / Ready")};val views=rows.mapNotNull{progress[it.key]?.views?.toLongOrNull()}.sum();val animated by animateFloatAsState(if(rows.isEmpty())0f else published.toFloat()/rows.size,tween(700),label="insight")
            Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(15.dp)){Column(Modifier.padding(14.dp)){Text(channel,color=Accent,fontWeight=FontWeight.Bold);Text(published.toString()+" published · "+recorded+" recorded/edited · "+rows.size+" planned",color=Color.White,fontSize=12.sp);LinearProgressIndicator(progress={animated},modifier=Modifier.fillMaxWidth().padding(top=7.dp).height(6.dp).clip(CircleShape),color=Good,trackColor=Panel2);Text("Entered views: "+views,color=Muted,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))}}
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemEditor(item:ContentItem,initial:Progress,save:(Progress)->Unit,close:()->Unit){
    var status by remember(item.key){mutableStateOf(initial.status)};var notes by remember(item.key){mutableStateOf(initial.notes)};var url by remember(item.key){mutableStateOf(initial.url)};var views by remember(item.key){mutableStateOf(initial.views)};var expanded by remember{mutableStateOf(false)}
    AlertDialog(onDismissRequest=close,confirmButton={TextButton(onClick={save(Progress(status,notes,url,views))}){Text("Save",color=Accent)}},dismissButton={TextButton(onClick=close){Text("Close",color=Muted)}},title={Text(item.title,color=Color.White,fontWeight=FontWeight.Bold)},text={
        Column(Modifier.heightIn(max=520.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(item.channel+" · "+item.date+" · "+item.label,color=Accent,fontSize=10.sp)
            if(item.hook.isNotBlank())Text(item.hook,color=Muted,fontSize=12.sp)
            if(item.brief.isNotBlank())Text(item.brief,color=Color.White,fontSize=12.sp)
            if(item.production.isNotBlank())Text(item.production,color=Muted,fontSize=11.sp)
            Box{OutlinedButton(onClick={expanded=true}){Text("Status: "+status)};DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}){Statuses.forEach{value->DropdownMenuItem(text={Text(value)},onClick={status=value;expanded=false})}}}
            OutlinedTextField(value=notes,onValueChange={notes=it},label={Text("Your notes")},minLines=2)
            OutlinedTextField(value=url,onValueChange={url=it},label={Text("Published URL")},singleLine=true)
            OutlinedTextField(value=views,onValueChange={views=it.filter{c->c.isDigit()}},label={Text("Views (optional)")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
        }
    },containerColor=Panel,titleContentColor=Color.White,textContentColor=Muted)
}

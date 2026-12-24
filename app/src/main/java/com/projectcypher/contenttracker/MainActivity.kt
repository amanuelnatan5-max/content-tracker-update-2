package com.projectcypher.contenttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

private val Bg = Color(0xFF090B11)
private val Panel = Color(0xFF151A25)
private val Panel2 = Color(0xFF202838)
private val Accent = Color(0xFF9B8CFF)
private val Cyan = Color(0xFF64D9E8)
private val Muted = Color(0xFF9AA4B5)
private val Good = Color(0xFF72D6A0)
private val Months = listOf("January","February","March","April","May","June","July","August","September","October","November","December")
private val Channels = listOf("YouTube","International TikTok","Ethiopian TikTok")
private val Statuses = listOf("Planned","In Progress","Recorded","Edited / Ready","Published","Skipped")

data class DayBrief(val date:String,val day:String,val weekday:String,val month:String,val mission:String,val challenge:String,val hook:String,val youtubeTitle:String,val youtubeAction:String,val ethiopianAction:String,val ethiopianTopic:String,val fitness:String)
data class ContentItem(val key:String,val channel:String,val date:String,val label:String,val title:String,val hook:String,val brief:String,val production:String)
data class Progress(val status:String="Planned",val notes:String="",val url:String="",val views:String="")
data class AppData(val days:List<DayBrief>,val items:List<ContentItem>)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val prefs=getSharedPreferences("project_cypher_progress",MODE_PRIVATE)
  setContent {
   val data=remember { loadAppData(this@MainActivity) }
   var progress by remember { mutableStateOf(readProgress(prefs.getString("items","[]") ?: "[]")) }
   val save:(String,Progress)->Unit={key,value->
    progress=progress.toMutableMap().apply{put(key,value)}
    prefs.edit().putString("items",writeProgress(progress)).apply()
   }
   CypherApp(data,progress,save)
  }
 }
}

private fun loadAppData(activity:MainActivity):AppData {
 val yt=readCsv(activity,"content_plan/01_YouTube_2027_Content_Calendar.csv")
 val et=readCsv(activity,"content_plan/02_Ethiopian_TikTok_2027_Content_Calendar.csv")
 val intl=readCsv(activity,"content_plan/03_International_TikTok_365_Day_Calendar.csv")
 val master=readCsv(activity,"content_plan/04_Project_Cypher_Integrated_Master_Calendar_2027.csv")
 val items=mutableListOf<ContentItem>()
 yt.forEach { r->
  val date=r["Publish_Date"].orEmpty()
  items.add(ContentItem("youtube:"+date,"YouTube",date,"WEEKLY DOCUMENTARY",r["Video_Title_Working"].orEmpty(),r["Central_Story_Question"].orEmpty(),r["Story_Angle_and_Outline"].orEmpty(),listOf("English_Footage_to_Capture","Fitness_Footage_to_Capture","AI_and_Communication_Thread","Production_Note").mapNotNull{r[it]}.filter{it.isNotBlank()}.joinToString("\n\n")))
 }
 intl.forEach { r->
  val label=r["Day_Label"].orEmpty()
  val date=r["Publish_Date"].orEmpty()
  items.add(ContentItem("international:"+label,"International TikTok",date,label,r["Original_Challenge_Prompt"].orEmpty(),r["Public_Episode_Hook"].orEmpty(),r["Documentary_Angle"].orEmpty(),listOf("Post_Attempt_Reflection","Suggested_Audience_Engagement","Editing_and_Production","YouTube_Master_Episode_Title").mapNotNull{r[it]}.filter{it.isNotBlank()}.joinToString("\n\n")))
 }
 et.forEach { r->
  val date=r["Publish_Date"].orEmpty()
  items.add(ContentItem("ethiopian:"+date,"Ethiopian TikTok",date,"WEEKLY AMHARIC ADAPTATION",r["Working_Post_Title_English"].orEmpty(),r["English_Hook_or_Open"].orEmpty(),r["Main_Story_Angle_English"].orEmpty(),listOf("Audience_Connection_English","Footage_to_Reuse_English","Positioning_Guardrail_English").mapNotNull{r[it]}.filter{it.isNotBlank()}.joinToString("\n\n")))
 }
 val days=master.map { r->DayBrief(r["Date"].orEmpty(),r["Day_of_Year"].orEmpty(),r["Weekday"].orEmpty(),r["Month"].orEmpty(),r["Project_Cypher_Monthly_English_Mission"].orEmpty(),r["International_TikTok_Challenge"].orEmpty(),r["International_TikTok_Hook"].orEmpty(),r["YouTube_Master_Episode_Title"].orEmpty(),r["YouTube_Action_Today"].orEmpty(),r["Ethiopian_TikTok_Action"].orEmpty(),r["Ethiopian_TikTok_Topic_if_Publish_Day"].orEmpty(),r["Fitness_Footage_or_Archive_Action"].orEmpty())}
 return AppData(days,items.sortedWith(compareBy<ContentItem>{it.date}.thenBy{it.channel}))
}

private fun readCsv(activity:MainActivity,path:String):List<Map<String,String>> = try {
 val raw=activity.assets.open(path).bufferedReader(Charsets.UTF_8).use{it.readText()}.removePrefix("\uFEFF")
 val rows=parseCsv(raw)
 if(rows.isEmpty()) emptyList() else {
  val headers=rows.first()
  rows.drop(1).filter{row->row.any{it.isNotBlank()}}.map{row->headers.mapIndexedNotNull{i,name->if(name.isBlank()) null else name to row.getOrElse(i){""}}.toMap()}
 }
} catch(_:Exception){emptyList()}

private fun parseCsv(text:String):List<List<String>> {
 val output=mutableListOf<List<String>>()
 var row=mutableListOf<String>()
 val cell=StringBuilder()
 var quoted=false
 var i=0
 while(i<text.length){
  val c=text[i]
  when {
   c=='"' && quoted && i+1<text.length && text[i+1]=='"'->{cell.append('"');i++}
   c=='"'->quoted=!quoted
   c==',' && !quoted->{row.add(cell.toString());cell.setLength(0)}
   (c=='\n'||c=='\r') && !quoted->{row.add(cell.toString());cell.setLength(0);if(row.any{it.isNotBlank()})output.add(row);row=mutableListOf();if(c=='\r'&&i+1<text.length&&text[i+1]=='\n')i++}
   else->cell.append(c)
  }
  i++
 }
 if(cell.isNotEmpty()||row.isNotEmpty()){row.add(cell.toString());if(row.any{it.isNotBlank()})output.add(row)}
 return output
}

private fun readProgress(raw:String):Map<String,Progress> = try {
 val a=JSONArray(raw)
 (0 until a.length()).associate{i->
  val o=a.getJSONObject(i)
  o.getString("key") to Progress(o.optString("status","Planned"),o.optString("notes"),o.optString("url"),o.optString("views"))
 }
} catch(_:Exception){emptyMap()}

private fun writeProgress(map:Map<String,Progress>):String=JSONArray().apply{
 map.forEach{(key,p)->put(JSONObject().apply{put("key",key);put("status",p.status);put("notes",p.notes);put("url",p.url);put("views",p.views)})}
}.toString()

private fun todayString():String {
 val c=Calendar.getInstance()
 return String.format(Locale.US,"%04d-%02d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CypherApp(data:AppData,progress:Map<String,Progress>,save:(String,Progress)->Unit){
 var tab by remember{mutableStateOf("Home")}
 var channel by remember{mutableStateOf(Channels.first())}
 var query by remember{mutableStateOf("")}
 var selectedDate by remember{mutableStateOf(data.days.firstOrNull{it.date>=todayString()}?.date ?: data.days.firstOrNull()?.date.orEmpty())}
 var month by remember{mutableIntStateOf(0)}
 var selected by remember{mutableStateOf<ContentItem?>(null)}
 MaterialTheme(colorScheme=darkColorScheme(background=Bg,surface=Panel,primary=Accent,secondary=Cyan,onBackground=Color.White,onSurface=Color.White,onSurfaceVariant=Muted)){
  Scaffold(containerColor=Bg,bottomBar={
   NavigationBar(containerColor=Panel){
    listOf("Home","Calendar","Channels","Library","Insights").forEach{name->
     val icon=when(name){"Home"->Icons.Default.Home;"Calendar"->Icons.Default.CalendarMonth;"Channels"->Icons.Default.VideoLibrary;"Library"->Icons.Default.Search;else->Icons.Default.Insights}
     NavigationBarItem(selected=tab==name,onClick={tab=name},icon={Icon(icon,name)},label={Text(name,fontSize=10.sp)})
    }
   }
  }){pad->
   Column(Modifier.fillMaxSize().padding(pad)){
    Header()
    AnimatedContent(targetState=tab,label="tab"){
     when(it){
      "Home"->HomeScreen(data,progress,selectedDate){selected=it}
      "Calendar"->CalendarScreen(data,selectedDate,{selectedDate=it},month,{month=(month+it+12)%12}){date->selected=data.items.firstOrNull{it.date==date&&it.channel=="YouTube"}?:data.items.firstOrNull{it.date==date&&it.channel=="International TikTok"}}
      "Channels"->ChannelScreen(data,progress,channel,{channel=it}){selected=it}
      "Library"->LibraryScreen(data,progress,query,{query=it}){selected=it}
      else->InsightsScreen(data,progress)
     }
    }
   }
  }
  selected?.let{item->ItemEditor(item,progress[item.key]?:Progress(),{save(item.key,it);selected=null},{selected=null})}
 }
}

@Composable
private fun Header(){
 Row(Modifier.fillMaxWidth().padding(horizontal=20.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically){
  Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(Accent.copy(alpha=.17f)),contentAlignment=Alignment.Center){Text("C",color=Accent,fontWeight=FontWeight.Black,fontSize=22.sp)}
  Spacer(Modifier.width(10.dp))
  Column{Text("PROJECT CYPHER",color=Accent,fontSize=10.sp,letterSpacing=2.5.sp,fontWeight=FontWeight.Bold);Text("CONTENT WORKSPACE",color=Muted,fontSize=9.sp,letterSpacing=1.8.sp)}
  Spacer(Modifier.weight(1f));Text("2027",color=Color.White,fontWeight=FontWeight.Bold)
 }
}

@Composable
private fun HomeScreen(data:AppData,progress:Map<String,Progress>,date:String,open:(ContentItem)->Unit){
 val day=data.days.firstOrNull{it.date==date}?:data.days.firstOrNull()
 val yt=data.items.filter{it.channel=="YouTube"}
 val intl=data.items.filter{it.channel=="International TikTok"}
 val eth=data.items.filter{it.channel=="Ethiopian TikTok"}
 LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(bottom=20.dp)){
  item{
   Text("YOUR YEAR, IN MOTION",color=Muted,fontSize=10.sp,letterSpacing=2.sp)
   Text(day?.date?: "2027",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold)
   Text("Day "+(day?.day?: "001")+" · "+(day?.weekday.orEmpty())+" · "+(day?.month.orEmpty()),color=Accent,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
  }
  item{Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)){Column(Modifier.padding(17.dp)){Text("MONTHLY ENGLISH MISSION",color=Muted,fontSize=10.sp,letterSpacing=1.5.sp);Text(day?.mission?: "Break the Silence",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("Two transformations. One year. Real evidence.",color=Muted,fontSize=12.sp)}}}
  item{BriefCard("INTERNATIONAL TIKTOK · "+(day?.day.orEmpty()),day?.challenge.orEmpty(),day?.hook.orEmpty(),Accent){data.items.firstOrNull{it.channel=="International TikTok"&&it.date==date}?.let(open)}}
  item{BriefCard("YOUTUBE MASTER STORY",day?.youtubeTitle.orEmpty(),day?.youtubeAction.orEmpty(),Cyan){data.items.firstOrNull{it.channel=="YouTube"&&it.date==date}?.let(open)}}
  item{BriefCard("ETHIOPIAN TIKTOK",day?.ethiopianTopic?.takeIf{it.isNotBlank()}?: "No scheduled post today",day?.ethiopianAction.orEmpty(),Good){data.items.firstOrNull{it.channel=="Ethiopian TikTok"&&it.date==date}?.let(open)}}
  item{BriefCard("FITNESS / MEMORY BANK","Capture real life, not extra workouts",day?.fitness.orEmpty(),Muted){}}
  item{
   Text("CHANNEL PROGRESS",color=Muted,fontSize=10.sp,letterSpacing=2.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    ProgressTile("YouTube",yt,progress,Modifier.weight(1f))
    ProgressTile("International",intl,progress,Modifier.weight(1f))
    ProgressTile("Ethiopian",eth,progress,Modifier.weight(1f))
   }
  }
 }
}

@Composable
private fun BriefCard(label:String,title:String,detail:String,color:Color,click:()->Unit){
 Card(Modifier.fillMaxWidth().clickable{click()},colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(17.dp)){
  Column(Modifier.padding(15.dp)){
   Text(label,color=color,fontSize=9.sp,letterSpacing=1.2.sp,fontWeight=FontWeight.Bold)
   Spacer(Modifier.height(6.dp));Text(title.ifBlank{"No content scheduled"},color=Color.White,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
   if(detail.isNotBlank()){Spacer(Modifier.height(4.dp));Text(detail,color=Muted,fontSize=11.sp,maxLines=4,overflow=TextOverflow.Ellipsis)}
   Spacer(Modifier.height(6.dp));Text("Open details →",color=color,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
  }
 }
}

@Composable
private fun ProgressTile(label:String,items:List<ContentItem>,progress:Map<String,Progress>,modifier:Modifier){
 val done=items.count{progress[it.key]?.status=="Published"}
 val fraction=if(items.isEmpty())0f else done.toFloat()/items.size
 val animated by animateFloatAsState(fraction,label="progress")
 Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel2),shape=RoundedCornerShape(13.dp)){
  Column(Modifier.padding(9.dp)){Text(label,color=Muted,fontSize=9.sp,maxLines=1);Text(done.toString()+" / "+items.size,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold);LinearProgressIndicator(progress={animated},modifier=Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),color=Accent,trackColor=Bg)}
 }
}

@Composable
private fun CalendarScreen(data:AppData,selected:String,select:(String)->Unit,month:Int,change:(Int)->Unit,openDate:(String)->Unit){
 Column(Modifier.fillMaxSize().padding(horizontal=18.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){
   Text("2027 CALENDAR",color=Muted,fontSize=10.sp,letterSpacing=2.sp,modifier=Modifier.weight(1f))
   TextButton(onClick={change(-1)}){Text("‹",color=Accent,fontSize=22.sp)}
   Text(Months[month],color=Color.White,fontWeight=FontWeight.Bold)
   TextButton(onClick={change(1)}){Text("›",color=Accent,fontSize=22.sp)}
  }
  LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(bottom=20.dp)){
   items(data.days.filter{it.month.equals(Months[month],true)}){d->
    Card(Modifier.fillMaxWidth().clickable{select(d.date);openDate(d.date)},colors=CardDefaults.cardColors(containerColor=if(d.date==selected)Panel2 else Panel),shape=RoundedCornerShape(13.dp)){
     Column(Modifier.padding(11.dp)){
      Row(verticalAlignment=Alignment.CenterVertically){Text(d.date+" · Day "+d.day,color=if(d.date==selected)Accent else Muted,fontSize=10.sp,modifier=Modifier.weight(1f));Text(d.weekday,color=Muted,fontSize=10.sp)}
      Text(d.challenge,color=Color.White,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
      Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){if(d.weekday=="Friday")Tag("YOUTUBE",Cyan);if(d.weekday=="Saturday")Tag("ETHIOPIAN",Good);Tag("ENGLISH "+d.day,Accent)}
     }
    }
   }
  }
 }
}

@Composable
private fun Tag(text:String,color:Color){
 Text(text,color=color,fontSize=8.sp,fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=5.dp).clip(RoundedCornerShape(5.dp)).background(color.copy(alpha=.13f)).padding(horizontal=6.dp,vertical=3.dp))
}

@Composable
private fun ChannelScreen(data:AppData,progress:Map<String,Progress>,channel:String,selectChannel:(String)->Unit,open:(ContentItem)->Unit){
 Column(Modifier.fillMaxSize().padding(horizontal=18.dp)){
  Text("YOUR PUBLISHING CHANNELS",color=Muted,fontSize=10.sp,letterSpacing=2.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(4.dp),modifier=Modifier.padding(vertical=8.dp)){
   Channels.forEach{name->FilterChip(selected=channel==name,onClick={selectChannel(name)},label={Text(when(name){"International TikTok"->"International";"Ethiopian TikTok"->"Ethiopian";else->"YouTube"},fontSize=9.sp)})}
  }
  val rows=data.items.filter{it.channel==channel}
  Text(rows.size.toString()+" planned items",color=Muted,fontSize=11.sp,modifier=Modifier.padding(bottom=6.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(bottom=20.dp)){items(rows){item->ContentCard(item,progress[item.key]?:Progress()){open(item)}}}
 }
}

@Composable
private fun LibraryScreen(data:AppData,progress:Map<String,Progress>,query:String,setQuery:(String)->Unit,open:(ContentItem)->Unit){
 Column(Modifier.fillMaxSize().padding(horizontal=18.dp)){
  Text("CONTENT LIBRARY",color=Muted,fontSize=10.sp,letterSpacing=2.sp)
  OutlinedTextField(value=query,onValueChange=setQuery,modifier=Modifier.fillMaxWidth(),label={Text("Search titles, hooks and prompts")},singleLine=true)
  val results=data.items.filter{item->query.isBlank()||listOf(item.title,item.hook,item.brief,item.production,item.channel,item.date,item.label).any{it.contains(query,true)}}
  Text(results.size.toString()+" results",color=Muted,fontSize=11.sp,modifier=Modifier.padding(vertical=7.dp))
  LazyColumn(verticalArrangement=Arrangement.spacedBy(7.dp),contentPadding=PaddingValues(bottom=20.dp)){items(results){item->ContentCard(item,progress[item.key]?:Progress()){open(item)}}}
 }
}

@Composable
private fun ContentCard(item:ContentItem,p:Progress,click:()->Unit){
 Card(Modifier.fillMaxWidth().clickable{click()},colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(14.dp)){
  Column(Modifier.padding(12.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){Text(item.channel.uppercase(),color=Accent,fontSize=9.sp,letterSpacing=1.sp,modifier=Modifier.weight(1f));Tag(p.status.uppercase(),if(p.status=="Published")Good else Muted)}
   Text(item.label,color=Muted,fontSize=10.sp)
   Text(item.title,color=Color.White,fontSize=14.sp,fontWeight=FontWeight.SemiBold)
   if(item.hook.isNotBlank())Text(item.hook,color=Muted,fontSize=11.sp,maxLines=2,overflow=TextOverflow.Ellipsis)
   Text(item.date,color=Accent,fontSize=10.sp,modifier=Modifier.padding(top=4.dp))
  }
 }
}

@Composable
private fun InsightsScreen(data:AppData,progress:Map<String,Progress>){
 LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(11.dp),contentPadding=PaddingValues(bottom=20.dp)){
  item{Text("MEASURE WHAT ACTUALLY HAPPENED",color=Muted,fontSize=10.sp,letterSpacing=1.5.sp);Text("Your progress",color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold);Text("Only entered values are counted. Blank metrics remain unknown.",color=Muted,fontSize=11.sp)}
  items(Channels){channel->
   val list=data.items.filter{it.channel==channel}
   val published=list.count{progress[it.key]?.status=="Published"}
   val recorded=list.count{progress[it.key]?.status in listOf("Recorded","Edited / Ready")}
   val views=list.mapNotNull{progress[it.key]?.views?.toLongOrNull()}.sum()
   Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(15.dp)){
    Column(Modifier.padding(14.dp)){Text(channel,color=Accent,fontWeight=FontWeight.Bold);Text(published.toString()+" published · "+recorded+" recorded/edited · "+list.size+" planned",color=Color.White,fontSize=12.sp);LinearProgressIndicator(progress={if(list.isEmpty())0f else published.toFloat()/list.size},modifier=Modifier.fillMaxWidth().padding(top=7.dp).height(6.dp).clip(CircleShape),color=Good,trackColor=Panel2);Text("Entered views: "+views,color=Muted,fontSize=10.sp,modifier=Modifier.padding(top=5.dp))}
   }
  }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItemEditor(item:ContentItem,initial:Progress,save:(Progress)->Unit,close:()->Unit){
 var status by remember(item.key){mutableStateOf(initial.status)}
 var notes by remember(item.key){mutableStateOf(initial.notes)}
 var url by remember(item.key){mutableStateOf(initial.url)}
 var views by remember(item.key){mutableStateOf(initial.views)}
 var expanded by remember{mutableStateOf(false)}
 AlertDialog(onDismissRequest=close,
  confirmButton={TextButton(onClick={save(Progress(status,notes,url,views))}){Text("Save",color=Accent)}},
  dismissButton={TextButton(onClick=close){Text("Close",color=Muted)}},
  title={Text(item.title,color=Color.White,fontWeight=FontWeight.Bold)},
  text={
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

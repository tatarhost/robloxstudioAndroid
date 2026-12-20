package fun.cheatlab.studiomobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.cos
import kotlin.math.sin

private val Bg = Color(0xFF090B0E)
private val Panel = Color(0xFF11151B)
private val Panel2 = Color(0xFF171D25)
private val Line = Color(0xFF252D38)
private val Accent = Color(0xFF77A9FF)
private val Muted = Color(0xFF8A96A6)
private val TextMain = Color(0xFFE7ECF3)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioApp(filesDir.absolutePath) }
    }
}

data class SceneObject(val id: Int, val name: String, val kind: String, val x: Float = 0f, val y: Float = 1f, val z: Float = 0f)

@Composable
private fun StudioApp(dataDir: String) {
    var tab by remember { mutableStateOf("Scene") }
    var selected by remember { mutableIntStateOf(1) }
    var angle by remember { mutableFloatStateOf(0.55f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var script by remember { mutableStateOf("-- Welcome to Studio Mobile\n-- Select a Part in Explorer\n\nlocal part = workspace.Part\npart.Anchored = true\n") }
    var objects by remember { mutableStateOf(listOf(SceneObject(1, "Part", "Part"), SceneObject(2, "SpawnLocation", "SpawnLocation", 0f, 0f, -5f))) }
    var status by remember { mutableStateOf("Ready") }
    var projectName by remember { mutableStateOf("Untitled place") }
    val current = objects.firstOrNull { it.id == selected }

    fun addPart() {
        val id = (objects.maxOfOrNull { it.id } ?: 0) + 1
        objects = objects + SceneObject(id, "Part$id", "Part", (id % 3 - 1).toFloat() * 2f, 1f, (id % 4).toFloat() * 2f)
        selected = id
        status = "Part added"
    }
    fun saveProject() {
        try {
            val root = JSONObject().put("format", "studio-mobile-place").put("version", 1).put("name", projectName)
            val arr = JSONArray()
            objects.forEach { arr.put(JSONObject().put("id",it.id).put("name",it.name).put("className",it.kind).put("x",it.x).put("y",it.y).put("z",it.z)) }
            root.put("objects",arr).put("script",script)
            java.io.File(dataDir, "project.json").writeText(root.toString(2))
            status = "Saved locally"
        } catch (e: Exception) { status = "Save failed: ${e.message}" }
    }

    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Accent, onBackground = TextMain, onSurface = TextMain)) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal=14.dp, vertical=10.dp), verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).background(Accent, RoundedCornerShape(7.dp)), contentAlignment=Alignment.Center) { Text("S", color=Bg, fontWeight=FontWeight.Black) }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("STUDIO MOBILE", fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=1.4.sp)
                    Text(projectName, fontSize=11.sp, color=Muted)
                }
                IconButton(onClick={saveProject()}, modifier=Modifier.size(36.dp)) { Icon(Icons.Default.Save, null, tint=TextMain) }
                IconButton(onClick={status="Play test is not available in this preview build"}, modifier=Modifier.size(36.dp)) { Icon(Icons.Default.PlayArrow, null, tint=Accent) }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).background(Panel).padding(horizontal=8.dp), horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                listOf("Scene","Script","Assets","MCP").forEach { item ->
                    val active = tab == item
                    Text(item, modifier=Modifier.padding(bottom=8.dp).background(if(active) Panel2 else Color.Transparent, RoundedCornerShape(8.dp)).clickable { tab=item }.padding(horizontal=16.dp, vertical=9.dp), color=if(active) Accent else Muted, fontSize=13.sp, fontWeight=if(active) FontWeight.Bold else FontWeight.Medium)
                }
            }
            when(tab) {
                "Scene" -> {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        Column(Modifier.weight(1.7f).fillMaxHeight()) {
                            Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment=Alignment.CenterVertically) {
                                Text("VIEWPORT", color=Muted, fontSize=10.sp, letterSpacing=1.3.sp, modifier=Modifier.weight(1f))
                                IconButton(onClick={angle += 0.3f}, modifier=Modifier.size(30.dp)) { Icon(Icons.Default.RotateRight,null,tint=Muted) }
                                IconButton(onClick={zoom=(zoom+0.15f).coerceAtMost(1.8f)}, modifier=Modifier.size(30.dp)) { Icon(Icons.Default.ZoomIn,null,tint=Muted) }
                            }
                            SceneViewport(objects, angle, zoom, Modifier.fillMaxWidth().weight(1f).padding(horizontal=8.dp))
                            Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                ToolChip("＋ Part", true) { addPart() }
                                ToolChip("Folder", false) { status="Folder creation coming next" }
                                ToolChip("Save", false) { saveProject() }
                            }
                            Text(status, color=Muted, fontSize=10.sp, modifier=Modifier.padding(start=12.dp,bottom=8.dp))
                        }
                        Column(Modifier.weight(1f).fillMaxHeight().background(Panel).padding(8.dp)) {
                            Text("EXPLORER", color=Muted, fontSize=10.sp, letterSpacing=1.sp)
                            Spacer(Modifier.height(8.dp))
                            listOf("Workspace","Camera","Terrain").forEach { Text("▾  $it", color=TextMain, fontSize=12.sp, modifier=Modifier.padding(vertical=5.dp)) }
                            objects.forEach { obj ->
                                Text("  ◇  ${obj.name}", color=if(selected==obj.id) Accent else TextMain, fontSize=11.sp, modifier=Modifier.fillMaxWidth().background(if(selected==obj.id) Panel2 else Color.Transparent, RoundedCornerShape(5.dp)).clickable { selected=obj.id }.padding(vertical=7.dp, horizontal=4.dp))
                            }
                            Spacer(Modifier.height(12.dp)); DividerLine()
                            Text("PROPERTIES", color=Muted, fontSize=10.sp, letterSpacing=1.sp, modifier=Modifier.padding(top=10.dp,bottom=8.dp))
                            if(current!=null) {
                                Text(current.name, color=TextMain, fontSize=12.sp, fontWeight=FontWeight.Bold)
                                Text(current.kind, color=Muted, fontSize=10.sp)
                                Text("Position", color=Muted, fontSize=10.sp, modifier=Modifier.padding(top=12.dp))
                                Text("X  ${current.x}   Y  ${current.y}   Z  ${current.z}", color=TextMain, fontSize=10.sp)
                                TextButton(onClick={objects=objects.filterNot{it.id==selected}; selected=objects.firstOrNull()?.id ?: -1}) { Text("Delete", color=Color(0xFFFF7777), fontSize=11.sp) }
                            } else Text("No selection", color=Muted, fontSize=11.sp)
                        }
                    }
                }
                "Script" -> Column(Modifier.fillMaxSize().padding(12.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) { Text("SCRIPT EDITOR", color=Muted, fontSize=10.sp, modifier=Modifier.weight(1f)); Text("Luau · draft", color=Accent, fontSize=10.sp) }
                    Spacer(Modifier.height(8.dp))
                    BasicTextField(value=script,onValueChange={script=it},modifier=Modifier.fillMaxSize().background(Panel, RoundedCornerShape(8.dp)).border(1.dp,Line,RoundedCornerShape(8.dp)).padding(12.dp),textStyle=androidx.compose.ui.text.TextStyle(color=TextMain,fontSize=12.sp,fontFamily=FontFamily.Monospace,lineHeight=19.sp),cursorBrush=androidx.compose.ui.graphics.SolidColor(Accent))
                }
                "Assets" -> Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text("ASSET BROWSER", color=Muted, fontSize=10.sp, letterSpacing=1.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Project assets", fontSize=18.sp, fontWeight=FontWeight.Bold)
                    Text("This panel is reserved for importing local models, textures and audio. Roblox catalog integration is not connected.", color=Muted, fontSize=12.sp, modifier=Modifier.padding(top=8.dp))
                    Spacer(Modifier.height(18.dp))
                    ToolChip("＋ Create Part", true) { addPart() }
                }
                else -> Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Text("MCP BRIDGE", color=Muted, fontSize=10.sp, letterSpacing=1.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("AI tool connection", fontSize=18.sp, fontWeight=FontWeight.Bold)
                    Text("MCP server is not running in this first build. The next milestone is a local Streamable HTTP endpoint with tools for scene inspection, object creation and script editing.", color=Muted, fontSize=12.sp, modifier=Modifier.padding(top=8.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Planned tools", color=Accent, fontSize=12.sp)
                    listOf("get_scene_tree","create_part","set_property","read_script","write_script").forEach { Text("•  $it", color=TextMain, fontSize=12.sp, modifier=Modifier.padding(top=7.dp)) }
                }
            }
            Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal=12.dp, vertical=7.dp), verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(6.dp).background(Color(0xFF58C98B), RoundedCornerShape(50)))
                Spacer(Modifier.width(7.dp))
                Text(status, color=Muted, fontSize=10.sp, modifier=Modifier.weight(1f))
                Text("v0.1.0 · Android", color=Muted, fontSize=10.sp)
            }
        }
    }
}

@Composable
private fun SceneViewport(objects: List<SceneObject>, angle: Float, zoom: Float, modifier: Modifier = Modifier) {
    var drag by remember { mutableFloatStateOf(0f) }
    Canvas(modifier.background(Color(0xFF0D131B), RoundedCornerShape(10.dp)).pointerInput(Unit) { detectDragGestures { change, amount -> change.consume(); drag += amount.x * .008f } }) {
        val cx=size.width/2; val cy=size.height*.52f
        val rot=angle+drag
        fun project(x:Float,y:Float,z:Float): Offset {
            val rx=x*cos(rot)-z*sin(rot); val rz=x*sin(rot)+z*cos(rot)
            val scale=36f*zoom/(1f+rz*.035f)
            return Offset(cx+rx*scale,cy-y*scale+rz*scale*.28f)
        }
        val gridPaint=Color(0xFF263444)
        for(i in -8..8) {
            drawLine(gridPaint,project(i.toFloat(),0f,-8f),project(i.toFloat(),0f,8f),1f)
            drawLine(gridPaint,project(-8f,0f,i.toFloat()),project(8f,0f,i.toFloat()),1f)
        }
        objects.forEachIndexed { index,obj ->
            val x=obj.x; val y=obj.y; val z=obj.z
            val pts=listOf(project(x-1,y-1,z-1),project(x+1,y-1,z-1),project(x+1,y+1,z-1),project(x-1,y+1,z-1),project(x-1,y-1,z+1),project(x+1,y-1,z+1),project(x+1,y+1,z+1),project(x-1,y+1,z+1))
            val edges=listOf(0 to 1,1 to 2,2 to 3,3 to 0,4 to 5,5 to 6,6 to 7,7 to 4,0 to 4,1 to 5,2 to 6,3 to 7)
            edges.forEach { (a,b) -> drawLine(if(obj.id==1) Accent else Color(0xFF8B9AAF),pts[a],pts[b],if(index==0) 2.5f else 1.8f, cap=StrokeCap.Round) }
        }
        drawCircle(Color(0xFF77A9FF),3f,Offset(18f,size.height-18f))
    }
}

@Composable
private fun ToolChip(label: String, primary: Boolean, onClick: () -> Unit) {
    Text(label, modifier=Modifier.background(if(primary) Accent else Panel2,RoundedCornerShape(7.dp)).clickable(onClick=onClick).padding(horizontal=11.dp,vertical=8.dp), color=if(primary) Bg else TextMain,fontSize=11.sp,fontWeight=FontWeight.SemiBold)
}
@Composable private fun DividerLine() { Spacer(Modifier.fillMaxWidth().height(1.dp).background(Line)) }

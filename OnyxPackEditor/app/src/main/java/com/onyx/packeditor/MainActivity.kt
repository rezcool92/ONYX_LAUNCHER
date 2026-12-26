package com.onyx.packeditor
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.app.AlertDialog
import android.widget.SeekBar
import android.text.InputType
import android.widget.FrameLayout
import android.os.Bundle
import android.view.View
import android.widget.*
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.json.JSONObject

class MainActivity:Activity(){
 private val purple=Color.rgb(117,75,166); private val dark=Color.rgb(31,23,43); private val panel=Color.rgb(49,37,65)
 private lateinit var root:LinearLayout
 private var edition="Java"; private var version="1.8.9"; private var packName="My Onyx Pack"; private var description="Created with Onyx Pack Editor"; private var creator="Onyx"; private var stage=0
 private var icon:ByteArray?=null; private val textures=linkedMapOf<String,ByteArray>(); private var pending=""; private var currentKey=""; private var paintView:PaintView?=null; private var brushColor=Color.BLACK; private var brushSize=12f; private var erasing=false; private var pixelResolution=16; private val pickCode=41
 private val stages=listOf(
 "LV1 · SWORDS" to listOf("wooden_sword","stone_sword","iron_sword","golden_sword","diamond_sword"),
 "LV2 · WOOLS" to listOf("white_wool","orange_wool","magenta_wool","light_blue_wool","yellow_wool","lime_wool","pink_wool","gray_wool","light_gray_wool","cyan_wool","purple_wool","blue_wool","brown_wool","green_wool","red_wool","black_wool"),
 "LV3 · ITEMS" to listOf("ender_pearl","egg","bow","arrow","fishing_rod","wooden_axe","stone_axe","iron_axe","diamond_axe","wooden_pickaxe","stone_pickaxe","iron_pickaxe","diamond_pickaxe","golden_apple"),
 "LV4 · GUI" to listOf("inventory_gui","crosshair_gui","inventory_9_slot","armor_changer","hearts","food"),
 "LV5 · BLOCKS" to listOf("stone","grass_block","dirt","cobblestone","oak_planks","glass","sand","obsidian","netherrack","end_stone","diamond_block","iron_block","gold_block"),
 "LV6 · SKY" to listOf("sky_dawn","sky_day","sky_sunset","sky_night","sky_custom"))
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=Color.rgb(36,22,50);window.navigationBarColor=Color.rgb(23,16,32);home()}
 private fun screen(title:String,sub:String=""){root=LinearLayout(this).apply{orientation=1;setPadding(22,22,22,22);setBackgroundColor(dark)};val sc=ScrollView(this);sc.addView(root);setContentView(sc);label("ONYX PACK EDITOR",13,0xFFBFA0E8.toInt(),true);label(title,26,Color.WHITE,true);if(sub.isNotEmpty())label(sub,13,0xFFD5C9E2.toInt(),false);gap(14)}
 private fun label(s:String,size:Int,color:Int,bold:Boolean){root.addView(TextView(this).apply{text=s;textSize=size.toFloat();setTextColor(color);if(bold)setTypeface(typeface,1);setPadding(0,5,0,8)})}
 private fun gap(h:Int){root.addView(View(this),LinearLayout.LayoutParams(1,h))}
 private fun btn(s:String,run:()->Unit){root.addView(Button(this).apply{text=s;isAllCaps=false;textSize=14f;setTextColor(-1);backgroundTintList=android.content.res.ColorStateList.valueOf(purple);setOnClickListener{run()}},LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=8})}
 private fun tile(t:String,d:String,run:()->Unit){val b=LinearLayout(this).apply{orientation=1;setPadding(15,12,15,12);setBackgroundColor(panel);setOnClickListener{run()}};b.addView(TextView(this).apply{text=t;textSize=16f;setTextColor(-1);setTypeface(typeface,1)});b.addView(TextView(this).apply{text=d;textSize=12f;setTextColor(0xFFD5C9E2.toInt());setPadding(0,5,0,0)});root.addView(b,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=9})}
 private fun field(t:String,v:String):EditText{label(t,13,0xFFE9DDF5.toInt(),true);val e=EditText(this).apply{setText(v);textSize=15f;setTextColor(-1);setBackgroundColor(panel)};root.addView(e,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=10});return e}
 private fun home(){screen("Resource Pack Studio","Create · Edit · Export");tile("＋ NEW PROJECT","Start a Java or Bedrock resource pack"){newProject()};tile("PROJECT","$edition · $version"){newProject()};label("Build your own textures, GUI and skies.",14,0xFFD5C9E2.toInt(),false)}
 private fun newProject(){screen("New Project","Choose Minecraft edition");btn("JAVA EDITION"){edition="Java";versions()};btn("BEDROCK EDITION"){edition="Bedrock";versions()};btn("BACK"){home()}}
 private fun versions(){val list=if(edition=="Java")listOf("1.8.9","1.12.2","1.16.5","1.20.1","1.21.4")else listOf("1.21.50","1.21.60","1.21.70","1.21.80","1.21.90");screen("$edition Version","Choose target version");list.forEach{v->btn(v){version=v;descriptionPage()}};btn("BACK"){newProject()}}
 private fun descriptionPage(){screen("Description Pack","Pack information and icon");val n=field("PACK NAME",packName);val d=field("DESCRIPTION",description);val c=field("CREATOR",creator);btn("CHOOSE PACK ICON"){pending="__icon__";pickImage()};btn("SAVE & OPEN PACK EDITOR"){packName=n.text.toString().ifBlank{"My Onyx Pack"};description=d.text.toString();creator=c.text.toString();stage=0;editor()};btn("BACK"){versions()}}
 private fun editor(){screen("Pack Editor","$edition $version · ${textures.size} images selected");stages.forEachIndexed{i,p->tile(p.first,if(i<stage)"Completed stage"else if(i==stage)"Current stage"else"Next stage"){if(i<=stage)stagePage(i)}};btn("EXPORT RESOURCE PACK"){exportPack()};btn("HOME"){home()}}
 private fun stagePage(i:Int){stage=i;screen(stages[i].first,"Choose an image for each texture slot");stages[i].second.forEach{k->tile((if(textures.containsKey(k))"✓ "else"＋ ")+k,if(textures.containsKey(k))"Open drawing editor · image ready"else"Open drawing editor · blank canvas"){paintEditor(k)}};btn("COMPLETE STAGE & CONTINUE"){val missing=stages[i].second.filter{!textures.containsKey(it)};if(missing.isNotEmpty())Toast.makeText(this,"${missing.size} texture slots are still empty",Toast.LENGTH_SHORT).show()else if(i==5){stage=5;editor()}else{stage=i+1;stagePage(i+1)}};btn("BACK TO EDITOR"){editor()}}
 private fun pickImage(){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="image/*"},pickCode)}
 @Deprecated("Deprecated") override fun onActivityResult(req:Int,res:Int,data:Intent?){super.onActivityResult(req,res,data);if(req==pickCode&&res==RESULT_OK){val uri=data?.data?:return;try{val bytes=contentResolver.openInputStream(uri)!!.use{it.readBytes()};if(pending=="__icon__"){icon=bytes;descriptionPage()}else{val bmp=BitmapFactory.decodeByteArray(bytes,0,bytes.size);if(bmp!=null){textures[pending]=bytes;paintEditor(pending)}}}catch(e:Exception){Toast.makeText(this,"Could not open image",Toast.LENGTH_SHORT).show()}}}

 private fun paintEditor(key:String){
  currentKey=key
  screen("PIXEL ART · $key","Minecraft texture editor · هر مربع یک پیکسل است")
  val imported=textures[key]?.let{BitmapFactory.decodeByteArray(it,0,it.size)}
  val bmp=Bitmap.createBitmap(pixelResolution,pixelResolution,Bitmap.Config.ARGB_8888)
  bmp.eraseColor(Color.TRANSPARENT)
  if(imported!=null) Canvas(bmp).drawBitmap(Bitmap.createScaledBitmap(imported,pixelResolution,pixelResolution,false),0f,0f,Paint().apply{isFilterBitmap=false})
  paintView=PaintView(bmp)
  val holder=FrameLayout(this).apply{setBackgroundColor(Color.rgb(38,32,48));addView(paintView,FrameLayout.LayoutParams(-1,440))}
  root.addView(holder,LinearLayout.LayoutParams(-1,440).apply{bottomMargin=10})
  label("GRID: \${pixelResolution} × \${pixelResolution}  ·  TAP OR DRAG TO COLOR",12,0xFFE9DDF5.toInt(),true)
  btn("GRID SIZE · \${pixelResolution} × \${pixelResolution}"){chooseGridSize()}
  btn("＋ IMPORT BASE TEXTURE"){pending=key;pickImage()}
  btn(if(erasing)"ERASER: ON" else "ERASER: OFF"){erasing=!erasing;paintView?.setMode(erasing,brushColor);paintEditorRefreshTools()}
  btn("PIXEL PEN"){erasing=false;paintView?.setMode(false,brushColor);paintEditorRefreshTools()}
  btn("CHOOSE PIXEL COLOR"){chooseColor()}
  btn("CLEAR ALL PIXELS"){AlertDialog.Builder(this).setTitle("Clear texture?").setMessage("تمام پیکسل‌های این تکسچر پاک شوند؟").setNegativeButton("CANCEL",null).setPositiveButton("CLEAR"){_,_->paintView?.clear()}.show()}
  btn("SAVE PIXEL ART"){val b=paintView?.bitmap;if(b!=null){val out=java.io.ByteArrayOutputStream();b.compress(Bitmap.CompressFormat.PNG,100,out);textures[key]=out.toByteArray();Toast.makeText(this,"\$key saved · \${pixelResolution}×\${pixelResolution}",Toast.LENGTH_SHORT).show();stagePage(stage)}}
  btn("BACK TO ITEMS"){stagePage(stage)}
 }
 private fun chooseGridSize(){
  val sizes=arrayOf("8 × 8","16 × 16","32 × 32","64 × 64")
  AlertDialog.Builder(this).setTitle("Pixel canvas size").setItems(sizes){_,which->
   val next=intArrayOf(8,16,32,64)[which]
   val old=paintView?.bitmap
   pixelResolution=next
   if(old!=null){val scaled=Bitmap.createScaledBitmap(old,next,next,false);val out=java.io.ByteArrayOutputStream();scaled.compress(Bitmap.CompressFormat.PNG,100,out);textures[currentKey]=out.toByteArray();paintEditor(currentKey)}
  }.show()
 }
 private fun paintEditorRefreshTools(){paintView?.setMode(erasing,brushColor);Toast.makeText(this,if(erasing)"Eraser enabled" else "Brush enabled",Toast.LENGTH_SHORT).show()}
 private fun chooseColor(){
  val names=arrayOf("Black","White","Red","Green","Blue","Yellow","Purple","Orange","Custom HEX")
  val colors=intArrayOf(Color.BLACK,Color.WHITE,Color.RED,Color.GREEN,Color.BLUE,Color.YELLOW,0xFF9C27B0.toInt(),0xFFFF9800.toInt())
  AlertDialog.Builder(this).setTitle("Choose drawing color").setItems(names){_,which->
   if(which<colors.size){brushColor=colors[which];erasing=false;paintView?.setMode(false,brushColor)}
   else{val input=EditText(this).apply{hint="#RRGGBB";inputType=InputType.TYPE_CLASS_TEXT};AlertDialog.Builder(this).setTitle("Custom HEX color").setView(input).setNegativeButton("CANCEL",null).setPositiveButton("APPLY"){_,_->try{brushColor=Color.parseColor(input.text.toString().trim());erasing=false;paintView?.setMode(false,brushColor,brushSize)}catch(_:Exception){Toast.makeText(this,"Invalid color",Toast.LENGTH_SHORT).show()}}.show()}
  }.show()
 }
 inner class PaintView(start:Bitmap):View(this){
  var bitmap:Bitmap=start
  private var lastCol=-1;private var lastRow=-1
  private val pixelPaint=Paint().apply{isAntiAlias=false;isFilterBitmap=false;style=Paint.Style.FILL}
  private val gridPaint=Paint().apply{color=0x665B5265;style=Paint.Style.STROKE;strokeWidth=1f}
  private var erase=false
  init{setLayerType(View.LAYER_TYPE_SOFTWARE,null);setMode(false,brushColor)}
  fun setMode(e:Boolean,c:Int){erase=e;pixelPaint.color=c}
  fun clear(){bitmap.eraseColor(Color.TRANSPARENT);invalidate()}
  private fun cellAt(x:Float,y:Float):Pair<Int,Int>?{
   val side=minOf(width.toFloat(),height.toFloat())*0.94f
   val left=(width-side)/2f;val top=(height-side)/2f
   if(x<left||y<top||x>=left+side||y>=top+side)return null
   val col=((x-left)/side*bitmap.width).toInt().coerceIn(0,bitmap.width-1)
   val row=((y-top)/side*bitmap.height).toInt().coerceIn(0,bitmap.height-1)
   return col to row
  }
  private fun putPixel(col:Int,row:Int){bitmap.setPixel(col,row,if(erase)Color.TRANSPARENT else pixelPaint.color)}
  override fun onDraw(c:Canvas){
   super.onDraw(c)
   val side=minOf(width.toFloat(),height.toFloat())*0.94f
   val left=(width-side)/2f;val top=(height-side)/2f
   val cell=side/bitmap.width
   val checker=Paint().apply{isAntiAlias=false}
   for(y in 0 until bitmap.height)for(x in 0 until bitmap.width){
    checker.color=if((x+y)%2==0)0xFFEEEAF2.toInt() else 0xFFD4CEDD.toInt()
    c.drawRect(left+x*cell,top+y*cell,left+(x+1)*cell,top+(y+1)*cell,checker)
    val color=bitmap.getPixel(x,y)
    if(Color.alpha(color)>0){pixelPaint.color=color;c.drawRect(left+x*cell,top+y*cell,left+(x+1)*cell,top+(y+1)*cell,pixelPaint)}
   }
   for(i in 0..bitmap.width){val p=left+i*cell;c.drawLine(p,top,p,top+side,gridPaint);c.drawLine(left,p,left+side,p,gridPaint)}
   pixelPaint.color=brushColor
  }
  override fun onTouchEvent(e:MotionEvent):Boolean{
   when(e.action){
    MotionEvent.ACTION_DOWN->{val cell=cellAt(e.x,e.y)?:return true;lastCol=cell.first;lastRow=cell.second;putPixel(lastCol,lastRow);invalidate();parent?.requestDisallowInterceptTouchEvent(true);return true}
    MotionEvent.ACTION_MOVE->{val cell=cellAt(e.x,e.y)?:return true;val dx=cell.first-lastCol;val dy=cell.second-lastRow;val steps=maxOf(kotlin.math.abs(dx),kotlin.math.abs(dy),1);for(i in 1..steps){val x=lastCol+dx*i/steps;val y=lastRow+dy*i/steps;putPixel(x,y)};lastCol=cell.first;lastRow=cell.second;invalidate();return true}
    MotionEvent.ACTION_UP->{lastCol=-1;lastRow=-1;performClick();return true}
    MotionEvent.ACTION_CANCEL->{lastCol=-1;lastRow=-1;return true}
   }
   return true
  }
  override fun performClick():Boolean{super.performClick();return true}
 }

 private fun exportPack(){try{val ext=if(edition=="Bedrock")"mcpack"else"zip";val out=File(getExternalFilesDir(null),"${packName.replace(Regex("[^A-Za-z0-9_-]"),"_")}-$edition.$ext");ZipOutputStream(FileOutputStream(out)).use{z->fun put(p:String,b:ByteArray){z.putNextEntry(ZipEntry(p));z.write(b);z.closeEntry()};if(edition=="Java"){val fmt=when(version){"1.8.9"->1;"1.12.2"->3;"1.16.5"->6;"1.20.1"->15;else->34};put("pack.mcmeta",JSONObject().put("pack",JSONObject().put("pack_format",fmt).put("description",description)).toString(2).toByteArray());textures.forEach{(k,b)->put("assets/minecraft/${javaPath(k)}",b)};icon?.let{put("pack.png",it)}}else{val manifest=JSONObject().put("format_version",2).put("header",JSONObject().put("name",packName).put("description",description).put("uuid",UUID.randomUUID().toString()).put("version",org.json.JSONArray("[1,0,0]")).put("min_engine_version",org.json.JSONArray("[1,21,0]"))).put("modules",org.json.JSONArray().put(JSONObject().put("type","resources").put("uuid",UUID.randomUUID().toString()).put("version",org.json.JSONArray("[1,0,0]"))));put("manifest.json",manifest.toString(2).toByteArray());textures.forEach{(k,b)->put("textures/${bedrockPath(k)}",b)};icon?.let{put("pack_icon.png",it)}}};Toast.makeText(this,"Saved ${out.name} in app files",Toast.LENGTH_LONG).show();val u=androidx.core.content.FileProvider.getUriForFile(this,"$packageName.provider",out);startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="application/zip";putExtra(Intent.EXTRA_STREAM,u);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)},"Share pack"))}catch(e:Exception){Toast.makeText(this,"Export error: ${e.message}",Toast.LENGTH_LONG).show()}}
 private fun javaPath(k:String)=when{k.endsWith("_wool")->"textures/blocks/$k.png";k.startsWith("sky_")->"optifine/sky/world0/$k.png";k.contains("gui")||k.contains("inventory")||k=="hearts"||k=="food"||k=="armor_changer"->"textures/gui/$k.png";k.contains("sword")||k.contains("pearl")||k=="egg"||k.contains("axe")||k.contains("pickaxe")->"textures/items/$k.png";else->"textures/blocks/$k.png"}
 private fun bedrockPath(k:String)=when{k.startsWith("sky_")->"environment/$k.png";k.contains("gui")||k.contains("inventory")||k=="hearts"||k=="food"->"ui/$k.png";k.contains("sword")||k.contains("pearl")||k=="egg"||k.contains("axe")||k.contains("pickaxe")->"items/$k.png";else->"blocks/$k.png"}
}

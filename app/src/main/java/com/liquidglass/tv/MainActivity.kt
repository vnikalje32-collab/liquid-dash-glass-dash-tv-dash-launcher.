package com.liquidglass.tv
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.*
import android.view.View
import android.view.Gravity

class MainActivity : Activity() {
 private lateinit var body: LinearLayout
 private lateinit var menu: LinearLayout
 private fun dp(n:Int) = (n * resources.displayMetrics.density).toInt()
 private fun glass(focus:Boolean=false): GradientDrawable = GradientDrawable(GradientDrawable.Orientation.TL_BR, if(focus) intArrayOf(0xff6985aa.toInt(),0xff304766.toInt()) else intArrayOf(0xff354760.toInt(),0xff192637.toInt())).apply {
  cornerRadius=dp(18).toFloat(); setStroke(dp(if(focus) 2 else 1), if(focus) Color.WHITE else 0xff52627a.toInt())
 }
 private fun label(s:String,size:Float)=TextView(this).apply { text=s; textSize=size; setTextColor(Color.WHITE); gravity=Gravity.CENTER_VERTICAL }
 private fun tile(s:String,w:Int,h:Int,action:()->Unit):TextView = label(s,18f).apply {
  gravity=Gravity.CENTER; isFocusable=true; isClickable=true; background=glass()
  layoutParams=LinearLayout.LayoutParams(dp(w),dp(h)).apply { setMargins(dp(7),dp(7),dp(7),dp(7)) }
  setOnFocusChangeListener { v,f -> v.background=glass(f); v.animate().scaleX(if(f) 1.05f else 1f).scaleY(if(f) 1.05f else 1f).setDuration(140).start() }
  setOnClickListener { action() }
 }
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.decorView.systemUiVisibility=5894
  val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(30),dp(18),dp(30),dp(12)); background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff263f60.toInt(),0xff101a2b.toInt(),0xff070c15.toInt())) }
  root.addView(label("Liquid Glass TV   •   Alpha 2",20f))
  menu=LinearLayout(this)
  for(n in listOf("Home","Movies","TV Shows","Apps","Settings")) menu.addView(tile(n,112,42){ show(n) })
  root.addView(menu)
  val scroll=ScrollView(this).apply { isFillViewport=true }
  body=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
  scroll.addView(body); root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  setContentView(root); show("Home"); menu.getChildAt(0).requestFocus()
 }
 private fun show(section:String) {
  body.removeAllViews()
  if(section=="Home"){
   body.addView(label("Your entertainment, together",30f).apply { setTypeface(null,Typeface.BOLD); setPadding(dp(8),dp(10),0,dp(10)) })
   row("Explore",listOf("Movies","TV Shows","Apps")) { show(it) }
   apps()
  } else if(section=="Apps") apps()
  else if(section=="Settings") row("Preferences",listOf("Device settings")) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
  else { body.addView(label(section,30f)); body.addView(label("Catalog connection planned for Alpha 3",18f)) }
 }
 private fun row(title:String,items:List<String>,action:(String)->Unit){
  body.addView(label(title,22f))
  val strip=LinearLayout(this)
  for(item in items) strip.addView(tile(item,165,86){ action(item) })
  body.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled=false; addView(strip) })
 }
 private fun apps(){
  val query=Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
  val entries=packageManager.queryIntentActivities(query,0).filter { it.activityInfo.packageName!=packageName }.sortedBy { it.loadLabel(packageManager).toString() }
  body.addView(label("Your apps",22f))
  val strip=LinearLayout(this)
  for(entry in entries){
   val name=entry.loadLabel(packageManager).toString()
   val card=tile(name,140,80){
    try { startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER).setClassName(entry.activityInfo.packageName,entry.activityInfo.name)) }
    catch(e:Exception){ Toast.makeText(this,"Unable to open app",Toast.LENGTH_SHORT).show() }
   }
   val icon=entry.loadIcon(packageManager); icon.setBounds(0,0,dp(36),dp(36)); card.setCompoundDrawables(null,icon,null,null); strip.addView(card)
  }
  if(entries.isEmpty()) strip.addView(label("No visible TV apps",18f))
  body.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled=false; addView(strip) })
 }
}

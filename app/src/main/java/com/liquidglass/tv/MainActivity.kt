package com.liquidglass.tv
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.widget.*
import android.view.Gravity
import android.view.View

class MainActivity: Activity() {
 private lateinit var body: LinearLayout
 private lateinit var nav: LinearLayout
 private var section="Home"
 private val providers=listOf("Netflix","Prime Video","Apple TV","Crunchyroll","YouTube","JioHotstar","ZEE5","Sony LIV","JioCinema")
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun glass(f:Boolean=false)=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(if(f) 0xff829ab8.toInt() else 0xff384a62.toInt(),0xff192333.toInt())).apply{cornerRadius=dp(18).toFloat();setStroke(dp(if(f) 2 else 1),if(f) Color.WHITE else 0xff62748a.toInt())}
 private fun label(s:String,z:Float)=TextView(this).apply{text=s;textSize=z;setTextColor(Color.WHITE);gravity=Gravity.CENTER_VERTICAL}
 private fun card(s:String,h:Int,action:()->Unit)=LinearLayout(this).apply{
 orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;isFocusable=true;isClickable=true;background=glass();minimumHeight=dp(h);setPadding(dp(8),dp(6),dp(8),dp(6))
 addView(label(s,16f).apply{gravity=Gravity.CENTER})
 setOnFocusChangeListener{v,f->v.background=glass(f);v.animate().scaleX(if(f)1.04f else 1f).scaleY(if(f)1.04f else 1f).setDuration(130).start()}
 setOnClickListener{action()}
 }
 private fun entries():List<ResolveInfo> = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER).flatMap{packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it),0)}.filter{it.activityInfo.packageName!=packageName}.distinctBy{it.activityInfo.packageName}.sortedBy{it.loadLabel(packageManager).toString().lowercase()}
 private fun launch(a:ResolveInfo){
 val p=a.activityInfo.packageName
 try{startActivity(packageManager.getLeanbackLaunchIntentForPackage(p) ?: packageManager.getLaunchIntentForPackage(p) ?: Intent(Intent.ACTION_MAIN).setClassName(p,a.activityInfo.name))}
 catch(e:Exception){Toast.makeText(this,"Unable to open this app",Toast.LENGTH_SHORT).show()}
 }
 override fun onCreate(savedInstanceState:Bundle?){
 super.onCreate(savedInstanceState)
 window.decorView.systemUiVisibility=5894
 val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(24),dp(12),dp(24),dp(12));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff314b69.toInt(),0xff182337.toInt(),0xff080d17.toInt()))}
 nav=LinearLayout(this).apply{gravity=Gravity.CENTER}
 for(n in listOf("Home","OTT","Apps","Settings","Profile")){nav.addView(card(n,42){show(n)},LinearLayout.LayoutParams(0,dp(46),1f).apply{setMargins(dp(4),dp(4),dp(4),dp(4))})}
 root.addView(nav)
 body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
 root.addView(ScrollView(this).apply{addView(body)},LinearLayout.LayoutParams(-1,0,1f))
 setContentView(root);show("Home");nav.getChildAt(0).requestFocus()
 }
 private fun grid(items:List<ResolveInfo>){
 val columns=if(resources.configuration.screenWidthDp>=900) 6 else 4
 for(chunk in items.chunked(columns)){
 val row=LinearLayout(this)
 for(a in chunk){
 val c=card(a.loadLabel(packageManager).toString(),90){launch(a)}
 c.addView(ImageView(this).apply{setImageDrawable(a.loadIcon(packageManager));scaleType=ImageView.ScaleType.FIT_CENTER},0,LinearLayout.LayoutParams(dp(48),dp(48)))
 row.addView(c,LinearLayout.LayoutParams(0,dp(96),1f).apply{setMargins(dp(5),dp(5),dp(5),dp(5))})
 }
 repeat(columns-chunk.size){row.addView(View(this),LinearLayout.LayoutParams(0,1,1f))}
 body.addView(row)
 }
 }
 private fun show(s:String){
 section=s;body.removeAllViews()
 val all=entries()
 val ott=all.filter{a->providers.any{a.loadLabel(packageManager).toString().contains(it,true)}}
 if(s=="Home"){
 body.addView(label("Liquid Glass TV",32f).apply{setTypeface(null,Typeface.BOLD)})
 body.addView(label("Your entertainment, together",18f))
 }
 when(s){
 "Home","OTT"->{body.addView(label("Streaming services",24f));grid(ott);if(ott.isEmpty())body.addView(label("No streaming apps detected. Install them from Google Play.",16f));if(s=="Home"){body.addView(label("Your apps",24f));grid(all)}}
 "Apps"->{body.addView(label("All installed apps",24f));grid(all)}
 "Settings"->body.addView(card("Device settings",70){startActivity(Intent(Settings.ACTION_SETTINGS))})
 "Profile"->body.addView(label("Local TV profile",26f))
 }
 }
 override fun onResume(){super.onResume();if(::body.isInitialized)show(section)}
}

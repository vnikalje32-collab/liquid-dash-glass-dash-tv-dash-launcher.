package com.liquidglass.tv
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import android.provider.Settings

class MainActivity:Activity(){
 private lateinit var root:FrameLayout
 private lateinit var stage:FrameLayout
 private lateinit var dock:LinearLayout
 private var index=2
 private var busy=false
 private var selectedCard:View?=null
 private var page="Home"
 private var actionFocus="Like"
 private val titles=listOf("Spider-Man: Across the Spider-Verse","Oppenheimer","Dune: Part Two","Godzilla x Kong","Interstellar")
 private val colors=listOf(0xff563a91.toInt(),0xffb24a22.toInt(),0xffd78028.toInt(),0xff95336d.toInt(),0xff26598c.toInt())
 private val saved by lazy{getSharedPreferences("movies",0)}
 private fun apps():List<ResolveInfo> = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER).flatMap{packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it),0)}.filter{it.activityInfo.packageName!=packageName}.distinctBy{it.activityInfo.packageName}
 private fun launch(a:ResolveInfo){try{startActivity(packageManager.getLeanbackLaunchIntentForPackage(a.activityInfo.packageName)?:packageManager.getLaunchIntentForPackage(a.activityInfo.packageName)?:Intent(Intent.ACTION_MAIN).setClassName(a.activityInfo.packageName,a.activityInfo.name))}catch(e:Exception){Toast.makeText(this,"Cannot open app",0).show()}}
 private fun glass(c:Int=0xff394258.toInt(),f:Boolean=false)=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(c,0xff141a30.toInt())).apply{cornerRadius=32f;setStroke(if(f)3 else 1,if(f)Color.WHITE else 0xff8290ad.toInt())}
 private fun label(s:String,z:Float)=TextView(this).apply{text=s;textSize=z;setTextColor(Color.WHITE);gravity=Gravity.CENTER}
 private fun button(s:String,action:()->Unit)=label(s,17f).apply{background=glass();isFocusable=true;isClickable=true;setOnClickListener{action()};setOnFocusChangeListener{v,f->v.background=glass(f=f);v.animate().scaleX(if(f)1.06f else 1f).scaleY(if(f)1.06f else 1f).setDuration(150).start()}}
 private fun place(parent:FrameLayout,v:View,x:Float,y:Float,w:Float,h:Float){val sw=root.width;val sh=root.height;parent.addView(v,FrameLayout.LayoutParams((sw*w).toInt(),(sh*h).toInt()).apply{leftMargin=(sw*x).toInt();topMargin=(sh*y).toInt()})}
 override fun onCreate(b:Bundle?){super.onCreate(b);window.decorView.systemUiVisibility=5894;root=FrameLayout(this);setContentView(root);root.post{render()}}
 private fun render(){
 root.removeAllViews();root.background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff302042.toInt(),0xff10182e.toInt(),0xff204576.toInt()))
 place(root,label("Liquid Glass TV",20f),.02f,.02f,.22f,.07f)
 place(root,label(java.text.SimpleDateFormat("EEE, d MMM  •  HH:mm",java.util.Locale.getDefault()).format(java.util.Date()),12f),.76f,.095f,.22f,.035f)
 val nav=LinearLayout(this).apply{background=glass()}
 for(n in listOf("Home","Discover","My List","Apps"))nav.addView(button(n){page=n;render()},LinearLayout.LayoutParams(0,-1,1f))
 place(root,nav,.26f,.02f,.48f,.07f)
 place(root,button("Search"){val e=EditText(this);android.app.AlertDialog.Builder(this).setTitle("Find movie").setView(e).setPositiveButton("Search"){_,_->val i=titles.indexOfFirst{it.contains(e.text.toString(),true)};if(i>=0){index=i;page="Discover";render()}}.setNegativeButton("Cancel",null).show()},.76f,.02f,.07f,.07f)
 place(root,button("⚙"){startActivity(Intent(Settings.ACTION_SETTINGS))},.84f,.02f,.06f,.07f)
 place(root,button("Profile"){android.app.AlertDialog.Builder(this).setTitle("Local profile").setMessage("Your watchlist is saved on this TV.").setPositiveButton("OK",null).show()},.91f,.02f,.07f,.07f)
 stage=FrameLayout(this);place(root,stage,0f,0f,1f,1f)
 if(page=="Home"||page=="Discover"){
 place(stage,label("Movie\nDiscovery\n\nBuild your watchlist",22f),.02f,.22f,.16f,.34f)
 for(offset in listOf(-2,2,-1,1,0)){
 val i=(index+offset+titles.size)%titles.size
 val center=offset==0
 val v=label(titles[i],if(center)26f else 17f).apply{background=glass(colors[i]);rotationY=offset*-9f;elevation=if(center)18f else 3f;isFocusable=false}
 if(center)selectedCard=v
 place(stage,v,.38f+offset*.095f,if(center).12f else .20f,if(center).24f else .18f,if(center).52f else .39f)
 }
 place(stage,label(titles[index]+"  •  Movie Discovery",16f),.24f,.635f,.55f,.04f)
 place(stage,button("←  ♡ Like"){actionFocus="Like";advance(true)},.18f,.68f,.20f,.09f)
 place(stage,button("▶ Watch Now"){val q=Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.google.com/search?q="+android.net.Uri.encode(titles[index]+" where to watch")));try{startActivity(q)}catch(e:Exception){Toast.makeText(this,"No browser available",0).show()}},.40f,.68f,.20f,.09f)
 place(stage,button("✕ Not Interested  →"){actionFocus="Skip";advance(false)},.65f,.68f,.25f,.09f)
 }else if(page=="My List"){val list=saved.getStringSet("liked",emptySet())?:emptySet();place(stage,label(if(list.isEmpty())"Your watchlist is empty" else list.joinToString("\n"),24f),.15f,.18f,.70f,.55f)}
 else{val grid=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};for(chunk in apps().chunked(6)){val row=LinearLayout(this@MainActivity);for(a in chunk)row.addView(button(a.loadLabel(packageManager).toString()){launch(a)},LinearLayout.LayoutParams(0,90,1f));grid.addView(row)};place(stage,ScrollView(this).apply{addView(grid)},.04f,.13f,.92f,.64f)}
 dock=LinearLayout(this).apply{background=glass();gravity=Gravity.CENTER;setPadding(18,12,18,12)}
 val all=apps();val names=listOf("Netflix","Prime Video","YouTube","Hotstar","Sony","ZEE5","Crunchyroll","Airtel","Apple TV","MX Player")
 for(n in names){val a=all.firstOrNull{it.loadLabel(packageManager).toString().contains(n,true)||(n=="MX Player" && it.activityInfo.packageName.startsWith("com.mxtech"))};val tile=button(n){if(a!=null)launch(a) else Toast.makeText(this,"Install "+n+" from Google Play",0).show()};if(a!=null){val icon=a.loadIcon(packageManager);val size=(root.height*.085f).toInt();icon.setBounds(0,0,size,size);tile.text="";tile.contentDescription=n;tile.setCompoundDrawables(null,icon,null,null)};dock.addView(tile,LinearLayout.LayoutParams(0,-1,1f).apply{setMargins(4,4,4,4)})}
 place(root,dock,.02f,.81f,.96f,.17f);nav.bringToFront();if(page=="Home"||page=="Discover"){val target=(0 until stage.childCount).map{stage.getChildAt(it)}.filterIsInstance<TextView>().firstOrNull{it.text.toString().contains(if(actionFocus=="Skip")"Not Interested" else "♡ Like")};target?.requestFocus()}else nav.getChildAt(0).requestFocus()
 }
 private fun advance(like:Boolean){if(busy)return;busy=true;if(like){val s=(saved.getStringSet("liked",emptySet())?:emptySet()).toMutableSet();s.add(titles[index]);saved.edit().putStringSet("liked",s).apply()}else{val s=(saved.getStringSet("skipped",emptySet())?:emptySet()).toMutableSet();s.add(titles[index]);saved.edit().putStringSet("skipped",s).apply()};(selectedCard?:stage).animate().translationX(if(like)-root.width*.55f else root.width*.55f).rotation(if(like)-12f else 12f).alpha(0f).setDuration(if(like)400L else 200L).withEndAction{index=(index+1)%titles.size;busy=false;render()}.start()}
}

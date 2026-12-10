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
 private var titles=listOf("Spider-Man: Across the Spider-Verse","Oppenheimer","Dune: Part Two","Godzilla x Kong","Interstellar")
 private val posters=mutableMapOf<String,String>()
 private val ids=mutableMapOf<String,Int>()
 private val executor=java.util.concurrent.Executors.newFixedThreadPool(3)
 private val colors=listOf(0xff563a91.toInt(),0xffb24a22.toInt(),0xffd78028.toInt(),0xff95336d.toInt(),0xff26598c.toInt())
 private val saved by lazy{getSharedPreferences("movies",0)}
 private fun apps():List<ResolveInfo> = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER,Intent.CATEGORY_LAUNCHER).flatMap{packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(it),0)}.filter{it.activityInfo.packageName!=packageName}.distinctBy{it.activityInfo.packageName}
 private fun launch(a:ResolveInfo){try{startActivity(packageManager.getLeanbackLaunchIntentForPackage(a.activityInfo.packageName)?:packageManager.getLaunchIntentForPackage(a.activityInfo.packageName)?:Intent(Intent.ACTION_MAIN).setClassName(a.activityInfo.packageName,a.activityInfo.name))}catch(e:Exception){Toast.makeText(this,"Cannot open app",0).show()}}
 private fun glass(c:Int=0xff394258.toInt(),f:Boolean=false)=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf((c and 0x00ffffff) or 0x99000000.toInt(),0x66141a30)).apply{cornerRadius=32f;setStroke(if(f)3 else 1,if(f)Color.WHITE else 0xff8290ad.toInt())}
 private fun label(s:String,z:Float)=TextView(this).apply{text=s;textSize=z;setTextColor(Color.WHITE);gravity=Gravity.CENTER}
 private fun button(s:String,action:()->Unit)=label(s,17f).apply{background=glass();isFocusable=true;isClickable=true;setOnClickListener{action()};setOnFocusChangeListener{v,f->v.background=glass(f=f);v.animate().scaleX(if(f)1.06f else 1f).scaleY(if(f)1.06f else 1f).setDuration(150).start()}}
 private fun place(parent:FrameLayout,v:View,x:Float,y:Float,w:Float,h:Float){val sw=root.width;val sh=root.height;parent.addView(v,FrameLayout.LayoutParams((sw*w).toInt(),(sh*h).toInt()).apply{leftMargin=(sw*x).toInt();topMargin=(sh*y).toInt()})}
 override fun onCreate(b:Bundle?){super.onCreate(b);window.decorView.systemUiVisibility=5894;root=FrameLayout(this);setContentView(root);root.post{render();if(saved.getString("tmdb_key","").orEmpty().isNotBlank())loadMovies()}}
 private fun render(){
 root.removeAllViews();root.background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff21182e.toInt(),0xff0b1020.toInt(),0xff183359.toInt()))
 place(root,label("Liquid Glass TV",20f),.02f,.02f,.22f,.07f)
 place(root,label(java.text.SimpleDateFormat("EEE, d MMM  •  HH:mm",java.util.Locale.getDefault()).format(java.util.Date()),12f),.76f,.095f,.22f,.035f)
 val nav=LinearLayout(this).apply{background=glass()}
 for(n in listOf("Home","Discover","My List","Apps"))nav.addView(button(n){page=n;render()},LinearLayout.LayoutParams(0,-1,1f))
 place(root,nav,.26f,.02f,.48f,.07f)
 place(root,button("Search"){val e=EditText(this);android.app.AlertDialog.Builder(this).setTitle("Find movie").setView(e).setPositiveButton("Search"){_,_->val i=titles.indexOfFirst{it.contains(e.text.toString(),true)};if(i>=0){index=i;page="Discover";render()}}.setNegativeButton("Cancel",null).show()},.76f,.02f,.07f,.07f)
 place(root,button("⚙"){android.app.AlertDialog.Builder(this).setItems(arrayOf("TMDB API setup","Android settings","Default Home app")){_,i->when(i){0->apiSetup();1->startActivity(Intent(Settings.ACTION_SETTINGS));2->try{startActivity(Intent(Settings.ACTION_HOME_SETTINGS))}catch(e:Exception){Toast.makeText(this,"Home selection unavailable",0).show()}}}.show()},.84f,.02f,.06f,.07f)
 place(root,button("Profile"){android.app.AlertDialog.Builder(this).setTitle("Local profile").setMessage("Your watchlist is saved on this TV.").setPositiveButton("OK",null).show()},.91f,.02f,.07f,.07f)
 stage=FrameLayout(this);place(root,stage,0f,0f,1f,1f)
 if(page=="Home"||page=="Discover"){
 place(stage,label("Movie\nDiscovery\n\nBuild your watchlist",22f),.02f,.22f,.16f,.34f)
 for(offset in listOf(-2,2,-1,1,0)){
 val i=(index+offset+titles.size)%titles.size
 val center=offset==0
 val v=FrameLayout(this).apply{background=glass();clipToOutline=true;rotationY=offset*-9f;elevation=if(center)18f else 3f;isFocusable=false};val poster=ImageView(this).apply{scaleType=ImageView.ScaleType.CENTER_CROP};v.addView(poster,FrameLayout.LayoutParams(-1,-1));val title=label(titles[i],if(center)20f else 14f);v.addView(title,FrameLayout.LayoutParams(-1,-1));posters[titles[i]]?.let{url->executor.execute{try{val bitmap=java.net.URL(url).openStream().use{android.graphics.BitmapFactory.decodeStream(it)};runOnUiThread{if(bitmap!=null){poster.setImageBitmap(bitmap);title.visibility=View.GONE}}}catch(e:Exception){}}}
 if(center)selectedCard=v
 place(stage,v,.38f+offset*.095f,if(center).12f else .20f,if(center).24f else .18f,if(center).52f else .39f)
 }
 place(stage,label(titles[index]+"  •  Movie Discovery",16f),.24f,.635f,.55f,.04f)
 place(stage,button("←  ♡ Like"){actionFocus="Like";advance(true)},.18f,.68f,.20f,.09f)
 place(stage,button("▶ Watch Now"){chooseStreamingApp()},.40f,.68f,.20f,.09f)
 place(stage,button("✕ Not Interested  →"){actionFocus="Skip";advance(false)},.65f,.68f,.25f,.09f)
 }else if(page=="My List"){val list=saved.getStringSet("liked",emptySet())?:emptySet();place(stage,label(if(list.isEmpty())"Your watchlist is empty" else list.joinToString("\n"),24f),.15f,.18f,.70f,.55f)}
 else{val grid=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};for(chunk in apps().chunked(6)){val row=LinearLayout(this@MainActivity);for(a in chunk)row.addView(button(a.loadLabel(packageManager).toString()){launch(a)},LinearLayout.LayoutParams(0,90,1f));grid.addView(row)};place(stage,ScrollView(this).apply{addView(grid)},.04f,.13f,.92f,.64f)}
 dock=LinearLayout(this).apply{background=glass();gravity=Gravity.CENTER;setPadding(18,12,18,12)}
 val all=apps();val names=listOf("Netflix","Prime Video","YouTube","Hotstar","Sony","ZEE5","Crunchyroll","Airtel","Apple TV","MX Player")
 for(n in names){val a=all.firstOrNull{it.loadLabel(packageManager).toString().contains(n,true)||(n=="MX Player" && it.activityInfo.packageName.startsWith("com.mxtech"))};val tile=button(n){if(a!=null)launch(a) else Toast.makeText(this,"Install "+n+" from Google Play",0).show()};if(a!=null){val icon=a.loadIcon(packageManager);val size=(root.height*.065f).toInt();icon.setBounds(0,0,size,size);tile.text=n;tile.textSize=12f;tile.contentDescription=n;tile.setCompoundDrawables(null,icon,null,null)};dock.addView(tile,LinearLayout.LayoutParams(0,-1,1f).apply{setMargins(4,4,4,4)})}
 place(root,dock,.02f,.81f,.96f,.17f);nav.bringToFront();if(page=="Home"||page=="Discover"){val target=(0 until stage.childCount).map{stage.getChildAt(it)}.filterIsInstance<TextView>().firstOrNull{it.text.toString().contains(if(actionFocus=="Skip")"Not Interested" else "♡ Like")};target?.requestFocus()}else nav.getChildAt(0).requestFocus()
 }
 private fun chooseStreamingApp(){val available=apps().filter{a->listOf("Netflix","Prime Video","YouTube","Hotstar","Sony","ZEE5","Crunchyroll","Airtel","Apple TV","MX Player").any{a.loadLabel(packageManager).toString().contains(it,true)}};if(available.isEmpty()){Toast.makeText(this,"No streaming apps detected",0).show();return};android.app.AlertDialog.Builder(this).setTitle("Open streaming app — movie availability not verified").setItems(available.map{it.loadLabel(packageManager).toString()}.toTypedArray()){_,i->launch(available[i])}.show()}
 private fun apiSetup(){val e=EditText(this).apply{inputType=129;hint="TMDB v3 API key"};android.app.AlertDialog.Builder(this).setTitle("TMDB API setup").setView(e).setPositiveButton("Connect"){_,_->saved.edit().putString("tmdb_key",e.text.toString().trim()).apply();loadMovies()}.setNegativeButton("Cancel",null).show()}
 private fun loadMovies(){val key=saved.getString("tmdb_key","").orEmpty();if(key.isBlank())return;executor.execute{try{val url=java.net.URL("https://api.themoviedb.org/3/trending/movie/week?api_key="+android.net.Uri.encode(key));val conn=url.openConnection().apply{connectTimeout=10000;readTimeout=10000};val arr=org.json.JSONObject(conn.getInputStream().bufferedReader().use{it.readText()}).getJSONArray("results");val names=mutableListOf<String>();val images=mutableMapOf<String,String>();val movieIds=mutableMapOf<String,Int>();for(i in 0 until arr.length()){val m=arr.getJSONObject(i);val name=m.optString("title");val poster=m.optString("poster_path");if(name.isNotBlank()&&poster.startsWith("/")){names.add(name);images[name]="https://image.tmdb.org/t/p/w500"+poster;movieIds[name]=m.getInt("id")}};runOnUiThread{if(names.size>=5){titles=names;posters.putAll(images);ids.putAll(movieIds);index=2;render()}else Toast.makeText(this,"Not enough movies returned",0).show()}}catch(e:Exception){runOnUiThread{Toast.makeText(this,"TMDB connection failed. Check key and network.",1).show()}}}}
 private fun advance(like:Boolean){if(busy)return;busy=true;if(like){val s=(saved.getStringSet("liked",emptySet())?:emptySet()).toMutableSet();s.add(titles[index]);saved.edit().putStringSet("liked",s).apply()}else{val s=(saved.getStringSet("skipped",emptySet())?:emptySet()).toMutableSet();s.add(titles[index]);saved.edit().putStringSet("skipped",s).apply()};(selectedCard?:stage).animate().translationX(if(like)-root.width*.55f else root.width*.55f).rotation(if(like)-12f else 12f).alpha(0f).setDuration(if(like)400L else 200L).withEndAction{index=(index+1)%titles.size;busy=false;render()}.start()}
}

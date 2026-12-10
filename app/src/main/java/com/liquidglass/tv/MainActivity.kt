package com.liquidglass.tv
import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.*
import android.view.View

class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48,32,48,32); background = GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff172b46.toInt(),0xff090d18.toInt())) }
  root.addView(TextView(this).apply { text = "Liquid Glass TV"; textSize = 32f; setTextColor(Color.WHITE) })
  root.addView(TextView(this).apply { text = "Movies • Preview"; textSize = 22f; setTextColor(Color.LTGRAY) })
  val scroll = ScrollView(this)
  val grid = GridLayout(this).apply { columnCount = 4 }
  for (i in 1..12) {
   val tile = Button(this).apply {
    text = "Movie $i"; isFocusable = true; setTextColor(Color.WHITE)
    setOnFocusChangeListener { v, focused -> v.alpha = if(focused) 1f else 0.65f }
    setOnClickListener { Toast.makeText(this@MainActivity,"Movie data not connected yet",Toast.LENGTH_SHORT).show() }
   }
   grid.addView(tile, GridLayout.LayoutParams().apply { width = 220; height = 140; setMargins(8,8,8,8) })
  }
  scroll.addView(grid); root.addView(scroll); setContentView(root)
  grid.getChildAt(0).requestFocus()
 }
}

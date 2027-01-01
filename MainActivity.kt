package com.example.gameplaysimulator

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(247,248,250)
    private val ink = Color.rgb(28,31,37)
    private val muted = Color.rgb(105,111,120)
    private val blue = Color.rgb(0,162,255)
    private val green = Color.rgb(0,176,92)
    private lateinit var root: FrameLayout
    private var player: VideoView? = null
    private var paused = false
    private val pickVideo = 74

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        showHome()
    }
    private fun dp(n:Int)= (n*resources.displayMetrics.density).toInt()
    private fun base(): FrameLayout { root=FrameLayout(this); root.setBackgroundColor(bg); setContentView(root); return root }
    private fun txt(s:String,size:Float=14f,color:Int=ink,bold:Boolean=false):TextView = TextView(this).apply { text=s; textSize=size; setTextColor(color); if(bold)setTypeface(typeface,Typeface.BOLD) }
    private fun btn(s:String,color:Int=blue,action:()->Unit):Button = Button(this).apply { text=s; textSize=12f; isAllCaps=false; setTextColor(Color.WHITE); setBackgroundColor(color); setOnClickListener{action()} }
    private fun label(s:String):TextView=txt(s,18f,ink,true).apply{setPadding(dp(18),dp(15),dp(18),dp(8))}
    private fun showHome(){
        val f=base(); val page=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        val top=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(16),dp(12),dp(16),dp(10))}
        top.addView(txt("R",23f,Color.rgb(230,50,65),true)); top.addView(txt("BLOX",20f,ink,true)); top.addView(Space(this),LinearLayout.LayoutParams(0,1,1f)); top.addView(txt("⌕  Search",14f,muted,false)); top.addView(txt("   ◉   ●",18f,ink,true))
        page.addView(top)
        val tabs=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(14),0,dp(14),dp(8))}
        listOf("For You","Charts").forEachIndexed{idx,t-> val v=txt(t,14f,if(idx==0)ink else muted,idx==0);v.setPadding(dp(10),dp(8),dp(18),dp(8));tabs.addView(v) }
        page.addView(tabs)
        val actions=LinearLayout(this).apply{gravity=Gravity.CENTER;setPadding(dp(8),dp(8),dp(8),dp(8))}
        listOf("＋\nAdd Friends","▦\nShare QR").forEach{val v=txt(it,13f,ink,true).apply{gravity=Gravity.CENTER;setPadding(dp(22),dp(10),dp(22),dp(10))};actions.addView(v)}
        page.addView(actions)
        page.addView(label("Continue  ›"))
        val sc=HorizontalScrollView(this); val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setPadding(dp(14),dp(4),dp(14),dp(12))}
        gameTile("GRAND\nTHEFT\nAUTO VI","GTA 6",Color.rgb(246,143,150)){showGamePage()}.also{row.addView(it)}
        gameTile("CITY LIFE","City Life",Color.rgb(245,190,199)){}.also{row.addView(it)}
        gameTile("BLOX FRUITS","Blox Fruits",Color.rgb(255,170,55)){}.also{row.addView(it)}
        gameTile("RIVALS","Rivals",Color.rgb(65,65,80)){}.also{row.addView(it)}
        gameTile("HYPER REAL","Hyper Realistic",Color.rgb(60,155,220)){}.also{row.addView(it)}
        sc.addView(row);page.addView(sc)
        page.addView(label("Recommended for you  ›"))
        val hint=txt("Tap the GTA 6 tile to open its experience page.",13f,muted).apply{setPadding(dp(18),dp(4),dp(18),dp(12))};page.addView(hint)
        page.addView(Space(this),LinearLayout.LayoutParams(1,0,1f))
        page.addView(bottomNav("Home"))
        f.addView(page)
    }
    private fun gameTile(art:String,name:String,color:Int,onClick:()->Unit):View{
        val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(4),dp(4),dp(4),dp(4));setOnClickListener{onClick()}}
        val image=FrameLayout(this).apply{setBackgroundColor(color)}
        val title=txt(art,18f,Color.WHITE,true).apply{gravity=Gravity.CENTER;textAlignment=View.TEXT_ALIGNMENT_CENTER}
        image.addView(title,FrameLayout.LayoutParams(dp(142),dp(102),Gravity.CENTER));box.addView(image)
        box.addView(txt(name,12f,ink,true).apply{setPadding(dp(3),dp(7),0,0)})
        box.addView(txt("▶  Experience",10f,muted).apply{setPadding(dp(3),dp(2),0,0)})
        return box
    }
    private fun bottomNav(active:String):View{
        val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setPadding(0,dp(8),0,dp(8));setBackgroundColor(Color.WHITE)}
        listOf("⌂\nHome","▤\nDiscover","▣\nChat","☺\nAvatar","•••\nMore").forEach{item->val name=item.substringAfter('\n');val v=txt(item,11f,if(name==active)blue else muted,true).apply{gravity=Gravity.CENTER;setPadding(dp(13),0,dp(13),0);setOnClickListener{when(name){"Home"->showHome();"Discover"->showDiscover();"Chat"->showChat();"Avatar"->showAvatar();else->showMore()}}};bar.addView(v)}
        return bar
    }
    private fun shell(title:String,content:LinearLayout,active:String){val f=base();val col=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};col.addView(txt("‹     $title",20f,ink,true).apply{setPadding(dp(18),dp(18),dp(12),dp(14));setOnClickListener{showHome()}});val scroll=ScrollView(this);scroll.addView(content);col.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));col.addView(bottomNav(active));f.addView(col)}
    private fun showGamePage(){
        val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL}
        val banner=FrameLayout(this).apply{setBackgroundColor(Color.rgb(246,143,150))}
        banner.addView(txt("VICE CITY  •  GRAND THEFT AUTO VI",20f,Color.WHITE,true).apply{gravity=Gravity.CENTER;textAlignment=View.TEXT_ALIGNMENT_CENTER},FrameLayout.LayoutParams(-1,dp(155)))
        c.addView(banner,LinearLayout.LayoutParams(-1,dp(155)))
        c.addView(txt("Grand Theft Auto VI",21f,ink,true).apply{setPadding(dp(18),dp(12),dp(18),dp(3))})
        c.addView(txt("Fan-made video experience  •  Not an official Roblox or Rockstar game",11f,muted).apply{setPadding(dp(18),0,dp(18),dp(10))})
        val play=btn("▶   PLAY",green){chooseVideo()};c.addView(play,LinearLayout.LayoutParams(-1,dp(52)).apply{setMargins(dp(18),dp(8),dp(18),dp(10))})
        c.addView(txt("👍  90%     ♡  Favourite       ↗  Share       ⋯",13f,muted).apply{setPadding(dp(18),dp(10),dp(18),dp(12))})
        c.addView(label("About this experience"));c.addView(txt("Choose a walkthrough video from your device. The on-screen joystick and buttons are interactive visual overlays; they do not control the recorded gameplay.",13f,muted).apply{setPadding(dp(18),dp(4),dp(18),dp(18))})
        c.addView(label("Screenshots"));c.addView(txt("Vice City • Open-world driving • Story gameplay",12f,muted).apply{setPadding(dp(18),dp(4),dp(18),dp(20))})
        shell("Experience",c,"Discover")
    }
    private fun showDiscover(){val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};c.addView(label("For You"));c.addView(txt("Find experiences to explore.",13f,muted).apply{setPadding(dp(18),0,dp(18),dp(14))});c.addView(btn("GRAND THEFT AUTO VI  ·  OPEN",blue){showGamePage()});shell("Discover",c,"Discover")}
    private fun showAvatar(){val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER_HORIZONTAL};c.addView(txt("🧑🏻‍🚀",92f,ink).apply{setPadding(0,dp(30),0,dp(10))});c.addView(txt("Your Avatar",22f,ink,true));c.addView(txt("Block-style character preview",13f,muted));c.addView(btn("CUSTOMIZE AVATAR",blue){Toast.makeText(this@MainActivity,"Avatar customization demo",Toast.LENGTH_SHORT).show()});shell("Avatar",c,"Avatar")}
    private fun showChat(){val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};c.addView(label("Messages"));c.addView(txt("This is a local demo chat. It is not connected to Roblox or other users.",13f,muted).apply{setPadding(dp(18),0,dp(18),dp(12))});c.addView(txt("No messages yet",16f,ink,true).apply{gravity=Gravity.CENTER;paddingAll(dp(38))});val input=EditText(this).apply{hint="Write a demo message…"};c.addView(input);c.addView(btn("SEND DEMO MESSAGE",blue){if(input.text.isNotBlank()){c.addView(txt("You: ${input.text}",14f,ink).apply{setPadding(dp(18),dp(10),dp(18),dp(10))});input.text.clear()}});shell("Chat",c,"Chat")}
    private fun showMore(){val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};listOf("Settings","Help","About this simulator","Privacy").forEach{c.addView(txt("›  $it",16f,ink).apply{setPadding(dp(20),dp(18),dp(20),dp(18))})};shell("More",c,"More")}
    private fun chooseVideo(){val i=Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="video/*"};startActivityForResult(i,pickVideo)}
    @Deprecated("Compatibility") override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==pickVideo&&resultCode==RESULT_OK){data?.data?.let{uri->try{contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){};showGameplay(uri)}}}
    private fun showGameplay(uri:Uri){
        requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.decorView.systemUiVisibility=(View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        val f=base();val vv=VideoView(this);player=vv;vv.setVideoURI(uri);vv.setOnPreparedListener{it.isLooping=true;vv.start()};vv.setOnErrorListener{_,_,_->Toast.makeText(this,"Could not play this video. Try another video.",Toast.LENGTH_LONG).show();true};f.addView(vv,FrameLayout.LayoutParams(-1,-1))
        val top=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(10),dp(4),dp(10),dp(4));setBackgroundColor(0x66000000)}
        val title=txt("GTA VI  ·  VIDEO SIMULATOR",12f,Color.WHITE,true);top.addView(title,LinearLayout.LayoutParams(0,dp(40),1f));top.addView(btn("Ⅱ",Color.DKGRAY){if(vv.isPlaying){vv.pause();paused=true}else{vv.start();paused=false}});top.addView(btn("EXIT",Color.DKGRAY){vv.stopPlayback();requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_VISIBLE;showGamePage()});f.addView(top,FrameLayout.LayoutParams(-1,dp(48),Gravity.TOP))
        val joy=Joystick(this);f.addView(joy,FrameLayout.LayoutParams(dp(145),dp(145),Gravity.START or Gravity.BOTTOM).apply{leftMargin=dp(24);bottomMargin=dp(20)})
        val buttons=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER}
        listOf("JUMP     RUN","ACTION    INTERACT").forEach{line->val r=LinearLayout(this).apply{gravity=Gravity.END};line.split("     ","    ").filter{it.isNotBlank()}.forEach{word->r.addView(btn(word,0x88444444.toInt()){Toast.makeText(this@MainActivity,"$word",Toast.LENGTH_SHORT).show()})};buttons.addView(r)}
        f.addView(buttons,FrameLayout.LayoutParams(dp(230),dp(112),Gravity.END or Gravity.BOTTOM).apply{rightMargin=dp(22);bottomMargin=dp(22)})
        f.addView(txt("DEMO CONTROLS • DO NOT CONTROL VIDEO",9f,Color.WHITE,true).apply{setBackgroundColor(0x55000000);setPadding(dp(8),dp(4),dp(8),dp(4))},FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply{bottomMargin=dp(5)})
    }
    override fun onBackPressed(){requestedOrientation=android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;window.decorView.systemUiVisibility=View.SYSTEM_UI_FLAG_VISIBLE;showHome()}
}
private fun TextView.paddingAll(v:Int){setPadding(v,v,v,v)}
private class Joystick(context:android.content.Context):View(context){private val p=android.graphics.Paint(3);private var x=0f;private var y=0f;override fun onDraw(c:android.graphics.Canvas){val cx=width/2f;val cy=height/2f;val r=width*.44f;p.color=0x66000000;c.drawCircle(cx,cy,r,p);p.color=0x99FFFFFF;p.style=android.graphics.Paint.Style.STROKE;p.strokeWidth=3f;c.drawCircle(cx,cy,r,p);p.style=android.graphics.Paint.Style.FILL;p.color=0xCCFFFFFF;c.drawCircle(cx+x,cy+y,r*.32f,p)};override fun onTouchEvent(e:MotionEvent):Boolean{val cx=width/2f;val cy=height/2f;val max=width*.28f;when(e.actionMasked){MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE->{var dx=e.x-cx;var dy=e.y-cy;val len=kotlin.math.sqrt(dx*dx+dy*dy);if(len>max){dx=dx/len*max;dy=dy/len*max};x=dx;y=dy;invalidate();return true};MotionEvent.ACTION_UP,MotionEvent.ACTION_CANCEL->{x=0f;y=0f;invalidate();performClick();return true}};return true};override fun performClick():Boolean{super.performClick();return true}}

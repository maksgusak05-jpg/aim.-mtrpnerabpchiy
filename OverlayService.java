package com.panda.matreshka;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class OverlayService extends Service {
    WindowManager wm;
    WindowManager.LayoutParams panelLp, visualLp;
    View panel;
    VisualView visual;
    SharedPreferences prefs;
    boolean visible = true;
    int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density); }
    @Override public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        prefs=getSharedPreferences("panda_assist",MODE_PRIVATE);
        addVisual();
        addPanel();
    }

    void addVisual() {
        visual=new VisualView();
        visualLp=new WindowManager.LayoutParams(-1,-1,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE |
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        visualLp.gravity=Gravity.TOP|Gravity.START;
        wm.addView(visual,visualLp);
    }

    TextView txt(String s,int size) {
        TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(size); return t;
    }

    void addPanel() {
        LinearLayout root=new LinearLayout(this); root.setOrientation(1);
        root.setPadding(dp(13),dp(11),dp(13),dp(11));
        GradientDrawable bg=new GradientDrawable(); bg.setColor(0xF0182032);
        bg.setCornerRadius(dp(16)); bg.setStroke(dp(1),0xFF8B5CF6); root.setBackground(bg);
        TextView head=txt("PANDA  •  MATRESHKA",14); root.addView(head);
        TextView state=txt("",13); state.setPadding(dp(8),dp(8),dp(8),dp(8));
        state.setGravity(Gravity.CENTER); root.addView(state);
        updateState(state);
        state.setOnClickListener(v->{ visible=!visible; prefs.edit().putBoolean("visible",visible).apply(); visual.setVisibility(visible?View.VISIBLE:View.GONE); updateState(state); });
        slider(root,"Радиус круга","radius",prefs.getInt("radius",180),30,450);
        slider(root,"Прозрачность","alpha",prefs.getInt("alpha",170),30,255);
        TextView hint=txt("Визуальный ориентир. Не наводит оружие и не отслеживает игроков.",10);
        hint.setTextColor(0xFFB8C0D4); hint.setPadding(0,dp(7),0,dp(8)); root.addView(hint);
        TextView close=txt("ЗАКРЫТЬ  ×",12); close.setGravity(Gravity.CENTER);
        close.setPadding(dp(8),dp(8),dp(8),dp(8)); close.setBackgroundColor(0xFF4C1D95);
        close.setOnClickListener(v->stopSelf()); root.addView(close);
        head.setOnTouchListener(new View.OnTouchListener(){
            int sx,sy; float x,y;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==0){sx=panelLp.x;sy=panelLp.y;x=e.getRawX();y=e.getRawY();return true;}
                if(e.getAction()==2){panelLp.x=sx+(int)(e.getRawX()-x);panelLp.y=sy+(int)(e.getRawY()-y);wm.updateViewLayout(panel,panelLp);return true;}
                return true;
            }
        });
        panelLp=new WindowManager.LayoutParams(dp(270),-2,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        panelLp.gravity=Gravity.TOP|Gravity.START; panelLp.x=dp(14);panelLp.y=dp(100);
        panel=root;wm.addView(panel,panelLp);
    }

    void updateState(TextView t){t.setText(visible?"ВИЗУАЛЬНЫЙ ОРИЕНТИР: ВКЛ":"ВИЗУАЛЬНЫЙ ОРИЕНТИР: ВЫКЛ");t.setBackgroundColor(visible?0xFF166534:0xFF374151);}
    void slider(LinearLayout root,String name,String key,int initial,int min,int max){
        TextView label=txt(name+": "+initial,12);label.setPadding(0,dp(8),0,0);root.addView(label);
        SeekBar bar=new SeekBar(this);bar.setMax(max-min);bar.setProgress(initial-min);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int p,boolean from){int val=p+min;label.setText(name+": "+val);if(from){prefs.edit().putInt(key,val).apply();visual.invalidate();}}
            public void onStartTrackingTouch(SeekBar b){} public void onStopTrackingTouch(SeekBar b){}
        });root.addView(bar);
    }

    class VisualView extends View {
        Paint p=new Paint(3);
        VisualView(){super(OverlayService.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        protected void onDraw(Canvas c){
            super.onDraw(c);
            if(!visible)return;
            int radius=prefs.getInt("radius",180), alpha=prefs.getInt("alpha",170);
            float cx=getWidth()/2f,cy=getHeight()/2f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(Color.argb(alpha,167,139,250));
            c.drawCircle(cx,cy,dp(radius),p);
            p.setStrokeWidth(dp(2));p.setColor(Color.argb(Math.min(255,alpha+40),255,255,255));
            c.drawLine(cx-dp(9),cy,cx+dp(9),cy,p);c.drawLine(cx,cy-dp(9),cx,cy+dp(9),p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(alpha,167,139,250));c.drawCircle(cx,cy,dp(2),p);
        }
    }

    @Override public void onDestroy(){
        try{if(panel!=null)wm.removeView(panel);}catch(Exception ignored){}
        try{if(visual!=null)wm.removeView(visual);}catch(Exception ignored){}
        super.onDestroy();
    }
}

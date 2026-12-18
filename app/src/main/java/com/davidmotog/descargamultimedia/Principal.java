package com.davidmotog.descargamultimedia;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;

public class Principal extends Activity {
    private static final int VERDE=0xff173b2f, TINTA=0xff192f27, PAPEL=0xfff5f5ef, LIMA=0xffd9f57c, GRIS=0xff52645c;
    private EditText enlace;
    private Button mp3,mp4,accion,pegar,abrir;
    private ProgressBar barra;
    private TextView estado,detalle;
    private boolean audio;
    private final Handler reloj = new Handler(Looper.getMainLooper());
    private final Runnable refrescar = new Runnable() {
        public void run() { mostrar(); reloj.postDelayed(this,400); }
    };

    private int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    private LinearLayout caja(boolean vertical,int margen) {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(vertical?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        l.setPadding(dp(margen),dp(margen),dp(margen),dp(margen));
        return l;
    }
    private GradientDrawable fondo(int color,int radio) {
        GradientDrawable g=new GradientDrawable();
        g.setColor(color); g.setCornerRadius(dp(radio));
        return g;
    }
    private TextView texto(String s,int tam,int color,boolean negrita) {
        TextView t=new TextView(this);
        t.setText(s); t.setTextSize(tam); t.setTextColor(color);
        if(negrita)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0,dp(4),0,dp(4));
        return t;
    }
    private Button boton(String s,View.OnClickListener listener) {
        Button b=new Button(this);
        b.setText(s); b.setTextSize(15); b.setAllCaps(false);
        b.setMinHeight(dp(48)); b.setMinimumHeight(dp(48)); b.setMinWidth(0);
        b.setTextColor(VERDE); b.setBackground(fondo(PAPEL,12)); b.setElevation(0);
        b.setPadding(dp(13),dp(10),dp(13),dp(10)); b.setOnClickListener(listener);
        return b;
    }
    private void hueco(LinearLayout l,int n) { l.addView(new View(this),dp(n),dp(n)); }
    private void flexible(LinearLayout l,View v) { l.addView(v,new LinearLayout.LayoutParams(0,-2,1)); }
    private void formato(boolean a) {
        audio=a;
        for(Button b:new Button[]{mp3,mp4}) {
            boolean activo=(b==mp3)==a;
            b.setSelected(activo);
            b.setBackground(fondo(activo?LIMA:PAPEL,12));
            b.setTypeface(activo?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
        }
        mostrar();
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(PAPEL);
        scroll.setFitsSystemWindows(true);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        LinearLayout raiz=caja(true,0);
        scroll.addView(raiz);
        LinearLayout cab=caja(false,18);
        cab.setBackgroundColor(VERDE);
        ImageView logo=new ImageView(this);
        logo.setImageResource(R.drawable.dm);
        cab.addView(logo,dp(46),dp(46));hueco(cab,12);
        LinearLayout marca=caja(true,0);
        marca.addView(texto("Descarga Multimedia",19,Color.WHITE,true));
        try { marca.addView(texto("Android   ·   v"+getPackageManager().getPackageInfo(getPackageName(),0).versionName,12,LIMA,false)); }
        catch(PackageManager.NameNotFoundException ignored){}
        flexible(cab,marca);raiz.addView(cab);
        LinearLayout zona=caja(true,18);raiz.addView(zona);
        zona.addView(texto("Nueva descarga",28,TINTA,true));hueco(zona,14);
        LinearLayout tarjeta=caja(true,16);
        tarjeta.setBackground(fondo(Color.WHITE,18));zona.addView(tarjeta);
        tarjeta.addView(texto("Enlace de vídeo o audio",14,TINTA,true));
        LinearLayout fila=caja(false,0);
        enlace=new EditText(this);
        enlace.setTextSize(16);enlace.setTextColor(TINTA);enlace.setHint("https://…");
        enlace.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        enlace.setSingleLine(true);enlace.setBackgroundTintList(ColorStateList.valueOf(VERDE));
        flexible(fila,enlace);hueco(fila,8);
        pegar=boton("Pegar",v->{
            ClipData clip=getSystemService(ClipboardManager.class).getPrimaryClip();
            if(clip!=null && clip.getItemCount()>0)poner(clip.getItemAt(0).getText());
            else mensaje("Copia primero un enlace.");
        });
        fila.addView(pegar);tarjeta.addView(fila);hueco(tarjeta,16);
        tarjeta.addView(texto("Formato de salida",14,TINTA,true));hueco(tarjeta,6);
        LinearLayout opciones=caja(false,0);
        mp3=boton("Audio · MP3",v->formato(true));mp4=boton("Vídeo · MP4",v->formato(false));
        flexible(opciones,mp3);hueco(opciones,8);flexible(opciones,mp4);tarjeta.addView(opciones);
        hueco(tarjeta,18);tarjeta.addView(texto("Descargas / Descarga Multimedia",13,GRIS,false));
        hueco(tarjeta,10);accion=boton("Descargar",v->iniciar());
        accion.setTextColor(Color.WHITE);accion.setBackground(fondo(VERDE,12));
        tarjeta.addView(accion,-1,-2);hueco(zona,16);
        LinearLayout actividad=caja(true,16);actividad.setBackground(fondo(Color.WHITE,18));zona.addView(actividad);
        estado=texto("",17,VERDE,true);actividad.addView(estado);
        barra=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        barra.setProgressTintList(ColorStateList.valueOf(VERDE));actividad.addView(barra,-1,dp(18));
        detalle=texto("",14,GRIS,false);detalle.setTextIsSelectable(true);actividad.addView(detalle);
        abrir=boton("Abrir archivo",v->abrir(new Intent(Intent.ACTION_VIEW).setDataAndType(Descarga.resultado,Descarga.tipo)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)));
        actividad.addView(abrir,-1,-2);hueco(actividad,6);
        actividad.addView(boton("Ver descargas",v->abrir(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))),-1,-2);
        hueco(zona,14);zona.addView(texto("Descarga solo contenido propio o que tengas permiso para guardar.",13,GRIS,false));
        setContentView(scroll);
        formato(b!=null && b.getBoolean("audio"));
        if(b!=null) enlace.setText(b.getString("url")); else recibir(getIntent());
    }
    private void abrir(Intent i) {
        try { startActivity(i); } catch (RuntimeException e) { mensaje("No se encontró una aplicación para abrirlo."); }
    }
    private void poner(CharSequence texto) {
        String s=Enlace.extraer(texto==null?null:texto.toString());
        if(s.isEmpty()) mensaje("No se encontró un enlace HTTP o HTTPS válido.");
        else {enlace.setText(s); enlace.setSelection(s.length());}
    }
    private void recibir(Intent i) {
        if(Intent.ACTION_SEND.equals(i.getAction()))poner(i.getCharSequenceExtra(Intent.EXTRA_TEXT));
    }
    private void mensaje(String texto) {Toast.makeText(this,texto,Toast.LENGTH_LONG).show();}
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);recibir(i);}
    @Override protected void onSaveInstanceState(Bundle b){
        super.onSaveInstanceState(b);b.putString("url",enlace.getText().toString());b.putBoolean("audio",audio);
    }
    @Override protected void onStart(){super.onStart();refrescar.run();}
    @Override protected void onStop(){reloj.removeCallbacks(refrescar);super.onStop();}
    private void iniciar() {
        if(Descarga.ocupada){Descarga.cancelar();return;}
        String url=Enlace.extraer(enlace.getText().toString());
        if(url.isEmpty()){enlace.setError("Introduce un enlace válido");return;}
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED
            && !getPreferences(0).getBoolean("preguntado",false)){
            getPreferences(0).edit().putBoolean("preguntado",true).apply();
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},1);
            return;
        }
        startForegroundService(new Intent(this,Descarga.class).putExtra("url",url).putExtra("audio",audio));
    }
    @Override public void onRequestPermissionsResult(int code,String[] perms,int[] res){
        super.onRequestPermissionsResult(code,perms,res);
        if(code==1 && !Descarga.ocupada) iniciar();
    }
    private void mostrar() {
        boolean busy=Descarga.ocupada;
        int p=Descarga.porcentaje;
        estado.setText(Descarga.estado+(busy && p>=0?"  ·  "+p+" %":""));
        if(!detalle.getText().toString().equals(Descarga.detalle))detalle.setText(Descarga.detalle);
        detalle.setVisibility(Descarga.detalle.isEmpty()?View.GONE:View.VISIBLE);
        barra.setVisibility(busy?View.VISIBLE:View.GONE);barra.setIndeterminate(p<0);
        if(p>=0)barra.setProgress(p);
        accion.setText(busy?"Cancelar descarga":audio?"Descargar MP3":"Descargar MP4");
        for(View v:new View[]{mp3,mp4,pegar,enlace})v.setEnabled(!busy);
        abrir.setVisibility(!busy && Descarga.resultado!=null?View.VISIBLE:View.GONE);
    }
}

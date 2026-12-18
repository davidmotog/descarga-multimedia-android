package com.davidmotog.descargamultimedia;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import com.yausername.ffmpeg.FFmpeg;
import com.yausername.youtubedl_android.*;
import java.io.*;
import java.util.UUID;
import kotlin.Unit;

public class Descarga extends Service {
    static final String CANAL = "descargas";
    static volatile boolean ocupada;
    static volatile String estado = "Listo para descargar", detalle = "", tipo;
    static volatile int porcentaje = -1;
    static volatile Uri resultado;
    private static volatile Descarga actual;
    private volatile boolean cancelada;
    private final String id = UUID.randomUUID().toString();
    private NotificationManager avisos;
    private long ultimo;

    @Override public IBinder onBind(Intent intent) { return null; }

    private Notification aviso(String titulo) {
        Intent abrir = new Intent(this, Principal.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        Notification.Builder b = new Notification.Builder(this, CANAL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(titulo).setContentText("Descarga Multimedia")
            .setOnlyAlertOnce(true).setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(this, 0, abrir, PendingIntent.FLAG_IMMUTABLE));
        if (ocupada) b.setProgress(100, Math.max(0, porcentaje), porcentaje < 0);
        return b.build();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (ocupada) return START_NOT_STICKY;
        String url = Enlace.extraer(intent.getStringExtra("url"));
        boolean audio = intent.getBooleanExtra("audio", false);
        avisos = getSystemService(NotificationManager.class);
        avisos.createNotificationChannel(new NotificationChannel(CANAL,"Descargas",NotificationManager.IMPORTANCE_LOW));
        porcentaje = -1;
        estado = "Preparando herramientas…";
        resultado = null;
        detalle = "";
        cancelada = false;
        ocupada = true;
        actual = this;
        startForeground(1, aviso(estado));
        new Thread(() -> ejecutar(url, audio), "descarga").start();
        return START_NOT_STICKY;
    }

    static void cancelar() {
        Descarga d = actual;
        if (d == null || d.cancelada) return;
        d.cancelada = true;
        new Thread(() -> {
            while (actual == d) {
                try {
                    if (YoutubeDL.getInstance().destroyProcessById(d.id)) return;
                    Thread.sleep(250);
                } catch (Exception e) { return; }
            }
        }).start();
    }

    @Override public void onTimeout(int startId, int fgsType) {
        cancelar();
        stopSelf();
    }

    private void comprobar() throws InterruptedIOException {
        if (cancelada) throw new InterruptedIOException();
    }

    private void ejecutar(String url, boolean audio) {
        File dir = new File(getCacheDir(), "dm-" + id);
        try {
            if (url.isEmpty() || !dir.mkdir()) throw new IOException("No se pudo preparar la descarga.");
            YoutubeDL yt = YoutubeDL.getInstance();
            yt.init(this);
            FFmpeg.getInstance().init(this);
            comprobar();
            YoutubeDLRequest r = new YoutubeDLRequest(url);
            r.addOption("--no-playlist").addOption("--newline").addOption("--no-mtime")
                .addOption("--windows-filenames").addOption("--socket-timeout","25")
                .addOption("-o", new File(dir,"%(title).120B [%(id)s].%(ext)s").getAbsolutePath());
            if (audio) r.addOption("-f","ba/b").addOption("-x").addOption("--audio-format","mp3").addOption("--audio-quality","0");
            else r.addOption("-f","bv*[ext=mp4]+ba[ext=m4a]/b[ext=mp4]/bv*+ba/b")
                  .addOption("--merge-output-format","mp4").addOption("--recode-video","mp4");
            estado = "Consultando el enlace…";
            yt.execute(r, id, (p, eta, linea) -> {
                if (!cancelada) {
                    if (linea.contains("[download]")) {
                        estado = "Descargando";
                        porcentaje = p < 0 ? -1 : Math.min(100,Math.round(p));
                    } else if (linea.contains("[ExtractAudio]") || linea.contains("[Merger]") || linea.contains("[VideoConvertor]")) {
                        estado = "Procesando archivo…";
                        porcentaje = -1;
                    }
                    long ahora = SystemClock.elapsedRealtime();
                    if (ahora - ultimo > 1200) {
                        ultimo = ahora;
                        avisos.notify(1,aviso(estado));
                    }
                }
                return Unit.INSTANCE;
            });
            comprobar();
            String ext = audio ? ".mp3" : ".mp4";
            File[] files = dir.listFiles(f -> f.isFile() && f.length()>0 && f.getName().endsWith(ext));
            if (files == null || files.length != 1) throw new IOException("No se obtuvo un archivo " + ext);
            porcentaje = -1;
            estado = "Guardando en Descargas…";
            tipo = audio ? "audio/mpeg" : "video/mp4";
            resultado = guardar(files[0]);
            detalle = files[0].getName();
            estado = "Descarga completada";
        } catch (Exception e) {
            estado = cancelada ? "Descarga cancelada" : "No se pudo descargar";
            String error = String.valueOf(e.getMessage());
            detalle = cancelada ? "" : error.substring(Math.max(0,error.length()-550));
        } finally {
            File[] restos = dir.listFiles();
            if (restos != null) for (File f : restos) f.delete();
            dir.delete();
            new Handler(getMainLooper()).post(() -> {
                actual = null;
                ocupada = false;
                porcentaje = -1;
                stopForeground(STOP_FOREGROUND_REMOVE);
                avisos.notify(2,aviso(estado));
                stopSelf();
            });
        }
    }

    private Uri guardar(File f) throws IOException {
        ContentResolver cr = getContentResolver();
        ContentValues valores = new ContentValues();
        valores.put(MediaStore.Downloads.DISPLAY_NAME, f.getName());
        valores.put(MediaStore.Downloads.MIME_TYPE, tipo);
        valores.put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS + "/Descarga Multimedia");
        valores.put(MediaStore.Downloads.IS_PENDING,1);
        Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,valores);
        if (uri == null) throw new IOException("No se pudo crear el archivo.");
        boolean completo = false;
        try {
            try (InputStream in = new FileInputStream(f); OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) throw new IOException("No se puede escribir en Descargas.");
                byte[] buffer = new byte[65536];
                int n;
                while ((n = in.read(buffer)) != -1) { comprobar(); out.write(buffer,0,n); }
            }
            comprobar();
            valores.clear();
            valores.put(MediaStore.Downloads.IS_PENDING,0);
            if (cr.update(uri,valores,null,null) != 1) throw new IOException("No se pudo finalizar el archivo.");
            completo = true;
            return uri;
        } finally {
            if (!completo) cr.delete(uri,null,null);
        }
    }
}

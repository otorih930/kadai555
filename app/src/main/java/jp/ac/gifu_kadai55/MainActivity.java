package jp.ac.gifu_kadai55;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Camera;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

public class MainActivity extends Activity {

    private MediaPlayer player;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(new MySurfaceView(this));
    }

    @Override
    protected void onResume() {
        super.onResume();

        final int FREQUENCY = 8000;

        int bufsize = AudioRecord.getMinBufferSize(
                FREQUENCY,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);

        short[] buf = new short[bufsize];

        int permissionCheck = android.os.Process.myPid();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        AudioRecord rec = new AudioRecord(
                MediaRecorder.AudioSource.MIC,
                FREQUENCY,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufsize);

        rec.startRecording();

        rec.read(buf, 0, bufsize);

        int datasize = rec.read(buf, 0, bufsize);
        int max = 0;

        for (int i = 0; i < datasize; i++) {
            if ((buf[i] > 0) && (buf[i] > max)) {
                max = buf[i];
            }
            if ((buf[i] < 0) && (buf[i] < -max)) {
                max = -buf[i];
            }
        }

        rec.stop();
        rec.release();

        String str = Integer.toString(max);
        Toast.makeText(this, str, Toast.LENGTH_SHORT).show();

        player = MediaPlayer.create(this, R.raw.sample);
        player.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) {
            player.stop();
            player.release();
            player = null;
        }
    }

    class MySurfaceView extends SurfaceView implements SurfaceHolder.Callback {
        private Camera cam;

        public MySurfaceView(Context context) {
            super(context);
            SurfaceHolder holder = getHolder();
            holder.addCallback(this);
            holder.setType(SurfaceHolder.SURFACE_TYPE_PUSH_BUFFERS);
        }

        @Override
        public void surfaceCreated(SurfaceHolder holder) {
            try {
                cam = Camera.open(0);
                cam.setPreviewDisplay(holder);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            cam.startPreview();
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
            if (cam != null) {
                cam.setPreviewCallback(null);
                cam.stopPreview();
                cam.release();
                cam = null;
            }
        }
    }
}
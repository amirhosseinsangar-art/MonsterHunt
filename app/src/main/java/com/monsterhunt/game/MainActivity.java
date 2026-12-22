package com.monsterhunt.game;

import android.app.Activity;
import android.os.Bundle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;

import java.util.Arrays;

public class MainActivity extends Activity {

    private TextureView preview;
    private CameraDevice camera;
    private CameraCaptureSession session;
    private TextView score;
    private int pp = 0;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(Color.BLACK);

        preview = new TextureView(this);
        root.addView(preview,
            new LinearLayout.LayoutParams(-1, 0, 1));

        TextView title = new TextView(this);
        title.setText("MONSTER HUNT\nورز ۴ | کوسه ۸ | شیر گوریلی ۱۵");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setPadding(15, 20, 15, 20);
        root.addView(title);

        score = new TextView(this);
        score.setText("PP: 0");
        score.setTextColor(Color.YELLOW);
        score.setTextSize(22);
        root.addView(score);

        Button shoot = new Button(this);
        shoot.setText("شلیک");
        shoot.setOnClickListener(v -> {
            pp++;
            score.setText("PP: " + pp);
        });
        root.addView(shoot);

        setContentView(root);

        preview.setSurfaceTextureListener(
            new TextureView.SurfaceTextureListener() {
                public void onSurfaceTextureAvailable(
                    SurfaceTexture s, int w, int h) {
                    openCamera();
                }

                public void onSurfaceTextureSizeChanged(
                    SurfaceTexture s, int w, int h) {}

                public boolean onSurfaceTextureDestroyed(
                    SurfaceTexture s) {
                    return true;
                }

                public void onSurfaceTextureUpdated(
                    SurfaceTexture s) {}
            });
    }

    private void openCamera() {
        try {
            if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    new String[]{Manifest.permission.CAMERA}, 10);
                return;
            }

            CameraManager manager =
                (CameraManager)getSystemService(CAMERA_SERVICE);

            String id = manager.getCameraIdList()[0];

            manager.openCamera(id,
                new CameraDevice.StateCallback() {

                    public void onOpened(CameraDevice c) {
                        camera = c;
                        try {
                            SurfaceTexture st =
                                preview.getSurfaceTexture();

                            st.setDefaultBufferSize(1280, 720);

                            android.view.Surface surface =
                                new android.view.Surface(st);

                            camera.createCaptureSession(
                                Arrays.asList(surface),
                                new CameraCaptureSession.StateCallback() {

                                    public void onConfigured(
                                        CameraCaptureSession s) {
                                        session = s;
                                        try {
                                            CaptureRequest.Builder req =
                                                camera.createCaptureRequest(
                                                    CameraDevice.TEMPLATE_PREVIEW);

                                            req.addTarget(surface);

                                            session.setRepeatingRequest(
                                                req.build(), null, null);
                                        } catch (Exception e) {}
                                    }

                                    public void onConfigureFailed(
                                        CameraCaptureSession s) {}
                                }, null);

                        } catch (Exception e) {}
                    }

                    public void onDisconnected(CameraDevice c) {
                        c.close();
                    }

                    public void onError(CameraDevice c, int e) {
                        c.close();
                    }
                }, null);

        } catch (Exception e) {
            Toast.makeText(this, "خطای دوربین",
                Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(
        int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r, p, g);

        if (r == 10 && g.length > 0
            && g[0] == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (session != null) session.close();
        if (camera != null) camera.close();
    }
}

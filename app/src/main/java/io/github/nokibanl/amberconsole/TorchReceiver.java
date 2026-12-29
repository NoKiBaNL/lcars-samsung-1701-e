package io.github.nokibanl.amberconsole;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.Looper;

/** Switches the torch. This needs no camera permission. */
public class TorchReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final CameraManager cameras = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        final PendingResult result = goAsync();
        final Handler handler = new Handler(Looper.getMainLooper());
        try {
            for (final String id : cameras.getCameraIdList()) {
                CameraCharacteristics camera = cameras.getCameraCharacteristics(id);
                Integer facing = camera.get(CameraCharacteristics.LENS_FACING);
                if (!Boolean.TRUE.equals(camera.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))
                        || facing == null || facing != CameraCharacteristics.LENS_FACING_BACK) continue;
                final CameraManager.TorchCallback callback = new CameraManager.TorchCallback() {
                    private boolean done;

                    // Android calls this at once with the current state, so the widget never has to remember it
                    @Override
                    public void onTorchModeChanged(String changed, boolean on) {
                        if (done || !changed.equals(id)) return;
                        done = true;
                        cameras.unregisterTorchCallback(this);
                        try {
                            cameras.setTorchMode(id, !on);
                        } catch (CameraAccessException | IllegalArgumentException e) {
                            // The camera is in use, so the torch stays as it is
                        }
                    }
                };
                cameras.registerTorchCallback(callback, handler);
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        cameras.unregisterTorchCallback(callback);
                        result.finish();
                    }
                }, 1000);
                return;
            }
        } catch (CameraAccessException e) {
            // No camera, so nothing to switch
        }
        result.finish();
    }
}

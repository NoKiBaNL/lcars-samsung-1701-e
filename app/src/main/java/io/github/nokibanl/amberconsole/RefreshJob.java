package io.github.nokibanl.amberconsole;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;

import org.json.JSONException;

import java.io.IOException;

/** Keeps the widgets up to date. Without widgets there are no jobs, so the app then uses no power. */
public class RefreshJob extends JobService {
    /** LOCAL is the battery and the agenda, which need no internet. */
    private static final int LOCAL = 1, WEATHER = 2;
    private static final long MINUTE = 60_000;

    /** Starts and stops the jobs, depending on which widgets are in use. Safe to call at any time. */
    static void plan(Context context) {
        JobScheduler jobs = (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        ComponentName service = new ComponentName(context, RefreshJob.class);
        boolean weather = has(context, WidgetArt.CLOCK) || has(context, WidgetArt.WEATHER);
        boolean local = weather || has(context, WidgetArt.BATTERY) || has(context, WidgetArt.AGENDA);
        // Android allows a repeat of 15 minutes at the shortest
        set(jobs, local, LOCAL, new JobInfo.Builder(LOCAL, service).setPeriodic(15 * MINUTE));
        set(jobs, weather && Weather.place(context) != null, WEATHER, new JobInfo.Builder(WEATHER, service)
                .setPeriodic(60 * MINUTE).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY));
    }

    private static boolean has(Context context, int kind) {
        return ConsoleWidget.ids(context, kind).length > 0;
    }

    private static void set(JobScheduler jobs, boolean wanted, int id, JobInfo.Builder job) {
        boolean planned = false;
        for (JobInfo info : jobs.getAllPendingJobs()) planned |= info.getId() == id;
        // Planning an existing job again would restart its waiting time
        if (wanted && !planned) jobs.schedule(job.build());
        if (!wanted && planned) jobs.cancel(id);
    }

    @Override
    public boolean onStartJob(final JobParameters job) {
        // Beside the main thread, because reading the calendar and drawing can take a moment
        new Thread("refresh") {
            @Override
            public void run() {
                boolean failed = false;
                try {
                    if (job.getJobId() == WEATHER) Weather.refresh(RefreshJob.this);
                } catch (IOException | JSONException e) {
                    failed = true;
                }
                ConsoleWidget.showAll(RefreshJob.this);
                // After a failure Android tries again by itself, with a longer pause each time
                jobFinished(job, failed);
            }
        }.start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters job) {
        return true;
    }
}

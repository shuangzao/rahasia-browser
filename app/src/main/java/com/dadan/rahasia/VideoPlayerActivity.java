package com.dadan.rahasia;

import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Built-in ad-free player (Media3 ExoPlayer) for a video the user picked
 * from the detected list. Plays the plain file/stream the site sent to the
 * browser; DRM or paywalled video cannot and will not be played here.
 * Session headers (User-Agent, Referer, cookies of the page) are forwarded
 * only for the video the user chose.
 */
public class VideoPlayerActivity extends AppCompatActivity {
    static final String EXTRA_URL = "url";
    static final String EXTRA_TYPE = "type";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_PAGE_URL = "pageUrl";
    static final String EXTRA_USER_AGENT = "userAgent";

    private static final float[] SPEEDS = {1f, 1.25f, 1.5f, 2f, 0.5f};

    private ExoPlayer player;
    private PlayerView playerView;
    private ProgressBar loading;
    private ImageView btnBigPlay;
    private ImageView btnPlayPause;
    private ImageView btnFullscreen;
    private SeekBar seek;
    private TextView timeLabel;
    private TextView btnSpeed;
    private View topBar;
    private View controls;
    private boolean seeking = false;
    private boolean fullscreen = false;
    private int speedIndex = 0;
    private VideoItem item;
    private String userAgent;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            updateProgress();
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        String url = getIntent().getStringExtra(EXTRA_URL);
        String type = getIntent().getStringExtra(EXTRA_TYPE);
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String pageUrl = getIntent().getStringExtra(EXTRA_PAGE_URL);
        userAgent = getIntent().getStringExtra(EXTRA_USER_AGENT);
        if (url == null || type == null) {
            Toast.makeText(this, "Video tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        item = new VideoItem(url, type);
        item.pageTitle = title;
        item.pageUrl = pageUrl;

        playerView = findViewById(R.id.playerView);
        loading = findViewById(R.id.playerLoading);
        btnBigPlay = findViewById(R.id.btnBigPlay);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        btnFullscreen = findViewById(R.id.btnFullscreen);
        seek = findViewById(R.id.playerSeek);
        timeLabel = findViewById(R.id.playerTime);
        btnSpeed = findViewById(R.id.btnSpeed);
        topBar = findViewById(R.id.playerTopBar);
        controls = findViewById(R.id.playerControls);

        TextView titleView = findViewById(R.id.playerTitle);
        titleView.setText(title == null || title.isEmpty() ? "Video" : title);
        TextView subtitle = findViewById(R.id.playerSubtitle);
        subtitle.setText(type + " \u00b7 " + item.host + " \u00b7 tanpa iklan situs");
        tintIcons();

        findViewById(R.id.btnPlayerBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnPlayerDownload).setOnClickListener(v ->
                VideoDownloader.download(this, item, userAgent));
        View.OnClickListener toggle = v -> togglePlay();
        btnPlayPause.setOnClickListener(toggle);
        btnBigPlay.setOnClickListener(toggle);
        playerView.setOnClickListener(toggle);
        btnSpeed.setOnClickListener(v -> cycleSpeed());
        btnFullscreen.setOnClickListener(v -> setFullscreen(!fullscreen));

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    long duration = player.getDuration();
                    if (duration > 0) {
                        timeLabel.setText(formatTime(duration * progress / 1000)
                                + " / " + formatTime(duration));
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                seeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                seeking = false;
                if (player != null && player.getDuration() > 0) {
                    player.seekTo(player.getDuration() * bar.getProgress() / 1000);
                }
            }
        });

        buildPlayer(pageUrl);
    }

    private void tintIcons() {
        int white = 0xFFF4F4F5;
        ((ImageView) findViewById(R.id.btnPlayerBack)).setColorFilter(white);
        ((ImageView) findViewById(R.id.btnPlayerDownload)).setColorFilter(white);
        btnPlayPause.setColorFilter(white);
        btnFullscreen.setColorFilter(white);
        btnBigPlay.setColorFilter(0xFF34D399);
    }

    private void buildPlayer(String pageUrl) {
        Map<String, String> headers = new HashMap<>();
        if (pageUrl != null && !pageUrl.isEmpty()) headers.put("Referer", pageUrl);
        String cookie = CookieManager.getInstance().getCookie(item.url);
        if ((cookie == null || cookie.isEmpty()) && pageUrl != null) {
            cookie = CookieManager.getInstance().getCookie(pageUrl);
        }
        if (cookie != null && !cookie.isEmpty()) headers.put("Cookie", cookie);

        DefaultHttpDataSource.Factory http = new DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setDefaultRequestProperties(headers);
        if (userAgent != null && !userAgent.isEmpty()) http.setUserAgent(userAgent);

        player = new ExoPlayer.Builder(this)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(http))
                .build();
        playerView.setPlayer(player);
        playerView.setUseController(false);

        MediaItem media = new MediaItem.Builder()
                .setUri(Uri.parse(item.url))
                .setMimeType(item.mimeType())
                .build();
        player.setMediaItem(media);
        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int state) {
                loading.setVisibility(state == Player.STATE_BUFFERING
                        ? View.VISIBLE : View.GONE);
                if (state == Player.STATE_ENDED) {
                    btnBigPlay.setVisibility(View.VISIBLE);
                    btnPlayPause.setImageResource(R.drawable.ic_play);
                }
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                btnPlayPause.setImageResource(isPlaying
                        ? R.drawable.ic_pause : R.drawable.ic_play);
                btnBigPlay.setVisibility(isPlaying ? View.GONE : View.VISIBLE);
                if (player != null
                        && player.getPlaybackState() == Player.STATE_BUFFERING) {
                    btnBigPlay.setVisibility(View.GONE);
                }
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                loading.setVisibility(View.GONE);
                btnBigPlay.setVisibility(View.VISIBLE);
                Toast.makeText(VideoPlayerActivity.this,
                        "Video gagal diputar. Mungkin tautannya kedaluwarsa, "
                                + "butuh login, atau videonya ber-DRM sehingga "
                                + "tidak bisa diekstrak.",
                        Toast.LENGTH_LONG).show();
            }
        });
        player.prepare();
        player.play();
    }

    private void togglePlay() {
        if (player == null) return;
        if (player.getPlaybackState() == Player.STATE_ENDED) {
            player.seekTo(0);
            player.play();
        } else if (player.isPlaying()) {
            player.pause();
        } else {
            player.play();
        }
    }

    private void cycleSpeed() {
        speedIndex = (speedIndex + 1) % SPEEDS.length;
        float speed = SPEEDS[speedIndex];
        if (player != null) player.setPlaybackSpeed(speed);
        btnSpeed.setText(speed == Math.floor(speed)
                ? String.format(Locale.US, "%.0fx", speed)
                : String.format(Locale.US, "%.2fx", speed).replace("0x", "x"));
    }

    private void setFullscreen(boolean on) {
        fullscreen = on;
        topBar.setVisibility(on ? View.GONE : View.VISIBLE);
        controls.setVisibility(on ? View.GONE : View.VISIBLE);
        btnFullscreen.setImageResource(on
                ? R.drawable.ic_minimize : R.drawable.ic_maximize);
        setRequestedOrientation(on
                ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        WindowInsetsControllerCompat controller = WindowCompat
                .getInsetsController(getWindow(), getWindow().getDecorView());
        if (on) {
            controller.hide(WindowInsetsCompat.Type.systemBars());
            controller.setSystemBarsBehavior(
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars());
        }
        if (on) {
            Toast.makeText(this, "Ketuk video untuk jeda, tombol kembali untuk keluar layar penuh",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (fullscreen) {
            setFullscreen(false);
        } else {
            super.onBackPressed();
        }
    }

    private void updateProgress() {
        if (player == null || seeking) return;
        long duration = player.getDuration();
        long position = player.getCurrentPosition();
        if (duration == C.TIME_UNSET || duration <= 0) {
            timeLabel.setText(formatTime(position) + " / siaran langsung");
            seek.setProgress(0);
            return;
        }
        seek.setProgress((int) (1000 * position / duration));
        timeLabel.setText(formatTime(position) + " / " + formatTime(duration));
    }

    private String formatTime(long ms) {
        if (ms < 0) ms = 0;
        long totalSeconds = ms / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(tick);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(tick);
        if (player != null) player.pause();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(tick);
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}

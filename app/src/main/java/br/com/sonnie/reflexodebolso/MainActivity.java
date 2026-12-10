package br.com.sonnie.reflexodebolso;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

public final class MainActivity extends Activity {
private enum Phase { READY, WAITING, GO, RESULT, EARLY }

private static final String PREFS = "reflexo_local";
private static final String KEY_BEST = "best_ms";
private final Handler handler = new Handler(Looper.getMainLooper());
private final Random random = new Random();

private Phase phase = Phase.READY;
private long goStartedAt;
private long lastResultMs;
private boolean interruptedRound;
private int bestMs;
private LinearLayout root;
private LinearLayout arena;
private TextView eyebrow;
private TextView prompt;
private TextView detail;
private TextView bestLabel;
private Button actionButton;

private final Runnable goSignal = new Runnable() {
@Override public void run() {
if (phase != Phase.WAITING) return;
phase = Phase.GO;
goStartedAt = SystemClock.elapsedRealtime();
render();
}
};

@Override protected void onCreate(Bundle state) {
super.onCreate(state);
getWindow().setStatusBarColor(Color.rgb(16, 28, 52));
getWindow().setNavigationBarColor(Color.rgb(16, 28, 52));
bestMs = getSharedPreferences(PREFS, MODE_PRIVATE).getInt(KEY_BEST, 0);
buildScreen();
render();
}

private void buildScreen() {
int base = dp(22);
root = new LinearLayout(this);
root.setOrientation(LinearLayout.VERTICAL);
root.setPadding(base, base, base, base);
root.setBackgroundColor(Color.rgb(244, 246, 250));
root.setOnApplyWindowInsetsListener((view, insets) -> {
int left, top, right, bottom;
if (android.os.Build.VERSION.SDK_INT >= 30) {
android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
left = bars.left; top = bars.top; right = bars.right; bottom = bars.bottom;
} else {
left = insets.getSystemWindowInsetLeft(); top = insets.getSystemWindowInsetTop();
right = insets.getSystemWindowInsetRight(); bottom = insets.getSystemWindowInsetBottom();
}
view.setPadding(base + left, base + top, base + right, base + bottom);
return insets;
});

LinearLayout header = new LinearLayout(this);
header.setOrientation(LinearLayout.VERTICAL);
header.setPadding(dp(22), dp(20), dp(22), dp(20));
header.setBackground(roundRect(0xFF101C34, dp(22)));
TextView kicker = text("JOGO RÁPIDO  ·  01", 11, 0xFF9FB0CC, true);
header.addView(kicker);
TextView title = text("Reflexo de Bolso", 25, Color.WHITE, true);
LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
titleLp.topMargin = dp(5);
header.addView(title, titleLp);
TextView tagline = text("Um toque. Um reflexo. Quanto deu?", 14, 0xFFD2D9E6, false);
LinearLayout.LayoutParams tagLp = new LinearLayout.LayoutParams(-1, -2);
tagLp.topMargin = dp(4);
header.addView(tagline, tagLp);
root.addView(header, new LinearLayout.LayoutParams(-1, -2));

LinearLayout scoreRow = new LinearLayout(this);
scoreRow.setGravity(Gravity.CENTER_VERTICAL);
TextView scoreCaption = text("SEU MELHOR", 11, 0xFF69758A, true);
scoreRow.addView(scoreCaption, new LinearLayout.LayoutParams(0, -2, 1));
bestLabel = text("—", 15, 0xFF18243A, true);
scoreRow.addView(bestLabel);
LinearLayout.LayoutParams scoreLp = new LinearLayout.LayoutParams(-1, -2);
scoreLp.topMargin = dp(18);
scoreLp.bottomMargin = dp(10);
root.addView(scoreRow, scoreLp);

arena = new LinearLayout(this);
arena.setGravity(Gravity.CENTER);
arena.setOrientation(LinearLayout.VERTICAL);
arena.setPadding(dp(18), dp(18), dp(18), dp(18));
arena.setBackground(roundRect(0xFFEBEFF7, dp(25)));
arena.setOnClickListener(v -> handleTap());
LinearLayout.LayoutParams arenaLp = new LinearLayout.LayoutParams(-1, 0, 1f);
arenaLp.bottomMargin = dp(16);
root.addView(arena, arenaLp);

eyebrow = text("PREPARADO?", 11, 0xFF66748A, true);
eyebrow.setGravity(Gravity.CENTER);
arena.addView(eyebrow);
prompt = text("Bora testar\nseu reflexo?", 29, 0xFF17243B, true);
prompt.setGravity(Gravity.CENTER);
LinearLayout.LayoutParams promptLp = new LinearLayout.LayoutParams(-1, -2);
promptLp.topMargin = dp(14);
arena.addView(prompt, promptLp);
detail = text("Toque em começar e espere o verde.", 14, 0xFF59677C, false);
detail.setGravity(Gravity.CENTER);
LinearLayout.LayoutParams detailLp = new LinearLayout.LayoutParams(-1, -2);
detailLp.topMargin = dp(11);
arena.addView(detail, detailLp);

actionButton = new Button(this);
actionButton.setAllCaps(false);
actionButton.setTextSize(16);
actionButton.setTextColor(Color.WHITE);
actionButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
actionButton.setBackground(roundRect(0xFF172944, dp(17)));
actionButton.setPadding(dp(18), dp(7), dp(18), dp(7));
actionButton.setOnClickListener(v -> handleTap());
root.addView(actionButton, new LinearLayout.LayoutParams(-1, dp(58)));

TextView footer = text("Sem pressa no início. Antecipou? A rodada recomeça.", 12, 0xFF7B8799, false);
footer.setGravity(Gravity.CENTER);
LinearLayout.LayoutParams footerLp = new LinearLayout.LayoutParams(-1, -2);
footerLp.topMargin = dp(12);
root.addView(footer, footerLp);
setContentView(root);
root.requestApplyInsets();
}

private void handleTap() {
switch (phase) {
case READY:
case RESULT:
case EARLY:
startRound();
break;
case WAITING:
handler.removeCallbacks(goSignal);
phase = Phase.EARLY;
render();
break;
case GO:
long elapsed = ReactionMath.reactionMillis(goStartedAt, SystemClock.elapsedRealtime());
lastResultMs = elapsed;
phase = Phase.RESULT;
int nextBest = ReactionMath.updatedBest(bestMs, elapsed);
if (nextBest != bestMs) {
bestMs = nextBest;
getSharedPreferences(PREFS, MODE_PRIVATE).edit().putInt(KEY_BEST, bestMs).apply();
}
render();
break;
}
}

private void startRound() {
handler.removeCallbacks(goSignal);
phase = Phase.WAITING;
render();
handler.postDelayed(goSignal, ReactionMath.nextWaitMillis(random));
}

private void render() {
if (bestLabel == null) return;
bestLabel.setText(bestMs > 0 ? bestMs + " ms" : "Ainda sem recorde");
switch (phase) {
case READY:
arena.setBackground(roundRect(0xFFEBEFF7, dp(25)));
eyebrow.setText("PREPARADO?"); eyebrow.setTextColor(0xFF66748A);
prompt.setText("Bora testar\nseu reflexo?"); prompt.setTextColor(0xFF17243B);
detail.setText("Toque em começar e espere o verde."); detail.setTextColor(0xFF59677C);
actionButton.setText("Começar");
break;
case WAITING:
arena.setBackground(roundRect(0xFFF4AA54, dp(25)));
eyebrow.setText("NÃO TOQUE AINDA"); eyebrow.setTextColor(0xFF60370F);
prompt.setText("Segura..."); prompt.setTextColor(0xFF38220E);
detail.setText("O verde aparece numa hora surpresa."); detail.setTextColor(0xFF543514);
actionButton.setText("Esperando...");
break;
case GO:
arena.setBackground(roundRect(0xFF20C58C, dp(25)));
eyebrow.setText("AGORA!"); eyebrow.setTextColor(0xFF064A36);
prompt.setText("TOQUE!"); prompt.setTextColor(0xFF073B2D);
detail.setText("Toque nesta área ou no botão abaixo."); detail.setTextColor(0xFF07533C);
actionButton.setText("TOQUE AGORA");
break;
case RESULT:
arena.setBackground(roundRect(0xFFE1F5EC, dp(25)));
eyebrow.setText("SEU TEMPO"); eyebrow.setTextColor(0xFF08724F);
prompt.setText(lastResultMs + " ms");
prompt.setTextColor(0xFF123A2C);
detail.setText(bestMs > 0 && lastResultMs == bestMs ? "Novo recorde. Boa!" : "Boa! Quer tentar de novo?");
detail.setTextColor(0xFF356655);
actionButton.setText("Jogar de novo");
break;
case EARLY:
arena.setBackground(roundRect(0xFFFFE8E4, dp(25)));
eyebrow.setText("FOI ANTES!"); eyebrow.setTextColor(0xFF9B392B);
prompt.setText("Ops.\nAntecipou."); prompt.setTextColor(0xFF58241D);
detail.setText("Aguarde o verde pra valer."); detail.setTextColor(0xFF78443C);
actionButton.setText("Tentar de novo");
break;
}
}

@Override protected void onPause() {
if (phase == Phase.WAITING || phase == Phase.GO) interruptedRound = true;
handler.removeCallbacksAndMessages(null);
super.onPause();
}

@Override protected void onResume() {
super.onResume();
if (interruptedRound) {
interruptedRound = false;
phase = Phase.READY;
if (root != null) {
render();
detail.setText("Rodada cancelada ao sair. Pode recomeçar.");
}
}
}

private TextView text(String value, float sizeSp, int color, boolean bold) {
TextView view = new TextView(this);
view.setText(value);
view.setTextSize(sizeSp);
view.setTextColor(color);
if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
return view;
}

private GradientDrawable roundRect(int color, int radiusPx) {
GradientDrawable drawable = new GradientDrawable();
drawable.setColor(color);
drawable.setCornerRadius(radiusPx);
return drawable;
}

private int dp(float value) {
return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
}
}

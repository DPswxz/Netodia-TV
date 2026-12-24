package com.netodia.tv;

import static com.netodia.tv.TvLanguage.tr;
import static com.netodia.tv.TvUi.*;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** The illustrated keys are instructional only. System keys stay under TV control. */
final class RemoteGuide extends Dialog {
  private static final int UP = 1, DOWN = 2, LEFT = 4, RIGHT = 8, OK = 16, MENU = 32,
      BACK = 64, HOME = 128, INPUT = 256, VOLUME = 512, MUTE = 1024, POWER = 2048,
      SETTINGS = 4096, NUMBERS = 8192;
  private static final int PEACH = 0xffffb092, BLUE = 0xff79dce9,
      LIME = 0xffb9e36a, YELLOW = 0xffffdf66;
  private final Diagram diagram;
  private final LinearLayout list;
  private final TextView counter;

  RemoteGuide(Activity host) {
    super(host);
    requestWindowFeature(Window.FEATURE_NO_TITLE);
    android.util.DisplayMetrics screen = host.getResources().getDisplayMetrics();
    int w = Math.min(dp(host, 930), (int) (screen.widthPixels * .92f));
    int h = Math.min(dp(host, 640), (int) (screen.heightPixels * .91f));
    int pad = Math.min(dp(host, 22), h / 24);
    LinearLayout panel = row(host);
    panel.setBackground(fill(host, MANTLE, 16));
    panel.setPadding(pad, pad, pad, pad);
    diagram = new Diagram(host);
    diagram.setBackground(fill(host, 0xff303943, 12));
    panel.addView(diagram, w / 4, -1);

    LinearLayout body = column(host);
    body.setPadding(pad, 0, 0, 0);
    panel.addView(body, new LinearLayout.LayoutParams(0, -1, 1));
    LinearLayout header = row(host);
    header.setGravity(Gravity.CENTER_VERTICAL);
    TextView title = text(host, tr("欢迎指南"), 23, TEXT);
    title.setTypeface(fontBold);
    header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
    counter = text(host, "", 15, ACCENT);
    header.addView(counter);
    body.addView(header, -1, -2);
    TextView hint = text(host, tr("上下键查看按键说明，确定或返回关闭"), 15, MUTED);
    hint.setPadding(0, pad / 4, 0, pad / 2);
    body.addView(hint, -1, -2);
    ScrollView scroll = new ScrollView(host);
    scroll.setFocusable(false);
    scroll.setVerticalFadingEdgeEnabled(false);
    list = column(host);
    scroll.addView(list);
    body.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

    item(UP | DOWN | LEFT | RIGHT, "方向键", "在侧栏、歌曲列表和播放栏之间移动。");
    item(OK, "确定", "按 OK 打开或播放，长按歌曲可加入队列。");
    item(MENU, "菜单", "打开所选歌曲的操作菜单，可选择下一首播放。");
    item(BACK, "返回", "关闭弹窗或返回上一页。在首页按返回可打开退出菜单。");
    item(OK | LEFT | RIGHT, "播放进度", "选中进度条后按 OK，左右键快退或快进，按 OK 或返回结束。");
    item(OK | UP | DOWN, "歌词", "上下键选择歌词，按 OK 跳到该句。停止操作五秒后恢复跟随。");
    item(VOLUME | MUTE, "音量与静音", "按 ＋ 或 − 调节音量，按左上角的静音键切换静音。");
    item(HOME, "主页", "回到电视桌面。音乐可在后台继续播放。");
    item(INPUT, "信号源", "切换电视输入源，例如 HDMI。");
    item(SETTINGS | POWER | NUMBERS, "电视按键", "齿轮、电源和数字键由电视系统控制。");

    setContentView(panel);
    getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    getWindow().getDecorView().setPadding(0, 0, 0, 0);
    getWindow().setLayout(w, h);
    getWindow().setDimAmount(.62f);
    setOnShowListener(d -> list.getChildAt(0).requestFocus());
  }

  private void item(int keys, String label, String explanation) {
    Context c = list.getContext();
    int index = list.getChildCount();
    LinearLayout entry = column(c);
    entry.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
    entry.setBackground(focus(c, true));
    entry.setFocusable(true);
    entry.setId(View.generateViewId());
    TextView name = text(c, tr(label), 18, TEXT);
    name.setTypeface(fontBold);
    entry.addView(name);
    entry.addView(text(c, tr(explanation), 16, MUTED));
    entry.setContentDescription(tr(label) + tr("，") + tr(explanation));
    entry.setOnClickListener(v -> dismiss());
    entry.setOnFocusChangeListener((v, focused) -> {
      if (!focused) return;
      diagram.keys = keys;
      diagram.invalidate();
      counter.setText((index + 1) + " / " + list.getChildCount());
    });
    if (index > 0) {
      View previous = list.getChildAt(index - 1);
      previous.setNextFocusDownId(entry.getId());
      entry.setNextFocusUpId(previous.getId());
    }
    list.addView(entry, -1, -2);
  }

  /** Coordinates are in a 120 x 540 design grid, scaled uniformly at draw time. */
  private static final class Diagram extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path triangle = new Path();
    private int keys = UP | DOWN | LEFT | RIGHT;

    Diagram(Context c) {
      super(c);
      setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
      paint.setTextAlign(Paint.Align.CENTER);
      paint.setStrokeCap(Paint.Cap.ROUND);
      triangle.moveTo(0, -4);
      triangle.lineTo(4, 3);
      triangle.lineTo(-4, 3);
      triangle.close();
    }

    private void box(Canvas canvas, float x, float y, float w, float h, float radius, int color) {
      paint.setColor(color);
      canvas.drawRoundRect(x - w / 2, y - h / 2, x + w / 2, y + h / 2, radius, radius, paint);
    }

    private void symbol(Canvas canvas, String label, int x, int y, int size, int color, Typeface face) {
      paint.setTypeface(face);
      paint.setTextSize(size);
      paint.setColor(color);
      canvas.drawText(label, x, y - (paint.ascent() + paint.descent()) / 2, paint);
    }

    private void icon(Canvas c, int id, int x, int y, int ink) {
      c.save();
      c.translate(x, y);
      paint.setStyle(Paint.Style.STROKE);
      paint.setStrokeWidth(1.6f);
      paint.setColor(ink);
      switch (id) {
        case MENU:
          for (int dy = -5; dy <= 5; dy += 5) c.drawLine(-6, dy, 6, dy, paint);
          break;
        case HOME:
          c.drawLine(-7, 0, 0, -7, paint);
          c.drawLine(0, -7, 7, 0, paint);
          c.drawLine(-5, -2, -5, 6, paint);
          c.drawLine(-5, 6, 5, 6, paint);
          c.drawLine(5, 6, 5, -2, paint);
          break;
        case BACK:
          c.drawArc(-3, -4, 7, 6, -90, 180, false, paint);
          c.drawLine(2, 6, -5, 6, paint);
          c.drawLine(2, -4, -6, -4, paint);
          c.drawLine(-6, -4, -3, -7, paint);
          c.drawLine(-6, -4, -3, -1, paint);
          break;
        case INPUT:
          c.drawRect(-5, -6, 7, 6, paint);
          c.drawLine(-8, 0, 2, 0, paint);
          c.drawLine(-1, -3, 2, 0, paint);
          c.drawLine(-1, 3, 2, 0, paint);
          break;
        case MUTE:
        case VOLUME:
          c.drawRect(-6, -2, -3, 2, paint);
          c.drawLine(-3, -2, 2, -6, paint);
          c.drawLine(2, -6, 2, 6, paint);
          c.drawLine(2, 6, -3, 2, paint);
          if (id == MUTE) c.drawLine(-7, -7, 7, 7, paint);
          else c.drawArc(-2, -5, 6, 5, -50, 100, false, paint);
          break;
        case POWER:
          c.drawArc(-6, -5, 6, 7, -55, 290, false, paint);
          c.drawLine(0, -8, 0, 0, paint);
          break;
        case SETTINGS:
          c.drawCircle(0, 0, 5.5f, paint);
          c.drawCircle(0, 0, 2, paint);
          for (int i = 0; i < 8; i++) {
            c.drawLine(0, -6, 0, -7.5f, paint);
            c.rotate(45);
          }
          break;
        default:
          c.drawCircle(0, 0, 6, paint);
          c.drawLine(-6, -1, 6, -1, paint);
          c.drawLine(0, -1, 0, 6, paint);
      }
      paint.setStyle(Paint.Style.FILL);
      c.restore();
    }

    private void key(Canvas canvas, int id, int x, int y, String label, int color) {
      int height = id == VOLUME ? 68 : 28;
      boolean active = (keys & id) != 0;
      if (active) {
        box(canvas, x, y, 36, height + 8, 8, 0xff77e8ff);
        box(canvas, x, y, 31, height + 3, 6, 0xff102939);
      } else {
        box(canvas, x, y + 1, 30, height + 2, 6, 0xff090b0d);
      }
      box(canvas, x, y, 28, height, 5, color != 0 ? color : active ? 0xff17536b : 0xff27292d);
      int ink = color != 0 ? 0xff1c2830 : active ? 0xffffffff : 0xffced2d7;
      if (id == VOLUME) {
        symbol(canvas, "+", x, y - 20, 19, ink, font);
        icon(canvas, VOLUME, x, y, ink);
        symbol(canvas, "−", x, y + 20, 19, ink, font);
      } else if ((id & (UP | DOWN | LEFT | RIGHT)) != 0) {
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(id == LEFT ? -90 : id == RIGHT ? 90 : id == DOWN ? 180 : 0);
        paint.setColor(ink);
        canvas.drawPath(triangle, paint);
        canvas.restore();
      } else if (id == NUMBERS || id == OK) {
        symbol(canvas, label, x, y, id == OK ? 11 : 14, ink, fontBold);
      } else {
        icon(canvas, id, x, y, id == POWER ? 0xffff6868 : ink);
      }
    }

    @Override protected void onDraw(Canvas c) {
      super.onDraw(c);
      float scale = Math.min(getWidth() / 140f, getHeight() / 562f);
      c.save();
      c.translate((getWidth() - 120 * scale) / 2, (getHeight() - 540 * scale) / 2);
      c.scale(scale, scale);
      box(c, 60, 270, 120, 540, 21, 0xff51565e);
      box(c, 60, 270, 117, 537, 20, 0xff16181c);
      key(c, MUTE, 24, 33, "", 0);
      key(c, POWER, 96, 33, "", 0);
      for (int i = 0; i < 9; i++)
        key(c, NUMBERS, 24 + i % 3 * 36, 80 + i / 3 * 36, Integer.toString(i + 1), 0);
      key(c, 0, 24, 188, "", 0);
      key(c, NUMBERS, 60, 188, "0", 0);
      key(c, SETTINGS, 96, 188, "", 0);
      key(c, HOME, 24, 226, "", PEACH);
      key(c, UP, 60, 226, "", 0);
      key(c, MENU, 96, 226, "", BLUE);
      key(c, LEFT, 24, 262, "", 0);
      key(c, OK, 60, 262, "OK", 0);
      key(c, RIGHT, 96, 262, "", 0);
      key(c, BACK, 24, 298, "", LIME);
      key(c, DOWN, 60, 298, "", 0);
      key(c, INPUT, 96, 298, "", YELLOW);
      key(c, VOLUME, 60, 366, "", 0);
      symbol(c, "TCL", 60, 510, 13, 0xff90969f, fontBold);
      c.restore();
    }
  }
}

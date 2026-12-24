package com.netodia.tv;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.io.File;
import java.util.Locale;

/** Host-only width checks using the actual bundled font. Run from android-tv/. */
public final class LocalizedControlsTest {
  private static final FontRenderContext METRICS = new FontRenderContext(null, true, true);
  private static Font font;

  private static void fits(int width, int padding, int size, String... labels) {
    for (String label : labels) {
      String text = TvLanguage.tr(label);
      for (float scale : new float[]{.8f, .9f, 1, 1.1f, 1.25f, 1.5f}) {
        double needed = font.deriveFont(size * scale).getStringBounds(text, METRICS).getWidth();
        int available = Math.round(width * scale) - 2 * Math.round(padding * scale);
        if (needed > available) throw new AssertionError(text + " at " + scale + ": " + needed + " > " + available);
      }
    }
  }

  public static void main(String[] args) throws Exception {
    File root = new File("android-tv").isDirectory() ? new File(".") : new File("..");
    font = Font.createFont(Font.TRUETYPE_FONT,
        new File(root, "crates/netodia-ui/ui/assets/fonts/NotoSansSC-VF.ttf"));
    for (int choice = 1; choice <= 3; choice++) {
      TvLanguage.select(choice);
      fits(144, 14, 17, "取消", "确定", "上一级", "知道了");
      fits(210, 14, 17, "下载并安装", "继续安装", "安装", "重试", "添加此文件夹");
      fits(88, 0, 13, "收藏", "最近", "音乐库", "设置", "浏览", "搜索");
      fits(184, 14, 15, "列表循环", "单曲循环", "随机播放", "清空队列");
      fits(160, 12, 13, "清空队列");
      fits(185, 0, 15, "显示翻译", "显示罗马字转写", "在线搜索歌词", "歌词字号", "时间偏移",
          "睡眠定时器", "音质选择", "均衡器", "速度");
    }
    TvLanguage.select(2);
    if (!"1 track".equals(TvLanguage.quantity(1, " 首曲目"))
        || !"2 tracks".equals(TvLanguage.quantity(2, " 首曲目"))) throw new AssertionError();
    Locale.setDefault(Locale.JAPAN);
    TvLanguage.select(-1);
    if (!"キャンセル".equals(TvLanguage.tr("取消"))) throw new AssertionError();
    System.out.println("Localized control widths passed for 3 languages and 6 UI scales");
  }
}

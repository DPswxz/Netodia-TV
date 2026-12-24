package com.netodia.tv;

import java.util.Locale;

public final class TvLanguageTest {
  private static void expect(String key, String expected) {
    if (!expected.equals(TvLanguage.tr(key))) throw new AssertionError(key);
  }

  public static void main(String[] args) {
    Locale.setDefault(Locale.CHINA);
    expect("设置", "设置");
    TvLanguage.select(2);
    expect("设置", "Settings");
    expect("选择首选语言", "Language");
    expect("确定：打开或播放\n", "OK:Open or play\n");
    expect("player:循环模式", "player:" + TvLanguage.tr("循环模式"));
    expect("player:播放 / 暂停", "player:" + TvLanguage.tr("播放 / 暂停"));
    Locale.setDefault(Locale.US);
    TvLanguage.select(1);
    expect("设置", "设置");
    TvLanguage.select(0);
    expect("设置", "Settings");
    Locale.setDefault(Locale.JAPAN);
    expect("设置", "設定");
    expect("选择首选语言", "言語");
    expect("检查更新", "更新を確認");
    expect("确定：打开或播放\n", "決定：開く、または再生\n");
    TvLanguage.select(2);
    expect("设置", "Settings");
    TvLanguage.select(1);
    expect("设置", "设置");
    Locale.setDefault(Locale.CHINA);
    TvLanguage.select(3);
    expect("设置", "設定");
    expect("player:循环模式", "player:" + TvLanguage.tr("循环模式"));
    expect("player:播放 / 暂停", "player:" + TvLanguage.tr("播放 / 暂停"));
    expect("海阔天空", "海阔天空");
    TvLanguage.select(0);
    Locale.setDefault(Locale.FRANCE);
    expect("设置", "Settings");
  }
}

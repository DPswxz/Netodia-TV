package com.netodia.tv;

public final class TvApplication extends android.app.Application {
  @Override
  public void onCreate() {
    super.onCreate();
    TvLanguage.select(getSharedPreferences("music", MODE_PRIVATE).getInt("language", 0));
  }
}

package com.netodia.tv;

import static com.netodia.tv.TvLanguage.tr;
import static com.netodia.tv.TvUi.*;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class UpdateDialog extends Dialog {
  private final Activity host;
  private final TextView status;
  private final Button action;
  private final Button close;
  private final ExecutorService worker = Executors.newSingleThreadExecutor();
  private final UpdateFeed feed = new UpdateFeed();
  private UpdateFeed.Release release;

  UpdateDialog(Activity activity, String version) {
    super(activity);
    host = activity;
    requestWindowFeature(Window.FEATURE_NO_TITLE);
    LinearLayout panel = column(host);
    int pad = dp(host, 24);
    panel.setPadding(pad, pad, pad, pad);
    panel.setBackground(fill(host, MANTLE, 14));
    panel.addView(text(host, tr("检查更新"), 23, TEXT));
    panel.addView(text(host, "Netodia TV " + version, 16, MUTED));
    status = text(host, "", 18, TEXT);
    status.setPadding(0, pad, 0, pad);
    status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
    panel.addView(status);
    LinearLayout buttons = row(host);
    buttons.setGravity(Gravity.END);
    close = button(host, tr("取消"), this::dismiss);
    buttons.addView(close, dp(host, 112), dp(host, 46));
    action = button(host, "", () -> {});
    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(host, 196), dp(host, 46));
    params.leftMargin = dp(host, 12);
    buttons.addView(action, params);
    panel.addView(buttons);
    setContentView(panel);
    getWindow().setBackgroundDrawableResource(android.R.color.transparent);
    getWindow().setLayout(Math.min(dp(host, 540),
        host.getResources().getDisplayMetrics().widthPixels - pad), -2);
    setCanceledOnTouchOutside(false);
  }

  @Override protected void onStart() {
    super.onStart();
    check();
  }

  @Override protected void onStop() {
    feed.cancel();
    worker.shutdownNow();
    super.onStop();
  }

  private void showAction(String message, String label, Runnable next) {
    status.setText(message);
    close.setText(tr("取消"));
    action.setText(label);
    action.setOnClickListener(v -> next.run());
    action.setVisibility(View.VISIBLE);
    action.requestFocus();
  }

  private void postResult(Runnable update) {
    host.runOnUiThread(() -> {
      if (isShowing() && !host.isDestroyed() && !host.isFinishing()) update.run();
    });
  }

  private void busy(String message) {
    status.setText(message);
    action.setVisibility(View.GONE);
    close.requestFocus();
  }

  private PackageInfo installed() throws Exception {
    return host.getPackageManager().getPackageInfo(host.getPackageName(), PackageManager.GET_SIGNATURES);
  }

  private void check() {
    busy(tr("正在检查更新…"));
    worker.execute(() -> {
      try {
        PackageInfo current = installed();
        UpdateFeed.Release available = feed.check(current.versionCode);
        postResult(() -> {
          release = available;
          if (available == null) {
            status.setText(tr("已是最新版本"));
            close.setText(tr("知道了"));
          } else {
            showAction(tr("发现新版本 ") + available.version, tr("下载并安装"), this::download);
          }
        });
      } catch (Exception failure) {
        postResult(() -> showAction(tr("检查失败，请检查网络后重试"), tr("重试"), this::check));
      }
    });
  }

  private void download() {
    busy(tr("正在下载 ") + "0%");
    worker.execute(() -> {
      File temp = null;
      try {
        temp = File.createTempFile("update-", ".apk", host.getCacheDir());
        feed.download(release, temp, percent ->
            postResult(() -> status.setText(tr("正在下载 ") + percent + "%")));
        postResult(() -> status.setText(tr("正在校验安装包…")));
        PackageInfo current = installed();
        PackageInfo apk = host.getPackageManager().getPackageArchiveInfo(
            temp.getAbsolutePath(), PackageManager.GET_SIGNATURES);
        if (apk == null || !current.packageName.equals(apk.packageName)
            || !release.version.equals(apk.versionName) || apk.versionCode != release.code
            || apk.versionCode <= current.versionCode || current.signatures == null
            || current.signatures.length == 0 || !Arrays.equals(current.signatures, apk.signatures)
            || Thread.currentThread().isInterrupted() || !temp.renameTo(UpdateProvider.apk(host))) {
          throw new IOException();
        }
        postResult(() -> {
          if (host.hasWindowFocus() || getWindow().getDecorView().hasWindowFocus()) install();
          else showAction(tr("安装包已验证"), tr("安装"), this::install);
        });
      } catch (Exception failure) {
        postResult(() -> showAction(tr("下载或校验失败，请重试"), tr("重试"), this::download));
      } finally {
        if (temp != null) temp.delete();
      }
    });
  }

  private void install() {
    try {
      if (!host.getPackageManager().canRequestPackageInstalls()) {
        showAction(tr("请允许此应用安装更新，然后返回继续安装"), tr("继续安装"), this::install);
        host.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:" + host.getPackageName())));
        return;
      }
      host.startActivity(new Intent(Intent.ACTION_VIEW)
          .setDataAndType(UpdateProvider.URI, UpdateProvider.MIME)
          .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
      dismiss();
    } catch (RuntimeException failed) {
      showAction(tr("无法打开系统安装器或权限设置"), tr("重试"), this::install);
    }
  }
}

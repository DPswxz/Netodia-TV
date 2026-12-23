package com.netodia.tv;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.function.IntConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/** GitHub supplies the asset length and SHA-256. The file name carries Android's versionCode. */
final class UpdateFeed {
  static final String REPO = "DPswxz/Netodia-TV";
  static final String MIRROR = "https://dpswxz.com/netodia-updates/";
  static final String INDEX = "https://api.github.com/repos/" + REPO + "/releases?per_page=10";
  static final int MAX_SIZE = 100 * 1024 * 1024;
  static final Pattern NAME = Pattern.compile(
      "Netodia-TV-v([0-9]+[.][0-9]+[.][0-9]+-tv)-([1-9][0-9]{0,8})-armeabi-v7a[.]apk");
  private volatile boolean cancelled;

  static final class Release {
    final int code, size;
    final String version, url, digest;
    final boolean mirrored;

    Release(JSONObject manifest) throws Exception {
      this(validateName(manifest), manifest, true);
    }

    private static Matcher validateName(JSONObject manifest) throws Exception {
      Matcher name = NAME.matcher(manifest.getString("apk"));
      if (!name.matches() || !"com.netodia.tv".equals(manifest.getString("packageName"))
          || !name.group(1).equals(manifest.getString("version"))
          || !name.group(2).equals(String.valueOf(manifest.get("versionCode")))) throw new IOException();
      return name;
    }

    Release(Matcher name, JSONObject asset, boolean mirrored) throws Exception {
      this.mirrored = mirrored;
      version = name.group(1);
      code = Integer.parseInt(name.group(2));
      url = "https://github.com/" + REPO + "/releases/download/v" + version + "/" + name.group();
      long length = asset.getLong("size");
      String hash = mirrored ? "sha256:" + asset.getString("sha256") : asset.getString("digest");
      if (length <= 0 || length > MAX_SIZE || !hash.matches("sha256:[a-f0-9]{64}")
          || (!mirrored && !url.equals(asset.getString("browser_download_url")))) throw new IOException();
      size = (int) length;
      digest = hash.substring(7);
    }
  }

  static Release latest(JSONArray releases) throws Exception {
    Release latest = null;
    for (int i = 0; i < releases.length(); i++) {
      JSONObject release = releases.getJSONObject(i);
      if (release.getBoolean("draft")) continue;
      JSONArray assets = release.getJSONArray("assets");
      for (int j = 0; j < assets.length(); j++) {
        JSONObject asset = assets.getJSONObject(j);
        Matcher name = NAME.matcher(asset.getString("name"));
        if (!name.matches() || !"uploaded".equals(asset.getString("state"))
            || !release.getString("tag_name").equals("v" + name.group(1))) continue;
        Release candidate = new Release(name, asset, false);
        if (latest == null || candidate.code > latest.code) latest = candidate;
      }
    }
    if (latest == null) throw new IOException("No compatible release");
    return latest;
  }

  void cancel() { cancelled = true; }

  private void ensureActive() throws IOException {
    if (cancelled || Thread.currentThread().isInterrupted()) throw new IOException("Cancelled");
  }

  private HttpURLConnection open(String address) throws IOException {
    URL url = new URL(address);
    for (int i = 0; i < 3; i++) {
      ensureActive();
      HttpURLConnection connection = (HttpURLConnection) url.openConnection();
      connection.setInstanceFollowRedirects(false);
      connection.setConnectTimeout(15000);
      connection.setReadTimeout(20000);
      connection.setUseCaches(false);
      connection.setRequestProperty("User-Agent", "Netodia-TV");
      connection.setRequestProperty("Accept-Encoding", "identity");
      try {
        int status = connection.getResponseCode();
        if (status == 200) return connection;
        String location = connection.getHeaderField("Location");
        if (status < 300 || status >= 400 || location == null || !address.startsWith("https://github.com/" + REPO + "/releases/download/"))
          throw new IOException("HTTP " + status);
        url = new URL(url, location);
        if (!"https".equals(url.getProtocol()) || url.getUserInfo() != null
            || (url.getPort() != -1 && url.getPort() != 443)
            || !"release-assets.githubusercontent.com".equals(url.getHost()))
          throw new IOException("Unexpected redirect");
      } catch (IOException failure) {
        connection.disconnect();
        throw failure;
      }
      connection.disconnect();
    }
    throw new IOException("Too many redirects");
  }

  Release check(int installed) throws Exception {
    Release release;
    try {
      release = new Release(new JSONObject(read(MIRROR + "latest.json", 65536)));
    } catch (Exception unavailable) {
      ensureActive();
      release = latest(new JSONArray(read(INDEX, 1024 * 1024)));
    }
    return release.code > installed ? release : null;
  }

  private String read(String url, int limit) throws Exception {
    HttpURLConnection connection = open(url);
    try (InputStream in = connection.getInputStream()) {
      ByteArrayOutputStream data = new ByteArrayOutputStream();
      byte[] buffer = new byte[8192];
      int n;
      while ((n = in.read(buffer)) != -1) {
        ensureActive();
        if (data.size() + n > limit) throw new IOException();
        data.write(buffer, 0, n);
      }
      return data.toString("UTF-8");
    } finally {
      connection.disconnect();
    }
  }

  void download(Release release, File file, IntConsumer progress) throws Exception {
    if (release.mirrored) {
      try {
        String filename = release.url.substring(release.url.lastIndexOf('/') + 1);
        downloadFrom(MIRROR + filename, release, file, progress);
        return;
      } catch (IOException unavailable) {
        ensureActive();
        progress.accept(0);
      }
    }
    downloadFrom(release.url, release, file, progress);
  }

  private void downloadFrom(String url, Release release, File file, IntConsumer progress) throws Exception {
    HttpURLConnection connection = open(url);
    try (InputStream in = connection.getInputStream()) {
      copy(release, in, file, progress);
    } finally {
      connection.disconnect();
    }
  }

  void copy(Release release, InputStream in, File file, IntConsumer progress) throws Exception {
    MessageDigest digest = MessageDigest.getInstance("SHA-256");
    try (FileOutputStream out = new FileOutputStream(file)) {
      byte[] bytes = new byte[65536];
      int count, total = 0, percent = 0;
      while ((count = in.read(bytes)) != -1) {
        ensureActive();
        total += count;
        if (total > release.size) throw new IOException();
        digest.update(bytes, 0, count);
        out.write(bytes, 0, count);
        int next = (int) (100L * total / release.size);
        if (next != percent) progress.accept(next);
        percent = next;
      }
      String hash = String.format(java.util.Locale.ROOT, "%064x", new java.math.BigInteger(1, digest.digest()));
      if (total != release.size || !release.digest.equals(hash)) throw new IOException();
    }
  }
}

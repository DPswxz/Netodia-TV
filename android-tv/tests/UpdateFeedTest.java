package com.netodia.tv;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONObject;

public final class UpdateFeedTest {
  private static JSONObject release(int code) throws Exception {
    String name = "Netodia-TV-v0.5.47-tv-" + code + "-armeabi-v7a.apk";
    JSONObject apk = new JSONObject().put("name", name).put("state", "uploaded")
        .put("browser_download_url", "https://github.com/DPswxz/Netodia-TV/releases/download/v0.5.47-tv/" + name)
        .put("size", 3)
        .put("digest", "sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    return new JSONObject().put("draft", false).put("prerelease", true)
        .put("tag_name", "v0.5.47-tv").put("assets", new JSONArray().put(apk));
  }

  interface Attempt { void run() throws Exception; }

  private static void reject(Attempt operation) throws Exception {
    try {
      operation.run();
      throw new AssertionError("Invalid update accepted");
    } catch (IOException expected) {
      // Expected rejection.
    }
  }

  public static void main(String[] args) throws Exception {
    UpdateFeed feed = new UpdateFeed();
    JSONObject manifest = new JSONObject().put("packageName", "com.netodia.tv")
        .put("version", "0.5.47-tv").put("versionCode", 89).put("size", 3)
        .put("apk", "Netodia-TV-v0.5.47-tv-89-armeabi-v7a.apk")
        .put("sha256", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    if (!new UpdateFeed.Release(manifest).mirrored) throw new AssertionError();
    for (String key : new String[]{"packageName", "version", "versionCode", "apk", "sha256"}) {
      JSONObject invalid = new JSONObject(manifest.toString()).put(key, "../invalid");
      reject(() -> new UpdateFeed.Release(invalid));
    }
    UpdateFeed.Release update = UpdateFeed.latest(new JSONArray().put(release(89))
        .put(release(99).put("draft", true)).put(release(88)));
    if (update.code != 89) throw new AssertionError();
    reject(() -> UpdateFeed.latest(new JSONArray().put(release(89).put("tag_name", "v1"))));
    for (String key : new String[]{"size", "browser_download_url", "digest", "name"}) {
      JSONObject invalid = release(89);
      invalid.getJSONArray("assets").getJSONObject(0).put(key, key.equals("size") ? (Object) 0 : "invalid");
      reject(() -> UpdateFeed.latest(new JSONArray().put(invalid)));
    }
    File file = File.createTempFile("netodia-test", ".apk");
    try {
      feed.copy(update, new ByteArrayInputStream("abc".getBytes()), file, n -> {
        if (n != 100) throw new AssertionError();
      });
      for (String bad : new String[]{"ab", "abd", "abcd"})
        reject(() -> feed.copy(update, new ByteArrayInputStream(bad.getBytes()), file, n -> {}));
      feed.cancel();
      reject(() -> feed.copy(update, new ByteArrayInputStream("abc".getBytes()), file, n -> {}));
    } finally {
      file.delete();
    }
  }
}

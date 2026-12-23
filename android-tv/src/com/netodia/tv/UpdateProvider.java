package com.netodia.tv;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;

/** Read-only installer grant for the verified APK. No caller-supplied file paths. */
public final class UpdateProvider extends ContentProvider {
  static final Uri URI = Uri.parse("content://com.netodia.tv.updates/Netodia-TV.apk");
  static final String MIME = "application/vnd.android.package-archive";

  static File apk(android.content.Context context) {
    return new File(context.getCacheDir(), "Netodia-TV.apk");
  }

  @Override public boolean onCreate() { return true; }

  @Override public String getType(Uri uri) {
    return URI.equals(uri) ? MIME : null;
  }

  @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
    if (!URI.equals(uri) || !"r".equals(mode)) throw new FileNotFoundException();
    return ParcelFileDescriptor.open(apk(getContext()), ParcelFileDescriptor.MODE_READ_ONLY);
  }

  @Override public Cursor query(Uri uri, String[] columns, String where, String[] args, String order) {
    if (!URI.equals(uri)) throw new IllegalArgumentException();
    if (columns == null) columns = new String[] {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
    MatrixCursor cursor = new MatrixCursor(columns);
    MatrixCursor.RowBuilder row = cursor.newRow();
    File file = apk(getContext());
    for (String column : columns) {
      if (OpenableColumns.DISPLAY_NAME.equals(column)) row.add(file.getName());
      else if (OpenableColumns.SIZE.equals(column)) row.add(file.length());
      else row.add(null);
    }
    return cursor;
  }

  @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
  @Override public int delete(Uri uri, String where, String[] args) { throw new UnsupportedOperationException(); }
  @Override public int update(Uri uri, ContentValues values, String where, String[] args) {
    throw new UnsupportedOperationException();
  }
}

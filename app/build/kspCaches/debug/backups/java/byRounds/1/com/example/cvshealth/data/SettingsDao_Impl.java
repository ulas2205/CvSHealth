package com.example.cvshealth.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SettingsDao_Impl implements SettingsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppSettings> __insertionAdapterOfAppSettings;

  public SettingsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppSettings = new EntityInsertionAdapter<AppSettings>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `app_settings` (`id`,`water_goal_ml`,`notifications_enabled`,`snooze_minutes`,`sound_uri`,`sound_title`,`full_screen_alert`,`updated_at`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppSettings entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getWaterGoalMl());
        final int _tmp = entity.getNotificationsEnabled() ? 1 : 0;
        statement.bindLong(3, _tmp);
        statement.bindLong(4, entity.getSnoozeMinutes());
        statement.bindString(5, entity.getSoundUri());
        statement.bindString(6, entity.getSoundTitle());
        final int _tmp_1 = entity.getFullScreenAlert() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getUpdatedAt());
      }
    };
  }

  @Override
  public Object save(final AppSettings settings, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppSettings.insert(settings);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object get(final Continuation<? super AppSettings> $completion) {
    final String _sql = "SELECT * FROM app_settings WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AppSettings>() {
      @Override
      @Nullable
      public AppSettings call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWaterGoalMl = CursorUtil.getColumnIndexOrThrow(_cursor, "water_goal_ml");
          final int _cursorIndexOfNotificationsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "notifications_enabled");
          final int _cursorIndexOfSnoozeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "snooze_minutes");
          final int _cursorIndexOfSoundUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sound_uri");
          final int _cursorIndexOfSoundTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "sound_title");
          final int _cursorIndexOfFullScreenAlert = CursorUtil.getColumnIndexOrThrow(_cursor, "full_screen_alert");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final AppSettings _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpWaterGoalMl;
            _tmpWaterGoalMl = _cursor.getInt(_cursorIndexOfWaterGoalMl);
            final boolean _tmpNotificationsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotificationsEnabled);
            _tmpNotificationsEnabled = _tmp != 0;
            final int _tmpSnoozeMinutes;
            _tmpSnoozeMinutes = _cursor.getInt(_cursorIndexOfSnoozeMinutes);
            final String _tmpSoundUri;
            _tmpSoundUri = _cursor.getString(_cursorIndexOfSoundUri);
            final String _tmpSoundTitle;
            _tmpSoundTitle = _cursor.getString(_cursorIndexOfSoundTitle);
            final boolean _tmpFullScreenAlert;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfFullScreenAlert);
            _tmpFullScreenAlert = _tmp_1 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new AppSettings(_tmpId,_tmpWaterGoalMl,_tmpNotificationsEnabled,_tmpSnoozeMinutes,_tmpSoundUri,_tmpSoundTitle,_tmpFullScreenAlert,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<AppSettings> observe() {
    final String _sql = "SELECT * FROM app_settings WHERE id = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"app_settings"}, new Callable<AppSettings>() {
      @Override
      @Nullable
      public AppSettings call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfWaterGoalMl = CursorUtil.getColumnIndexOrThrow(_cursor, "water_goal_ml");
          final int _cursorIndexOfNotificationsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "notifications_enabled");
          final int _cursorIndexOfSnoozeMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "snooze_minutes");
          final int _cursorIndexOfSoundUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sound_uri");
          final int _cursorIndexOfSoundTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "sound_title");
          final int _cursorIndexOfFullScreenAlert = CursorUtil.getColumnIndexOrThrow(_cursor, "full_screen_alert");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final AppSettings _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpWaterGoalMl;
            _tmpWaterGoalMl = _cursor.getInt(_cursorIndexOfWaterGoalMl);
            final boolean _tmpNotificationsEnabled;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotificationsEnabled);
            _tmpNotificationsEnabled = _tmp != 0;
            final int _tmpSnoozeMinutes;
            _tmpSnoozeMinutes = _cursor.getInt(_cursorIndexOfSnoozeMinutes);
            final String _tmpSoundUri;
            _tmpSoundUri = _cursor.getString(_cursorIndexOfSoundUri);
            final String _tmpSoundTitle;
            _tmpSoundTitle = _cursor.getString(_cursorIndexOfSoundTitle);
            final boolean _tmpFullScreenAlert;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfFullScreenAlert);
            _tmpFullScreenAlert = _tmp_1 != 0;
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new AppSettings(_tmpId,_tmpWaterGoalMl,_tmpNotificationsEnabled,_tmpSnoozeMinutes,_tmpSoundUri,_tmpSoundTitle,_tmpFullScreenAlert,_tmpUpdatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

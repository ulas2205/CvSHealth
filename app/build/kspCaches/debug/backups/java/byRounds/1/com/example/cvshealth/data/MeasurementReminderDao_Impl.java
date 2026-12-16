package com.example.cvshealth.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MeasurementReminderDao_Impl implements MeasurementReminderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MeasurementReminder> __insertionAdapterOfMeasurementReminder;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<MeasurementReminder> __deletionAdapterOfMeasurementReminder;

  private final EntityDeletionOrUpdateAdapter<MeasurementReminder> __updateAdapterOfMeasurementReminder;

  public MeasurementReminderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMeasurementReminder = new EntityInsertionAdapter<MeasurementReminder>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `measurement_reminders` (`id`,`metric_type`,`time_hhmm`,`repeat_type`,`days_of_week`,`enabled`,`start_date`,`end_date`,`created_at`,`updated_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MeasurementReminder entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMeasurementReminderType(entity.getMetricType());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getTimeHhmm());
        final String _tmp_1 = __converters.fromReminderRepeatType(entity.getRepeatType());
        statement.bindString(4, _tmp_1);
        statement.bindString(5, entity.getDaysOfWeek());
        final int _tmp_2 = entity.getEnabled() ? 1 : 0;
        statement.bindLong(6, _tmp_2);
        statement.bindLong(7, entity.getStartDate());
        statement.bindLong(8, entity.getEndDate());
        statement.bindLong(9, entity.getCreatedAt());
        statement.bindLong(10, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfMeasurementReminder = new EntityDeletionOrUpdateAdapter<MeasurementReminder>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `measurement_reminders` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MeasurementReminder entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfMeasurementReminder = new EntityDeletionOrUpdateAdapter<MeasurementReminder>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `measurement_reminders` SET `id` = ?,`metric_type` = ?,`time_hhmm` = ?,`repeat_type` = ?,`days_of_week` = ?,`enabled` = ?,`start_date` = ?,`end_date` = ?,`created_at` = ?,`updated_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MeasurementReminder entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMeasurementReminderType(entity.getMetricType());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getTimeHhmm());
        final String _tmp_1 = __converters.fromReminderRepeatType(entity.getRepeatType());
        statement.bindString(4, _tmp_1);
        statement.bindString(5, entity.getDaysOfWeek());
        final int _tmp_2 = entity.getEnabled() ? 1 : 0;
        statement.bindLong(6, _tmp_2);
        statement.bindLong(7, entity.getStartDate());
        statement.bindLong(8, entity.getEndDate());
        statement.bindLong(9, entity.getCreatedAt());
        statement.bindLong(10, entity.getUpdatedAt());
        statement.bindLong(11, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final MeasurementReminder reminder,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMeasurementReminder.insertAndReturnId(reminder);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final MeasurementReminder reminder,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMeasurementReminder.handle(reminder);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final MeasurementReminder reminder,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMeasurementReminder.handle(reminder);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MeasurementReminder>> observeAll() {
    final String _sql = "SELECT * FROM measurement_reminders ORDER BY time_hhmm ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"measurement_reminders"}, new Callable<List<MeasurementReminder>>() {
      @Override
      @NonNull
      public List<MeasurementReminder> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "time_hhmm");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeat_type");
          final int _cursorIndexOfDaysOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "days_of_week");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<MeasurementReminder> _result = new ArrayList<MeasurementReminder>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MeasurementReminder _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MeasurementReminderType _tmpMetricType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMeasurementReminderType(_tmp);
            final String _tmpTimeHhmm;
            _tmpTimeHhmm = _cursor.getString(_cursorIndexOfTimeHhmm);
            final ReminderRepeatType _tmpRepeatType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __converters.toReminderRepeatType(_tmp_1);
            final String _tmpDaysOfWeek;
            _tmpDaysOfWeek = _cursor.getString(_cursorIndexOfDaysOfWeek);
            final boolean _tmpEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp_2 != 0;
            final long _tmpStartDate;
            _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
            final long _tmpEndDate;
            _tmpEndDate = _cursor.getLong(_cursorIndexOfEndDate);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new MeasurementReminder(_tmpId,_tmpMetricType,_tmpTimeHhmm,_tmpRepeatType,_tmpDaysOfWeek,_tmpEnabled,_tmpStartDate,_tmpEndDate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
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

  @Override
  public Object getEnabled(final Continuation<? super List<MeasurementReminder>> $completion) {
    final String _sql = "SELECT * FROM measurement_reminders WHERE enabled = 1 ORDER BY time_hhmm ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MeasurementReminder>>() {
      @Override
      @NonNull
      public List<MeasurementReminder> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "time_hhmm");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeat_type");
          final int _cursorIndexOfDaysOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "days_of_week");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<MeasurementReminder> _result = new ArrayList<MeasurementReminder>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MeasurementReminder _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MeasurementReminderType _tmpMetricType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMeasurementReminderType(_tmp);
            final String _tmpTimeHhmm;
            _tmpTimeHhmm = _cursor.getString(_cursorIndexOfTimeHhmm);
            final ReminderRepeatType _tmpRepeatType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __converters.toReminderRepeatType(_tmp_1);
            final String _tmpDaysOfWeek;
            _tmpDaysOfWeek = _cursor.getString(_cursorIndexOfDaysOfWeek);
            final boolean _tmpEnabled;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp_2 != 0;
            final long _tmpStartDate;
            _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
            final long _tmpEndDate;
            _tmpEndDate = _cursor.getLong(_cursorIndexOfEndDate);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new MeasurementReminder(_tmpId,_tmpMetricType,_tmpTimeHhmm,_tmpRepeatType,_tmpDaysOfWeek,_tmpEnabled,_tmpStartDate,_tmpEndDate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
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
  public Object getByType(final MeasurementReminderType type,
      final Continuation<? super List<MeasurementReminder>> $completion) {
    final String _sql = "SELECT * FROM measurement_reminders WHERE metric_type = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromMeasurementReminderType(type);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MeasurementReminder>>() {
      @Override
      @NonNull
      public List<MeasurementReminder> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfTimeHhmm = CursorUtil.getColumnIndexOrThrow(_cursor, "time_hhmm");
          final int _cursorIndexOfRepeatType = CursorUtil.getColumnIndexOrThrow(_cursor, "repeat_type");
          final int _cursorIndexOfDaysOfWeek = CursorUtil.getColumnIndexOrThrow(_cursor, "days_of_week");
          final int _cursorIndexOfEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "enabled");
          final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "start_date");
          final int _cursorIndexOfEndDate = CursorUtil.getColumnIndexOrThrow(_cursor, "end_date");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<MeasurementReminder> _result = new ArrayList<MeasurementReminder>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MeasurementReminder _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MeasurementReminderType _tmpMetricType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMeasurementReminderType(_tmp_1);
            final String _tmpTimeHhmm;
            _tmpTimeHhmm = _cursor.getString(_cursorIndexOfTimeHhmm);
            final ReminderRepeatType _tmpRepeatType;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfRepeatType);
            _tmpRepeatType = __converters.toReminderRepeatType(_tmp_2);
            final String _tmpDaysOfWeek;
            _tmpDaysOfWeek = _cursor.getString(_cursorIndexOfDaysOfWeek);
            final boolean _tmpEnabled;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfEnabled);
            _tmpEnabled = _tmp_3 != 0;
            final long _tmpStartDate;
            _tmpStartDate = _cursor.getLong(_cursorIndexOfStartDate);
            final long _tmpEndDate;
            _tmpEndDate = _cursor.getLong(_cursorIndexOfEndDate);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new MeasurementReminder(_tmpId,_tmpMetricType,_tmpTimeHhmm,_tmpRepeatType,_tmpDaysOfWeek,_tmpEnabled,_tmpStartDate,_tmpEndDate,_tmpCreatedAt,_tmpUpdatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

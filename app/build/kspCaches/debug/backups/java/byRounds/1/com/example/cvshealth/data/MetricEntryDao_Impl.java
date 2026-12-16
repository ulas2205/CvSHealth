package com.example.cvshealth.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
public final class MetricEntryDao_Impl implements MetricEntryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MetricEntry> __insertionAdapterOfMetricEntry;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<MetricEntry> __deletionAdapterOfMetricEntry;

  private final EntityDeletionOrUpdateAdapter<MetricEntry> __updateAdapterOfMetricEntry;

  public MetricEntryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMetricEntry = new EntityInsertionAdapter<MetricEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `metric_entries` (`id`,`type`,`value`,`unit`,`measured_at`,`context_note`,`created_at`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MetricEntry entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMetricType(entity.getType());
        statement.bindString(2, _tmp);
        statement.bindDouble(3, entity.getValue());
        statement.bindString(4, entity.getUnit());
        statement.bindLong(5, entity.getMeasuredAt());
        statement.bindString(6, entity.getContextNote());
        statement.bindLong(7, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfMetricEntry = new EntityDeletionOrUpdateAdapter<MetricEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `metric_entries` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MetricEntry entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfMetricEntry = new EntityDeletionOrUpdateAdapter<MetricEntry>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `metric_entries` SET `id` = ?,`type` = ?,`value` = ?,`unit` = ?,`measured_at` = ?,`context_note` = ?,`created_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MetricEntry entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMetricType(entity.getType());
        statement.bindString(2, _tmp);
        statement.bindDouble(3, entity.getValue());
        statement.bindString(4, entity.getUnit());
        statement.bindLong(5, entity.getMeasuredAt());
        statement.bindString(6, entity.getContextNote());
        statement.bindLong(7, entity.getCreatedAt());
        statement.bindLong(8, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final MetricEntry entry, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfMetricEntry.insertAndReturnId(entry);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final MetricEntry entry, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfMetricEntry.handle(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final MetricEntry entry, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfMetricEntry.handle(entry);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<MetricEntry>> observeByTypeInRange(final MetricType type, final long from,
      final long to) {
    final String _sql = "SELECT * FROM metric_entries WHERE type = ? AND measured_at BETWEEN ? AND ? ORDER BY measured_at ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    final String _tmp = __converters.fromMetricType(type);
    _statement.bindString(_argIndex, _tmp);
    _argIndex = 2;
    _statement.bindLong(_argIndex, from);
    _argIndex = 3;
    _statement.bindLong(_argIndex, to);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"metric_entries"}, new Callable<List<MetricEntry>>() {
      @Override
      @NonNull
      public List<MetricEntry> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfValue = CursorUtil.getColumnIndexOrThrow(_cursor, "value");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfMeasuredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "measured_at");
          final int _cursorIndexOfContextNote = CursorUtil.getColumnIndexOrThrow(_cursor, "context_note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<MetricEntry> _result = new ArrayList<MetricEntry>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MetricEntry _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toMetricType(_tmp_1);
            final double _tmpValue;
            _tmpValue = _cursor.getDouble(_cursorIndexOfValue);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final long _tmpMeasuredAt;
            _tmpMeasuredAt = _cursor.getLong(_cursorIndexOfMeasuredAt);
            final String _tmpContextNote;
            _tmpContextNote = _cursor.getString(_cursorIndexOfContextNote);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new MetricEntry(_tmpId,_tmpType,_tmpValue,_tmpUnit,_tmpMeasuredAt,_tmpContextNote,_tmpCreatedAt);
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
  public Object latestByType(final MetricType type,
      final Continuation<? super MetricEntry> $completion) {
    final String _sql = "SELECT * FROM metric_entries WHERE type = ? ORDER BY measured_at DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromMetricType(type);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MetricEntry>() {
      @Override
      @Nullable
      public MetricEntry call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfValue = CursorUtil.getColumnIndexOrThrow(_cursor, "value");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfMeasuredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "measured_at");
          final int _cursorIndexOfContextNote = CursorUtil.getColumnIndexOrThrow(_cursor, "context_note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final MetricEntry _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toMetricType(_tmp_1);
            final double _tmpValue;
            _tmpValue = _cursor.getDouble(_cursorIndexOfValue);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final long _tmpMeasuredAt;
            _tmpMeasuredAt = _cursor.getLong(_cursorIndexOfMeasuredAt);
            final String _tmpContextNote;
            _tmpContextNote = _cursor.getString(_cursorIndexOfContextNote);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new MetricEntry(_tmpId,_tmpType,_tmpValue,_tmpUnit,_tmpMeasuredAt,_tmpContextNote,_tmpCreatedAt);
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
  public Object latest(final int limit, final Continuation<? super List<MetricEntry>> $completion) {
    final String _sql = "SELECT * FROM metric_entries ORDER BY measured_at DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<MetricEntry>>() {
      @Override
      @NonNull
      public List<MetricEntry> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfValue = CursorUtil.getColumnIndexOrThrow(_cursor, "value");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfMeasuredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "measured_at");
          final int _cursorIndexOfContextNote = CursorUtil.getColumnIndexOrThrow(_cursor, "context_note");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final List<MetricEntry> _result = new ArrayList<MetricEntry>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MetricEntry _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpType;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfType);
            _tmpType = __converters.toMetricType(_tmp);
            final double _tmpValue;
            _tmpValue = _cursor.getDouble(_cursorIndexOfValue);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final long _tmpMeasuredAt;
            _tmpMeasuredAt = _cursor.getLong(_cursorIndexOfMeasuredAt);
            final String _tmpContextNote;
            _tmpContextNote = _cursor.getString(_cursorIndexOfContextNote);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new MetricEntry(_tmpId,_tmpType,_tmpValue,_tmpUnit,_tmpMeasuredAt,_tmpContextNote,_tmpCreatedAt);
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

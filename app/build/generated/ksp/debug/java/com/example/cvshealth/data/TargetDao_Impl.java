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
public final class TargetDao_Impl implements TargetDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Target> __insertionAdapterOfTarget;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<Target> __deletionAdapterOfTarget;

  private final EntityDeletionOrUpdateAdapter<Target> __updateAdapterOfTarget;

  public TargetDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTarget = new EntityInsertionAdapter<Target>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `targets` (`id`,`metric_type`,`low_target`,`high_target`,`unit`,`note`,`active`,`created_at`,`updated_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Target entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMetricType(entity.getMetricType());
        statement.bindString(2, _tmp);
        statement.bindDouble(3, entity.getLowTarget());
        statement.bindDouble(4, entity.getHighTarget());
        statement.bindString(5, entity.getUnit());
        statement.bindString(6, entity.getNote());
        final int _tmp_1 = entity.getActive() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfTarget = new EntityDeletionOrUpdateAdapter<Target>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `targets` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Target entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfTarget = new EntityDeletionOrUpdateAdapter<Target>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `targets` SET `id` = ?,`metric_type` = ?,`low_target` = ?,`high_target` = ?,`unit` = ?,`note` = ?,`active` = ?,`created_at` = ?,`updated_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Target entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMetricType(entity.getMetricType());
        statement.bindString(2, _tmp);
        statement.bindDouble(3, entity.getLowTarget());
        statement.bindDouble(4, entity.getHighTarget());
        statement.bindString(5, entity.getUnit());
        statement.bindString(6, entity.getNote());
        final int _tmp_1 = entity.getActive() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        statement.bindLong(8, entity.getCreatedAt());
        statement.bindLong(9, entity.getUpdatedAt());
        statement.bindLong(10, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final Target target, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTarget.insertAndReturnId(target);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final Target target, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfTarget.handle(target);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final Target target, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTarget.handle(target);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Target>> observeActiveForMetric(final MetricType type) {
    final String _sql = "SELECT * FROM targets WHERE metric_type = ? AND active = 1 ORDER BY created_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromMetricType(type);
    _statement.bindString(_argIndex, _tmp);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"targets"}, new Callable<List<Target>>() {
      @Override
      @NonNull
      public List<Target> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfLowTarget = CursorUtil.getColumnIndexOrThrow(_cursor, "low_target");
          final int _cursorIndexOfHighTarget = CursorUtil.getColumnIndexOrThrow(_cursor, "high_target");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfActive = CursorUtil.getColumnIndexOrThrow(_cursor, "active");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<Target> _result = new ArrayList<Target>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Target _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpMetricType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMetricType(_tmp_1);
            final double _tmpLowTarget;
            _tmpLowTarget = _cursor.getDouble(_cursorIndexOfLowTarget);
            final double _tmpHighTarget;
            _tmpHighTarget = _cursor.getDouble(_cursorIndexOfHighTarget);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final boolean _tmpActive;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfActive);
            _tmpActive = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new Target(_tmpId,_tmpMetricType,_tmpLowTarget,_tmpHighTarget,_tmpUnit,_tmpNote,_tmpActive,_tmpCreatedAt,_tmpUpdatedAt);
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
  public Object activeForMetric(final MetricType type,
      final Continuation<? super Target> $completion) {
    final String _sql = "SELECT * FROM targets WHERE metric_type = ? AND active = 1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromMetricType(type);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Target>() {
      @Override
      @Nullable
      public Target call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfLowTarget = CursorUtil.getColumnIndexOrThrow(_cursor, "low_target");
          final int _cursorIndexOfHighTarget = CursorUtil.getColumnIndexOrThrow(_cursor, "high_target");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfActive = CursorUtil.getColumnIndexOrThrow(_cursor, "active");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final Target _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpMetricType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMetricType(_tmp_1);
            final double _tmpLowTarget;
            _tmpLowTarget = _cursor.getDouble(_cursorIndexOfLowTarget);
            final double _tmpHighTarget;
            _tmpHighTarget = _cursor.getDouble(_cursorIndexOfHighTarget);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final boolean _tmpActive;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfActive);
            _tmpActive = _tmp_2 != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new Target(_tmpId,_tmpMetricType,_tmpLowTarget,_tmpHighTarget,_tmpUnit,_tmpNote,_tmpActive,_tmpCreatedAt,_tmpUpdatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}

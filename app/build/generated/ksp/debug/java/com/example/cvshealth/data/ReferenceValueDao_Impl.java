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

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ReferenceValueDao_Impl implements ReferenceValueDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ReferenceValue> __insertionAdapterOfReferenceValue;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<ReferenceValue> __deletionAdapterOfReferenceValue;

  private final EntityDeletionOrUpdateAdapter<ReferenceValue> __updateAdapterOfReferenceValue;

  public ReferenceValueDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfReferenceValue = new EntityInsertionAdapter<ReferenceValue>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `reference_values` (`id`,`metric_type`,`age_group`,`gender`,`low_value`,`high_value`,`unit`,`source_name`,`source_url`,`effective_date`,`updated_at`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReferenceValue entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMetricType(entity.getMetricType());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getAgeGroup());
        statement.bindString(4, entity.getGender());
        statement.bindDouble(5, entity.getLowValue());
        statement.bindDouble(6, entity.getHighValue());
        statement.bindString(7, entity.getUnit());
        statement.bindString(8, entity.getSourceName());
        statement.bindString(9, entity.getSourceUrl());
        statement.bindLong(10, entity.getEffectiveDate());
        statement.bindLong(11, entity.getUpdatedAt());
      }
    };
    this.__deletionAdapterOfReferenceValue = new EntityDeletionOrUpdateAdapter<ReferenceValue>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `reference_values` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReferenceValue entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfReferenceValue = new EntityDeletionOrUpdateAdapter<ReferenceValue>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `reference_values` SET `id` = ?,`metric_type` = ?,`age_group` = ?,`gender` = ?,`low_value` = ?,`high_value` = ?,`unit` = ?,`source_name` = ?,`source_url` = ?,`effective_date` = ?,`updated_at` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ReferenceValue entity) {
        statement.bindLong(1, entity.getId());
        final String _tmp = __converters.fromMetricType(entity.getMetricType());
        statement.bindString(2, _tmp);
        statement.bindString(3, entity.getAgeGroup());
        statement.bindString(4, entity.getGender());
        statement.bindDouble(5, entity.getLowValue());
        statement.bindDouble(6, entity.getHighValue());
        statement.bindString(7, entity.getUnit());
        statement.bindString(8, entity.getSourceName());
        statement.bindString(9, entity.getSourceUrl());
        statement.bindLong(10, entity.getEffectiveDate());
        statement.bindLong(11, entity.getUpdatedAt());
        statement.bindLong(12, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final ReferenceValue value, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfReferenceValue.insertAndReturnId(value);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final ReferenceValue value, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfReferenceValue.handle(value);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ReferenceValue value, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfReferenceValue.handle(value);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getByMetric(final MetricType type,
      final Continuation<? super List<ReferenceValue>> $completion) {
    final String _sql = "SELECT * FROM reference_values WHERE metric_type = ? ORDER BY age_group ASC, gender ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    final String _tmp = __converters.fromMetricType(type);
    _statement.bindString(_argIndex, _tmp);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ReferenceValue>>() {
      @Override
      @NonNull
      public List<ReferenceValue> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfAgeGroup = CursorUtil.getColumnIndexOrThrow(_cursor, "age_group");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfLowValue = CursorUtil.getColumnIndexOrThrow(_cursor, "low_value");
          final int _cursorIndexOfHighValue = CursorUtil.getColumnIndexOrThrow(_cursor, "high_value");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfSourceName = CursorUtil.getColumnIndexOrThrow(_cursor, "source_name");
          final int _cursorIndexOfSourceUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "source_url");
          final int _cursorIndexOfEffectiveDate = CursorUtil.getColumnIndexOrThrow(_cursor, "effective_date");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final List<ReferenceValue> _result = new ArrayList<ReferenceValue>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ReferenceValue _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpMetricType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMetricType(_tmp_1);
            final String _tmpAgeGroup;
            _tmpAgeGroup = _cursor.getString(_cursorIndexOfAgeGroup);
            final String _tmpGender;
            _tmpGender = _cursor.getString(_cursorIndexOfGender);
            final double _tmpLowValue;
            _tmpLowValue = _cursor.getDouble(_cursorIndexOfLowValue);
            final double _tmpHighValue;
            _tmpHighValue = _cursor.getDouble(_cursorIndexOfHighValue);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final String _tmpSourceName;
            _tmpSourceName = _cursor.getString(_cursorIndexOfSourceName);
            final String _tmpSourceUrl;
            _tmpSourceUrl = _cursor.getString(_cursorIndexOfSourceUrl);
            final long _tmpEffectiveDate;
            _tmpEffectiveDate = _cursor.getLong(_cursorIndexOfEffectiveDate);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item = new ReferenceValue(_tmpId,_tmpMetricType,_tmpAgeGroup,_tmpGender,_tmpLowValue,_tmpHighValue,_tmpUnit,_tmpSourceName,_tmpSourceUrl,_tmpEffectiveDate,_tmpUpdatedAt);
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
  public Object find(final MetricType type, final String ageGroup, final String gender,
      final Continuation<? super ReferenceValue> $completion) {
    final String _sql = "SELECT * FROM reference_values WHERE metric_type = ? AND (? IS NULL OR age_group = ?) AND (? IS NULL OR gender = ?) LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 5);
    int _argIndex = 1;
    final String _tmp = __converters.fromMetricType(type);
    _statement.bindString(_argIndex, _tmp);
    _argIndex = 2;
    if (ageGroup == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, ageGroup);
    }
    _argIndex = 3;
    if (ageGroup == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, ageGroup);
    }
    _argIndex = 4;
    if (gender == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, gender);
    }
    _argIndex = 5;
    if (gender == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, gender);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ReferenceValue>() {
      @Override
      @Nullable
      public ReferenceValue call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfMetricType = CursorUtil.getColumnIndexOrThrow(_cursor, "metric_type");
          final int _cursorIndexOfAgeGroup = CursorUtil.getColumnIndexOrThrow(_cursor, "age_group");
          final int _cursorIndexOfGender = CursorUtil.getColumnIndexOrThrow(_cursor, "gender");
          final int _cursorIndexOfLowValue = CursorUtil.getColumnIndexOrThrow(_cursor, "low_value");
          final int _cursorIndexOfHighValue = CursorUtil.getColumnIndexOrThrow(_cursor, "high_value");
          final int _cursorIndexOfUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "unit");
          final int _cursorIndexOfSourceName = CursorUtil.getColumnIndexOrThrow(_cursor, "source_name");
          final int _cursorIndexOfSourceUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "source_url");
          final int _cursorIndexOfEffectiveDate = CursorUtil.getColumnIndexOrThrow(_cursor, "effective_date");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updated_at");
          final ReferenceValue _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final MetricType _tmpMetricType;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfMetricType);
            _tmpMetricType = __converters.toMetricType(_tmp_1);
            final String _tmpAgeGroup;
            _tmpAgeGroup = _cursor.getString(_cursorIndexOfAgeGroup);
            final String _tmpGender;
            _tmpGender = _cursor.getString(_cursorIndexOfGender);
            final double _tmpLowValue;
            _tmpLowValue = _cursor.getDouble(_cursorIndexOfLowValue);
            final double _tmpHighValue;
            _tmpHighValue = _cursor.getDouble(_cursorIndexOfHighValue);
            final String _tmpUnit;
            _tmpUnit = _cursor.getString(_cursorIndexOfUnit);
            final String _tmpSourceName;
            _tmpSourceName = _cursor.getString(_cursorIndexOfSourceName);
            final String _tmpSourceUrl;
            _tmpSourceUrl = _cursor.getString(_cursorIndexOfSourceUrl);
            final long _tmpEffectiveDate;
            _tmpEffectiveDate = _cursor.getLong(_cursorIndexOfEffectiveDate);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new ReferenceValue(_tmpId,_tmpMetricType,_tmpAgeGroup,_tmpGender,_tmpLowValue,_tmpHighValue,_tmpUnit,_tmpSourceName,_tmpSourceUrl,_tmpEffectiveDate,_tmpUpdatedAt);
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

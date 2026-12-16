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
import androidx.room.SharedSQLiteStatement;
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
public final class IntakeLogDao_Impl implements IntakeLogDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<IntakeLog> __insertionAdapterOfIntakeLog;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<IntakeLog> __deletionAdapterOfIntakeLog;

  private final EntityDeletionOrUpdateAdapter<IntakeLog> __updateAdapterOfIntakeLog;

  private final SharedSQLiteStatement __preparedStmtOfSetStatus;

  public IntakeLogDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfIntakeLog = new EntityInsertionAdapter<IntakeLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `intake_logs` (`id`,`schedule_id`,`medication_id`,`planned_at`,`taken_at`,`status`,`amount_used`,`note`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final IntakeLog entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getScheduleId());
        statement.bindLong(3, entity.getMedicationId());
        statement.bindLong(4, entity.getPlannedAt());
        statement.bindLong(5, entity.getTakenAt());
        final String _tmp = __converters.fromIntakeStatus(entity.getStatus());
        statement.bindString(6, _tmp);
        statement.bindDouble(7, entity.getAmountUsed());
        statement.bindString(8, entity.getNote());
      }
    };
    this.__deletionAdapterOfIntakeLog = new EntityDeletionOrUpdateAdapter<IntakeLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `intake_logs` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final IntakeLog entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfIntakeLog = new EntityDeletionOrUpdateAdapter<IntakeLog>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `intake_logs` SET `id` = ?,`schedule_id` = ?,`medication_id` = ?,`planned_at` = ?,`taken_at` = ?,`status` = ?,`amount_used` = ?,`note` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final IntakeLog entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getScheduleId());
        statement.bindLong(3, entity.getMedicationId());
        statement.bindLong(4, entity.getPlannedAt());
        statement.bindLong(5, entity.getTakenAt());
        final String _tmp = __converters.fromIntakeStatus(entity.getStatus());
        statement.bindString(6, _tmp);
        statement.bindDouble(7, entity.getAmountUsed());
        statement.bindString(8, entity.getNote());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfSetStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE intake_logs SET status = ?, taken_at = ?, amount_used = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final IntakeLog log, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfIntakeLog.insertAndReturnId(log);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final IntakeLog log, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfIntakeLog.handle(log);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final IntakeLog log, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfIntakeLog.handle(log);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object setStatus(final long id, final IntakeStatus status, final long takenAt,
      final double amountUsed, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetStatus.acquire();
        int _argIndex = 1;
        final String _tmp = __converters.fromIntakeStatus(status);
        _stmt.bindString(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, takenAt);
        _argIndex = 3;
        _stmt.bindDouble(_argIndex, amountUsed);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetStatus.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<IntakeLog>> observeBySchedule(final long scheduleId) {
    final String _sql = "SELECT * FROM intake_logs WHERE schedule_id = ? ORDER BY planned_at DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, scheduleId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"intake_logs"}, new Callable<List<IntakeLog>>() {
      @Override
      @NonNull
      public List<IntakeLog> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "schedule_id");
          final int _cursorIndexOfMedicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "medication_id");
          final int _cursorIndexOfPlannedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "planned_at");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "taken_at");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amount_used");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<IntakeLog> _result = new ArrayList<IntakeLog>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final IntakeLog _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpScheduleId;
            _tmpScheduleId = _cursor.getLong(_cursorIndexOfScheduleId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final long _tmpPlannedAt;
            _tmpPlannedAt = _cursor.getLong(_cursorIndexOfPlannedAt);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final double _tmpAmountUsed;
            _tmpAmountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _item = new IntakeLog(_tmpId,_tmpScheduleId,_tmpMedicationId,_tmpPlannedAt,_tmpTakenAt,_tmpStatus,_tmpAmountUsed,_tmpNote);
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
  public Flow<List<IntakeLog>> observeInRange(final long from, final long to) {
    final String _sql = "SELECT * FROM intake_logs WHERE planned_at BETWEEN ? AND ? ORDER BY planned_at ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"intake_logs"}, new Callable<List<IntakeLog>>() {
      @Override
      @NonNull
      public List<IntakeLog> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "schedule_id");
          final int _cursorIndexOfMedicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "medication_id");
          final int _cursorIndexOfPlannedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "planned_at");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "taken_at");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amount_used");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final List<IntakeLog> _result = new ArrayList<IntakeLog>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final IntakeLog _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpScheduleId;
            _tmpScheduleId = _cursor.getLong(_cursorIndexOfScheduleId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final long _tmpPlannedAt;
            _tmpPlannedAt = _cursor.getLong(_cursorIndexOfPlannedAt);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final double _tmpAmountUsed;
            _tmpAmountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _item = new IntakeLog(_tmpId,_tmpScheduleId,_tmpMedicationId,_tmpPlannedAt,_tmpTakenAt,_tmpStatus,_tmpAmountUsed,_tmpNote);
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
  public Object getById(final long id, final Continuation<? super IntakeLog> $completion) {
    final String _sql = "SELECT * FROM intake_logs WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<IntakeLog>() {
      @Override
      @Nullable
      public IntakeLog call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "schedule_id");
          final int _cursorIndexOfMedicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "medication_id");
          final int _cursorIndexOfPlannedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "planned_at");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "taken_at");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amount_used");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final IntakeLog _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpScheduleId;
            _tmpScheduleId = _cursor.getLong(_cursorIndexOfScheduleId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final long _tmpPlannedAt;
            _tmpPlannedAt = _cursor.getLong(_cursorIndexOfPlannedAt);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final double _tmpAmountUsed;
            _tmpAmountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _result = new IntakeLog(_tmpId,_tmpScheduleId,_tmpMedicationId,_tmpPlannedAt,_tmpTakenAt,_tmpStatus,_tmpAmountUsed,_tmpNote);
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
  public Object getByScheduleAndPlanned(final long scheduleId, final long plannedAt,
      final Continuation<? super IntakeLog> $completion) {
    final String _sql = "SELECT * FROM intake_logs WHERE schedule_id = ? AND planned_at = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, scheduleId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, plannedAt);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<IntakeLog>() {
      @Override
      @Nullable
      public IntakeLog call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "schedule_id");
          final int _cursorIndexOfMedicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "medication_id");
          final int _cursorIndexOfPlannedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "planned_at");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "taken_at");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amount_used");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final IntakeLog _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpScheduleId;
            _tmpScheduleId = _cursor.getLong(_cursorIndexOfScheduleId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final long _tmpPlannedAt;
            _tmpPlannedAt = _cursor.getLong(_cursorIndexOfPlannedAt);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final double _tmpAmountUsed;
            _tmpAmountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _result = new IntakeLog(_tmpId,_tmpScheduleId,_tmpMedicationId,_tmpPlannedAt,_tmpTakenAt,_tmpStatus,_tmpAmountUsed,_tmpNote);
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
  public Object nextPending(final long from, final Continuation<? super IntakeLog> $completion) {
    final String _sql = "SELECT * FROM intake_logs WHERE planned_at >= ? AND status = 'MISSED' ORDER BY planned_at ASC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<IntakeLog>() {
      @Override
      @Nullable
      public IntakeLog call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfScheduleId = CursorUtil.getColumnIndexOrThrow(_cursor, "schedule_id");
          final int _cursorIndexOfMedicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "medication_id");
          final int _cursorIndexOfPlannedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "planned_at");
          final int _cursorIndexOfTakenAt = CursorUtil.getColumnIndexOrThrow(_cursor, "taken_at");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfAmountUsed = CursorUtil.getColumnIndexOrThrow(_cursor, "amount_used");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final IntakeLog _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpScheduleId;
            _tmpScheduleId = _cursor.getLong(_cursorIndexOfScheduleId);
            final long _tmpMedicationId;
            _tmpMedicationId = _cursor.getLong(_cursorIndexOfMedicationId);
            final long _tmpPlannedAt;
            _tmpPlannedAt = _cursor.getLong(_cursorIndexOfPlannedAt);
            final long _tmpTakenAt;
            _tmpTakenAt = _cursor.getLong(_cursorIndexOfTakenAt);
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final double _tmpAmountUsed;
            _tmpAmountUsed = _cursor.getDouble(_cursorIndexOfAmountUsed);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            _result = new IntakeLog(_tmpId,_tmpScheduleId,_tmpMedicationId,_tmpPlannedAt,_tmpTakenAt,_tmpStatus,_tmpAmountUsed,_tmpNote);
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
  public Object countByStatusInRange(final long from, final long to,
      final Continuation<? super List<StatusCount>> $completion) {
    final String _sql = "SELECT status AS status, COUNT(*) AS count FROM intake_logs WHERE planned_at BETWEEN ? AND ? GROUP BY status";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, from);
    _argIndex = 2;
    _statement.bindLong(_argIndex, to);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<StatusCount>>() {
      @Override
      @NonNull
      public List<StatusCount> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfStatus = 0;
          final int _cursorIndexOfCount = 1;
          final List<StatusCount> _result = new ArrayList<StatusCount>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final StatusCount _item;
            final IntakeStatus _tmpStatus;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfStatus);
            _tmpStatus = __converters.toIntakeStatus(_tmp);
            final int _tmpCount;
            _tmpCount = _cursor.getInt(_cursorIndexOfCount);
            _item = new StatusCount(_tmpStatus,_tmpCount);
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

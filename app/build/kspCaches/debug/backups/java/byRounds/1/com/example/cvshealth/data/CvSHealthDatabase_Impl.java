package com.example.cvshealth.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CvSHealthDatabase_Impl extends CvSHealthDatabase {
  private volatile MedicationDao _medicationDao;

  private volatile ScheduleDao _scheduleDao;

  private volatile IntakeLogDao _intakeLogDao;

  private volatile StockMoveDao _stockMoveDao;

  private volatile MetricEntryDao _metricEntryDao;

  private volatile ReferenceValueDao _referenceValueDao;

  private volatile TargetDao _targetDao;

  private volatile MeasurementReminderDao _measurementReminderDao;

  private volatile SettingsDao _settingsDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `medications` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `dose` TEXT NOT NULL, `unit` TEXT NOT NULL, `form` TEXT NOT NULL, `note` TEXT NOT NULL, `start_date` INTEGER NOT NULL, `end_date` INTEGER NOT NULL, `active` INTEGER NOT NULL, `min_stock` REAL NOT NULL, `max_stock` REAL NOT NULL, `current_stock` REAL NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `schedules` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medication_id` INTEGER NOT NULL, `dose_amount` REAL NOT NULL, `time_hhmm` TEXT NOT NULL, `repeat_type` TEXT NOT NULL, `days_of_week` TEXT NOT NULL, `interval_days` INTEGER NOT NULL, `start_date` INTEGER NOT NULL, `end_date` INTEGER NOT NULL, `active` INTEGER NOT NULL, FOREIGN KEY(`medication_id`) REFERENCES `medications`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_schedules_medication_id` ON `schedules` (`medication_id`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `intake_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `schedule_id` INTEGER NOT NULL, `medication_id` INTEGER NOT NULL, `planned_at` INTEGER NOT NULL, `taken_at` INTEGER NOT NULL, `status` TEXT NOT NULL, `amount_used` REAL NOT NULL, `note` TEXT NOT NULL, FOREIGN KEY(`schedule_id`) REFERENCES `schedules`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`medication_id`) REFERENCES `medications`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_intake_logs_schedule_id` ON `intake_logs` (`schedule_id`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_intake_logs_medication_id` ON `intake_logs` (`medication_id`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_intake_logs_planned_at` ON `intake_logs` (`planned_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `stock_moves` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `medication_id` INTEGER NOT NULL, `change_amount` REAL NOT NULL, `reason` TEXT NOT NULL, `note` TEXT NOT NULL, `created_at` INTEGER NOT NULL, FOREIGN KEY(`medication_id`) REFERENCES `medications`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_moves_medication_id` ON `stock_moves` (`medication_id`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `metric_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` TEXT NOT NULL, `value` REAL NOT NULL, `unit` TEXT NOT NULL, `measured_at` INTEGER NOT NULL, `context_note` TEXT NOT NULL, `created_at` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_metric_entries_type` ON `metric_entries` (`type`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_metric_entries_measured_at` ON `metric_entries` (`measured_at`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `reference_values` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `metric_type` TEXT NOT NULL, `age_group` TEXT NOT NULL, `gender` TEXT NOT NULL, `low_value` REAL NOT NULL, `high_value` REAL NOT NULL, `unit` TEXT NOT NULL, `source_name` TEXT NOT NULL, `source_url` TEXT NOT NULL, `effective_date` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_reference_values_metric_type` ON `reference_values` (`metric_type`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `targets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `metric_type` TEXT NOT NULL, `low_target` REAL NOT NULL, `high_target` REAL NOT NULL, `unit` TEXT NOT NULL, `note` TEXT NOT NULL, `active` INTEGER NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_targets_metric_type` ON `targets` (`metric_type`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `measurement_reminders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `metric_type` TEXT NOT NULL, `time_hhmm` TEXT NOT NULL, `repeat_type` TEXT NOT NULL, `days_of_week` TEXT NOT NULL, `enabled` INTEGER NOT NULL, `start_date` INTEGER NOT NULL, `end_date` INTEGER NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_measurement_reminders_metric_type` ON `measurement_reminders` (`metric_type`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` INTEGER NOT NULL, `water_goal_ml` INTEGER NOT NULL, `notifications_enabled` INTEGER NOT NULL, `snooze_minutes` INTEGER NOT NULL, `sound_uri` TEXT NOT NULL, `sound_title` TEXT NOT NULL, `full_screen_alert` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'a59820d003961ff92ef1408c02180772')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `medications`");
        db.execSQL("DROP TABLE IF EXISTS `schedules`");
        db.execSQL("DROP TABLE IF EXISTS `intake_logs`");
        db.execSQL("DROP TABLE IF EXISTS `stock_moves`");
        db.execSQL("DROP TABLE IF EXISTS `metric_entries`");
        db.execSQL("DROP TABLE IF EXISTS `reference_values`");
        db.execSQL("DROP TABLE IF EXISTS `targets`");
        db.execSQL("DROP TABLE IF EXISTS `measurement_reminders`");
        db.execSQL("DROP TABLE IF EXISTS `app_settings`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsMedications = new HashMap<String, TableInfo.Column>(14);
        _columnsMedications.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("dose", new TableInfo.Column("dose", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("unit", new TableInfo.Column("unit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("form", new TableInfo.Column("form", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("start_date", new TableInfo.Column("start_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("end_date", new TableInfo.Column("end_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("active", new TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("min_stock", new TableInfo.Column("min_stock", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("max_stock", new TableInfo.Column("max_stock", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("current_stock", new TableInfo.Column("current_stock", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMedications.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMedications = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMedications = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMedications = new TableInfo("medications", _columnsMedications, _foreignKeysMedications, _indicesMedications);
        final TableInfo _existingMedications = TableInfo.read(db, "medications");
        if (!_infoMedications.equals(_existingMedications)) {
          return new RoomOpenHelper.ValidationResult(false, "medications(com.example.cvshealth.data.Medication).\n"
                  + " Expected:\n" + _infoMedications + "\n"
                  + " Found:\n" + _existingMedications);
        }
        final HashMap<String, TableInfo.Column> _columnsSchedules = new HashMap<String, TableInfo.Column>(10);
        _columnsSchedules.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("medication_id", new TableInfo.Column("medication_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("dose_amount", new TableInfo.Column("dose_amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("time_hhmm", new TableInfo.Column("time_hhmm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("repeat_type", new TableInfo.Column("repeat_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("days_of_week", new TableInfo.Column("days_of_week", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("interval_days", new TableInfo.Column("interval_days", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("start_date", new TableInfo.Column("start_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("end_date", new TableInfo.Column("end_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSchedules.put("active", new TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSchedules = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysSchedules.add(new TableInfo.ForeignKey("medications", "CASCADE", "NO ACTION", Arrays.asList("medication_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesSchedules = new HashSet<TableInfo.Index>(1);
        _indicesSchedules.add(new TableInfo.Index("index_schedules_medication_id", false, Arrays.asList("medication_id"), Arrays.asList("ASC")));
        final TableInfo _infoSchedules = new TableInfo("schedules", _columnsSchedules, _foreignKeysSchedules, _indicesSchedules);
        final TableInfo _existingSchedules = TableInfo.read(db, "schedules");
        if (!_infoSchedules.equals(_existingSchedules)) {
          return new RoomOpenHelper.ValidationResult(false, "schedules(com.example.cvshealth.data.Schedule).\n"
                  + " Expected:\n" + _infoSchedules + "\n"
                  + " Found:\n" + _existingSchedules);
        }
        final HashMap<String, TableInfo.Column> _columnsIntakeLogs = new HashMap<String, TableInfo.Column>(8);
        _columnsIntakeLogs.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("schedule_id", new TableInfo.Column("schedule_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("medication_id", new TableInfo.Column("medication_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("planned_at", new TableInfo.Column("planned_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("taken_at", new TableInfo.Column("taken_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("amount_used", new TableInfo.Column("amount_used", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsIntakeLogs.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysIntakeLogs = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysIntakeLogs.add(new TableInfo.ForeignKey("schedules", "CASCADE", "NO ACTION", Arrays.asList("schedule_id"), Arrays.asList("id")));
        _foreignKeysIntakeLogs.add(new TableInfo.ForeignKey("medications", "CASCADE", "NO ACTION", Arrays.asList("medication_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesIntakeLogs = new HashSet<TableInfo.Index>(3);
        _indicesIntakeLogs.add(new TableInfo.Index("index_intake_logs_schedule_id", false, Arrays.asList("schedule_id"), Arrays.asList("ASC")));
        _indicesIntakeLogs.add(new TableInfo.Index("index_intake_logs_medication_id", false, Arrays.asList("medication_id"), Arrays.asList("ASC")));
        _indicesIntakeLogs.add(new TableInfo.Index("index_intake_logs_planned_at", false, Arrays.asList("planned_at"), Arrays.asList("ASC")));
        final TableInfo _infoIntakeLogs = new TableInfo("intake_logs", _columnsIntakeLogs, _foreignKeysIntakeLogs, _indicesIntakeLogs);
        final TableInfo _existingIntakeLogs = TableInfo.read(db, "intake_logs");
        if (!_infoIntakeLogs.equals(_existingIntakeLogs)) {
          return new RoomOpenHelper.ValidationResult(false, "intake_logs(com.example.cvshealth.data.IntakeLog).\n"
                  + " Expected:\n" + _infoIntakeLogs + "\n"
                  + " Found:\n" + _existingIntakeLogs);
        }
        final HashMap<String, TableInfo.Column> _columnsStockMoves = new HashMap<String, TableInfo.Column>(6);
        _columnsStockMoves.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMoves.put("medication_id", new TableInfo.Column("medication_id", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMoves.put("change_amount", new TableInfo.Column("change_amount", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMoves.put("reason", new TableInfo.Column("reason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMoves.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockMoves.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStockMoves = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysStockMoves.add(new TableInfo.ForeignKey("medications", "CASCADE", "NO ACTION", Arrays.asList("medication_id"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesStockMoves = new HashSet<TableInfo.Index>(1);
        _indicesStockMoves.add(new TableInfo.Index("index_stock_moves_medication_id", false, Arrays.asList("medication_id"), Arrays.asList("ASC")));
        final TableInfo _infoStockMoves = new TableInfo("stock_moves", _columnsStockMoves, _foreignKeysStockMoves, _indicesStockMoves);
        final TableInfo _existingStockMoves = TableInfo.read(db, "stock_moves");
        if (!_infoStockMoves.equals(_existingStockMoves)) {
          return new RoomOpenHelper.ValidationResult(false, "stock_moves(com.example.cvshealth.data.StockMove).\n"
                  + " Expected:\n" + _infoStockMoves + "\n"
                  + " Found:\n" + _existingStockMoves);
        }
        final HashMap<String, TableInfo.Column> _columnsMetricEntries = new HashMap<String, TableInfo.Column>(7);
        _columnsMetricEntries.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMetricEntries.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMetricEntries.put("value", new TableInfo.Column("value", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMetricEntries.put("unit", new TableInfo.Column("unit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMetricEntries.put("measured_at", new TableInfo.Column("measured_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMetricEntries.put("context_note", new TableInfo.Column("context_note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMetricEntries.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMetricEntries = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMetricEntries = new HashSet<TableInfo.Index>(2);
        _indicesMetricEntries.add(new TableInfo.Index("index_metric_entries_type", false, Arrays.asList("type"), Arrays.asList("ASC")));
        _indicesMetricEntries.add(new TableInfo.Index("index_metric_entries_measured_at", false, Arrays.asList("measured_at"), Arrays.asList("ASC")));
        final TableInfo _infoMetricEntries = new TableInfo("metric_entries", _columnsMetricEntries, _foreignKeysMetricEntries, _indicesMetricEntries);
        final TableInfo _existingMetricEntries = TableInfo.read(db, "metric_entries");
        if (!_infoMetricEntries.equals(_existingMetricEntries)) {
          return new RoomOpenHelper.ValidationResult(false, "metric_entries(com.example.cvshealth.data.MetricEntry).\n"
                  + " Expected:\n" + _infoMetricEntries + "\n"
                  + " Found:\n" + _existingMetricEntries);
        }
        final HashMap<String, TableInfo.Column> _columnsReferenceValues = new HashMap<String, TableInfo.Column>(11);
        _columnsReferenceValues.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("metric_type", new TableInfo.Column("metric_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("age_group", new TableInfo.Column("age_group", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("gender", new TableInfo.Column("gender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("low_value", new TableInfo.Column("low_value", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("high_value", new TableInfo.Column("high_value", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("unit", new TableInfo.Column("unit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("source_name", new TableInfo.Column("source_name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("source_url", new TableInfo.Column("source_url", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("effective_date", new TableInfo.Column("effective_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReferenceValues.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReferenceValues = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesReferenceValues = new HashSet<TableInfo.Index>(1);
        _indicesReferenceValues.add(new TableInfo.Index("index_reference_values_metric_type", false, Arrays.asList("metric_type"), Arrays.asList("ASC")));
        final TableInfo _infoReferenceValues = new TableInfo("reference_values", _columnsReferenceValues, _foreignKeysReferenceValues, _indicesReferenceValues);
        final TableInfo _existingReferenceValues = TableInfo.read(db, "reference_values");
        if (!_infoReferenceValues.equals(_existingReferenceValues)) {
          return new RoomOpenHelper.ValidationResult(false, "reference_values(com.example.cvshealth.data.ReferenceValue).\n"
                  + " Expected:\n" + _infoReferenceValues + "\n"
                  + " Found:\n" + _existingReferenceValues);
        }
        final HashMap<String, TableInfo.Column> _columnsTargets = new HashMap<String, TableInfo.Column>(9);
        _columnsTargets.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("metric_type", new TableInfo.Column("metric_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("low_target", new TableInfo.Column("low_target", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("high_target", new TableInfo.Column("high_target", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("unit", new TableInfo.Column("unit", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("active", new TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTargets.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTargets = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTargets = new HashSet<TableInfo.Index>(1);
        _indicesTargets.add(new TableInfo.Index("index_targets_metric_type", false, Arrays.asList("metric_type"), Arrays.asList("ASC")));
        final TableInfo _infoTargets = new TableInfo("targets", _columnsTargets, _foreignKeysTargets, _indicesTargets);
        final TableInfo _existingTargets = TableInfo.read(db, "targets");
        if (!_infoTargets.equals(_existingTargets)) {
          return new RoomOpenHelper.ValidationResult(false, "targets(com.example.cvshealth.data.Target).\n"
                  + " Expected:\n" + _infoTargets + "\n"
                  + " Found:\n" + _existingTargets);
        }
        final HashMap<String, TableInfo.Column> _columnsMeasurementReminders = new HashMap<String, TableInfo.Column>(10);
        _columnsMeasurementReminders.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("metric_type", new TableInfo.Column("metric_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("time_hhmm", new TableInfo.Column("time_hhmm", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("repeat_type", new TableInfo.Column("repeat_type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("days_of_week", new TableInfo.Column("days_of_week", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("enabled", new TableInfo.Column("enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("start_date", new TableInfo.Column("start_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("end_date", new TableInfo.Column("end_date", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMeasurementReminders.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMeasurementReminders = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMeasurementReminders = new HashSet<TableInfo.Index>(1);
        _indicesMeasurementReminders.add(new TableInfo.Index("index_measurement_reminders_metric_type", false, Arrays.asList("metric_type"), Arrays.asList("ASC")));
        final TableInfo _infoMeasurementReminders = new TableInfo("measurement_reminders", _columnsMeasurementReminders, _foreignKeysMeasurementReminders, _indicesMeasurementReminders);
        final TableInfo _existingMeasurementReminders = TableInfo.read(db, "measurement_reminders");
        if (!_infoMeasurementReminders.equals(_existingMeasurementReminders)) {
          return new RoomOpenHelper.ValidationResult(false, "measurement_reminders(com.example.cvshealth.data.MeasurementReminder).\n"
                  + " Expected:\n" + _infoMeasurementReminders + "\n"
                  + " Found:\n" + _existingMeasurementReminders);
        }
        final HashMap<String, TableInfo.Column> _columnsAppSettings = new HashMap<String, TableInfo.Column>(8);
        _columnsAppSettings.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("water_goal_ml", new TableInfo.Column("water_goal_ml", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("notifications_enabled", new TableInfo.Column("notifications_enabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("snooze_minutes", new TableInfo.Column("snooze_minutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("sound_uri", new TableInfo.Column("sound_uri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("sound_title", new TableInfo.Column("sound_title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("full_screen_alert", new TableInfo.Column("full_screen_alert", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppSettings.put("updated_at", new TableInfo.Column("updated_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppSettings = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppSettings = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppSettings = new TableInfo("app_settings", _columnsAppSettings, _foreignKeysAppSettings, _indicesAppSettings);
        final TableInfo _existingAppSettings = TableInfo.read(db, "app_settings");
        if (!_infoAppSettings.equals(_existingAppSettings)) {
          return new RoomOpenHelper.ValidationResult(false, "app_settings(com.example.cvshealth.data.AppSettings).\n"
                  + " Expected:\n" + _infoAppSettings + "\n"
                  + " Found:\n" + _existingAppSettings);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "a59820d003961ff92ef1408c02180772", "cd595c1295ab27f0a4b404c69e458d3f");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "medications","schedules","intake_logs","stock_moves","metric_entries","reference_values","targets","measurement_reminders","app_settings");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `medications`");
      _db.execSQL("DELETE FROM `schedules`");
      _db.execSQL("DELETE FROM `intake_logs`");
      _db.execSQL("DELETE FROM `stock_moves`");
      _db.execSQL("DELETE FROM `metric_entries`");
      _db.execSQL("DELETE FROM `reference_values`");
      _db.execSQL("DELETE FROM `targets`");
      _db.execSQL("DELETE FROM `measurement_reminders`");
      _db.execSQL("DELETE FROM `app_settings`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(MedicationDao.class, MedicationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ScheduleDao.class, ScheduleDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(IntakeLogDao.class, IntakeLogDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(StockMoveDao.class, StockMoveDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MetricEntryDao.class, MetricEntryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ReferenceValueDao.class, ReferenceValueDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TargetDao.class, TargetDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MeasurementReminderDao.class, MeasurementReminderDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(SettingsDao.class, SettingsDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public MedicationDao medicationDao() {
    if (_medicationDao != null) {
      return _medicationDao;
    } else {
      synchronized(this) {
        if(_medicationDao == null) {
          _medicationDao = new MedicationDao_Impl(this);
        }
        return _medicationDao;
      }
    }
  }

  @Override
  public ScheduleDao scheduleDao() {
    if (_scheduleDao != null) {
      return _scheduleDao;
    } else {
      synchronized(this) {
        if(_scheduleDao == null) {
          _scheduleDao = new ScheduleDao_Impl(this);
        }
        return _scheduleDao;
      }
    }
  }

  @Override
  public IntakeLogDao intakeLogDao() {
    if (_intakeLogDao != null) {
      return _intakeLogDao;
    } else {
      synchronized(this) {
        if(_intakeLogDao == null) {
          _intakeLogDao = new IntakeLogDao_Impl(this);
        }
        return _intakeLogDao;
      }
    }
  }

  @Override
  public StockMoveDao stockMoveDao() {
    if (_stockMoveDao != null) {
      return _stockMoveDao;
    } else {
      synchronized(this) {
        if(_stockMoveDao == null) {
          _stockMoveDao = new StockMoveDao_Impl(this);
        }
        return _stockMoveDao;
      }
    }
  }

  @Override
  public MetricEntryDao metricEntryDao() {
    if (_metricEntryDao != null) {
      return _metricEntryDao;
    } else {
      synchronized(this) {
        if(_metricEntryDao == null) {
          _metricEntryDao = new MetricEntryDao_Impl(this);
        }
        return _metricEntryDao;
      }
    }
  }

  @Override
  public ReferenceValueDao referenceValueDao() {
    if (_referenceValueDao != null) {
      return _referenceValueDao;
    } else {
      synchronized(this) {
        if(_referenceValueDao == null) {
          _referenceValueDao = new ReferenceValueDao_Impl(this);
        }
        return _referenceValueDao;
      }
    }
  }

  @Override
  public TargetDao targetDao() {
    if (_targetDao != null) {
      return _targetDao;
    } else {
      synchronized(this) {
        if(_targetDao == null) {
          _targetDao = new TargetDao_Impl(this);
        }
        return _targetDao;
      }
    }
  }

  @Override
  public MeasurementReminderDao measurementReminderDao() {
    if (_measurementReminderDao != null) {
      return _measurementReminderDao;
    } else {
      synchronized(this) {
        if(_measurementReminderDao == null) {
          _measurementReminderDao = new MeasurementReminderDao_Impl(this);
        }
        return _measurementReminderDao;
      }
    }
  }

  @Override
  public SettingsDao settingsDao() {
    if (_settingsDao != null) {
      return _settingsDao;
    } else {
      synchronized(this) {
        if(_settingsDao == null) {
          _settingsDao = new SettingsDao_Impl(this);
        }
        return _settingsDao;
      }
    }
  }
}

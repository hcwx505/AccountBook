package com.example.mypartcounter;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {
    // 数据库信息
    private static final String DATABASE_NAME = "PartCounter.db";
    private static final int DATABASE_VERSION = 1;

    // 表名和列名
    public static final String TABLE_RECORDS = "records";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_PART_NAME = "part_name";
    public static final String COLUMN_UNIT_PRICE = "unit_price";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_TIME = "time";

    // 创建表的SQL语句
    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_RECORDS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_PART_NAME + " TEXT, " +
                    COLUMN_UNIT_PRICE + " REAL, " +
                    COLUMN_QUANTITY + " INTEGER, " +
                    COLUMN_TIME + " TEXT" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 首次创建数据库时，执行建表语句
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 简单处理：删除旧表，创建新表（正式应用需要更复杂的迁移逻辑）
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECORDS);
        onCreate(db);
    }

    // ========== 核心数据操作方法 ==========

    // 插入一条新记录
    public long insertRecord(Record record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PART_NAME, record.getPartName());
        values.put(COLUMN_UNIT_PRICE, record.getUnitPrice());
        values.put(COLUMN_QUANTITY, record.getQuantity());
        values.put(COLUMN_TIME, record.getTime());
        long newRowId = db.insert(TABLE_RECORDS, null, values);
//        db.close();
        return newRowId; // 返回新插入行的ID，-1表示失败
    }

    // 获取所有记录（按时间倒序，最新的在前面）
    public List<Record> getAllRecords() {
        List<Record> recordList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_RECORDS,
                null, // 选择所有列
                null, null, null, null,
                COLUMN_TIME + " DESC" // 按时间降序排列
        );

        if (cursor.moveToFirst()) {
            do {
                // 从数据库游标中读取数据，构造Record对象
                String partName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PART_NAME));
                double unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNIT_PRICE));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY));
                String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME));

                // 注意：这里直接使用Record的构造方法，时间从数据库读取，不再重新生成
                Record record = new Record(partName, unitPrice, quantity,time);
                // 因为数据库中的时间格式可能和Record默认生成的不同，这里手动设置一下
                // 我们需要为Record类添加一个setTime方法，或者修改构造方法（见下方说明）
                recordList.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
//        db.close();
        return recordList;
    }

    // 删除所有记录（用于重置）
    public int deleteAllRecords() {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_RECORDS, null,null);
//        db.close();
        return rowsDeleted;
    }
    /**
     * 根据记录的时间戳删除一条记录（假设时间是唯一的）
     * @param time 记录的时间戳
     * @return 是否删除成功
     */
    public boolean deleteRecordByTime(String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        // 根据时间字段进行删除
        int rowsDeleted = db.delete(TABLE_RECORDS, COLUMN_TIME + " = ?", new String[]{time});
//        db.close();
        // rowsDeleted > 0 表示成功删除了至少一行
        return rowsDeleted > 0;
    }

    /**
     * 根据记录的唯一时间戳更新一条记录
     * @param record 包含新数据的记录对象
     * @param originalTime 该记录原始的唯一时间戳，用于定位要更新的行
     * @return 成功更新的行数
     */
    public boolean updateRecordByTime(Record record, String originalTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PART_NAME, record.getPartName());
        values.put(COLUMN_UNIT_PRICE, record.getUnitPrice());
        values.put(COLUMN_QUANTITY, record.getQuantity());
        // 确定更新条件 - 通常使用ID或时间戳
        String whereClause;
        String[] whereArgs;

        if (record.getId() > 0) {
            // 使用ID更新
            whereClause = COLUMN_ID + " = ?";
            whereArgs = new String[]{String.valueOf(record.getId())};
        } else {
            // 使用时间戳更新（假设getTime()返回时间字符串）
            whereClause = COLUMN_TIME + " = ?";
            whereArgs = new String[]{record.getTime()};
        }

        // 执行更新
        int rowsAffected = db.update(TABLE_RECORDS, values, whereClause, whereArgs);
        db.close();

        return rowsAffected > 0;
    }


    // 在 DatabaseHelper 类中添加
// 获取本月总收入
    public double getMonthlyIncome() {
        SQLiteDatabase db = this.getReadableDatabase();

        // 获取本月（yyyy-MM格式）
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        String currentMonth = sdf.format(new Date());

        String query = "SELECT SUM(" + COLUMN_UNIT_PRICE + " * " + COLUMN_QUANTITY + ")" +
                " FROM " + TABLE_RECORDS +
                " WHERE " + COLUMN_TIME + " LIKE ? || '%'";


        Cursor cursor = db.rawQuery(query, new String[]{currentMonth});
        double income = 0;
        if (cursor.moveToFirst()) {
            income = cursor.getDouble(0);
        }

        cursor.close();
        return income;
    }
    public int getMonthlyCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        String currentMonth = sdf.format(new Date());

        String query = "SELECT SUM(" + COLUMN_QUANTITY + ")" +
                " FROM " + TABLE_RECORDS +
                " WHERE " + COLUMN_TIME + " LIKE ? || '%'";


        Cursor cursor = db.rawQuery(query, new String[]{currentMonth});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }


        cursor.close();
        return count;
    }

    /**
     * 获取今日总收入（单价 * 数量的总和）
     * @return 今日总收入
     */
    public double getTodayIncome() {
        SQLiteDatabase db = this.getReadableDatabase();

        // 获取今天的日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        // 查询今天的所有记录
        String query = "SELECT SUM(" + COLUMN_UNIT_PRICE + " * " + COLUMN_QUANTITY + ")" +
                " FROM " + TABLE_RECORDS +
                " WHERE " + COLUMN_TIME + " LIKE ?";


        Cursor cursor = db.rawQuery(query, new String[]{today + "%"});
        double income = 0.0;
        if (cursor.moveToFirst()) {
            income = cursor.getDouble(0);
        }
        cursor.close();
        return income;
    }

    public int getTodayCount() {
        SQLiteDatabase db = this.getReadableDatabase();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        String query = "SELECT SUM(" + COLUMN_QUANTITY + ")" +
                " FROM " + TABLE_RECORDS +
                " WHERE " + COLUMN_TIME + " LIKE ?";



        Cursor cursor = db.rawQuery(query, new String[]{today + "%"});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);

        }
        cursor.close();
        return count;
    }

    /**
     * 【核心】备份所有记录到CSV文件，保存到手机“下载”目录
     * @param context 上下文（用于获取存储路径）
     * @return 成功则返回文件完整路径，失败返回null
     */
    public String backupAllRecordsToCsv(Context context) {
        // 1. 获取所有记录
        List<Record> records = getAllRecords();
        if (records == null || records.isEmpty()) {
            Log.d("BACKUP", "没有数据可备份");
            return null;
        }

        // 2. 创建专用备份文件夹
        File backupDir;
        // 优先尝试保存到“下载”目录下的子文件夹
        if (Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            backupDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "PartCounter_Backup");
        } else {
            // 备用方案（通常用不到）
            backupDir = new File(context.getExternalFilesDir(null), "PartCounter_Backup");
        }

        if (!backupDir.exists() && !backupDir.mkdirs()) {
            Log.e("BACKUP", "创建备份文件夹失败: " + backupDir.getAbsolutePath());
            return null;
        }

        // 3. 生成带时间戳的文件名
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA).format(new Date());
        String fileName = "零件记录_" + timeStamp + ".csv";
        File backupFile = new File(backupDir, fileName);

        try {
            // 4. 写入CSV格式数据
            FileWriter writer = new FileWriter(backupFile);
            writer.append("零件名称,单价,数量,总价,记录时间\n"); // 表头
            for (Record record : records) {
                writer.append(record.getPartName()).append(",");
                writer.append(String.valueOf(record.getUnitPrice())).append(",");
                writer.append(String.valueOf(record.getQuantity())).append(",");
                writer.append(String.format(Locale.CHINA, "%.2f", record.getTotalPrice())).append(",");
                writer.append(record.getTime()).append("\n");
            }
            writer.flush();
            writer.close();

            Log.i("BACKUP", "备份成功: " + backupFile.getAbsolutePath());
            return backupFile.getAbsolutePath();

        } catch (IOException e) {
            Log.e("BACKUP", "写入文件失败", e);
            return null;
        }
    }
}
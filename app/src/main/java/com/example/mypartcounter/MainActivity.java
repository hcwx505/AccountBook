package com.example.mypartcounter;


import android.content.DialogInterface;
import android.util.Log;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements RecordAdapter.OnItemActionListener {

    private int totalCount=0;
    private List<Record> recordList = new ArrayList<>(); // 用于存储记录的列表
    private RecordAdapter recordAdapter; // 列表适配器
    private DatabaseHelper dbHelper; // 新增：数据库帮助类实例
    private TextView monthlyIncomeText, monthlyCountText;
    // 将原来的 totalText 变量替换为以下两个
    private TextView todayTotalCountText, monthlyTotalCountText;
    private TextView todayIncomeText, todayCountText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        // 1. 初始化所有界面控件
        final EditText nameInput = findViewById(R.id.editText_part_name);
        final EditText numberInput = findViewById(R.id.edit_number);
        final EditText priceInput = findViewById(R.id.editText_unit_price);
        final TextView singleTotalText = findViewById(R.id.textView_single_total);
        // 替换原来的 totalText = findViewById(R.id.textView_total);
        todayTotalCountText = findViewById(R.id.textView_today_total_count);
        monthlyTotalCountText = findViewById(R.id.textView_monthly_total_count);
        monthlyIncomeText = findViewById(R.id.textView_monthly_income);
        monthlyCountText = findViewById(R.id.textView_monthly_count);
        todayIncomeText = findViewById(R.id.textView_today_income);
        todayCountText = findViewById(R.id.textView_today_count);

        Button myButton = findViewById(R.id.btn_add);
        // Button clearButton = findViewById(R.id.btn_clear); //清除按钮
        RecyclerView recyclerView = findViewById(R.id.recyclerView_records);

        // === 初始化数据库和列表 ===
        dbHelper = new DatabaseHelper(this); // 初始化DatabaseHelper
        recordList = dbHelper.getAllRecords(); // 启动时从数据库加载所有已有记录

        totalCount = 0;
        for (Record record : recordList) {
            totalCount += record.getQuantity();
        }
        //totalText.setText("零件总数：" + totalCount);


        // 初始化RecyclerView

        recyclerView.setLayoutManager(new LinearLayoutManager(this));// 设置布局管理器（必需
        recordAdapter = new RecordAdapter(recordList);// 创建适配器，传入空列表
        recyclerView.setAdapter(recordAdapter);// 将适配器设置给RecyclerView

        recordAdapter.setOnItemActionListener(this);

        updateMonthlySummary();
        updateTodaySummary();
        updateTotalCountsDisplay();

        // ... 你初始化 myButton (添加按钮) 的代码 ...

// 初始化“永久备份”按钮并设置点击事件
        Button backupButton = findViewById(R.id.btn_backup);
        backupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performBackup();
            }
        });

        myButton.setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            // 2. 获取用户输入
            String partName = nameInput.getText().toString().trim();
            String priceStr = priceInput.getText().toString().trim();
            String number = numberInput.getText().toString().trim();

            // 3. 简单的输入检查
            if (partName.isEmpty()) {
                partName = "未命名零件"; // 给个默认值
            }
            double unitPrice = 0.0;
            int unitnumber = 1;
            try {
                unitPrice = Double.parseDouble(priceStr);
                unitnumber = Integer.parseInt(number);
            } catch (NumberFormatException e) {
                // 如果用户没输入或输入的不是数字，单价默认为0
                unitPrice = 0.0;
                unitnumber = 0;
            }


            // 5. 计算并显示本次金额
            double singleTotal = unitPrice * unitnumber; // 数量默认为1，后续可以扩展
            singleTotalText.setText(String.format("本次金额：%.2f", singleTotal));

            // 6. 创建记录对象并打印日志
            Record newRecord = new Record(partName, unitPrice, unitnumber);

            long newRowId = dbHelper.insertRecord(newRecord);
            if (newRowId != -1) {
                totalCount += unitnumber;
                //totalText.setText("零件总数：" + totalCount);

                // === 将新记录添加到列表并刷新显示 ===
                recordList.add(0, newRecord); // 添加到列表开头（0位置）
                recordAdapter.notifyItemInserted(0); // 通知适配器在第一行插入了数据
                recyclerView.smoothScrollToPosition(0); // 平滑滚动到顶部，看到新加的记录

                updateMonthlySummary();
                updateTodaySummary();
                updateTotalCountsDisplay();

                nameInput.setText("");
                priceInput.setText("");
                numberInput.setText("");
                nameInput.requestFocus(); // 让光标回到单价输入框
            }

            Log.d("MyPartCounter", newRecord.toString());


        }

                                    }
        );


//        clearButton.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                nameInput.setText("");
//                priceInput.setText("");
//                numberInput.setText("");
//                numberInput.requestFocus();
//
//                int deletedRows = dbHelper.deleteAllRecords();
//                if (deletedRows>0){
//                    int oldSize = recordList.size();
//                    recordList.clear();
//                    if (oldSize > 0) {
//                        recordAdapter.notifyItemRangeRemoved(0, oldSize);
//                    }
//                }
//                totalCount=0;
//
//                //totalText.setText("零件总数：" + totalCount);
//                updateTotalCountsDisplay();
//                // 5. 计算并显示本次金额
//                double singleTotal = 0 ; // 数量默认为1，后续可以扩展
//                singleTotalText.setText(String.format("本次金额：%.2f", singleTotal));
//
//                updateMonthlySummary();
//                updateTodaySummary();
//
//                Toast.makeText(MainActivity.this, "已重置所有数据", Toast.LENGTH_SHORT).show();
//            }
//
//        });

    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
            Log.d("MainActivity", "数据库已关闭");
        }
    }


    /**
     * 更新“今日零件总数”和“本月零件总数”的显示
     */
    private void updateTotalCountsDisplay() {
        // 从数据库获取最新数据
        int todayCount = dbHelper.getTodayCount();
        int monthlyCount = dbHelper.getMonthlyCount();

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                todayTotalCountText.setText(String.valueOf(todayCount));
                monthlyTotalCountText.setText(String.valueOf(monthlyCount));
            }
        });
    }
    private void updateTodaySummary() {
        double income = dbHelper.getTodayIncome();
        int count = dbHelper.getTodayCount();
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                todayIncomeText.setText(String.format("¥%.2f", income));
                todayCountText.setText(String.valueOf(count));
            }
        });
    }
    /**
     * 更新界面上的月度汇总信息
     */
    private void updateMonthlySummary() {
        double income = dbHelper.getMonthlyIncome();
        int count = dbHelper.getMonthlyCount();
        // 【核心】使用 runOnUiThread 确保UI更新在主线程执行
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Log.d("DEBUG_SUMMARY", "正在设置文本，收入=" + income + "，数量=" + count);
                // 这里面的所有代码都确保在UI主线程运行
                if (monthlyIncomeText != null) {
                    monthlyIncomeText.setText(String.format("¥%.2f", income));
                } else {
                    Log.e("UI_UPDATE", "错误：monthlyIncomeText 是 null!");
                }
                if (monthlyCountText != null) {
                    monthlyCountText.setText(String.valueOf(count));
                } else {
                    Log.e("UI_UPDATE", "错误：monthlyCountText 是 null!");
                }

    }

    });

    }

    /**
     * 执行备份操作
     */
    private void performBackup() {
        // 调用我们刚刚在DatabaseHelper中写的方法
        String filePath = dbHelper.backupAllRecordsToCsv(this);

        if (filePath != null) {
            // 备份成功，给出明确提示
            String message = String.format(
                    "备份成功！\n文件已保存至：\n%s\n\n你可以在手机文件管理App的'下载/PartCounter_Backup'文件夹中找到它。",
                    filePath
            );
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        } else {
            // 备份失败（可能没数据或权限问题）
            Toast.makeText(this, "备份失败，请检查是否有数据或存储权限。", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onEditClick(int position) {
        // 编辑逻辑
        showEditDialog(position);
    }

    @Override
    public void onDeleteClick(int position) {
        // 删除逻辑
        showDeleteConfirmDialog(position);
    }
    private void showDeleteConfirmDialog(final int position) {
        if (position < 0 || position >= recordList.size()) return;
        final Record recordToDelete = recordList.get(position);

        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除这条记录吗？\n" + recordToDelete.getPartName())
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (position>=0 && position<recordList.size()) {
                            Record deletedRecord = recordList.remove(position);
                            recordAdapter.notifyItemRemoved(position);
                            boolean dbDeleted = dbHelper.deleteRecordByTime(deletedRecord.getTime());
                        if (dbDeleted){
                        // 2. 更新总计数和月度汇总
                        totalCount -= deletedRecord.getQuantity();
                        //totalText.setText("零件总数：" + totalCount);
                        updateTotalCountsDisplay();
                        updateMonthlySummary(); // 调用你已有的汇总更新方法
                        updateTodaySummary();

                        Toast.makeText(MainActivity.this, "已删除", Toast.LENGTH_SHORT).show();

                        TextView singleTotalText = findViewById(R.id.textView_single_total);
                        singleTotalText.setText("本次金额：0.00");
                        }
                        }

                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
    private void showEditDialog(final int position) {
        if (position < 0 || position >= recordList.size()) return;
        final Record recordToEdit = recordList.get(position);

        // 1. 创建对话框视图
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_record, null);
        final EditText editName = dialogView.findViewById(R.id.dialog_edit_name);
        final EditText editPrice = dialogView.findViewById(R.id.dialog_edit_price);
        final EditText editQuantity = dialogView.findViewById(R.id.dialog_edit_quantity);

        // 2. 用旧数据填充输入框
        editName.setText(recordToEdit.getPartName());
        editPrice.setText(String.valueOf(recordToEdit.getUnitPrice()));
        editQuantity.setText(String.valueOf(recordToEdit.getQuantity()));

        // 3. 构建并显示对话框
        new AlertDialog.Builder(this)
                .setTitle("编辑记录")
                .setView(dialogView)
                .setPositiveButton("保存", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // 4. 获取用户输入的新数据
                        String newName = editName.getText().toString().trim();
                        String newPriceStr = editPrice.getText().toString().trim();
                        String newQuantityStr = editQuantity.getText().toString().trim();

                        // 5. 验证和转换输入
                        double newPrice = 0;
                        int newQuantity = 0;
                        try { newPrice = Double.parseDouble(newPriceStr); } catch (Exception e) {}
                        try { newQuantity = Integer.parseInt(newQuantityStr); } catch (Exception e) {}

                        if (newName.isEmpty() || newQuantity <= 0) {
                            Toast.makeText(MainActivity.this, "输入无效", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // 6. 更新内存中的Record对象（注意：时间可以保留旧的，或更新为当前时间）
                        // 保留旧时间，表示记录发生的时间不变
                        Record updatedRecord = new Record(newName, newPrice, newQuantity, recordToEdit.getTime());

                        boolean rowsUpdated = dbHelper.updateRecordByTime(updatedRecord, recordToEdit.getTime());
                        // 7. 更新内存列表和UI
                        if(rowsUpdated){
                        recordList.set(position, updatedRecord);
                        recordAdapter.notifyItemChanged(position);


                        // 8. 更新总计数和月度汇总
                        totalCount = totalCount - recordToEdit.getQuantity() + newQuantity; // 减去旧数量，加上新数量
                        //totalText.setText("零件总数：" + totalCount);
                        updateTotalCountsDisplay();
                        updateMonthlySummary();
                        updateTodaySummary();
                        Toast.makeText(MainActivity.this, "已更新", Toast.LENGTH_SHORT).show();
                    }}
                })
                .setNegativeButton("取消", null)
                .show();
    }
    private void debugTimeIssues() {
        Log.d("TimeDebug", "=== 开始调试时间问题 ===");

        // 1. 获取当前时间
        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentTime = sdf1.format(new Date());
        String currentDate = sdf2.format(new Date());

        Log.d("TimeDebug", "当前完整时间: " + currentTime);
        Log.d("TimeDebug", "当前日期: " + currentDate);

        // 2. 获取今日统计（调试SQL）
        double todayIncome = dbHelper.getTodayIncome();
        int todayCount = dbHelper.getTodayCount();
        Log.d("TimeDebug", "SQL查询结果 - 收入: " + todayIncome + ", 数量: " + todayCount);

        // 3. 手动查询今天的所有记录
        new Thread(() -> {
            List<Record> allRecords = dbHelper.getAllRecords();
            Log.d("TimeDebug", "数据库总记录数: " + allRecords.size());

            // 检查每条记录的时间
            for (int i = 0; i < Math.min(5, allRecords.size()); i++) {
                Record r = allRecords.get(i);
                Log.d("TimeDebug", "记录" + i + ": " + r.getPartName() +
                        ", 时间: " + r.getTime() +
                        ", 金额: " + r.getUnitPrice() * r.getQuantity());
            }

            // 检查今天的记录
            int todayRecordsCount = 0;
            double todayRecordsSum = 0;
            for (Record r : allRecords) {
                if (r.getTime() != null && r.getTime().startsWith(currentDate)) {
                    todayRecordsCount++;
                    todayRecordsSum += r.getUnitPrice() * r.getQuantity();
                }
            }
            Log.d("TimeDebug", "手动计算今日记录: " + todayRecordsCount + "条, 总额: " + todayRecordsSum);
        }).start();

        Log.d("TimeDebug", "=== 调试结束 ===");
    }

    private void debugDeleteIssue() {
        Log.d("删除调试", "=== 开始分析删除问题 ===");

        // 1. 先获取所有记录
        List<Record> allRecords = dbHelper.getAllRecords();
        Log.d("删除调试", "当前数据库记录数: " + allRecords.size());

        // 2. 打印每条记录的详细信息
        for (int i = 0; i < allRecords.size(); i++) {
            Record record = allRecords.get(i);
            Log.d("删除调试", String.format("记录[%d]: ID=%d, 名称=%s, 时间=%s, 数量=%d",
                    i, record.getId(), record.getPartName(), record.getTime(), record.getQuantity()));
        }

        // 3. 尝试删除所有记录
        int deletedCount = dbHelper.deleteAllRecords();
        Log.d("删除调试", "deleteAllRecords() 删除了 " + deletedCount + " 条记录");

        // 4. 再次查询确认
        allRecords = dbHelper.getAllRecords();
        Log.d("删除调试", "删除后数据库记录数: " + allRecords.size());

        // 5. 如果还有记录，打印剩余记录
        if (allRecords.size() > 0) {
            Log.e("删除调试", "⚠️ 还有记录未被删除！");
            for (Record record : allRecords) {
                Log.e("删除调试", "剩余记录: " + record.getPartName() + " | 时间: " + record.getTime());
            }
        } else {
            Log.d("删除调试", "✅ 所有记录已删除");
        }

        // 6. 检查UI列表
        Log.d("删除调试", "内存列表记录数: " + recordList.size());

        Log.d("删除调试", "=== 分析结束 ===");
    }
}
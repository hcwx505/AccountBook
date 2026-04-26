package com.example.mypartcounter;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class Record {
    // 定义一条记录包含的属性
    private String partName;   // 零件名称
    private double unitPrice;  // 单价
    private int quantity;      // 数量
    private String time;       // 记录时间
    private  int id;

    public Record(int id, String partName, double unitPrice, int quantity, String time) {
        this.id = id;
        this.partName = partName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.time = time;
    }

    // Getter和Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    // 构造方法
    public Record(String partName, double unitPrice, int quantity) {
        this.partName = partName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        // 使用标准的ISO 8601格式，避免时区问题
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        this.time = sdf.format(new Date()).trim();
    }

    public Record(String partName, double unitPrice, int quantity, String time) {
        this.partName = partName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.time = time;
    }

    // 获取总价
    public double getTotalPrice() {
        return unitPrice * quantity;
    }

    public String getPartName() {
        return partName;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getTime() {
        return time;
    }
    // 为了方便打印，重写toString方法
    @Override
    public String toString() {
        return "记录：{" +
                "名称='" + partName + '\'' +
                ", 单价=" + unitPrice +
                ", 数量=" + quantity +
                ", 总价=" + getTotalPrice() +
                ", 时间='" + time + '\'' +
                '}';
    }
}
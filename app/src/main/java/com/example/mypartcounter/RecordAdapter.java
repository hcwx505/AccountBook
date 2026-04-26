package com.example.mypartcounter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.ViewHolder> {
    private List<Record> mRecordList; // 数据源
    private OnItemActionListener mListener;
    public void setOnItemActionListener(OnItemActionListener listener) {
        this.mListener = listener;
    }
    // 构造函数，传入数据列表
    public RecordAdapter(List<Record> recordList) {
        this.mRecordList = recordList;
    }

    // 创建每一行对应的视图模板
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_record, parent, false);
        return new ViewHolder(view);
    }

    // 将数据绑定到具体某一行上
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Record record = mRecordList.get(position);
        holder.partNameText.setText(record.getPartName());
        holder.unitPriceText.setText(String.valueOf(record.getUnitPrice()));
        holder.quantityText.setText(String.valueOf(record.getQuantity()));
        holder.totalPriceText.setText(String.format("¥%.2f", record.getTotalPrice()));
        holder.timeText.setText(record.getTime()); // 确保你的Record类有getTime()方法
        holder.buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener != null) {
                    int adapterPosition = holder.getBindingAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION){
                    // 将位置和操作类型（编辑）回调出去
                    mListener.onEditClick(adapterPosition);}
                }
            }
        });

        holder.buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener != null) {
                    // 将位置和操作类型（删除）回调出去
                    int adapterPosition = holder.getBindingAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION){
                    mListener.onDeleteClick(adapterPosition);}
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return mRecordList.size();
    }

    // ViewHolder：缓存列表项中的各个视图控件
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView partNameText, unitPriceText, quantityText, totalPriceText, timeText;
        Button buttonEdit, buttonDelete;
        ViewHolder(View itemView) {
            super(itemView);
            partNameText = itemView.findViewById(R.id.textView_partName);
            unitPriceText = itemView.findViewById(R.id.textView_unitPrice);
            quantityText = itemView.findViewById(R.id.textView_quantity);
            totalPriceText = itemView.findViewById(R.id.textView_totalPrice);
            timeText = itemView.findViewById(R.id.textView_time);
            buttonEdit = itemView.findViewById(R.id.button_edit);
            buttonDelete = itemView.findViewById(R.id.button_delete);
        }
    }

    public interface OnItemActionListener {
        void onEditClick(int position);
        void onDeleteClick(int position);
    }
}
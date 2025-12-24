
package com.obana.smsforwarder;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SmsAdapter extends RecyclerView.Adapter<SmsAdapter.SmsViewHolder> {
    private List<SmsMessageModel> smsList;

    public SmsAdapter(List<SmsMessageModel> smsList) {
        this.smsList = smsList;
    }

    @NonNull
    @Override
    public SmsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sms, parent, false);
        return new SmsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SmsViewHolder holder, int position) {
        SmsMessageModel message = smsList.get(position);
        holder.senderTextView.setText(message.getAddress());
        holder.messageTextView.setText(message.getBody());
        SimpleDateFormat sdf = new SimpleDateFormat("MM月dd日 HH时mm分", Locale.getDefault());
        String strDate =  sdf.format(new Date(message.getDate()));
        holder.dateTextView.setText(strDate);
    }

    @Override
    public int getItemCount() {
        return smsList.size();
    }

    static class SmsViewHolder extends RecyclerView.ViewHolder {
        TextView senderTextView, messageTextView,dateTextView;

        public SmsViewHolder(@NonNull View itemView) {
            super(itemView);
            senderTextView = itemView.findViewById(R.id.sender_text_view);
            messageTextView = itemView.findViewById(R.id.message_text_view);
            dateTextView= itemView.findViewById(R.id.date_text_view);
        }
    }
}

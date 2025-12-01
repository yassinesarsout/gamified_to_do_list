package tn.rnu.isi.todoapp;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.textview.MaterialTextView;

import java.util.ArrayList;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskCompleteListener {
        void onTaskCompleted(Task task, int position);
    }
    private Context context;
    private ArrayList<Task> tasks;
    private OnTaskCompleteListener completeListener;

    public TaskAdapter(Context context, ArrayList<Task> tasks, OnTaskCompleteListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.completeListener = listener;
    }

    public void addTask(Task task) {
        tasks.add(task);
        notifyItemInserted(tasks.size() - 1);
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.textTitle.setText(task.getTitle());
        holder.textSkillName.setText(task.getSkill());
        holder.chipDifficulty.setText(task.getDifficulty());
        holder.textDeadline.setText(task.getDate().toString());
        holder.imageSkillIcon.setImageResource(R.drawable.ic_launcher_foreground);

        // Update button UI based on completion state
        if (task.isCompleted()) {
            holder.buttonComplete.setText("Done");
            holder.buttonComplete.setEnabled(false);
            holder.buttonComplete.setIconResource(R.drawable.ic_done_24);
        } else {
            holder.buttonComplete.setText("Complete");
            holder.buttonComplete.setEnabled(true);
            holder.buttonComplete.setIcon(null);
        }

        holder.buttonComplete.setOnClickListener(v -> {
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                Task clickedTask = tasks.get(adapterPos);

                if (!clickedTask.isCompleted()) {
                    // mark as completed so UI updates
                    clickedTask.setCompleted(true);
                    notifyItemChanged(adapterPos);

                    // notify Activity to handle XP/level logic
                    if (completeListener != null) {
                        completeListener.onTaskCompleted(clickedTask, adapterPos);
                    }
                }
            }
        });
    }


    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        ImageView imageSkillIcon;
        TextView textTitle;
        TextView textSkillName;
        TextView textDeadline;
        Chip chipDifficulty;

        MaterialButton buttonComplete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            imageSkillIcon = itemView.findViewById(R.id.image_task_skill_icon);
            textTitle = itemView.findViewById(R.id.text_task_title);
            textSkillName = itemView.findViewById(R.id.text_task_skill_name);
            textDeadline = itemView.findViewById(R.id.text_task_deadline);
            chipDifficulty = itemView.findViewById(R.id.chip_task_difficulty);
            buttonComplete = itemView.findViewById(R.id.button_task_complete);
        }
    }
}


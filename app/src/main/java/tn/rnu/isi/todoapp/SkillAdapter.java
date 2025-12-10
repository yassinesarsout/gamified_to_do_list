package tn.rnu.isi.todoapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SkillAdapter extends RecyclerView.Adapter<SkillAdapter.SkillViewHolder>{
    private Context context;
    private ArrayList<Skill> skills;

    public SkillAdapter(Context context, ArrayList<Skill> skills) {
        this.context = context;
        this.skills = skills;
    }

    public void addSkill(Skill skill) {
        skills.add(skill);
        notifyItemInserted(skills.size() - 1);
    }

    @NonNull
    @Override
    public SkillAdapter.SkillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_skill_horizontal, parent, false);
        return new SkillAdapter.SkillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SkillAdapter.SkillViewHolder holder, int position){
        Skill skill = skills.get(position);
        holder.skillName.setText(skill.getName());
        holder.skillValue.setText(String.valueOf(skill.getValue()));
        holder.imageSkillIcon.setImageResource(R.drawable.ic_launcher_foreground);
    }

    @Override
    public int getItemCount() {
        return skills.size();
    }

    static class SkillViewHolder extends RecyclerView.ViewHolder {
        ImageView imageSkillIcon;
        TextView skillName;
        TextView skillValue;
        public SkillViewHolder(@NonNull View itemView){
            super(itemView);
            imageSkillIcon = itemView.findViewById(R.id.image_skill_icon);
            skillValue = itemView.findViewById(R.id.text_skill_value);
            skillName = itemView.findViewById(R.id.text_skill_name);
        }
    }
}

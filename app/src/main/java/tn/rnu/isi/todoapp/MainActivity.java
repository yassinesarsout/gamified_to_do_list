package tn.rnu.isi.todoapp; // change if needed

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerTasks;
    private RecyclerView recyclerSkills;
    private TaskAdapter taskAdapter;
    private SkillAdapter skillAdapter;
    private ArrayList<Task> taskList;
    private ArrayList<Skill> skillList;
    private FloatingActionButton fabAddTask;
    private MaterialToolbar toolbar;

    private TextView textPlayerName;
    private TextView textPlayerTitle;
    private TextView textLevel;
    private TextView textXpValue;
    private ProgressBar progressXp;

    private int str, intel, dex, cha;

    // Player stats
    private int currentLevel = 1;
    private int currentXp = 0;
    private int xpForNextLevel = 50;
    private static final int REQUEST_ACTIVITY_RECOGNITION = 1001;

    private TextView textStepsToday;

    private int stepsToday = 0;
    private int lastStepsCountedForRewards = 0;




    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) { // Android 10+
            if (checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                        new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                        REQUEST_ACTIVITY_RECOGNITION
                );
            } else {
                startStepCounterService();
            }
        } else {
            // Pre-Q, no runtime permission required
            startStepCounterService();
        }
// make sure this is your layout name

        initViews();
        setupRecyclerViewSkills();
        setupRecyclerView();
        setupFab();
    }

    private BroadcastReceiver stepReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (StepCounterService.ACTION_STEPS_UPDATED.equals(intent.getAction())) {
                stepsToday = intent.getIntExtra(StepCounterService.EXTRA_STEPS_TODAY, 0);
                onStepsUpdated(stepsToday);
            }
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(StepCounterService.ACTION_STEPS_UPDATED);
        LocalBroadcastManager.getInstance(this).registerReceiver(stepReceiver, filter);
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(stepReceiver);
    }

    private void onStepsUpdated(int stepsToday) {
        textStepsToday.setText("Steps today: " + stepsToday);

        int stepsSinceLastReward = stepsToday - lastStepsCountedForRewards;
        int threshold = 10; // e.g. every 50 steps

        if (stepsSinceLastReward >= threshold) {
            int rewardBlocks = stepsSinceLastReward / threshold;
            int xpPerBlock = 5;
            int strPerBlock = 1;

            int xpGain = rewardBlocks * xpPerBlock;
            int strGain = rewardBlocks * strPerBlock;

            // Update STR stat
            this.str += strGain;

            // Give XP using your existing XP system
            addXpFromSteps(xpGain);

            lastStepsCountedForRewards += rewardBlocks * threshold;

            Toast.makeText(this,
                    "Walked " + (rewardBlocks * threshold) + " steps! +" + xpGain + " XP, +" + strGain + " STR",
                    Toast.LENGTH_SHORT
            ).show();

            // Also refresh any UI sections showing STR
            updateSkillStatsUI();
        }
    }


    private void addXpFromSteps(int xpGain) {
        currentXp += xpGain;

        while (currentXp >= xpForNextLevel) {
            currentXp -= xpForNextLevel;
            currentLevel++;
            xpForNextLevel = currentLevel * 50;
            onLevelUp();
        }

        updateXpUi();
    }


    private void updateXpUi() {
        textLevel.setText("Level " + currentLevel);
        textXpValue.setText(currentXp + " / " + xpForNextLevel + " XP");

        int progressPercent = (int) ((currentXp * 100f) / xpForNextLevel);
        progressXp.setProgress(progressPercent);
    }


    private void updateSkillStatsUI() {
        // Example: if you have TextViews: textStr, textInt, textDex, textCha
        //skillList.set(skillList.indexOf("str"), new Skill("Strength", str));
        //skillAdapter.notifyItemChanged(skillList.indexOf("str"))
    }


    private void initViews() {
        recyclerTasks = findViewById(R.id.recycler_tasks);
        recyclerSkills = findViewById(R.id.recycler_skills);
        fabAddTask = findViewById(R.id.fab_add_task);
        toolbar = findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        // Hero card views (use the FIELDS, not new local variables)
        textPlayerName = findViewById(R.id.text_player_name);
        textPlayerTitle = findViewById(R.id.text_player_title);
        textLevel = findViewById(R.id.text_level);
        textXpValue = findViewById(R.id.text_xp_value);
        progressXp = findViewById(R.id.progress_xp);

        textStepsToday = findViewById(R.id.textStepsToday);


        // Default values
        String playerName = "Hero";
        str = intel = dex = cha = 0;

        // Get data from CharacterCreationActivity
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            playerName = extras.getString("player_name", playerName);
            str = extras.getInt("str", 0);
            intel = extras.getInt("int", 0);
            dex = extras.getInt("dex", 0);
            cha = extras.getInt("cha", 0);
        }


        // Apply to UI
        if (textPlayerName != null) {
            textPlayerName.setText(playerName);
        }
        if (textPlayerTitle != null) {
            textPlayerTitle.setText("Novice Adventurer"); // later: base on stats/class
        }

        updateHeroUi();
    }


    private void updateHeroUi() {
        textLevel.setText("Level " + currentLevel);
        textXpValue.setText(currentXp + " / " + xpForNextLevel + " XP");

        int progressPercent = (int) ((currentXp * 100f) / xpForNextLevel);
        progressXp.setProgress(progressPercent);
    }


    private void setupRecyclerView() {
        taskList = new ArrayList<>();

        taskAdapter = new TaskAdapter(this, taskList, (task, position) -> {
            // This runs when the complete button is pressed
            applyTaskCompletion(task);
        });

        recyclerTasks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTasks.setAdapter(taskAdapter);
    }
    private void setupRecyclerViewSkills() {
        skillList = new ArrayList<>();

        skillList.add(new Skill("Strength", str));
        skillList.add(new Skill("Intelligence", intel));
        skillList.add(new Skill("Dexterity", dex));
        skillList.add(new Skill("Charisma", cha));

        skillAdapter = new SkillAdapter(this, skillList);
        recyclerSkills.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerSkills.setAdapter(skillAdapter);
    }

    private void applyTaskCompletion(Task task) {
        // 1) Give XP based on difficulty
        int xpGain = getXpForDifficulty(task.getDifficulty());
        currentXp += xpGain;

        Toast.makeText(this,
                "Completed \"" + task.getTitle() + "\" +" + xpGain + " XP",
                Toast.LENGTH_SHORT).show();

        // 2) Check for level up
        while (currentXp >= xpForNextLevel) {
            currentXp -= xpForNextLevel;
            currentLevel++;
            xpForNextLevel = currentLevel * 50; // simple formula: level * 50

            onLevelUp();
        }

        // 3) Update hero card UI
        updateHeroUi();
    }

    private int getXpForDifficulty(String difficulty) {
        if (difficulty == null) return 10;

        switch (difficulty) {
            case "Easy":
                return 10;
            case "Medium":
                return 20;
            case "Hard":
                return 35;
            default:
                return 10;
        }
    }

    private void onLevelUp() {
        Toast.makeText(this,
                "LEVEL UP! You are now level " + currentLevel,
                Toast.LENGTH_LONG).show();

        // You could also change title based on level or skill later
        if (currentLevel == 5) {
            textPlayerTitle.setText("Apprentice Adventurer");
        } else if (currentLevel == 10) {
            textPlayerTitle.setText("Seasoned Hero");
        }
    }




    private void setupFab() {
        fabAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Quest");

        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.layout_add_task, null);
        builder.setView(dialogView);

        EditText editTitle = dialogView.findViewById(R.id.edit_task_title);
        Spinner spinnerSkill = dialogView.findViewById(R.id.spinner_skill);
        Spinner spinnerDifficulty = dialogView.findViewById(R.id.spinner_difficulty);
        DatePicker datePicker = dialogView.findViewById(R.id.datePicker);

        // Skills
        String[] skills = new String[]{
                "Strength", "Intelligence", "Dexterity", "Charisma", "Wisdom", "Constitution"
        };
        ArrayAdapter<String> skillAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                skills
        );
        spinnerSkill.setAdapter(skillAdapter);

        // Difficulty
        String[] difficulties = new String[]{"Easy", "Medium", "Hard"};
        ArrayAdapter<String> diffAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                difficulties
        );
        spinnerDifficulty.setAdapter(diffAdapter);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String title = editTitle.getText().toString().trim();
            String skill = spinnerSkill.getSelectedItem().toString();
            String difficulty = spinnerDifficulty.getSelectedItem().toString();
            int day = datePicker.getDayOfMonth();
            int month = datePicker.getMonth() + 1;  // +1 because months are 0-based
            int year = datePicker.getYear();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                return;
            }

            Task task = new Task(title, skill, difficulty, year, month, day);
            taskAdapter.addTask(task);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startStepCounterService();
            } else {
                Toast.makeText(this, "Step counting permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void startStepCounterService() {
        Intent serviceIntent = new Intent(this, StepCounterService.class);
        ContextCompat.startForegroundService(this, serviceIntent);
    }


}

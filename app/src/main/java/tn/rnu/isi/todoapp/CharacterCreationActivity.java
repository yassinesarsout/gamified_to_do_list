package tn.rnu.isi.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class CharacterCreationActivity extends AppCompatActivity {

    private static final int TOTAL_POINTS = 5;

    private EditText editPlayerName;
    private TextView textPointsRemaining;

    private TextView textStrValue, textIntValue, textDexValue, textChaValue;
    private Button buttonStrPlus, buttonStrMinus;
    private Button buttonIntPlus, buttonIntMinus;
    private Button buttonDexPlus, buttonDexMinus;
    private Button buttonChaPlus, buttonChaMinus;
    private Button buttonConfirm;

    private int remainingPoints = TOTAL_POINTS;
    private int str = 0, intel = 0, dex = 0, cha = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_character_creation);

        initViews();
        setupButtons();
    }

    private void initViews() {
        editPlayerName = findViewById(R.id.edit_player_name);
        textPointsRemaining = findViewById(R.id.text_points_remaining);

        textStrValue = findViewById(R.id.text_str_value);
        textIntValue = findViewById(R.id.text_int_value);
        textDexValue = findViewById(R.id.text_dex_value);
        textChaValue = findViewById(R.id.text_cha_value);

        buttonStrPlus = findViewById(R.id.button_str_plus);
        buttonStrMinus = findViewById(R.id.button_str_minus);

        buttonIntPlus = findViewById(R.id.button_int_plus);
        buttonIntMinus = findViewById(R.id.button_int_minus);

        buttonDexPlus = findViewById(R.id.button_dex_plus);
        buttonDexMinus = findViewById(R.id.button_dex_minus);

        buttonChaPlus = findViewById(R.id.button_cha_plus);
        buttonChaMinus = findViewById(R.id.button_cha_minus);

        buttonConfirm = findViewById(R.id.button_confirm_character);

        updatePointsText();
        updateSkillTexts();
    }

    private void setupButtons() {
        buttonStrPlus.setOnClickListener(v -> increaseSkill("STR"));
        buttonStrMinus.setOnClickListener(v -> decreaseSkill("STR"));

        buttonIntPlus.setOnClickListener(v -> increaseSkill("INT"));
        buttonIntMinus.setOnClickListener(v -> decreaseSkill("INT"));

        buttonDexPlus.setOnClickListener(v -> increaseSkill("DEX"));
        buttonDexMinus.setOnClickListener(v -> decreaseSkill("DEX"));

        buttonChaPlus.setOnClickListener(v -> increaseSkill("CHA"));
        buttonChaMinus.setOnClickListener(v -> decreaseSkill("CHA"));

        buttonConfirm.setOnClickListener(v -> confirmCharacter());
    }

    private void increaseSkill(String skill) {
        if (remainingPoints <= 0) {
            Toast.makeText(this, "No points left", Toast.LENGTH_SHORT).show();
            return;
        }
        switch (skill) {
            case "STR":
                str++;
                break;
            case "INT":
                intel++;
                break;
            case "DEX":
                dex++;
                break;
            case "CHA":
                cha++;
                break;
        }
        remainingPoints--;
        updateSkillTexts();
        updatePointsText();
    }

    private void decreaseSkill(String skill) {
        switch (skill) {
            case "STR":
                if (str <= 0) return;
                str--;
                break;
            case "INT":
                if (intel <= 0) return;
                intel--;
                break;
            case "DEX":
                if (dex <= 0) return;
                dex--;
                break;
            case "CHA":
                if (cha <= 0) return;
                cha--;
                break;
        }
        remainingPoints++;
        updateSkillTexts();
        updatePointsText();
    }

    private void updatePointsText() {
        textPointsRemaining.setText("Points remaining: " + remainingPoints);
    }

    private void updateSkillTexts() {
        textStrValue.setText(String.valueOf(str));
        textIntValue.setText(String.valueOf(intel));
        textDexValue.setText(String.valueOf(dex));
        textChaValue.setText(String.valueOf(cha));
    }

    private void confirmCharacter() {
        String name = editPlayerName.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            return;
        }

        // You can force all points to be used if you want:
        // if (remainingPoints > 0) { ... }

        // Put data in Bundle
        Bundle bundle = new Bundle();
        bundle.putString("player_name", name);
        bundle.putInt("str", str);
        bundle.putInt("int", intel);
        bundle.putInt("dex", dex);
        bundle.putInt("cha", cha);

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtras(bundle);
        startActivity(intent);
        finish(); // so user doesn't go back to creation screen with back button
    }
}

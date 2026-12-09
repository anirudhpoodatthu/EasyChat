
package com.anirudh.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreateGroupActivity extends AppCompatActivity {

    private EditText editGroupName;
    private Button buttonContinue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        editGroupName = findViewById(R.id.editGroupName);
        buttonContinue = findViewById(R.id.buttonContinue);


        buttonContinue.setOnClickListener(v -> {
            String groupName = editGroupName.getText()
                    .toString()
                    .trim();

            if (groupName.isEmpty()) {
                editGroupName.setError("Enter a group name");
                editGroupName.requestFocus();
                return;
            }

            Intent intent = new Intent(
                    CreateGroupActivity.this,
                    SelectGroupMembersActivity.class
            );

            intent.putExtra("groupName", groupName);
            startActivity(intent);
        });

    }
}

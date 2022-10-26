package com.kombicar;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Handler;
import android.os.Bundle;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // This method will be executed once the timer is over
                Intent currentIntent = getIntent();
                Bundle extras = currentIntent.getExtras();
                Intent i = new Intent(SplashActivity.this, MainActivity.class);

                if(extras != null){
                    i.putExtras(extras);
                }

                startActivity(i);
                finish();
            }
        }, 2500);
    }
}
package co.dspread.demoui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;

import java.nio.channels.FileLock;

public class WelcomeActivity extends Activity implements OnClickListener {

    private Button audio, serial_port, normal_blu, other_blu, cameraBt;
    private Intent intent;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        intent = new Intent(this, MainActivity.class);
        audio = (Button) findViewById(R.id.audio);
        serial_port = (Button) findViewById(R.id.serial_port);
        normal_blu = (Button) findViewById(R.id.normal_bluetooth);
        other_blu = (Button) findViewById(R.id.other_bluetooth);
        cameraBt = (Button) findViewById(R.id.cameraBtn);
        serial_port.setOnClickListener(this);
        normal_blu.setOnClickListener(this);
        other_blu.setOnClickListener(this);
        cameraBt.setOnClickListener(this);
    }

    FileLock lock = null;

    @Override
    public void onClick(View v) {
        // TODO Auto-generated method stub
        intent = new Intent();
        intent.setComponent(new ComponentName(WelcomeActivity.this, MainActivity.class));
        switch (v.getId()) {
            case R.id.audio://音频
                intent.putExtra("connect_type", 1);
                startActivity(intent);
                break;
            case R.id.serial_port://串口连接
                intent.putExtra("connect_type", 2);
                startActivity(intent);
                break;
            case R.id.normal_bluetooth://普通蓝牙连接
                intent.putExtra("connect_type", 3);
                startActivity(intent);
                break;
            case R.id.other_bluetooth://其他蓝牙连接，例如：BLE，，，
                intent.putExtra("connect_type", 4);
                startActivity(intent);
                break;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        //Log.d("data_return","requestCode: " + requestCode + "resultCode: " + resultCode + "data: " + data.getStringExtra("data_return"));
        switch (requestCode) {
            case 1:
                if (resultCode == RESULT_OK) {
                    String str = data.getStringExtra("data_return");
                    Log.d("data_return", str);
                }
        }
    }
}

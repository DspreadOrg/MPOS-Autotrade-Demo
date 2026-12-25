package co.dspread.demoui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.graphics.drawable.AnimationDrawable;
import android.graphics.drawable.Drawable;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.ViewGroup.MarginLayoutParams;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.dspread.xpos.CQPOSService;
import com.dspread.xpos.QPOSService;
import com.dspread.xpos.QPOSService.CardTradeMode;
import com.dspread.xpos.QPOSService.CommunicationMode;
import com.dspread.xpos.QPOSService.Display;
import com.dspread.xpos.QPOSService.DoTradeResult;
import com.dspread.xpos.QPOSService.EMVDataOperation;
import com.dspread.xpos.QPOSService.EmvOption;
import com.dspread.xpos.QPOSService.TransactionResult;
import com.dspread.xpos.QPOSService.TransactionType;
import com.dspread.xpos.QPOSService.UpdateInformationResult;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Decoder.BASE64Decoder;
import Decoder.BASE64Encoder;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import co.dspread.demoui.keyBoard.KeyBoardNumInterface;
import co.dspread.demoui.keyBoard.KeyboardUtil;
import co.dspread.demoui.keyBoard.MyKeyboardView;
import co.dspread.demoui.task.CardExistQueryThread;
import co.dspread.demoui.utils.ConfigUtil;
import co.dspread.demoui.utils.DUKPK2009_CBC;
import co.dspread.demoui.utils.FileUtils;
import co.dspread.demoui.utils.TLVParser;
import co.dspread.demoui.xmlparse.TagApp;
import co.dspread.demoui.xmlparse.TagCapk;


public class MainActivity extends Activity {

    private Button doTradeButton,singleTradeButton, serialBtn;
    private Button operateCardBtn;
    private Spinner cmdSp;
    private EditText amountEditText;
    private EditText statusEditText, blockAdd, status;
    private ListView appListView;
    private LinearLayout mafireLi, mafireUL;
    private Dialog dialog;
    private String nfcLog = "";
    private Spinner mafireSpinner;
    private Button pollBtn, pollULbtn, veriftBtn, veriftULBtn, readBtn, writeBtn, finishBtn, finishULBtn, getULBtn, readULBtn, fastReadUL, writeULBtn, transferBtn;
    private Button btnUSB;
    private Button btnQuickEMV;
    private Button btnEMVTest;
    private Button btnEMVAuto;
    private Button btnQuickEMVtrade;
    private Button btnBT;
    private Button btnDisconnect;
    private Button testMifare;
    private EditText etApdu;
    private EditText mKeyIndex;
    private EditText mhipStatus;
    private Button updateFwBtn;
    private LinearLayout lin;
    private String signatureData;
    private QPOSService pos;
    private UpdateThread updateThread;
    private String pubModel;
    private String amount = "";
    private String cashbackAmount = "";
    private boolean isPinCanceled = false;
    private String blueTootchAddress = "";
    private boolean isUart = true;
    private boolean isPosComm = false;
    private boolean isQuickEmv = false;
    private int type;
    private UsbDevice usbDevice;
    private InnerListview m_ListView;
    private MyListViewAdapter m_Adapter = null;
    private ImageView imvAnimScan;
    private AnimationDrawable animScan;
    private List<BluetoothDevice> lstDevScanned = new ArrayList<>();
    private boolean isNormalBlu = false;//判断是否为普通蓝牙的标志
    private List<TagApp> appList;
    private static final int LOCATION_CODE = 101;
    private static final int BLUETOOTH_PERMISSION_CODE = 102;
    private LocationManager lm;//【位置管理】
    private Boolean flag;//【位置管理】
    private Boolean readyFalg = false;
    private EMVDataOperation operation = EMVDataOperation.AttainList;
    private int index = 0;
    private ArrayList<String> list = new ArrayList<String>();
    private Boolean appOrCapk = true;
    private String appString = "";
    private String capkString = "";
    private List<BluetoothDevice> deviceList = new ArrayList<BluetoothDevice>();
    private int currentCount = 0;
    private BluetoothDevice currentBluDev = null;
    WebView myWebView;
    private Boolean updateTMKFlag = false;
    private Boolean getCardNumberFlag = false;
    private long currentTime = 0;
    private Handler handler;
    private KeyboardUtil keyboardUtil;
    private Boolean isTestDevice = false;
    private String currentKsn = "";
    private Button stopTrade;
    private boolean isStopTrade;
    private int tradeSuccessCount = 0;
    private int tradeFailCount = 0;
    private TextView tvTrdeSuccessCount;
    private TextView tvTradefailCount;
    private EditText tradeInterval;

    private void onBTPosSelected(Activity activity, View itemView, int index) {
        if (isNormalBlu) {
            pos.stopScanQPos2Mode();
        } else {
            pos.stopScanQposBLE();
        }
        start_time = System.currentTimeMillis();
        if (index == 0) {
            /*index for audio list*/
            open(CommunicationMode.AUDIO);
            posType = POS_TYPE.AUDIO;
//            pos.openAudio();
        } else if (index == 1 && isUart) {
            /* COM portl list */
//            open(CommunicationMode.UART_SERVICE);
            TRACE.d("+++++++UART");
            posType = POS_TYPE.UART;
            // blueTootchAddress = "/dev/ttyS1";//使用串口，同方那边地址为/dev/ttyS1 ttyMT0
            pos.setDeviceAddress(blueTootchAddress);
            pos.openUart();
        } else {
            Map<String, ?> dev = (Map<String, ?>) m_Adapter.getItem(index);
            blueTootchAddress = (String) dev.get("ADDRESS");
            BluetoothDevice btDevice;
            for (int i = 0; i < deviceList.size(); i++) {
                btDevice = deviceList.get(i);
                if (btDevice.getAddress() == blueTootchAddress) {
                    currentBluDev = btDevice;
                }
            }
            sendMsg(1001);
        }
    }

    @TargetApi(Build.VERSION_CODES.ECLAIR)
    protected List<Map<String, ?>> generateAdapterData() {
        if (isNormalBlu) {
            lstDevScanned = pos.getDeviceList();
        } else {
            lstDevScanned = pos.getBLElist();
        }
        TRACE.d("lstDevScanned----" + lstDevScanned);
        List<Map<String, ?>> data = new ArrayList<Map<String, ?>>();
        //
        Map<String, Object> itmAudio = new HashMap<String, Object>();
        itmAudio.put("ICON", Integer.valueOf(R.drawable.ic_headphones_on));
        itmAudio.put("TITLE", getResources().getString(R.string.audio));
        itmAudio.put("ADDRESS", getResources().getString(R.string.audio));

        data.add(itmAudio);
        if (isUart) {
            //
            Map<String, Object> itmSerialPort = new HashMap<String, Object>();
            itmSerialPort.put("ICON", Integer.valueOf(R.drawable.serialport));
            itmSerialPort.put("TITLE",
                    getResources().getString(R.string.serialport));
            itmSerialPort.put("ADDRESS",
                    getResources().getString(R.string.serialport));

            data.add(itmSerialPort);
            //
        }
        if (lstDevScanned != null && lstDevScanned.size() > 0) {
            for (BluetoothDevice dev : lstDevScanned) {
                if (dev.getName() == null) {
                    continue;
                }
                Map<String, Object> itm = new HashMap<String, Object>();
                itm.put("ICON",
                        dev.getBondState() == BluetoothDevice.BOND_BONDED ? Integer
                                .valueOf(R.drawable.bluetooth_blue) : Integer
                                .valueOf(R.drawable.bluetooth_blue_unbond));
                itm.put("TITLE", dev.getName() + "(" + dev.getAddress() + ")");
                itm.put("ADDRESS", dev.getAddress());
                data.add(itm);
            }
        }
        return data;
    }

    private void refreshAdapter() {
        if (m_Adapter != null) {
            m_Adapter.clearData();
            m_Adapter = null;
        }
        List<Map<String, ?>> data = generateAdapterData();
        m_Adapter = new MyListViewAdapter(this, data);
        m_ListView.setAdapter(m_Adapter);
        //
        setListViewHeightBasedOnChildren(m_ListView);
    }

    private class MyListViewAdapter extends BaseAdapter {
        private List<Map<String, ?>> m_DataMap;
        private LayoutInflater m_Inflater;

        public void clearData() {
            m_DataMap.clear();
        }

        public void addData(Map<String, ?> map) {
            boolean a = false;
            for (int i = 0; i < m_DataMap.size(); i++) {
                TRACE.d("ADDRESS: " + map.get("ADDRESS"));
                if (map.get("ADDRESS").equals(m_DataMap.get(i).get("ADDRESS"))) {
//
                    a = true;
                    break;
                } else {
                    continue;
                }
            }
            if (!a) {
                m_DataMap.add(map);
            }
        }

        public MyListViewAdapter(Context context, List<Map<String, ?>> map) {
            this.m_DataMap = map;
            this.m_Inflater = LayoutInflater.from(context);
        }

        @Override
        public int getCount() {
            return m_DataMap.size();
        }

        @Override
        public Object getItem(int position) {
            return m_DataMap.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View convertView,
                            ViewGroup parent) {
            if (convertView == null) {
                convertView = m_Inflater.inflate(R.layout.bt_qpos_item, null);
            }
            ImageView m_Icon = (ImageView) convertView
                    .findViewById(R.id.item_iv_icon);
            TextView m_TitleName = (TextView) convertView
                    .findViewById(R.id.item_tv_lable);
            //
            Map<String, ?> itemdata = (Map<String, ?>) m_DataMap.get(position);
            int idIcon = (Integer) itemdata.get("ICON");
            String sTitleName = (String) itemdata.get("TITLE");
            //
            m_Icon.setBackgroundResource(idIcon);
            m_TitleName.setText(sTitleName);
            //
            return convertView;
        }
    }

    //设置listview的高度
    public void setListViewHeightBasedOnChildren(ListView listView) {
        ListAdapter listAdapter = listView.getAdapter();
        if (listAdapter == null) {
            return;
        }

        int totalHeight = 0;
        for (int i = 0; i < listAdapter.getCount(); i++) {
            View listItem = listAdapter.getView(i, null, listView);
            listItem.measure(0, 0);
            totalHeight += listItem.getMeasuredHeight();
        }

        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = totalHeight
                + (listView.getDividerHeight() * (listAdapter.getCount() - 1));
        ((MarginLayoutParams) params).setMargins(10, 10, 10, 10);
        listView.setLayoutParams(params);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @SuppressLint({"SourceLockedOrientationActivity", "NewApi"})
    @Override
    public void onCreate(Bundle savedInstanceState) {
        TRACE.d("onCreate");
        super.onCreate(savedInstanceState);
        //当窗口为用户可见，保持设备常开，并保持亮度不变
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON, WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (!isUart) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        }
        setContentView(R.layout.activity_main);
//        bluetoothRelaPer();  // local permission
        initView();
        initIntent();
        initListener();
    }

    private Bitmap drawableToBitmap(Drawable drawable) {
        //取drawable的宽高
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        //取drawable的颜色格式
        Bitmap.Config config = drawable.getOpacity() != PixelFormat.OPAQUE
                ? Bitmap.Config.ARGB_8888
                : Bitmap.Config.RGB_565;
        //创建对应的bitmap
        Bitmap bitmap = Bitmap.createBitmap(width, height, config);
        //创建对应的bitmap的画布
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, width, height);
        //把drawable内容画到画布中
        drawable.draw(canvas);
        return bitmap;
    }

    @Override
    protected void onStart() {
        super.onStart();
        TRACE.d("onStart");
    }

    private void initIntent() {
        Intent intent = getIntent();
        type = intent.getIntExtra("connect_type", 0);
        switch (type) {
            case 1:
                btnBT.setVisibility(View.GONE);
                open(CommunicationMode.AUDIO);
                posType = POS_TYPE.AUDIO;
                // pos.openAudio();
                break;
            case 2:
                btnBT.setVisibility(View.GONE);
                serialBtn.setVisibility(View.VISIBLE);
                serialBtn.setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // TODO Auto-generated method stub
                        open(CommunicationMode.UART);
                        TRACE.d("+++++++UART");
                        posType = POS_TYPE.UART;
//                        blueTootchAddress = "/dev/ttyMT0";//同方那边是s1，天波是s3
                        blueTootchAddress = "/dev/ttyS1";//D20
//                        blueTootchAddress = "/dev/ttyHSL1";//D1000
                        pos.setDeviceAddress(blueTootchAddress);
                        pos.openUart();
                    }
                });
                break;
            case 3://普通蓝牙
                btnBT.setVisibility(View.VISIBLE);
                this.isNormalBlu = true;
                break;
            case 4://其他蓝牙
                btnBT.setVisibility(View.VISIBLE);
                isNormalBlu = false;
                break;
        }
    }

    /**
     * 开始连接前上电，断开连接后下电
     * test the D20 device powerOn and powerOff
     *
     * @param path  \sys\devices\platform\charger\sp_ctrl
     * @param value 0 powerOff. 1 powerOn
     */
    private void d20Write(String path, int value) {
        try {
            java.io.File file = new java.io.File(path);
            java.io.FileWriter fw = new java.io.FileWriter(file);
            fw.write(String.valueOf(value));
            fw.flush();
            fw.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void bluetoothRelaPer() {
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter != null && !adapter.isEnabled()) {//表示蓝牙不可用
            Intent enabler = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivity(enabler);
        }
        lm = (LocationManager) MainActivity.this.getSystemService(MainActivity.this.LOCATION_SERVICE);
        boolean ok = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (ok) {//开了定位服务
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                // Permission denied
                // Request authorization
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED) {
                        String[] list = new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.BLUETOOTH_SCAN, android.Manifest.permission.BLUETOOTH_CONNECT, android.Manifest.permission.BLUETOOTH_ADVERTISE};
                        ActivityCompat.requestPermissions(this, list, 100);

                    }
                } else {
                    ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_COARSE_LOCATION, android.Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_CODE);
                }
            } else {
                Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.e("BRG", "系统检测到未开启GPS定位服务");
            Toast.makeText(MainActivity.this, "系统检测到未开启GPS定位服务", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent();
            intent.setAction(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivityForResult(intent, 1315);
        }
    }

    private void initView() {
        lin = findViewById(R.id.lin);
        testMifare = findViewById(R.id.testMifare);
        stopTrade = findViewById(R.id.bt_stop_trade);

        tradeInterval = findViewById(R.id.et_trade_interval);


        imvAnimScan = (ImageView) findViewById(R.id.img_anim_scanbt);
        animScan = (AnimationDrawable) getResources().getDrawable(
                R.drawable.progressanmi);
        imvAnimScan.setBackgroundDrawable(animScan);
        mafireLi = (LinearLayout) findViewById(R.id.mifareid);
        mafireUL = (LinearLayout) findViewById(R.id.ul_ll);
        status = (EditText) findViewById(R.id.status);
        operateCardBtn = (Button) findViewById(R.id.operate_card);
        updateFwBtn = (Button) findViewById(R.id.updateFW);
        cmdSp = (Spinner) findViewById(R.id.cmd_spinner);

        String[] cmdList = new String[]{"add", "reduce", "restore"};
        ArrayAdapter<String> cmdAdapter = new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_spinner_item, cmdList);
        cmdSp.setAdapter(cmdAdapter);
        mafireSpinner = (Spinner) findViewById(R.id.verift_spinner);
        blockAdd = (EditText) findViewById(R.id.block_address);
        String[] keyClass = new String[]{"Key A", "Key B"};
        ArrayAdapter<String> spinneradapter = new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_spinner_item, keyClass);
        mafireSpinner.setAdapter(spinneradapter);
        doTradeButton = (Button) findViewById(R.id.doTradeButton);//开始交易
        singleTradeButton = (Button) findViewById(R.id.btn_single_trade);//单次交易
        serialBtn = (Button) findViewById(R.id.serialPort);
        amountEditText = (EditText) findViewById(R.id.amountEditText);
        statusEditText = (EditText) findViewById(R.id.statusEditText);
        btnBT = (Button) findViewById(R.id.btnBT);//选择设备开始扫描按钮
        btnUSB = (Button) findViewById(R.id.btnUSB);//扫描USB设备
        btnDisconnect = (Button) findViewById(R.id.disconnect);//断开连接

        btnQuickEMV = (Button) findViewById(R.id.btnQuickEMV);//隐藏按钮
        btnEMVTest = (Button) findViewById(R.id.btnEMVTest);//隐藏按钮
        btnEMVAuto = (Button) findViewById(R.id.btnAutoEMV);//隐藏按钮
        btnQuickEMVtrade = (Button) findViewById(R.id.btnQuickEMVtrade);
        pollBtn = (Button) findViewById(R.id.search_card);
        pollULbtn = (Button) findViewById(R.id.poll_ulcard);
        veriftBtn = (Button) findViewById(R.id.verify_card);
        veriftULBtn = (Button) findViewById(R.id.verify_ulcard);
        readBtn = (Button) findViewById(R.id.read_card);
        writeBtn = (Button) findViewById(R.id.write_card);
        finishBtn = (Button) findViewById(R.id.finish_card);
        finishULBtn = (Button) findViewById(R.id.finish_ulcard);
        getULBtn = (Button) findViewById(R.id.get_ul);
        readULBtn = (Button) findViewById(R.id.read_ulcard);
        fastReadUL = (Button) findViewById(R.id.fast_read_ul);
        writeULBtn = (Button) findViewById(R.id.write_ul);
        transferBtn = (Button) findViewById(R.id.transfer_card);
        ScrollView parentScrollView = (ScrollView) findViewById(R.id.parentScrollview);
        parentScrollView.smoothScrollTo(0, 0);
        m_ListView = (InnerListview) findViewById(R.id.lv_indicator_BTPOS);
        m_ListView.setAdapter(m_Adapter);
        mKeyIndex = ((EditText) findViewById(R.id.keyindex));
        mhipStatus = ((EditText) findViewById(R.id.chipStatus));
        etApdu = ((EditText) findViewById(R.id.et_apdu));
        tvTrdeSuccessCount = findViewById(R.id.tv_trade_success_count);
        tvTradefailCount = findViewById(R.id.tv_trade_fail_count);


        stopTrade.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                isStopTrade = true;
            }
        });
    }

    // View宽，高
    public String getLocation(View v, int i) {
        int[] loc = new int[4];
        int[] location = new int[2];
        v.getLocationOnScreen(location);
        loc[0] = location[0];
        loc[1] = location[1];
        int w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        int h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        v.measure(w, h);

        loc[2] = v.getMeasuredWidth();
        loc[3] = v.getMeasuredHeight();
        int x = loc[0];
        int y = loc[1];

        int we = loc[2];
        int he = loc[3];

//        x = x + (i % 4) * we;
//        if(i >= 4){
//            y = y + he;
//        }else if(i > 7){
//            y = y + 2 * he;
//        }else{
//            y = y + 3 * he;
//        }
        int leb = y + he;
        int rit = x + we;
        int riby = y + he;

        Log.w("test ", v.getX() + " " + v.getY() + " " + v.getRotationX() + " " + v.getBottom());

        //base = computeWH();
        Log.i("test ", "left top(" + x + ", " + y + ") left bottom(" + x + ", " + leb + ") " + "right top(" + rit + ", " + y + ") right bottom(" + rit + ", " + riby + ")");
        String locationStr = "";
        return locationStr;
    }

    /**
     *
     */
    private void initListener() {
        m_ListView.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                onBTPosSelected(MainActivity.this, view, position);
                m_ListView.setVisibility(View.GONE);
                animScan.stop();
                imvAnimScan.setVisibility(View.GONE);
            }
        });
        MyOnClickListener myOnClickListener = new MyOnClickListener();
        //以下是按钮的点击事件
        doTradeButton.setOnClickListener(myOnClickListener);//开始
        singleTradeButton.setOnClickListener(myOnClickListener);//单次交易
        btnBT.setOnClickListener(myOnClickListener);
        btnDisconnect.setOnClickListener(myOnClickListener);
        btnUSB.setOnClickListener(myOnClickListener);
        testMifare.setOnClickListener(myOnClickListener);
        updateFwBtn.setOnClickListener(myOnClickListener);
        btnQuickEMV.setOnClickListener(myOnClickListener);
        btnEMVTest.setOnClickListener(myOnClickListener);
        btnEMVAuto.setOnClickListener(myOnClickListener);
        btnQuickEMVtrade.setOnClickListener(myOnClickListener);
        pollBtn.setOnClickListener(myOnClickListener);
        pollULbtn.setOnClickListener(myOnClickListener);
        finishBtn.setOnClickListener(myOnClickListener);
        finishULBtn.setOnClickListener(myOnClickListener);
        readBtn.setOnClickListener(myOnClickListener);
        writeBtn.setOnClickListener(myOnClickListener);
        veriftBtn.setOnClickListener(myOnClickListener);
        veriftULBtn.setOnClickListener(myOnClickListener);
        operateCardBtn.setOnClickListener(myOnClickListener);
        getULBtn.setOnClickListener(myOnClickListener);
        readULBtn.setOnClickListener(myOnClickListener);
        fastReadUL.setOnClickListener(myOnClickListener);
        writeULBtn.setOnClickListener(myOnClickListener);
        transferBtn.setOnClickListener(myOnClickListener);
        myWebView = (WebView) findViewById(R.id.webview);
        ((Button) findViewById(R.id.sessionKeys)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
//                    pos.generateSessionKeys();
//                    pos.setSleepModeTime(10);
//                    pos.setShutDownTime();
//                    pos.updateIPEKByTransportKey("00","09118012400705E00000","4D3B65EAE20966F44D3B65EAE20966F4","82E13665B4624DF5",
//                    "09118012400705E00000","4D3B65EAE20966F44D3B65EAE20966F4","82E13665B4624DF5",
//                    "09118012400705E00000","4D3B65EAE20966F44D3B65EAE20966F4","82E13665B4624DF5");
                }
            }
        });

        ((Button) findViewById(R.id.getTransportKey)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
                    statusEditText.setText("update emv configure...");
//                    pos.generateTransportKey(30);
                }
            }
        });

        ((Button) findViewById(R.id.updateIPEKbyRSA)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
                    statusEditText.setText("update emv configure...");
                    TRACE.d("ipekgroup：" + "00" + "ipekgroup：" + "09118012400705E00000" +
                            "trackksn：" + "09118012400705E00000" + "trackipek：" + "1FF77D9FF1BA12671FF77D9FF1BA1267" + "trackipekcheckvalue：" + "82E13665B4624DF5" +
                            "emvksn：" + "09118012400705E00000" + "emvipek：" + "1FF77D9FF1BA12671FF77D9FF1BA1267" + "emvipekcheckvalue：" + "82E13665B4624DF5" +
                            "pinksn：" + "09118012400705E00000" + "pinipek：" + "1FF77D9FF1BA12671FF77D9FF1BA1267" + "pinipekcheckvalue：" + "82E13665B4624DF5");
//                    pos.updateIPEKByTransportKey("00","09118012400705E00000","5FCF3CD82FA5D9D45FCF3CD82FA5D9D4","82E13665B4624DF5",
//                    "09118012400705E00000","5FCF3CD82FA5D9D45FCF3CD82FA5D9D4","82E13665B4624DF5",
//                    "09118012400705E00000","5FCF3CD82FA5D9D45FCF3CD82FA5D9D4","82E13665B4624DF5");
                }
            }
        });

        ((Button) findViewById(R.id.getEMVAPP)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
                    statusEditText.setText("Updating Keys...");
                    updateTMKFlag = true;
                    pos.getQposId();
                }
            }
        });

        ((Button) findViewById(R.id.updateTestIPEK651)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
                    isTestDevice = false;
                    pos.getDevicePublicKey(30);
                }
            }
        });

        ((Button) findViewById(R.id.updateTestIPEK652)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
                    // pos.generateTransportKey(30);
                }
            }
        });

        ((Button) findViewById(R.id.updateTestIPEK653)).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pos != null) {
                    pos.updateIPEKByTransportKey("00", "09118012400705E00000", "CEF39BA1BDE86A83CEF39BA1BDE86A83", "82E13665B4624DF5",
                            "09118012400705E00000", "CEF39BA1BDE86A83CEF39BA1BDE86A83", "82E13665B4624DF5",
                            "09118012400705E00000", "CEF39BA1BDE86A83CEF39BA1BDE86A83", "82E13665B4624DF5");
                }
            }
        });
    }

    private PublicKey getRsaPublickey() {
        InputStream open = null;
        try {
            open = getAssets().open("rsa_public_pkcs8_test_2048.pem");
        } catch (IOException e) {
            e.printStackTrace();
        }
        String publicKeyStr = null;
        try {
            publicKeyStr = QPOSUtil.readRSAStream(open);
        } catch (Exception e) {
            e.printStackTrace();
        }
        BASE64Decoder base64Decoder = new BASE64Decoder();
        byte[] buffer = new byte[0];
        try {
            buffer = base64Decoder.decodeBuffer(publicKeyStr);
        } catch (IOException e) {
            e.printStackTrace();
        }
        KeyFactory keyFactory = null;
        try {
            keyFactory = KeyFactory.getInstance("RSA");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(buffer);
        PublicKey publicKey = null;
        try {
            publicKey = keyFactory.generatePublic(keySpec);
        } catch (InvalidKeySpecException e) {
            e.printStackTrace();
        }
        return publicKey;
    }

    @Override
    public void postponeEnterTransition() {
        super.postponeEnterTransition();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case LOCATION_CODE: {
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 权限被用户同意。
                    Toast.makeText(MainActivity.this, "定位权限被tongyi！", Toast.LENGTH_LONG).show();
                } else {
                    // 权限被用户拒绝了。
                    Toast.makeText(MainActivity.this, "定位权限被禁止，相关地图功能无法使用！", Toast.LENGTH_LONG).show();
                }
            }
            break;
            case BLUETOOTH_PERMISSION_CODE: {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // 权限被用户同意，自动开始扫描
                    Toast.makeText(MainActivity.this, "蓝牙权限已授予", Toast.LENGTH_LONG).show();
                    pos.clearBluetoothBuffer();
                    if (isNormalBlu) {
                        TRACE.d("begin scanQPos2Mode====");
                        pos.scanQPos2Mode(MainActivity.this, 20);
                    } else {
                        TRACE.d("begin startScanQposBLE====");
                        pos.startScanQposBLE(20);
                    }
                    animScan.start();
                    imvAnimScan.setVisibility(View.VISIBLE);
                    if (m_Adapter != null) {
                        m_Adapter.notifyDataSetChanged();
                    } else {
                        refreshAdapter();
                    }
                } else {
                    // 权限被用户拒绝了。
                    Toast.makeText(MainActivity.this, "蓝牙权限被禁止，无法扫描蓝牙设备！", Toast.LENGTH_LONG).show();
                }
            }
            break;
        }
    }

    /**
     * 检查并请求蓝牙权限
     * @return true 如果权限已授予，false 如果需要请求权限
     */
    private boolean checkAndRequestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ 需要新的蓝牙权限
            boolean bluetoothScanGranted = ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED;
            boolean bluetoothConnectGranted = ContextCompat.checkSelfPermission(this, android.Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
            boolean fineLocationGranted = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

            if (!bluetoothScanGranted || !bluetoothConnectGranted || !fineLocationGranted) {
                String[] permissions = new String[]{
                        android.Manifest.permission.BLUETOOTH_SCAN,
                        android.Manifest.permission.BLUETOOTH_CONNECT,
                        android.Manifest.permission.ACCESS_FINE_LOCATION
                };
                ActivityCompat.requestPermissions(this, permissions, BLUETOOTH_PERMISSION_CODE);
                return false;
            }
        } else {
            // Android 12 以下需要位置权限
            boolean coarseLocationGranted = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
            boolean fineLocationGranted = ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

            if (!coarseLocationGranted || !fineLocationGranted) {
                String[] permissions = new String[]{
                        android.Manifest.permission.ACCESS_COARSE_LOCATION,
                        android.Manifest.permission.ACCESS_FINE_LOCATION
                };
                ActivityCompat.requestPermissions(this, permissions, BLUETOOTH_PERMISSION_CODE);
                return false;
            }
        }

        // 检查蓝牙是否开启
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            Toast.makeText(this, "请先开启蓝牙", Toast.LENGTH_LONG).show();
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivity(enableBtIntent);
            return false;
        }

        return true;
    }

    private POS_TYPE posType = POS_TYPE.BLUETOOTH;

    private enum POS_TYPE {
        BLUETOOTH, AUDIO, UART, USB, OTG, BLUETOOTH_BLE
    }

    /**
     * 打开设备，获取类对象，开始监听
     *
     * @param mode
     */
    private void open(CommunicationMode mode) {
        TRACE.d("open");
        MyPosListener listener = new MyPosListener();
        pos = QPOSService.getInstance(MainActivity.this, mode);
//        pos.setConext(MainActivity.this);
        if (pos == null) {
            statusEditText.setText("CommunicationMode unknow");
            return;
        }
        if (mode == CommunicationMode.USB_OTG_CDC_ACM) {
            pos.setUsbSerialDriver(QPOSService.UsbOTGDriver.CDCACM);
        }
        String version = pos.getSdkVersion();
        TRACE.d("version: " + version);
        //通过handler处理，监听MyPosListener，实现QposService的接口，（回调接口）
        handler = new Handler(Looper.myLooper());
        pos.initListener(listener);
    }

    /**
     * 关闭设备
     */
    private void close() {
        TRACE.d("close");
        if (pos == null) {
            TRACE.d("pos = null");
            return;
        } else if (posType == POS_TYPE.AUDIO) {
            //pos.closeAudio();
        } else if (posType == POS_TYPE.BLUETOOTH) {
            pos.disconnectBT();
            //Toast.makeText(MainActivity.this, "Bluetooth has been disconnected, firmware update interrupted, please reconnect Bluetooth to continue the update", Toast.LENGTH_LONG).show();
        } else if (posType == POS_TYPE.BLUETOOTH_BLE) {
            TRACE.d("BLUETOOTH_BLE");
            pos.disconnectBLE();
        } else if (posType == POS_TYPE.UART) {
            pos.closeUart();
        } else if (posType == POS_TYPE.USB) {
            pos.closeUsb();
        } else if (posType == POS_TYPE.OTG) {
            pos.closeUsb();
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onMenuOpened(int featureId, Menu menu) {
        return super.onMenuOpened(featureId, menu);
    }

    MenuItem audioitem = null;

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.activity_main, menu);
        return true;
    }

    class UpdateThread extends Thread {

        private boolean concelFlag = false;

        @Override
        public void run() {
            while (!concelFlag) {
                int i = 0;
                while (!concelFlag && i < 100) {
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                    i++;
                }
                if (concelFlag) {
                    break;
                }
                if (pos == null) {
                    return;
                }
                final int progress = pos.getUpdateProgress();
                if (progress < 100) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            statusEditText.setText(progress + "%");
                        }
                    });
                    continue;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        statusEditText.setText("update completed " + "100%");
                    }
                });

                break;
            }
        }

        public void concelSelf() {
            concelFlag = true;
        }
    }

    /**
     * 菜单栏的点击事件
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (pos == null) {
            Toast.makeText(getApplicationContext(), "设备未连接", Toast.LENGTH_LONG).show();
            return true;
        } else if (item.getItemId() == R.id.get_update_key) {//get the key value
            pos.getUpdateCheckValue();
        } else if (item.getItemId() == R.id.menu_get_deivce_info) {
            statusEditText.setText(R.string.getting_info);
            TRACE.d("getQposInfo");
            pos.getQposInfo();
        } else if (item.getItemId() == R.id.menu_get_deivce_key_checkvalue) {
            statusEditText.setText("get_deivce_key_checkvalue..............");
            int keyIdex = getKeyIndex();
            pos.getKeyCheckValue(0, QPOSService.CHECKVALUE_KEYTYPE.DUKPT_MKSK_ALLTYPE);
        } else if (item.getItemId() == R.id.menu_get_pos_id) {
            pos.getQposId();
            statusEditText.setText(R.string.getting_pos_id);
        }
        return true;
    }

    private boolean resetIpekFlag;
    private boolean resetMasterKeyFlag;

    @Override
    public void onPause() {
        super.onPause();
        TRACE.d("onPause");
        if (type == 3 || type == 4) {
            if (pos != null) {
                if (isNormalBlu) {
                    //停止扫描普通蓝牙
                    pos.stopScanQPos2Mode();
                } else {
                    //停止扫描ble的蓝牙
                    pos.stopScanQposBLE();
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        TRACE.d("onResume");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        TRACE.d("onDestroy");
//        d20Write("/sys/devices/platform/charger/sp_power_ctrl",0);
        if (updateThread != null) {
            updateThread.concelSelf();
        }
        if (cardExistQueryThread != null) {
            cardExistQueryThread.concelSelf();
        }
        if (pos != null) {
            close();
            pos = null;
        }
//        TRACE.d("onDestroy printer" + printer);
//        printer.close();
//        printer = null;
    }

    private int yourChoice = 0;

    private void showSingleChoiceDialog() {
        final String[] items = {"Use Slot0 Key", "Use Slot4 Key"};
//	    yourChoice = -1;
        AlertDialog.Builder singleChoiceDialog =
                new AlertDialog.Builder(MainActivity.this);
        singleChoiceDialog.setTitle("please select key");
        // 第二个参数是默认选项，此处设置为0
        singleChoiceDialog.setSingleChoiceItems(items, 0,
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        yourChoice = which;
                    }
                });
        singleChoiceDialog.setPositiveButton("OK",
                new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (yourChoice == 1) {
                            yourChoice = 4;
                        }
                        TRACE.d("yourChoice: " + yourChoice);
                        pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD);
                        pos.doTrade(yourChoice, 30);
                    }
                });
        singleChoiceDialog.show();
    }

    public void dismissDialog() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }

    public void updateIPEKOperation(String ksn) {
        String tmk = "0123456789ABCDEFFEDCBA9876543210";
        String bdk = "6D2F851C7A8CC7CBA8897AAEA2CEB907";
        byte[] clearIpek = DUKPK2009_CBC.GenerateIPEK(QPOSUtil.HexStringToByteArray(ksn), QPOSUtil.HexStringToByteArray(bdk));
        TRACE.d("ksn：" + ksn + "clearIpek: " + QPOSUtil.byteArray2Hex(clearIpek));
        try {
            byte[] demoIpekKcv = TDES.tdesECBEncypt(clearIpek, QPOSUtil.HexStringToByteArray("0000000000000000"));
            byte[] encyptIpek = TDES.tdesECBEncypt(QPOSUtil.HexStringToByteArray(tmk), clearIpek);
            pos.doUpdateIPEKOperation(
                    "00", ksn, QPOSUtil.byteArray2Hex(encyptIpek), QPOSUtil.byteArray2Hex(demoIpekKcv),
                    ksn, QPOSUtil.byteArray2Hex(encyptIpek), QPOSUtil.byteArray2Hex(demoIpekKcv),
                    ksn, QPOSUtil.byteArray2Hex(encyptIpek), QPOSUtil.byteArray2Hex(demoIpekKcv));
        } catch (Exception e) {
            e.printStackTrace();
        }
        updateTMKFlag = false;
    }

    public void onRequestGoOnline() {
        dismissDialog();
        dialog = new Dialog(MainActivity.this);
        dialog.setContentView(R.layout.alert_dialog);
        dialog.setTitle(R.string.request_data_to_server);
        if (isPinCanceled) {
            ((TextView) dialog.findViewById(R.id.messageTextView))
                    .setText(R.string.replied_failed);
        } else {
            ((TextView) dialog.findViewById(R.id.messageTextView))
                    .setText(R.string.replied_success);
        }
        dialog.findViewById(R.id.confirmButton).setOnClickListener(
                new OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        pos.sendOnlineProcessResult("8A023030");//脚本通知/55域/ICCDATA
                        dismissDialog();
                    }
                });

        dialog.show();
    }

    private List<String> keyBoardList = new ArrayList<>();
    private String key = "0123456789ABCDEFFEDCBA9876543210";

    /**
     * @author qianmengChen
     * @ClassName: MyPosListener
     * @Function: TODO ADD FUNCTION
     * @date: 2016-11-10 下午6:35:06
     */
    class MyPosListener extends CQPOSService {
        private boolean isSuccess;
        private String result;

        @Override
        public void onReturnGetConnectedShutDownTimeResult(String b) {
            TRACE.d("b: " + b);
            statusEditText.setText("b: " + b);
        }

 /*       @Override
        public void onGetKeyCheckValue(Hashtable<String, String> checkValue) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("onGetKeyCheckValue: " + checkValue.toString());
                    statusEditText.setText("onGetKeyCheckValue: " + checkValue.toString());
                }
            });
        }*/

        @Override
        public void onRequestNFCBatchData(TransactionResult result, String tlv) {
            TRACE.d("onRequestNFCBatchData: " + result + "tlv: " + tlv);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    statusEditText.setText("onRequestNFCBatchData: " + result + "tlv: " + tlv);
                }
            });
        }

        @Override
        public void onReturnSpLogResult(String data) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("onReturnSpLogResult: " + data);
                    TRACE.d("Log path: " + MainActivity.this.getExternalFilesDir(null).getAbsolutePath() + File.separator + "PosLog.txt");
                    statusEditText.setText("Log path: " + MainActivity.this.getExternalFilesDir(null).getAbsolutePath() + File.separator + "PosLog.txt");
                }
            });
        }

        @Override
        public void onQposRequestPinResult(List<String> dataList, int offlineTime) {
            super.onQposRequestPinResult(dataList, offlineTime);
            TRACE.d("onQposRequestPinResult: " + dataList.toString());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    keyBoardList = dataList;
                    MyKeyboardView.setKeyBoardListener(new KeyBoardNumInterface() {
                        @Override
                        public void getNumberValue(String value) {
                            pos.pinMapSync(value, 10);
                        }
                    });
                    keyboardUtil = new KeyboardUtil(MainActivity.this, lin, dataList);
                    keyboardUtil.initKeyboard(MyKeyboardView.KEYBOARDTYPE_Only_Num_Pwd, statusEditText);//随机键盘
                }
            });
        }

        @Override
        public void onReturnAESTransmissonKeyResult(boolean isSuccess, String result) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    key = result.substring(0, 64);
                    TRACE.d("onReturnAESTransmissonKeyResult result:" + result);
                    if (isSuccess) {
                        statusEditText.setText("get AES key success, result: " + result);
                    } else {
                        statusEditText.setText("get AES key fail, result: " + result);
                    }
                }
            });
        }

        @Override
        public void onReturnSetAESResult(boolean isSuccess, String result) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    if (isSuccess) {
                        statusEditText.setText("set AES key success");
                    } else {
                        statusEditText.setText("set AES key fail");
                    }
                }
            });
            TRACE.d("onReturnSetAESResult result:" + result);

        }

        @Override
        public void onRequestWaitingUser() {//等待卡片
            TRACE.d("onRequestWaitingUser()");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    statusEditText.setText(getString(R.string.waiting_for_card));
                }
            });
        }

        /**
         * 返回选择的开始，返回交易的结果
         */
        @Override
        public void onDoTradeResult(DoTradeResult result, Hashtable<String, String> decodeData) {
            TRACE.d("(DoTradeResult result, Hashtable<String, String> decodeData) " + result.toString() + TRACE.NEW_LINE + "decodeData:" + decodeData);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    String cardNo = "";
                    if (result == DoTradeResult.PLS_SEE_PHONE) {
                        statusEditText.setText("Please see phone");
                        TRACE.d("Please see phone");
                    } else if (result == DoTradeResult.ICC) {
                        statusEditText.setText(getString(R.string.icc_card_inserted));
                        TRACE.d("EMV ICC Start");
                        if (getCardNumberFlag) {
                            pos.getIccCardNo(terminalTime);
                        } else {
                            pos.doEmvApp(EmvOption.START);
                        }
                    } else if (result == DoTradeResult.MCR) {//磁条卡
                        if (decodeData.size() == 0) {
                            return;
                        }
                        String content = getString(R.string.card_swiped);
                        String formatID = decodeData.get("formatID");
                        String maskedPAN = "";
                        if (formatID.equals("31") || formatID.equals("40") || formatID.equals("37") || formatID.equals("17") || formatID.equals("11") || formatID.equals("10")) {
                            maskedPAN = decodeData.get("maskedPAN");
                            String expiryDate = decodeData.get("expiryDate");
                            String cardHolderName = decodeData.get("cardholderName");
                            String serviceCode = decodeData.get("serviceCode");
                            String trackblock = decodeData.get("trackblock");
                            String psamId = decodeData.get("psamId");
                            String posId = decodeData.get("posId");
                            String pinblock = decodeData.get("pinblock");
                            String macblock = decodeData.get("macblock");
                            String activateCode = decodeData.get("activateCode");
                            String trackRandomNumber = decodeData.get("trackRandomNumber");

                            content += getString(R.string.format_id) + " " + formatID + "\n";
                            content += getString(R.string.masked_pan) + " " + maskedPAN + "\n";
                            content += getString(R.string.expiry_date) + " " + expiryDate + "\n";
                            content += getString(R.string.cardholder_name) + " " + cardHolderName + "\n";
                            content += getString(R.string.service_code) + " " + serviceCode + "\n";
                            content += "trackblock: " + trackblock + "\n";
                            content += "psamId: " + psamId + "\n";
                            content += "posId: " + posId + "\n";
                            content += getString(R.string.pinBlock) + " " + pinblock + "\n";
                            content += "macblock: " + macblock + "\n";
                            content += "activateCode: " + activateCode + "\n";
                            content += "trackRandomNumber: " + trackRandomNumber + "\n";
                            cardNo = maskedPAN;
                        } else if (formatID.equals("FF")) {
                            String type = decodeData.get("type");
                            String encTrack1 = decodeData.get("encTrack1");
                            String encTrack2 = decodeData.get("encTrack2");
                            String encTrack3 = decodeData.get("encTrack3");
                            content += "cardType:" + " " + type + "\n";
                            content += "track_1:" + " " + encTrack1 + "\n";
                            content += "track_2:" + " " + encTrack2 + "\n";
                            content += "track_3:" + " " + encTrack3 + "\n";
                        } else {
                            String orderID = decodeData.get("orderId");
                            maskedPAN = decodeData.get("maskedPAN");
                            String expiryDate = decodeData.get("expiryDate");
                            String cardHolderName = decodeData.get("cardholderName");
//					String ksn = decodeData.get("ksn");
                            String serviceCode = decodeData.get("serviceCode");
                            String track1Length = decodeData.get("track1Length");
                            String track2Length = decodeData.get("track2Length");
                            String track3Length = decodeData.get("track3Length");
                            String encTracks = decodeData.get("encTracks");
                            String encTrack1 = decodeData.get("encTrack1");
                            String encTrack2 = decodeData.get("encTrack2");
                            String encTrack3 = decodeData.get("encTrack3");
                            String partialTrack = decodeData.get("partialTrack");
                            // TODO
                            String pinKsn = decodeData.get("pinKsn");
                            String trackksn = decodeData.get("trackksn");
                            String pinBlock = decodeData.get("pinBlock");
                            String encPAN = decodeData.get("encPAN");
                            String trackRandomNumber = decodeData.get("trackRandomNumber");
                            String pinRandomNumber = decodeData.get("pinRandomNumber");
                            if (orderID != null && !"".equals(orderID)) {
                                content += "orderID:" + orderID;
                            }
                            content += getString(R.string.format_id) + " " + formatID + "\n";
                            content += getString(R.string.masked_pan) + " " + maskedPAN + "\n";
                            content += getString(R.string.expiry_date) + " " + expiryDate + "\n";
                            content += getString(R.string.cardholder_name) + " " + cardHolderName + "\n";
//					content += getString(R.string.ksn) + " " + ksn + "\n";
                            content += getString(R.string.pinKsn) + " " + pinKsn + "\n";
                            content += getString(R.string.trackksn) + " " + trackksn + "\n";
                            content += getString(R.string.service_code) + " " + serviceCode + "\n";
                            content += getString(R.string.track_1_length) + " " + track1Length + "\n";
                            content += getString(R.string.track_2_length) + " " + track2Length + "\n";
                            content += getString(R.string.track_3_length) + " " + track3Length + "\n";
                            content += getString(R.string.encrypted_tracks) + " " + encTracks + "\n";
                            content += getString(R.string.encrypted_track_1) + " " + encTrack1 + "\n";
                            content += getString(R.string.encrypted_track_2) + " " + encTrack2 + "\n";
                            content += getString(R.string.encrypted_track_3) + " " + encTrack3 + "\n";
                            content += getString(R.string.partial_track) + " " + partialTrack + "\n";
                            content += getString(R.string.pinBlock) + " " + pinBlock + "\n";
                            content += "encPAN: " + encPAN + "\n";
                            content += "trackRandomNumber: " + trackRandomNumber + "\n";
                            content += "pinRandomNumber:" + " " + pinRandomNumber + "\n";
                            cardNo = maskedPAN;
                            String realPan = null;
                        }
                        statusEditText.setText(content);
                        TRACE.d(content);
                    } else if ((result == DoTradeResult.NFC_ONLINE) || (result == DoTradeResult.NFC_OFFLINE)) {
                        nfcLog = decodeData.get("nfcLog");
                        String content = getString(R.string.tap_card);
                        String formatID = decodeData.get("formatID");
                        long duration = System.currentTimeMillis() - currentTime;
                        TRACE.d("返回交易数据时间: " + new SimpleDateFormat("mm:ss SSS").format(System.currentTimeMillis()));
                        content += "\nNFC交易耗时: " + duration + "毫秒\n";
                        if (formatID.equals("31") || formatID.equals("40")
                                || formatID.equals("37") || formatID.equals("17")
                                || formatID.equals("11") || formatID.equals("10")) {
                            String maskedPAN = decodeData.get("maskedPAN");
                            String expiryDate = decodeData.get("expiryDate");
                            String cardHolderName = decodeData.get("cardholderName");
                            String serviceCode = decodeData.get("serviceCode");
                            String trackblock = decodeData.get("trackblock");
                            String psamId = decodeData.get("psamId");
                            String posId = decodeData.get("posId");
                            String pinblock = decodeData.get("pinblock");
                            String macblock = decodeData.get("macblock");
                            String activateCode = decodeData.get("activateCode");
                            String trackRandomNumber = decodeData
                                    .get("trackRandomNumber");

                            content += getString(R.string.format_id) + " " + formatID
                                    + "\n";
                            content += getString(R.string.masked_pan) + " " + maskedPAN
                                    + "\n";
                            content += getString(R.string.expiry_date) + " "
                                    + expiryDate + "\n";
                            content += getString(R.string.cardholder_name) + " "
                                    + cardHolderName + "\n";

                            content += getString(R.string.service_code) + " "
                                    + serviceCode + "\n";
                            content += "trackblock: " + trackblock + "\n";
                            content += "psamId: " + psamId + "\n";
                            content += "posId: " + posId + "\n";
                            content += getString(R.string.pinBlock) + " " + pinblock
                                    + "\n";
                            content += "macblock: " + macblock + "\n";
                            content += "activateCode: " + activateCode + "\n";
                            content += "trackRandomNumber: " + trackRandomNumber + "\n";
                            cardNo = maskedPAN;
                        } else {

                            String maskedPAN = decodeData.get("maskedPAN");
                            String expiryDate = decodeData.get("expiryDate");
                            String cardHolderName = decodeData.get("cardholderName");
//					String ksn = decodeData.get("ksn");
                            String serviceCode = decodeData.get("serviceCode");
                            String track1Length = decodeData.get("track1Length");
                            String track2Length = decodeData.get("track2Length");
                            String track3Length = decodeData.get("track3Length");
                            String encTracks = decodeData.get("encTracks");
                            String encTrack1 = decodeData.get("encTrack1");
                            String encTrack2 = decodeData.get("encTrack2");
                            String encTrack3 = decodeData.get("encTrack3");
                            String partialTrack = decodeData.get("partialTrack");
                            // TODO
                            String pinKsn = decodeData.get("pinKsn");
                            String trackksn = decodeData.get("trackksn");
                            String pinBlock = decodeData.get("pinBlock");
                            String encPAN = decodeData.get("encPAN");
                            String trackRandomNumber = decodeData
                                    .get("trackRandomNumber");
                            String pinRandomNumber = decodeData.get("pinRandomNumber");

                            content += getString(R.string.format_id) + " " + formatID
                                    + "\n";
                            content += getString(R.string.masked_pan) + " " + maskedPAN
                                    + "\n";
                            content += getString(R.string.expiry_date) + " "
                                    + expiryDate + "\n";
                            content += getString(R.string.cardholder_name) + " "
                                    + cardHolderName + "\n";
//					content += getString(R.string.ksn) + " " + ksn + "\n";
                            content += getString(R.string.pinKsn) + " " + pinKsn + "\n";
                            content += getString(R.string.trackksn) + " " + trackksn
                                    + "\n";
                            content += getString(R.string.service_code) + " "
                                    + serviceCode + "\n";
                            content += getString(R.string.track_1_length) + " "
                                    + track1Length + "\n";
                            content += getString(R.string.track_2_length) + " "
                                    + track2Length + "\n";
                            content += getString(R.string.track_3_length) + " "
                                    + track3Length + "\n";
                            content += getString(R.string.encrypted_tracks) + " "
                                    + encTracks + "\n";
                            content += getString(R.string.encrypted_track_1) + " "
                                    + encTrack1 + "\n";
                            content += getString(R.string.encrypted_track_2) + " "
                                    + encTrack2 + "\n";
                            content += getString(R.string.encrypted_track_3) + " "
                                    + encTrack3 + "\n";
                            content += getString(R.string.partial_track) + " "
                                    + partialTrack + "\n";
                            content += getString(R.string.pinBlock) + " " + pinBlock
                                    + "\n";
                            content += "encPAN: " + encPAN + "\n";
                            content += "trackRandomNumber: " + trackRandomNumber + "\n";
                            content += "pinRandomNumber:" + " " + pinRandomNumber
                                    + "\n";
                            cardNo = maskedPAN;
                        }

                        statusEditText.setText(content);
                        sendMsg(8003);
                    }
                }
            });
        }

        @Override
        public void onQposInfoResult(Hashtable<String, String> posInfoData) {
            TRACE.d("onQposInfoResult" + posInfoData.toString());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    String isSupportedTrack1 = posInfoData.get("isSupportedTrack1") == null ? "" : posInfoData.get("isSupportedTrack1");
                    String isSupportedTrack2 = posInfoData.get("isSupportedTrack2") == null ? "" : posInfoData.get("isSupportedTrack2");
                    String isSupportedTrack3 = posInfoData.get("isSupportedTrack3") == null ? "" : posInfoData.get("isSupportedTrack3");
                    String bootloaderVersion = posInfoData.get("bootloaderVersion") == null ? "" : posInfoData.get("bootloaderVersion");
                    String firmwareVersion = posInfoData.get("firmwareVersion") == null ? "" : posInfoData.get("firmwareVersion");
                    String isUsbConnected = posInfoData.get("isUsbConnected") == null ? "" : posInfoData.get("isUsbConnected");
                    String isCharging = posInfoData.get("isCharging") == null ? "" : posInfoData.get("isCharging");
                    String batteryLevel = posInfoData.get("batteryLevel") == null ? "" : posInfoData.get("batteryLevel");
                    String batteryPercentage = posInfoData.get("batteryPercentage") == null ? ""
                            : posInfoData.get("batteryPercentage");
                    String hardwareVersion = posInfoData.get("hardwareVersion") == null ? "" : posInfoData.get("hardwareVersion");
                    String SUB = posInfoData.get("SUB") == null ? "" : posInfoData.get("SUB");
                    String pciFirmwareVersion = posInfoData.get("PCI_firmwareVersion") == null ? ""
                            : posInfoData.get("PCI_firmwareVersion");
                    String pciHardwareVersion = posInfoData.get("PCI_hardwareVersion") == null ? ""
                            : posInfoData.get("PCI_hardwareVersion");

                    String compileTime = posInfoData.get("compileTime") == null ? ""
                            : posInfoData.get("compileTime");
                    String modelInfor = posInfoData.get("ModelInfor") == null ? ""
                            : posInfoData.get("ModelInfor");
                    String content = "onQposInfoResult: " + "\n";
                    content += getString(R.string.bootloader_version) + bootloaderVersion + "\n";
                    content += getString(R.string.firmware_version) + firmwareVersion + "\n";
                    content += getString(R.string.usb) + isUsbConnected + "\n";
                    content += getString(R.string.charge) + isCharging + "\n";
//			if (batteryPercentage==null || "".equals(batteryPercentage)) {
                    content += getString(R.string.battery_level) + batteryLevel + "\n";
//			}else {
                    content += getString(R.string.battery_percentage) + batteryPercentage + "\n";
//			}
                    content += getString(R.string.hardware_version) + hardwareVersion + "\n";
                    content += "SUB : " + SUB + "\n";
                    content += getString(R.string.track_1_supported) + isSupportedTrack1 + "\n";
                    content += getString(R.string.track_2_supported) + isSupportedTrack2 + "\n";
                    content += getString(R.string.track_3_supported) + isSupportedTrack3 + "\n";
                    content += "PCI FirmwareVresion:" + pciFirmwareVersion + "\n";
                    content += "PCI HardwareVersion:" + pciHardwareVersion + "\n";
                    content += "compileTime:" + compileTime + "\n";
                    content += "modelInfor:" + modelInfor + "\n";
                    statusEditText.setText(statusEditText.getText() + "\n" + content);
                }
            });
        }

        String resultTansac = "";

        /**
         * 请求交易
         * TODO 简单描述该方法的实现功能（可选）
         *
         * @see com.dspread.xpos.QPOSService.QPOSServiceListener#onRequestTransactionResult(com.dspread.xpos.QPOSService.TransactionResult)
         */
        @Override
        public void onRequestTransactionResult(TransactionResult transactionResult) {
            TRACE.d("onRequestTransactionResult()" + transactionResult.toString());
            new Handler(getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    tradeSuccessCount++;
                    tvTrdeSuccessCount.setText("交易成功次数：" + tradeSuccessCount);
                }
            });

          /*  handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    dialog = new Dialog(MainActivity.this);
                    dialog.setContentView(R.layout.alert_dialog);
                    dialog.setTitle(R.string.transaction_result);
                    TextView messageTextView = (TextView) dialog.findViewById(R.id.messageTextView);
                    if (isQuickEmv) {
                        messageTextView.setText("please remove card. and send data to online");
                    } else {
                        if (transactionResult == TransactionResult.APPROVED) {
                            TRACE.d("TransactionResult.APPROVED");
                            String message = getString(R.string.transaction_approved) + "\n" + getString(R.string.amount) + ": $" + amount + "\n";
                            if (!cashbackAmount.equals("")) {
                                message += getString(R.string.cashback_amount) + ": INR" + cashbackAmount;
                            }
                            messageTextView.setText(message);
                        } else if (transactionResult == TransactionResult.TERMINATED) {
                            clearDisplay();
                            messageTextView.setText(getString(R.string.transaction_terminated));
                        } else if (transactionResult == TransactionResult.DECLINED) {
                            messageTextView.setText(getString(R.string.transaction_declined));
                        } else if (transactionResult == TransactionResult.CANCEL) {
                            clearDisplay();
                            messageTextView.setText(getString(R.string.transaction_cancel));
                        } else {
                            clearDisplay();
                            messageTextView.setText(transactionResult.toString());
                        }
                        statusEditText.setText(messageTextView.getText());
                    }

                    dialog.findViewById(R.id.confirmButton).setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dismissDialog();
                            amount = "";
                            cashbackAmount = "";
                            amountEditText.setText("");
                        }
                    });

                    dialog.show();
                }
            });*/
            new Handler(getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                    if (!isStopTrade) {
                        pos.doTrade(30);
                    }
                }
            }, (Integer.parseInt(tradeInterval.getText().toString().trim())) * 1000L);
        }

        @Override
        public void onRequestBatchData(String tlv) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    String content = getString(R.string.batch_data);
                    TRACE.d("onRequestBatchData(String tlv):" + tlv);
                    content += tlv;
                    statusEditText.setText(content);
               /*     new Handler(getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (!isStopTrade) {
                                pos.doTrade_CP(30);
                            }

                        }
                    }, (Integer.parseInt(tradeInterval.getText().toString().trim())) * 1000L);*/

                }
            });
            TRACE.d("ICC交易结束");
        }

        @Override
        public void onQposIdResult(Hashtable<String, String> posIdTable) {
            TRACE.w("onQposIdResult():" + posIdTable.toString());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    String posId = posIdTable.get("posId") == null ? "" : posIdTable.get("posId");
                    String csn = posIdTable.get("csn") == null ? "" : posIdTable.get("csn");
                    String psamId = posIdTable.get("psamId") == null ? "" : posIdTable
                            .get("psamId");
                    String NFCId = posIdTable.get("nfcID") == null ? "" : posIdTable
                            .get("nfcID");
                    String model = posIdTable.get("nfcID") == null ? "" : posIdTable
                            .get("nfcID");
                    String content = "onQposIdResult: " + "\n";
                    content += getString(R.string.posId) + posId + "\n";
                    content += "csn: " + csn + "\n";
                    content += "conn: " + pos.getBluetoothState() + "\n";
                    content += "psamId: " + psamId + "\n";
                    content += "NFCId: " + NFCId + "\n";
                    statusEditText.setText(content);
                    if (updateTMKFlag) {
                        updateTMKFlag = false;
                        if (posId != null && (posId.equals("01620018202503140733") || posId.equals("01804042025072100017"))) {
                            currentKsn = posId.substring(6) + "E00001";
                            TRACE.d("KSN： " + currentKsn);
                            updateIPEKOperation(currentKsn);
                        } else {
                            statusEditText.setText(posId + " sn don't match");
                        }
                    } else {
                        statusEditText.setText(content);
                    }
                }
            });
        }

        @Override
        public void onRequestSelectEmvApp(ArrayList<String> appList) {
            TRACE.d("onRequestSelectEmvApp():" + appList.toString());
            TRACE.d("请选择App -- S，emv卡片的多种配置");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    dialog = new Dialog(MainActivity.this);
                    dialog.setContentView(R.layout.emv_app_dialog);
                    dialog.setTitle(R.string.please_select_app);

                    String[] appNameList = new String[appList.size()];
                    for (int i = 0; i < appNameList.length; ++i) {

                        appNameList[i] = appList.get(i);
                    }
                    appListView = (ListView) dialog.findViewById(R.id.appList);
                    appListView.setAdapter(new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_list_item_1, appNameList));
                    appListView.setOnItemClickListener(new OnItemClickListener() {

                        @Override
                        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                            pos.selectEmvApp(position);
                            TRACE.d("请选择App -- 结束 position = " + position);
                            dismissDialog();
                        }
                    });
                    dialog.findViewById(R.id.cancelButton).setOnClickListener(new OnClickListener() {

                        @Override
                        public void onClick(View v) {
                            pos.cancelSelectEmvApp();
                            dismissDialog();

                        }
                    });
                    dialog.show();
                }
            });
        }

        @Override
        public void onRequestSetAmount() {
            TRACE.d("输入金额 -- S");
            TRACE.d("onRequestSetAmount()");
          /*  handler.post(new Runnable() {
                @Override
                public void run() {
                    if (isPosComm) {
                        TransactionType transactionType = TransactionType.GOODS;
                        String cashbackAmount = "";
                        return;
                    }
                    dismissDialog();
                    dialog = new Dialog(MainActivity.this);
                    dialog.setContentView(R.layout.amount_dialog);
                    dialog.setTitle(getString(R.string.set_amount));

                    final String[] transactionTypes = new String[]{"GOODS", "SERVICES", "CASH", "CASHBACK", "INQUIRY",
                            "TRANSFER", "ADMIN", "CASHDEPOSIT",
                            "PAYMENT", "PBOCLOG||ECQ_INQUIRE_LOG", "SALE",
                            "PREAUTH", "ECQ_DESIGNATED_LOAD", "ECQ_UNDESIGNATED_LOAD",
                            "ECQ_CASH_LOAD", "ECQ_CASH_LOAD_VOID", "CHANGE_PIN", "REFOUND", "SALES_NEW"};
                    ((Spinner) dialog.findViewById(R.id.transactionTypeSpinner)).setAdapter(new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_spinner_item,
                            transactionTypes));

                    dialog.findViewById(R.id.setButton).setOnClickListener(new View.OnClickListener() {

                        @Override
                        public void onClick(View v) {

                            String amount = ((EditText) (dialog.findViewById(R.id.amountEditText))).getText().toString();
                            String cashbackAmount = ((EditText) (dialog.findViewById(R.id.cashbackAmountEditText))).getText().toString();
                            String transactionTypeString = (String) ((Spinner) dialog.findViewById(R.id.transactionTypeSpinner)).getSelectedItem();

                            if (transactionTypeString.equals("GOODS")) {
                                transactionType = TransactionType.GOODS;
                            } else if (transactionTypeString.equals("SERVICES")) {
                                transactionType = TransactionType.SERVICES;
                            } else if (transactionTypeString.equals("CASH")) {
                                transactionType = TransactionType.CASH;
                            } else if (transactionTypeString.equals("CASHBACK")) {
                                transactionType = TransactionType.CASHBACK;
                            } else if (transactionTypeString.equals("INQUIRY")) {
                                transactionType = TransactionType.INQUIRY;
                            } else if (transactionTypeString.equals("TRANSFER")) {
                                transactionType = TransactionType.TRANSFER;
                            } else if (transactionTypeString.equals("ADMIN")) {
                                transactionType = TransactionType.ADMIN;
                            } else if (transactionTypeString.equals("CASHDEPOSIT")) {
                                transactionType = TransactionType.CASHDEPOSIT;
                            } else if (transactionTypeString.equals("PAYMENT")) {
                                transactionType = TransactionType.PAYMENT;
                            } else if (transactionTypeString.equals("PBOCLOG||ECQ_INQUIRE_LOG")) {
                                transactionType = TransactionType.PBOCLOG;
                            } else if (transactionTypeString.equals("SALE")) {
                                transactionType = TransactionType.SALE;
                            } else if (transactionTypeString.equals("PREAUTH")) {
                                transactionType = TransactionType.PREAUTH;
                            } else if (transactionTypeString.equals("ECQ_DESIGNATED_LOAD")) {
                                transactionType = TransactionType.ECQ_DESIGNATED_LOAD;
                            } else if (transactionTypeString.equals("ECQ_UNDESIGNATED_LOAD")) {
                                transactionType = TransactionType.ECQ_UNDESIGNATED_LOAD;
                            } else if (transactionTypeString.equals("ECQ_CASH_LOAD")) {
                                transactionType = TransactionType.ECQ_CASH_LOAD;
                            } else if (transactionTypeString.equals("ECQ_CASH_LOAD_VOID")) {
                                transactionType = TransactionType.ECQ_CASH_LOAD_VOID;
                            } else if (transactionTypeString.equals("CHANGE_PIN")) {
                                transactionType = TransactionType.UPDATE_PIN;
                            } else if (transactionTypeString.equals("REFOUND")) {
                                transactionType = TransactionType.REFUND;
                            } else if (transactionTypeString.equals("SALES_NEW")) {
                                transactionType = TransactionType.SALES_NEW;
                            }
                            MainActivity.this.amount = amount;
                            MainActivity.this.cashbackAmount = cashbackAmount;
                            currentTime = System.currentTimeMillis();
                            TRACE.d("设置金额时间: " + new SimpleDateFormat("mm:ss SSS").format(currentTime));
                            pos.setAmount(amount, "", "0484", transactionType);
                            TRACE.d("输入金额  -- 结束");
                            dismissDialog();

                        }
                    });

                    dialog.findViewById(R.id.cancelButton).setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pos.cancelSetAmount();
                            dialog.dismiss();
                        }
                    });
                    dialog.setCanceledOnTouchOutside(false);
                    dialog.show();
                }
            });*/

            pos.setAmount("1000", "", "0484", TransactionType.GOODS);
        }

        @Override
        public void onRequestOnlineProcess(final String tlv) {
            TRACE.d("onRequestOnlineProcess(): " + pos.anlysEmvIccData(tlv));
            pos.sendOnlineProcessResult("8A023030");//脚本通知/55域/ICCDATA
        }

        @Override
        public void onRequestTime() {
            TRACE.d("onRequestTime");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    String terminalTime = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
                    pos.sendTime(terminalTime);
                    TRACE.d(getString(R.string.request_terminal_time) + " " + terminalTime);
                }
            });
        }

        //
        @Override
        public void onRequestDisplay(Display displayMsg) {
            TRACE.d("onRequestDisplay(Display displayMsg):" + displayMsg.toString());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    String msg = "";
                    if (displayMsg == Display.MSR_DATA_READY) {
                        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                        builder.setTitle("音频");
                        builder.setMessage("Success,Contine ready");
                        builder.setPositiveButton("确定", null);
                        builder.show();
                    } else if (displayMsg == Display.PLEASE_WAIT) {
                        msg = getString(R.string.wait);
                    } else if (displayMsg == Display.REMOVE_CARD) {
                        msg = getString(R.string.remove_card);
                    } else if (displayMsg == Display.PROCESSING) {
                        msg = getString(R.string.processing);
                    } else if (displayMsg == Display.INPUT_PIN_ING) {
                        msg = "please input pin on pos";
                    } else if (displayMsg == Display.INPUT_OFFLINE_PIN_ONLY) {
                        msg = "please input offline pin on pos";
                    } else if (displayMsg == Display.INPUT_LAST_OFFLINE_PIN) {
                        msg = "please input last offline pin on pos";
                    } else if (displayMsg == Display.MAG_TO_ICC_TRADE) {
                        msg = "please insert chip card on pos";
//                else if (displayMsg == Display.PlEASE_TAP_CARD_AGAIN) {
//                    msg = "please retap card";
                    } else {
                        msg = displayMsg.toString();
                    }
                    statusEditText.setText(msg);
                }
            });
        }

        @Override
        public void onRequestFinalConfirm() {
            TRACE.d("onRequestFinalConfirm() ");
            TRACE.d("onRequestFinalConfirm+确认金额-- S");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    if (!isPinCanceled) {
                        dialog = new Dialog(MainActivity.this);
                        dialog.setContentView(R.layout.confirm_dialog);
                        dialog.setTitle(getString(R.string.confirm_amount));

                        String message = getString(R.string.amount) + ": $" + amount;
                        if (!cashbackAmount.equals("")) {
                            message += "\n" + getString(R.string.cashback_amount) + ": $" + cashbackAmount;
                        }

                        ((TextView) dialog.findViewById(R.id.messageTextView)).setText(message);

                        dialog.findViewById(R.id.confirmButton).setOnClickListener(new OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                pos.finalConfirm(true);
                                dialog.dismiss();
                                TRACE.d("确认金额-- 结束");
                            }
                        });

                        dialog.findViewById(R.id.cancelButton).setOnClickListener(new OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                pos.finalConfirm(false);
                                dialog.dismiss();
                            }
                        });
                        dialog.show();
                    } else {
                        pos.finalConfirm(false);
                    }
                }
            });
        }

        @Override
        public void onRequestNoQposDetected() {
            TRACE.d("onRequestNoQposDetected()");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    statusEditText.setText(getString(R.string.no_device_detected));
                }
            });
        }

        @Override
        public void onRequestQposConnected() {
            TRACE.d("onRequestQposConnected()");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MainActivity.this, "onRequestQposConnected", Toast.LENGTH_LONG).show();
                    dismissDialog();
                    statusEditText.setText(getString(R.string.device_plugged));
                    doTradeButton.setEnabled(true);
                    btnDisconnect.setEnabled(true);
                    singleTradeButton.setEnabled(true);
                }
            });
        }

        @Override
        public void onRequestQposDisconnected() {
            TRACE.d("onRequestQposDisconnected()");
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    statusEditText.setText(getString(R.string.device_unplugged));
                    btnDisconnect.setEnabled(false);
                    doTradeButton.setEnabled(false);
                    singleTradeButton.setEnabled(false);
                }
            });
        }

        @Override
        public void onError(QPOSService.Error errorState) {
            TRACE.d("onError" + errorState.toString());
            new Handler(getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    tradeFailCount++;
                    tvTradefailCount.setText("交易失败次数：" + tradeFailCount);
                    pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                    if (!isStopTrade) {
                        pos.doTrade(30);
                    }
                }
            }, (Integer.parseInt(tradeInterval.getText().toString().trim())) * 1000L);

            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    amountEditText.setText("");
                    if (errorState == QPOSService.Error.CMD_NOT_AVAILABLE) {
                        statusEditText.setText(getString(R.string.command_not_available));
                    } else if (errorState == QPOSService.Error.TIMEOUT) {
                        statusEditText.setText(getString(R.string.device_no_response));
                    } else if (errorState == QPOSService.Error.DEVICE_RESET) {
                        statusEditText.setText(getString(R.string.device_reset));
                    } else if (errorState == QPOSService.Error.UNKNOWN) {
                        statusEditText.setText(getString(R.string.unknown_error));
                    } else if (errorState == QPOSService.Error.DEVICE_BUSY) {
                        statusEditText.setText(getString(R.string.device_busy));
                    } else if (errorState == QPOSService.Error.INPUT_OUT_OF_RANGE) {
                        statusEditText.setText(getString(R.string.out_of_range));
                    } else if (errorState == QPOSService.Error.INPUT_INVALID_FORMAT) {
                        statusEditText.setText(getString(R.string.invalid_format));
                    } else if (errorState == QPOSService.Error.INPUT_INVALID) {
                        statusEditText.setText(getString(R.string.input_invalid));
                    } else if (errorState == QPOSService.Error.MAC_ERROR) {
                        statusEditText.setText(getString(R.string.mac_error));
                    } else if (errorState == QPOSService.Error.APP_SELECT_TIMEOUT) {
                        statusEditText.setText(getString(R.string.app_select_timeout_error));
                    } else if (errorState == QPOSService.Error.ICC_ONLINE_TIMEOUT) {
                        if (pos == null) {
                            return;
                        }
                        pos.resetPosStatus();
                        statusEditText.setText(getString(R.string.device_reset));
                    } else {
                        statusEditText.setText(errorState.toString());
                    }
                }
            });
        }

        @Override
        public void onReturnReversalData(String tlv) {
            TRACE.d("onReturnReversalData(): " + tlv);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    String content = getString(R.string.reversal_data);
                    content += tlv;
                    statusEditText.setText(content);
                }
            });
        }

        @Override
        public void onReturnGetPinResult(Hashtable<String, String> result) {
            TRACE.d("onReturnGetPinResult(Hashtable<String, String> result):" + result.toString());
            handler.post(new Runnable() {
                @Override
                public void run() {
                    String pinBlock = result.get("pinBlock");
                    String pinKsn = result.get("pinKsn");
                    String content = "get pin result\n";
                    content += getString(R.string.pinKsn) + " " + pinKsn + "\n";
                    content += getString(R.string.pinBlock) + " " + pinBlock + "\n";
                    statusEditText.setText(content);
                    TRACE.i(content);
                }
            });
        }

        @Override
        public void onReturnApduResult(boolean arg0, String arg1, int arg2) {
            // TODO Auto-generated method stub
            TRACE.d("onReturnApduResult(boolean arg0, String arg1, int arg2):" + arg0 + TRACE.NEW_LINE + arg1 + TRACE.NEW_LINE + arg2);
        }

        @Override
        public void onReturnPowerOffIccResult(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onReturnPowerOffIccResult(boolean arg0):" + arg0);

        }

        @Override
        public void onReturnPowerOnIccResult(boolean arg0, String arg1, String arg2, int arg3) {
            // TODO Auto-generated method stub
            TRACE.d("onReturnPowerOnIccResult(boolean arg0, String arg1, String arg2, int arg3) :" + arg0 + TRACE.NEW_LINE + arg1 + TRACE.NEW_LINE + arg2 + TRACE.NEW_LINE + arg3);
        }

        @Override
        public void onReturnSetSleepTimeResult(boolean isSuccess) {
            TRACE.d("onReturnSetSleepTimeResult(boolean isSuccess):" + isSuccess);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    String content = "";
                    if (isSuccess) {
                        content = "set the sleep time success.";
                    } else {
                        content = "set the sleep time failed.";
                    }
                    statusEditText.setText(content);
                }
            });
        }

        @Override
        public void onGetCardNoResult(String cardNo) {
            TRACE.d("onGetCardNoResult(String cardNo):" + cardNo);
            getCardNumberFlag = false;
            pos.doTrade(30);
            pos.setAmount(amount, cashbackAmount, currencyCode, TransactionType.GOODS);
        }

        @Override
        public void onRequestCalculateMac(String calMac) {
            TRACE.d("onRequestCalculateMac(String calMac):" + calMac);

            if (calMac != null && !"".equals(calMac)) {
                calMac = QPOSUtil.byteArray2Hex(calMac.getBytes());
            }
            statusEditText.setText("calMac: " + calMac);
            TRACE.d("calMac_result: calMac=> e: " + calMac);
        }

        @Override
        public void onRequestSignatureResult(byte[] arg0) {
            TRACE.d("onRequestSignatureResult(byte[] arg0):" + arg0.toString());
        }

        @Override
        public void onRequestUpdateWorkKeyResult(UpdateInformationResult result) {
            TRACE.d("onRequestUpdateWorkKeyResult(UpdateInformationResult result):" + result);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    if (result == UpdateInformationResult.UPDATE_SUCCESS) {
                        statusEditText.setText("update work key success");
                    } else if (result == UpdateInformationResult.UPDATE_FAIL) {
                        statusEditText.setText("update work key fail");
                    } else if (result == UpdateInformationResult.UPDATE_PACKET_VEFIRY_ERROR) {
                        statusEditText.setText("update work key packet vefiry error");
                    } else if (result == UpdateInformationResult.UPDATE_PACKET_LEN_ERROR) {
                        statusEditText.setText("update work key packet len error");
                    }
                }
            });
        }

        @Override
        public void onReturnCustomConfigResult(boolean isSuccess, String result) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("Thread: " + Thread.currentThread().getName());
                    TRACE.d("onReturnCustomConfigResult(boolean isSuccess, String result):" + isSuccess + TRACE.NEW_LINE + result);
                    String testResult = isSuccess ? "Success" : "Fail";
                    statusEditText.setText("result: " + testResult + "\ndata: " + result);
                }
            });
        }

        @Override
        public void onRequestSetPin() {
            TRACE.d("onRequestSetPin()===");
            pos.cancelTrade();
            handler.post(new Runnable() {
                @Override
                public void run() {
                    dismissDialog();
                    dialog = new Dialog(MainActivity.this);
                    dialog.setContentView(R.layout.pin_dialog);
                    dialog.setTitle(getString(R.string.enter_pin));
                    dialog.findViewById(R.id.confirmButton).setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String pin = ((EditText) dialog.findViewById(R.id.pinEditText)).getText().toString();
                            TRACE.d("pin: " + pin);
                            if (pin.length() >= 4 && pin.length() <= 12) {
                                dismissDialog();
                            }
                        }
                    });
                    dialog.findViewById(R.id.bypassButton).setOnClickListener(new OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            pos.bypassPin();
                            dismissDialog();
                        }
                    });

                    dialog.findViewById(R.id.cancelButton).setOnClickListener(new OnClickListener() {

                        @Override
                        public void onClick(View v) {
                            isPinCanceled = true;
                            pos.cancelTrade();
                            dismissDialog();
                        }
                    });

                    dialog.show();
                }
            });
        }

        @Override
        public void onReturnBatchSendAPDUResult(LinkedHashMap<Integer, String> batchAPDUResult) {
            TRACE.d("onReturnBatchSendAPDUResult(LinkedHashMap<Integer, String> batchAPDUResult):" + batchAPDUResult.toString());
            StringBuilder sb = new StringBuilder();
            sb.append("APDU Responses: \n");
            for (HashMap.Entry<Integer, String> entry : batchAPDUResult.entrySet()) {
                sb.append("[" + entry.getKey() + "]: " + entry.getValue() + "\n");
            }
            statusEditText.setText("\n" + sb.toString());
        }

        @Override
        public void onBluetoothBondFailed() {
            TRACE.d("onBluetoothBondFailed()");
            statusEditText.setText("bond failed");
        }

        @Override
        public void onBluetoothBondTimeout() {
            TRACE.d("onBluetoothBondTimeout()");
            statusEditText.setText("bond timeout");
        }

        @Override
        public void onBluetoothBonded() {
            TRACE.d("onBluetoothBonded()");
            statusEditText.setText("bond success");

        }

        @Override
        public void onBluetoothBonding() {
            TRACE.d("onBluetoothBonding()");
            statusEditText.setText("bonding .....");

        }

        @Override
        public void onReturniccCashBack(Hashtable<String, String> result) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("onReturniccCashBack(Hashtable<String, String> result):" + result.toString());
                    String s = "serviceCode: " + result.get("serviceCode");
                    s += "\n";
                    s += "trackblock: " + result.get("trackblock");
                    s += "\n";
                    s += "pinblock: " + result.get("pinblock");
                    statusEditText.setText(s);
                }
            });
        }

        @Override
        public void onLcdShowCustomDisplay(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onLcdShowCustomDisplay(boolean arg0):" + arg0);
            pos.getNFCBatchData();
        }

        @Override
        public void onUpdatePosFirmwareResult(UpdateInformationResult arg0) {
            TRACE.d("onUpdatePosFirmwareResult(UpdateInformationResult arg0):" + arg0.toString());
            if (arg0 != UpdateInformationResult.UPDATE_SUCCESS) {
                updateThread.concelSelf();
            }
            close();
            handler.post(new Runnable() {
                @Override
                public void run() {
                    statusEditText.setText("onUpdatePosFirmwareResult" + arg0.toString());
                }
            });
        }

        @Override
        public void onReturnDownloadRsaPublicKey(HashMap<String, String> map) {
            TRACE.d("onReturnDownloadRsaPublicKey(HashMap<String, String> map):" + map.toString());
            if (map == null) {
                TRACE.d("MainActivity++++++++++++++map == null");
                return;
            }
            String randomKeyLen = map.get("randomKeyLen");
            String randomKey = map.get("randomKey");
            String randomKeyCheckValueLen = map.get("randomKeyCheckValueLen");
            String randomKeyCheckValue = map.get("randomKeyCheckValue");
            TRACE.d("randomKey" + randomKey + "    \n    randomKeyCheckValue" + randomKeyCheckValue);
            statusEditText.setText("randomKeyLen:" + randomKeyLen + "\nrandomKey:" + randomKey + "\nrandomKeyCheckValueLen:" + randomKeyCheckValueLen + "\nrandomKeyCheckValue:"
                    + randomKeyCheckValue);
        }

        @Override
        public void onGetPosComm(int mod, String amount, String posid) {
            TRACE.d("onGetPosComm(int mod, String amount, String posid):" + mod + TRACE.NEW_LINE + amount + TRACE.NEW_LINE + posid);
            if (mod == 1) {
                isPosComm = false;
                MainActivity.this.amount = "FFFFFFFF";
            } else {
                dismissDialog();
                statusEditText.setText("user cancel");
            }
        }

        @Override
        public void onPinKey_TDES_Result(String arg0) {
            TRACE.d("onPinKey_TDES_Result(String arg0):" + arg0);
            statusEditText.setText("result:" + arg0);

        }

        @Override
        public void onUpdateMasterKeyResult(boolean arg0, Hashtable<String, String> arg1) {
            // TODO Auto-generated method stub
            TRACE.d("onUpdateMasterKeyResult(boolean arg0, Hashtable<String, String> arg1):" + arg0 + TRACE.NEW_LINE + arg1.toString());

        }

        @Override
        public void onEmvICCExceptionData(String arg0) {
            // TODO Auto-generated method stub
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("onEmvICCExceptionData(String arg0):" + arg0);
                    statusEditText.setText("onEmvICCExceptionData(String arg0):" + arg0);
                    pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                    if (!isStopTrade) {
                        pos.doTrade(30);
                    }
                }
            });
        }

        @Override
        public void onSetParamsResult(boolean arg0, Hashtable<String, Object> arg1) {
            // TODO Auto-generated method stub
            TRACE.d("onSetParamsResult(boolean arg0, Hashtable<String, Object> arg1):" + arg0 + TRACE.NEW_LINE + arg1.toString());

        }

        @Override
        public void onGetInputAmountResult(boolean arg0, String arg1) {
            // TODO Auto-generated method stub
            TRACE.d("onGetInputAmountResult(boolean arg0, String arg1):" + arg0 + TRACE.NEW_LINE + arg1.toString());

        }

        @Override
        public void onReturnNFCApduResult(boolean arg0, String arg1, int arg2) {
            // TODO Auto-generated method stub
            TRACE.d("onReturnNFCApduResult(boolean arg0, String arg1, int arg2):" + arg0 + TRACE.NEW_LINE + arg1 + TRACE.NEW_LINE + arg2);
            statusEditText.setText("onReturnNFCApduResult(boolean arg0, String arg1, int arg2):" + arg0 + TRACE.NEW_LINE + arg1 + TRACE.NEW_LINE + arg2);
        }

        @Override
        public void onReturnPowerOffNFCResult(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d(" onReturnPowerOffNFCResult(boolean arg0) :" + arg0);
            statusEditText.setText(" onReturnPowerOffNFCResult(boolean arg0) :" + arg0);
        }

        @Override
        public void onCbcMacResult(String result) {
            TRACE.d("onCbcMacResult(String result):" + result);
            if (result == null || "".equals(result)) {
                statusEditText.setText("cbc_mac:false");
            } else {
                statusEditText.setText("cbc_mac: " + result);
            }
        }

        @Override
        public void onReadBusinessCardResult(boolean arg0, String arg1) {
            // TODO Auto-generated method stub
            TRACE.d(" onReadBusinessCardResult(boolean arg0, String arg1):" + arg0 + TRACE.NEW_LINE + arg1);
        }

        @Override
        public void onWriteBusinessCardResult(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d(" onWriteBusinessCardResult(boolean arg0):" + arg0);
        }

        @Override
        public void onConfirmAmountResult(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onConfirmAmountResult(boolean arg0):" + arg0);
        }

        @Override
        public void onQposIsCardExist(boolean cardIsExist) {
            TRACE.d("onQposIsCardExist(boolean cardIsExist):" + cardIsExist);
            if (cardIsExist) {
                statusEditText.setText("cardIsExist:" + cardIsExist);
            } else {
                statusEditText.setText("cardIsExist:" + cardIsExist);
            }
        }

        @Override
        public void onBatchReadMifareCardResult(String msg, Hashtable<String, List<String>> cardData) {
            if (cardData != null) {
                TRACE.d("onBatchReadMifareCardResult(boolean arg0):" + msg + cardData.toString());
            }
        }

        @Override
        public void onBatchWriteMifareCardResult(String msg, Hashtable<String, List<String>> cardData) {
            if (cardData != null) {
                TRACE.d("onBatchWriteMifareCardResult(boolean arg0):" + msg + cardData.toString());
            }
        }

        @Override
        public void onSetBuzzerResult(boolean arg0) {
            TRACE.d("onSetBuzzerResult(boolean arg0):" + arg0);

            if (arg0) {
                statusEditText.setText("蜂鸣器设置成功");
            } else {
                statusEditText.setText("蜂鸣器设置失败");
            }

        }

        @Override
        public void onSetBuzzerTimeResult(boolean b) {
            TRACE.d("onSetBuzzerTimeResult(boolean b):" + b);

        }

        @Override
        public void onSetBuzzerStatusResult(boolean b) {
            TRACE.d("onSetBuzzerStatusResult(boolean b):" + b);

        }

        @Override
        public void onGetBuzzerStatusResult(String s) {
            TRACE.d("onGetBuzzerStatusResult(String s):" + s);

        }

        @Override
        public void onSetManagementKey(boolean arg0) {
            TRACE.d("onSetManagementKey(boolean arg0):" + arg0);

            if (arg0) {
                statusEditText.setText("设置主密钥成功");
            } else {
                statusEditText.setText("设置主密钥失败");
            }
        }

        @Override
        public void onReturnUpdateIPEKResult(boolean arg0) {
            TRACE.d("onReturnUpdateIPEKResult(boolean arg0):" + arg0);
            if (updateTMKFlag) {
                updateTMKFlag = false;
            }
            if (arg0) {
                statusEditText.setText("update IPEK success");
            } else {
                statusEditText.setText("update IPEK fail");
                pos.getKeyCheckValue(0, QPOSService.CHECKVALUE_KEYTYPE.DUKPT_MKSK_ALLTYPE);
            }
        }

        @Override
        public void onReturnUpdateEMVRIDResult(boolean arg0) {
            TRACE.d("onReturnUpdateEMVRIDResult(boolean arg0):" + arg0);

            if (arg0) {
                statusEditText.setText("operation RID EMV success");
            } else {
                statusEditText.setText("operation RID EMV fail");
                ConfigUtil.putReadXmlStatus(MainActivity.this, false);
            }
        }

        @Override
        public void onReturnUpdateEMVResult(boolean isSuccess) {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("onReturnUpdateEMVResult(boolean arg0):" + isSuccess);
                }
            });
        }

        @Override
        public void onBluetoothBoardStateResult(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onBluetoothBoardStateResult(boolean arg0):" + arg0);
        }

        @Override
        public void onDeviceFound(BluetoothDevice arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onDeviceFound: " + Thread.currentThread());
            if (arg0 != null && arg0.getName() != null) {
                TRACE.d("onDeviceFound(BluetoothDevice arg0):" + arg0.getName() + ":" + arg0.toString());
                m_ListView.setVisibility(View.VISIBLE);
                animScan.start();
                imvAnimScan.setVisibility(View.VISIBLE);
                deviceList.add(arg0);
                if (m_Adapter != null) {
                    Map<String, Object> itm = new HashMap<String, Object>();
                    itm.put("ICON",
                            arg0.getBondState() == BluetoothDevice.BOND_BONDED ? Integer
                                    .valueOf(R.drawable.bluetooth_blue) : Integer
                                    .valueOf(R.drawable.bluetooth_blue_unbond));
                    itm.put("TITLE", arg0.getName() + "(" + arg0.getAddress() + ")");
                    itm.put("ADDRESS", arg0.getAddress());
                    m_Adapter.addData(itm);
                    m_Adapter.notifyDataSetChanged();
                }
                String address = arg0.getAddress();
                String name = arg0.getName();
                name += address + "\n";
                statusEditText.setText(name);
                TRACE.d("发现有新设备" + name);
                deviceList.add(arg0);
            } else {
                statusEditText.setText("没有发现新设备");
                TRACE.i("onDeviceFound(BluetoothDevice arg0):" + arg0.getName() + ":" + arg0.toString());
                TRACE.d("没有发现新设备");
            }
        }

        public void removeBond(BluetoothDevice device) {
            try {
                BluetoothDevice.class.getMethod("removeBond", (Class[]) null)
                        .invoke(device, new Object[0]);
            } catch (NoSuchMethodException e) {
                e.printStackTrace();
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            } catch (InvocationTargetException e) {
                e.printStackTrace();
            }
        }

        @Override
        public void onSetSleepModeTime(boolean arg0) {
            TRACE.d("onSetSleepModeTime(boolean arg0):" + arg0);

            if (arg0) {
                statusEditText.setText("set the Sleep timee Success");
            } else {
                statusEditText.setText("set the Sleep timee unSuccess");
            }
        }

        @Override
        public void onReturnGetEMVListResult(String arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onReturnGetEMVListResult(String arg0):" + arg0);
        }

        @Override
        public void onWaitingforData(String arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onWaitingforData(String arg0):" + arg0);

        }

        @Override
        public void onRequestDeviceScanFinished() {
            // TODO Auto-generated method stub
            TRACE.d("onRequestDeviceScanFinished()");
        }

        @Override
        public void onRequestUpdateKey(String arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onRequestUpdateKey(String arg0):" + arg0);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    statusEditText.setText("onRequestUpdateKey: " + arg0);
                }
            });
        }

        @Override
        public void onReturnGetQuickEmvResult(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onReturnGetQuickEmvResult(boolean arg0):" + arg0);

            if (arg0) {
                statusEditText.setText("emv已配置");
//				isQuickEmv=true;
                //pos.setQuickEmv(true);
            } else {
                statusEditText.setText("emv未配置");
            }
        }

        @Override
        public void onQposDoGetTradeLogNum(String arg0) {
            TRACE.d("onQposDoGetTradeLogNum(String arg0):" + arg0);

            int a = Integer.parseInt(arg0, 16);
            if (a >= 188) {
                statusEditText.setText("the trade num has become max value!!");
                return;
            }
            statusEditText.setText("get log num:" + a);
        }

        @Override
        public void onQposDoTradeLog(boolean arg0) {
            TRACE.d("onQposDoTradeLog(boolean arg0) :" + arg0);

            // TODO Auto-generated method stub
            if (arg0) {
                statusEditText.setText("clear log success!");
            } else {
                statusEditText.setText("clear log fail!");
            }
        }

        @Override
        public void onAddKey(boolean arg0) {
            TRACE.d("onAddKey(boolean arg0) :" + arg0);
            pos.doTrade(30);
            if (arg0) {
                statusEditText.setText("ksn add 1 success");
            } else {
                statusEditText.setText("ksn add 1 failed");
            }
        }

        @Override
        public void onQposKsnResult(Hashtable<String, String> arg0) {
            TRACE.d("onQposKsnResult(Hashtable<String, String> arg0):" + arg0.toString());
            // TODO Auto-generated method stub
            String pinKsn = arg0.get("pinKsn");
            String trackKsn = arg0.get("trackKsn");
            String emvKsn = arg0.get("emvKsn");
            TRACE.d("get the ksn result is :" + "pinKsn: " + pinKsn + "\ntrackKsn: " + trackKsn + "\nemvKsn: " + emvKsn);
        }

        @Override
        public void onQposDoGetTradeLog(String arg0, String arg1) {
            TRACE.d("onQposDoGetTradeLog(String arg0, String arg1):" + arg0 + TRACE.NEW_LINE + arg1);

            // TODO Auto-generated method stub
            arg1 = QPOSUtil.convertHexToString(arg1);
            statusEditText.setText("orderId:" + arg1 + "\ntrade log:" + arg0);
        }

        @Override
        public void onRequestDevice() {
            TRACE.d("onRequestDevice");
            List<UsbDevice> deviceList = getPermissionDeviceList();
            UsbManager mManager = (UsbManager) MainActivity.this.getSystemService(Context.USB_SERVICE);
            for (int i = 0; i < deviceList.size(); i++) {
                UsbDevice usbDevice = deviceList.get(i);
                if (usbDevice.getVendorId() == 2965 || usbDevice.getVendorId() == 0x03EB) {
                    if (mManager.hasPermission(usbDevice)) {
                        pos.setPermissionDevice(usbDevice);
                    } else {
                        devicePermissionRequest(mManager, usbDevice);
                    }
                }
            }
        }

  /*      @Override
        public void onGetDevicePubKey(Hashtable<String, String> clearKeys) {
            TRACE.d("onGetDevicePubKey(clearKeys):" + clearKeys);
            handler.post(new Runnable() {
                @Override
                public void run() {
                    statusEditText.setText(clearKeys.toString());
                }
            });
        }*/

        @Override
        public void onTradeCancelled() {
            handler.post(new Runnable() {
                @Override
                public void run() {
                    TRACE.d("onTradeCancelled");
                    statusEditText.setText("onTradeCancelled");
                }
            });
        }

        @Override
        public void onReturnSignature(boolean b, String signaturedData) {
            if (b) {
                BASE64Encoder base64Encoder = new BASE64Encoder();
                String encode = base64Encoder.encode(signaturedData.getBytes());
                statusEditText.setText("signature data (Base64 encoding):" + encode);
            }
        }

        @Override
        public void onReturnConverEncryptedBlockFormat(String result) {
            statusEditText.setText(result);
        }

        @Override
        public void onQposIsCardExistInOnlineProcess(boolean haveCard) {

        }

        @Override
        public void onReadMifareCardResult(Hashtable<String, String> arg0) {
            // TODO Auto-generated method stub
//			String msg = pos.getMifareStatusMsg();
            if (arg0 != null) {
                TRACE.d("onReadMifareCardResult(Hashtable<String, String> arg0):" + arg0.toString());
                String addr = arg0.get("addr");
                String cardDataLen = arg0.get("cardDataLen");
                String cardData = arg0.get("cardData");
                statusEditText.setText("addr:" + addr + "\ncardDataLen:" + cardDataLen + "\ncardData:" + cardData);
            } else {
                statusEditText.setText("onReadMifareCardResult fail" + arg0);
            }
        }

        @Override
        public void onOperateMifareCardResult(Hashtable<String, String> arg0) {
            // TODO Auto-generated method stub

            if (arg0 != null) {
                TRACE.d("onOperateMifareCardResult(Hashtable<String, String> arg0):" + arg0.toString());

                String cmd = arg0.get("Cmd");
                String blockAddr = arg0.get("blockAddr");
                statusEditText.setText("Cmd:" + cmd + "\nBlock Addr:" + blockAddr);
            } else {
                statusEditText.setText("operate failed");
            }
        }

//    @Override
//    public void onQposGetDeviceECCPublicKeyResult(String publicKeyValue) {
//        super.onQposGetDeviceECCPublicKeyResult(publicKeyValue);
//        TRACE.d("publicKeyValue: " + publicKeyValue);
//        pos.updateServerECCPublicKey("30819b301006072a8648ce3d020106052b810400230381860004003cc0b3b2202e680a0524cde835ce7ac212aa552984a50077eb636e4f9c995d056e3e553c9e31b1bba5eb56bb75f36b2990a0c9f0fe1317913a11e5c8a9279227ee00737cabd9cf3d27a5e1e3e8d9b6b8c988fab6055fc22932e6229f6f8ddf96da544e4eb866e2da14519a7fa09aaf196a86133e8e2aa0ea747f4aae65023e1cbeed29",20);
//    }
//
//        @Override
//        public void onQposUpdateServerECCPublicKeyResult(boolean result) {
//            super.onQposUpdateServerECCPublicKeyResult(result);
//            TRACE.d("result: " + result);
//        }

//        @Override
//    public void onQposUpdateKeyDataByECCResult(boolean isSuccess) {
//        super.onQposUpdateKeyDataByECCResult(isSuccess);
//        TRACE.d("isSuccess: " + isSuccess);
//    }


        @Override
        public void getMifareCardVersion(Hashtable<String, String> arg0) {

            // TODO Auto-generated method stub
            if (arg0 != null) {
                TRACE.d("getMifareCardVersion(Hashtable<String, String> arg0):" + arg0.toString());

                String verLen = arg0.get("versionLen");
                String ver = arg0.get("cardVersion");
                statusEditText.setText("versionLen:" + verLen + "\nverison:" + ver);
            } else {
                statusEditText.setText("get mafire UL version failed");
            }
        }

        @Override
        public void getMifareFastReadData(Hashtable<String, String> arg0) {

            // TODO Auto-generated method stub
            handler.post(new Runnable() {
                @Override
                public void run() {
                    if (arg0 != null) {
                        String startAddr = arg0.get("startAddr");
                        String endAddr = arg0.get("endAddr");
                        String dataLen = arg0.get("dataLen");
                        String cardData = arg0.get("cardData");
                        statusEditText.setText("startAddr:" + startAddr + "\nendAddr:" + endAddr + "\ndataLen:" + dataLen
                                + "\ncardData:" + cardData);
                        TRACE.d("getMifareFastReadData(Hashtable<String, String> arg0):" + arg0.toString());
                    } else {
                        TRACE.d("getMifareFastReadData(Hashtable<String, String> arg0):" + arg0);
                        statusEditText.setText("read fast UL failed");
                    }
                }
            });
        }

        @Override
        public void getMifareReadData(Hashtable<String, String> arg0) {

            if (arg0 != null) {
                TRACE.d("getMifareReadData(Hashtable<String, String> arg0):" + arg0.toString());

                String blockAddr = arg0.get("blockAddr");
                String dataLen = arg0.get("dataLen");
                String cardData = arg0.get("cardData");
                statusEditText.setText("blockAddr:" + blockAddr + "\ndataLen:" + dataLen + "\ncardData:" + cardData);
            } else {
                statusEditText.setText("read mafire UL failed");
            }
        }

        @Override
        public void writeMifareULData(String arg0) {

            handler.post(new Runnable() {
                @Override
                public void run() {
                    if (arg0 != null) {
                        statusEditText.setText("addr:" + arg0);
                        TRACE.d("writeMifareULData(String arg0):" + arg0.toString());
                    } else {
                        TRACE.d("writeMifareULData(String arg0):" + arg0);
                        statusEditText.setText("write UL failed");
                    }
                }
            });
        }

        @Override
        public void verifyMifareULData(Hashtable<String, String> arg0) {

            handler.post(new Runnable() {
                @Override
                public void run() {
                    if (arg0 != null) {
                        String dataLen = arg0.get("dataLen");
                        String pack = arg0.get("pack");
                        statusEditText.setText("dataLen:" + dataLen + "\npack:" + pack);
                        TRACE.d("verifyMifareULData(Hashtable<String, String> arg0):" + arg0.toString());
                    } else {
                        TRACE.d("verifyMifareULData(Hashtable<String, String> arg0):" + arg0);
                        statusEditText.setText("verify UL failed");
                    }
                }
            });
            if (arg0 != null) {
                pos.fastReadMifareCardData("08", "0F", 20);
            } else {
            }
        }

        @Override
        public void onGetSleepModeTime(String arg0) {
            // TODO Auto-generated method stub

            if (arg0 != null) {
                TRACE.d("onGetSleepModeTime(String arg0):" + arg0.toString());

                int time = Integer.parseInt(arg0, 16);
                statusEditText.setText("time is ： " + time + " seconds");
            } else {
                statusEditText.setText("get the time is failed");
            }
        }

        @Override
        public void onGetShutDownTime(String arg0) {

            if (arg0 != null) {
                TRACE.d("onGetShutDownTime(String arg0):" + arg0.toString());

                statusEditText.setText("shut down time is : " + Integer.parseInt(arg0, 16) + "s");
            } else {
                statusEditText.setText("get the shut down time is fail!");
            }
        }

        @Override
        public void onReturnSetConnectedShutDownTimeResult(boolean isSuccess) {
            TRACE.d("onReturnSetConnectedShutDownTimeResult(boolean arg0):" + isSuccess);

            if (isSuccess) {
                statusEditText.setText("set ShutDown is successed!");

            } else {
                statusEditText.setText("set ShutDown is failed!");
            }
        }

        @Override
        public void onQposDoSetRsaPublicKey(boolean arg0) {
            // TODO Auto-generated method stub
            TRACE.d("onQposDoSetRsaPublicKey(boolean arg0):" + arg0);

            if (arg0) {
                statusEditText.setText("set rsa is successed!");

            } else {
                statusEditText.setText("set rsa is failed!");
            }
        }

        @Override
        public void onQposGenerateSessionKeysResult(Hashtable<String, String> arg0) {
            if (arg0 != null) {
                TRACE.d("onQposGenerateSessionKeysResult(Hashtable<String, String> arg0):" + arg0.toString());
                String rsaFileName = arg0.get("rsaReginString");
                String enPinKeyData = arg0.get("enPinKey");
                String enKcvPinKeyData = arg0.get("enPinKcvKey");
                String enCardKeyData = arg0.get("enDataCardKey");
                String enKcvCardKeyData = arg0.get("enKcvDataCardKey");
                String publicKey = arg0.get("publicKey");
                statusEditText.setText("PublicKey:" + publicKey);
            } else {
                statusEditText.setText("get key failed,pls try again!");
            }
        }

        @Override
        public void onRequestNoQposDetectedUnbond() {
            // TODO Auto-generated method stub
            TRACE.d("onRequestNoQposDetectedUnbond()");
        }
    }

    public void getMissingTag() {
        Log.e("pos", "Missing Tag Start...");
        String tags = "9F09" +
                "9F109F1A9F1E9F269F279F359F369F379F415F2A5F34" +
                "50" +
                "82" +
                "84" +
                "95" +
                "98" +
                "9B" +
                "9C";
        int tagcount = 19;
        String tlv;

        Hashtable<String, String> terminalCabapality;
        terminalCabapality = pos.getICCTag(1, 1, "5F25");

        tlv = terminalCabapality.get("tlv");

        if (tlv != null && tlv.length() > 0) {
            Log.e("pos", "TLV: " + tlv);
        }
        Log.e("pos", "Missing Tag END");
    }

    private void deviceShowDisplay(String diplay) {
        Log.e("execut start:", "deviceShowDisplay");
        String customDisplayString = "";
        try {
            byte[] paras = diplay.getBytes("GBK");
            customDisplayString = QPOSUtil.byteArray2Hex(paras);
//            pos.setCustomLogoDisplay(QPOSService.LcdModeAlign.LCD_MODE_ALIGNCENTER,customDisplayString,5);
        } catch (Exception e) {
            e.printStackTrace();
            TRACE.d("gbk error");
        }
        Log.e("execute end:", "deviceShowDisplay");
    }

    private void devicePermissionRequest(UsbManager mManager, UsbDevice usbDevice) {
        PendingIntent mPermissionIntent = PendingIntent.getBroadcast(MainActivity.this, 0, new Intent(
                "com.android.example.USB_PERMISSION"), 0);
        IntentFilter filter = new IntentFilter(ACTION_USB_PERMISSION);
        registerReceiver(mUsbReceiver, filter);
        mManager.requestPermission(usbDevice, mPermissionIntent);
    }

    private static final String ACTION_USB_PERMISSION = "com.android.example.USB_PERMISSION";
    private final BroadcastReceiver mUsbReceiver = new BroadcastReceiver() {

        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (ACTION_USB_PERMISSION.equals(action)) {
                synchronized (this) {
                    UsbDevice device = (UsbDevice) intent
                            .getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    if (intent.getBooleanExtra(
                            UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                        if (device != null) {
                            // call method to set up device communication
                            TRACE.i("usb" + "permission granted for device "
                                    + device);
                            pos.setPermissionDevice(device);
                        }
                    } else {
                        TRACE.i("usb" + "permission denied for device " + device);

                    }
                    MainActivity.this.unregisterReceiver(mUsbReceiver);
                }
            }
        }
    };

    private List getPermissionDeviceList() {
        UsbManager mManager = (UsbManager) MainActivity.this.getSystemService(Context.USB_SERVICE);
        List deviceList = new ArrayList<UsbDevice>();
        // check for existing devices
        for (UsbDevice device : mManager.getDeviceList().values()) {
            deviceList.add(device);
        }
        return deviceList;

    }

    private void clearDisplay() {
        statusEditText.setText("");
    }

    private String terminalTime = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
    private String currencyCode = "0156";
    private TransactionType transactionType = TransactionType.PAYMENT;

    // Intent request codes
    private static final int REQUEST_CONNECT_DEVICE = 1;
    private static final int REQUEST_CONNECTED_DEVICE = 2;
    private static final int REQUEST_SELECT_USB_DEVICE = 3;

    /**
     * 发起一笔交易
     *
     * @param timeout  非串口设备刷卡超时时间(秒)
     * @param autoLoop 交易结束后是否自动循环发起下一笔交易
     */
    private void startTrade(int timeout, boolean autoLoop) {
        if (pos == null) {
            statusEditText.setText(R.string.scan_bt_pos_error);
            return;
        }

        if (posType == POS_TYPE.BLUETOOTH
                && (blueTootchAddress == null || "".equals(blueTootchAddress))) {
            statusEditText.setText(R.string.scan_bt_pos_error);
            return;
        }

        isPinCanceled = false;
        amountEditText.setText("");
        statusEditText.setText(R.string.starting);
        terminalTime = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());

        // 单次交易时置位停止标志,保证交易结束回调后不再自动发起下一笔交易
        isStopTrade = !autoLoop;
        tradeFailCount = 0;
        tradeSuccessCount = 0;
        tvTradefailCount.setText("交易失败次数：" + tradeFailCount);
        tvTrdeSuccessCount.setText("交易成功次数：" + tradeSuccessCount);

        pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
        if (posType == POS_TYPE.UART) {//通用异步收发报机
            pos.doTrade(30);
        } else {
            pos.doTrade(timeout);
        }
    }

// ... existing code ...
    class MyOnClickListener implements OnClickListener {

        @SuppressLint("NewApi")
        @Override
        public void onClick(View v) {
            statusEditText.setText("");
            if (selectBTFlag) {
                statusEditText.setText(R.string.wait);
                return;
            } else if (v == doTradeButton) {//开始按钮
                if (pos == null) {
                    statusEditText.setText(R.string.scan_bt_pos_error);
                    return;
                }

                if (posType == POS_TYPE.BLUETOOTH) {
                    if (blueTootchAddress == null || "".equals(blueTootchAddress)) {
                        statusEditText.setText(R.string.scan_bt_pos_error);
                        return;
                    }
                }

                isPinCanceled = false;
                amountEditText.setText("");
                statusEditText.setText(R.string.starting);
                terminalTime = new SimpleDateFormat("yyyyMMddHHmmss").format(Calendar.getInstance().getTime());
                if (posType == POS_TYPE.UART) {//通用异步收发报机
                    pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                    // pos.setFormatId(QPOSService.FORMATID.DUKPT_PKCS5_PADDING);
                    pos.doTrade(30);
                } else {
                    int keyIdex = getKeyIndex();
                    //pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD);
                    isStopTrade = false;
                    tradeFailCount = 0;
                    tradeSuccessCount = 0;
                    tvTradefailCount.setText("交易失败次数：" + tradeFailCount);
                    tvTrdeSuccessCount.setText("交易成功次数：" + tradeSuccessCount);
                    pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                    startTrade(30, true);
                }
            }else if (v == singleTradeButton) {//单次交易:只完成一次交易
                pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                startTrade(30, false);
            } else if (v == btnUSB) {
                USBClass usb = new USBClass();
                ArrayList<String> deviceList = usb.GetUSBDevices(getBaseContext());
                if (deviceList == null) {
                    Toast.makeText(MainActivity.this, "没有权限", Toast.LENGTH_SHORT).show();
                    return;
                }
                final CharSequence[] items = deviceList.toArray(new CharSequence[deviceList.size()]);

                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setTitle("Select a Reader");
                builder.setSingleChoiceItems(items, -1, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int item) {
                        String selectedDevice = (String) items[item];
                        dialog.dismiss();
                        usbDevice = USBClass.getMdevices().get(selectedDevice);
                        open(CommunicationMode.USB_OTG_CDC_ACM);
                        posType = POS_TYPE.OTG;
                        pos.openUsb(usbDevice);
                    }
                });
                AlertDialog alert = builder.create();
                alert.show();
            } else if (v == btnBT) {
                TRACE.d("trype==" + type);
                pos = null;//在连接前一定要保证之前的连接类型已经重置。
                if (pos == null) {
                    if (type == 3) {
                        open(CommunicationMode.BLUETOOTH);
                        posType = POS_TYPE.BLUETOOTH;
                    } else if (type == 4) {
                        open(CommunicationMode.BLUETOOTH_BLE);
                        posType = POS_TYPE.BLUETOOTH_BLE;
                    }
                }
                pos.clearBluetoothBuffer();
                //	close();//扫描前断开蓝牙
                // 检查蓝牙权限
                if (!checkAndRequestBluetoothPermissions()) {
                    return;
                }
                if (isNormalBlu) {//普通蓝牙的扫描
//					pos.stopQPos2Mode();//每次开始扫描，需要先停止再开始
                    TRACE.d("begin scanQPos2Mode====");
                    pos.scanQPos2Mode(MainActivity.this, 20);//等到扫描结束后再进行下次点击扫描

                } else {//其他蓝牙的扫描
                    TRACE.d("begin startScanQposBLE====");
                    pos.startScanQposBLE(20);
                }
                animScan.start();
                imvAnimScan.setVisibility(View.VISIBLE);
                if (m_Adapter != null) {
                    TRACE.d("+++++=" + m_Adapter);
                    m_Adapter.notifyDataSetChanged();//刷新一下
                } else {
                    refreshAdapter();
                }
            } else if (v == btnDisconnect) {
                close();
            } else if (v == testMifare) {
//                TestMafire testMafire = new TestMafire(pos);
            } else if (v == btnQuickEMV) {
                statusEditText.setText("updating emv config, please wait...");
            } else if (v == btnEMVTest) {
               statusEditText.setText("updating emv config, please wait...");
                /* couFlag = 0;
                couFlagCapk = 0;*/
                btnEMVTest.setEnabled(true);
                pos.updateEMVConfigByXml(new String(FileUtils.readAssetsLine("emv_profile_tlv.xml", MainActivity.this)));

            } else if (v == btnQuickEMVtrade) {
                pos.doTrade(30);
                isQuickEmv = true;
            } else if (v == pollBtn) {
                statusEditText.setText("begin to poll card!");
                TRACE.d("poll card!");
                sendMsg(3000);
            } else if (v == pollULbtn) {
                statusEditText.setText("begin to poll UL card!");
                sendMsg(3000);
            } else if (v == finishBtn) {

            } else if (v == finishULBtn) {

            } else if (v == veriftBtn) {
                TRACE.d("verify card!");
                String keyValue = status.getText().toString();
                String blockaddr = blockAdd.getText().toString();
                String keyclass = (String) mafireSpinner.getSelectedItem();

//                pos.doMifareCard("02" + keyclass, 20);
            } else if (v == veriftULBtn) {
                String keyValue = status.getText().toString();

            } else if (v == readBtn) {
                TRACE.d("read card!");
                String blockaddr = blockAdd.getText().toString();

            } else if (v == writeBtn) {
                TRACE.d("write card!");
                String blockaddr = blockAdd.getText().toString();
                String cardData = status.getText().toString();
//				SpannableString s = new SpannableString("please input card data");
//		        status.setHint(s);

            } else if (v == operateCardBtn) {
                String blockaddr = blockAdd.getText().toString();
                String cardData = status.getText().toString();
                ;
            } else if (v == getULBtn) {

            } else if (v == readULBtn) {
                String blockaddr = blockAdd.getText().toString();

            } else if (v == fastReadUL) {
                String endAddr = blockAdd.getText().toString();
                String startAddr = status.getText().toString();

            } else if (v == writeULBtn) {
                String addr = blockAdd.getText().toString();
                String data = status.getText().toString();

            } else if (v == transferBtn) {//透传数据
                String data = status.getText().toString();
                String len = blockAdd.getText().toString();

            } else if (v == updateFwBtn) {//update firmware
                if (ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    //申请权限
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_EXTERNAL_STORAGE);

                } else {
//                    LogFileConfig.getInstance().setWriteFlag(true);
                    byte[] data = null;
                    List<String> allFiles = null;
                    allFiles = FileUtils.getAllFiles(FileUtils.POS_Storage_Dir);
                    if (allFiles != null) {
                        for (String fileName : allFiles) {
                            if (!TextUtils.isEmpty(fileName)) {
                                if (fileName.toUpperCase().endsWith(".asc".toUpperCase())) {
                                    data = FileUtils.readLine(fileName);
                                    Toast.makeText(MainActivity.this, "Upgrade package path:" +
                                            Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "dspread" + File.separator + fileName, Toast.LENGTH_SHORT).show();
                                    break;
                                }
                            }
                        }
                    }

                    if (data == null || data.length == 0) {
                        data = FileUtils.readAssetsLine("A29DW_Xflash_master.asc", MainActivity.this);
                    }

                    int a = pos.updatePosFirmware(data, blueTootchAddress);

                    if (a == -1) {
                        Toast.makeText(MainActivity.this, "please keep the device charging", Toast.LENGTH_LONG).show();
                        return;
                    }
                    updateThread = new UpdateThread();
                    updateThread.start();
                }
            }
        }
    }

    private int checkBin(int i, String emvAppCfg, String emvCapkCfg) {
        int flag = -1;

        if (!TextUtils.isEmpty(emvAppCfg) && !TextUtils.isEmpty(emvCapkCfg)) {

            if (TLVParser.VerifyTLV(emvAppCfg) && TLVParser.VerifyTLV(emvCapkCfg)) {
                //新平台
                flag = 1;
            } else {
                if (!TLVParser.VerifyTLV(emvAppCfg) && !TLVParser.VerifyTLV(emvCapkCfg)) {
                    flag = -1;
                } else {
                    flag = 0;
                }
            }
        } else {
            if (!TextUtils.isEmpty(emvAppCfg)) {

                if (TLVParser.VerifyTLV(emvAppCfg)) {
                    //新平台
                    flag = 1;
                }
            } else {

                if (TLVParser.VerifyTLV(emvCapkCfg)) {
                    //新平台
                    flag = 1;
                }
            }
        }
        return i * flag;
    }

    private static final int REQUEST_WRITE_EXTERNAL_STORAGE = 1001;

    private int getKeyIndex() {
        String s = mKeyIndex.getText().toString();
        if (TextUtils.isEmpty(s))
            return 0;
        int i = 0;
        try {
            i = Integer.parseInt(s);
            if (i > 9 || i < 0)
                i = 0;
        } catch (Exception e) {
            i = 0;
            return i;
        }
        return i;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode) {
            case REQUEST_CONNECT_DEVICE://提示：该demo中自动扫描连接过程中用不到该连接方法
                // When DeviceListActivity returns with a device to connect
			/*if (resultCode == Activity.RESULT_OK) {
				// Get the device MAC address
				int index = data.getExtras().getInt("index");
				String address = data.getExtras().getString(DeviceListActivity.EXTRA_DEVICE_ADDRESS);
				start_time = new Date().getTime();
				if (index == 0) {

					open(CommunicationMode.AUDIO);
					posType = POS_TYPE.AUDIO;
					pos.openAudio();
				} else if (index == 1 && isUart) {

					open(CommunicationMode.UART);
					TRACE.d(" =====UART");
					posType = POS_TYPE.UART;
					pos.openUart();
				} else if (index == 1 && isUsb) {

					open(CommunicationMode.USB);
					TRACE.d("=====USB");
					posType = POS_TYPE.USB;
					pos.setDeviceAddress("/dev/ttyS1");
					pos.openUsb();
				} else {
					if (address.equals("")) {
						Intent settintIntent = new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
						startActivity(settintIntent);
						return;
					}
					// open(CommunicationMode.BLUETOOTH_VER2);
					open(CommunicationMode.BLUETOOTH_2Mode);
					TRACE.d("------------>"+pos.isQposPresent());
					posType = POS_TYPE.BLUETOOTH;
					blueTootchAddress = address;
					sendMsg(1001);
				}
			}*/
                break;
            case REQUEST_CONNECTED_DEVICE:
                //断开
			/*if (resultCode == Activity.RESULT_OK) {
				String address = data.getExtras().getString(ConnectedDeviceListActivity.EXTRA_CONNECTED_ADDRESS);
				if(address.equals("no_devices")){
					return;
				}
				pos.disconnectBT(address);
			}*/
                pos.disconnectBT();
                break;

        }

    }

    public void onSelectBluetoothName(final ArrayList<String> btList) {
        dismissDialog();
        TRACE.d("onSelectBluetoothName");

        dialog = new Dialog(MainActivity.this);
        dialog.setContentView(R.layout.search_bt_name);
        dialog.setTitle(R.string.please_select_bt_name);

        String[] appNameList = new String[btList.size()];
        for (int i = 0; i < appNameList.length; ++i) {
            TRACE.d("i=" + i + "," + btList.get(i));
            appNameList[i] = btList.get(i).split(",")[0];
        }

        ListView btListView = (ListView) dialog.findViewById(R.id.btList);
        btListView.setAdapter(new ArrayAdapter<String>(MainActivity.this, android.R.layout.simple_list_item_1, appNameList));
        btListView.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                blueTootchAddress = btList.get(position).split(",")[1];
                dismissDialog();
                TRACE.d("blueTootchAddress:" + blueTootchAddress);
                sendMsg(1001);
            }
        });
        dialog.show();
    }

    private void sendMsg(int what) {
        Message msg = new Message();
        msg.what = what;
        mHandler.sendMessage(msg);
    }

    private void sendMsgDelay(int what) {
        Message msg = new Message();
        msg.what = what;
        mHandler.sendMessageDelayed(msg, 500);
    }

    private boolean selectBTFlag = false;
    private long start_time = 0L;
    private List<TagCapk> capkList;

    private Handler mHandler = new Handler() {
        @SuppressLint("HandlerLeak")
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case 1001:
                    btnBT.setEnabled(false);
                    btnQuickEMV.setEnabled(false);
                   // btnEMVTest.setEnabled(false);
                    doTradeButton.setEnabled(false);
                    singleTradeButton.setEnabled(false);
                    selectBTFlag = true;
                    statusEditText.setText(R.string.connecting_bt_pos);
                    sendMsg(1002);
                    break;
                case 1002:
                    if (isNormalBlu) {
                        pos.connectBluetoothDevice(true, 30, 1, blueTootchAddress);
                    } else {
                        pos.connectBLE(blueTootchAddress);
                    }
                    btnBT.setEnabled(true);
                    selectBTFlag = false;
                    break;
                case 8003:
                    String content = "";
                    Hashtable<String, String> h;
                    if (nfcLog == null) {
                        h = pos.getNFCBatchData();
                        content = statusEditText.getText().toString() + "\nNFCbatchData: " + h.get("tlv");
                    } else {
                        content = statusEditText.getText().toString() + "\nNFCbatchData: " + nfcLog;
                    }
                    TRACE.d(content);
                    Hashtable<String, String> terminalCabapality;
                    terminalCabapality = pos.getICCTag(QPOSService.EncryptType.ENCRYPTED, 1, 1, "5F25");
                    TRACE.d("tlv： " + terminalCabapality.get("tlv"));
                    statusEditText.setText(content);
                    new Handler(getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            pos.setCardTradeMode(CardTradeMode.SWIPE_TAP_INSERT_CARD_NOTUP);
                            tradeSuccessCount++;
                            tvTrdeSuccessCount.setText("交易成功次数：" + tradeSuccessCount);
                            if (!isStopTrade) {
                                pos.doTrade(30);
                            }
                        }
                    }, (Integer.parseInt(tradeInterval.getText().toString().trim())) * 1000L);
                    break;
                default:
                    break;
            }
        }
    };

    private CardExistQueryThread cardExistQueryThread;
    String[] capkTLVList = null;
    String[] appTLVList = null;
    private int couFlag = 0;
    private int couFlagCapk = 0;
}
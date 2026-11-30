package com.silkysys.driver.app.deliverySheet.scanBarcode.barcode_reader;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.vision.barcode.Barcode;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.silkysys.driver.R;

import java.util.List;

public class BarcodeReaderActivity extends AppCompatActivity implements BarcodeReaderFragment.BarcodeReaderListener {
    public static int BARCODE_READER_ACTIVITY_REQUEST = 313;
//    public static String KEY_CAPTURED_BARCODE = "key_captured_barcode";
//    public static String KEY_CAPTURED_RAW_BARCODE = "key_captured_raw_barcode";
    public static String KEY_CAPTURED_BARCODE_LIST = "key_captured_barcode_list";
    private static final String KEY_AUTO_FOCUS = "key_auto_focus";
    private static final String KEY_USE_FLASH = "key_use_flash";
    private boolean autoFocus = false;
    private boolean useFlash = false;
    private BarcodeReaderFragment mBarcodeReaderFragment;

    //Views
    private BottomSheetBehavior<LinearLayout> bottomSheetBehavior;
    private ImageView flashImageView;
    private ImageView closeImageView;
    private Button captureImageButton;
    private Button doneButton;
    private View scannedListContainer;
    private TextView scannedCountTextView;
    private TextView lastScannedTextView;
    private RecyclerView recyclerView;
    private BarcodeReaderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barcode_reader);

        final Intent intent = getIntent();
        if (intent != null) {
            autoFocus = intent.getBooleanExtra(KEY_AUTO_FOCUS, false);
            useFlash = intent.getBooleanExtra(KEY_USE_FLASH, false);
        }

        mBarcodeReaderFragment = attachBarcodeReaderFragment();

//        setupActionBar();
        setupInitView();
        setupRecyclerView();
        setupBottomSheet();
        setupClickListener();
        updateUI();
    }

    private void setupRecyclerView() {

        adapter = new BarcodeReaderAdapter(barcode -> {
            updateUI();
        });
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(linearLayoutManager);
        recyclerView.setAdapter(adapter);
    }

//    private void setupActionBar() {
//        if (getSupportActionBar() != null){
//            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//            getSupportActionBar().setTitle(getString(R.string.read_barcode));
//        }
//    }

    private void setupInitView() {
//        flashImageView = findViewById(R.id.flashImageView);
//        closeImageView = findViewById(R.id.closeImageView);
//        captureImageButton = findViewById(R.id.captureImageButton);
//        doneButton = findViewById(R.id.doneImageButton);
//        scannedListContainer = findViewById(R.id.scannedListContainer);
//        scannedCountTextView = findViewById(R.id.scannedCountTextView);
//        lastScannedTextView = findViewById(R.id.lastScannedTextView);
        recyclerView = findViewById(R.id.recyclerView);
        // set button tint color
        captureImageButton.setBackgroundTintList(ContextCompat.getColorStateList(BarcodeReaderActivity.this, R.color.colorWhite));
        flashImageView.setImageResource(useFlash ? R.drawable.ic_flash_on : R.drawable.ic_flash_off);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupClickListener() {
        closeImageView.setOnClickListener(view -> onBackPressed());
        captureImageButton.setOnTouchListener(captureScanTouchListener);
        captureImageButton.setOnLongClickListener(captureScanHoldListener);
        flashImageView.setOnClickListener(view -> {
            boolean value = !mBarcodeReaderFragment.useFlash;
            mBarcodeReaderFragment.setUseFlash(value);
            flashImageView.setImageResource(value ? R.drawable.ic_flash_on : R.drawable.ic_flash_off);
        });
        scannedListContainer.setOnClickListener(view -> bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED));
        doneButton.setOnClickListener( view -> {
            //TODO:: return scanned result list

            if (mBarcodeReaderFragment != null) {
                mBarcodeReaderFragment.pauseScanning();
            }

            Intent intent = new Intent();
            intent.putStringArrayListExtra(KEY_CAPTURED_BARCODE_LIST, adapter.getScannedList());
            setResult(RESULT_OK, intent);
            finish();

        });
    }

    private View.OnLongClickListener captureScanHoldListener = new View.OnLongClickListener() {
        @Override
        public boolean onLongClick(View pView) {
            startScanning();
            return true;
        }
    };

    private View.OnTouchListener captureScanTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View pView, MotionEvent pEvent) {
            pView.onTouchEvent(pEvent);
            if (pEvent.getAction() == MotionEvent.ACTION_UP) {
                stopScanning();
            }
            return false;
        }
    };

    private void startScanning() {
        if (mBarcodeReaderFragment != null)
            mBarcodeReaderFragment.resumeScanning();
        captureImageButton.animate().scaleX(1.5f).scaleY(1.5f);
        captureImageButton.setBackgroundTintList(ContextCompat.getColorStateList(BarcodeReaderActivity.this, R.color.success));
    }

    private void stopScanning() {
        if (mBarcodeReaderFragment != null)
            mBarcodeReaderFragment.pauseScanning();
        captureImageButton.animate().scaleX(1.0f).scaleY(1.0f);
        captureImageButton.setBackgroundTintList(ContextCompat.getColorStateList(BarcodeReaderActivity.this, R.color.colorWhite));
    }

//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        if (item.getItemId() == android.R.id.home){
//            onBackPressed();
//            return true;
//        }
//        return super.onOptionsItemSelected(item);
//    }

    private BarcodeReaderFragment attachBarcodeReaderFragment() {
        final FragmentManager supportFragmentManager = getSupportFragmentManager();
        final FragmentTransaction fragmentTransaction = supportFragmentManager.beginTransaction();
        BarcodeReaderFragment fragment = BarcodeReaderFragment.newInstance(autoFocus, useFlash);
        fragment.setListener(this);
        fragmentTransaction.replace(R.id.fm_container, fragment);
        fragmentTransaction.commitAllowingStateLoss();
        return fragment;
    }

    public static Intent getLaunchIntent(Context context, boolean autoFocus, boolean useFlash) {
        Intent intent = new Intent(context, BarcodeReaderActivity.class);
        intent.putExtra(KEY_AUTO_FOCUS, autoFocus);
        intent.putExtra(KEY_USE_FLASH, useFlash);
        return intent;
    }

    @Override
    public void onScanned(Barcode barcode) {
//        if (mBarcodeReaderFragment != null) {
//            mBarcodeReaderFragment.pauseScanning();
//        }

//        if (barcode != null) {
//            Intent intent = new Intent();
//            intent.putExtra(KEY_CAPTURED_BARCODE, barcode);
//            intent.putExtra(KEY_CAPTURED_RAW_BARCODE, barcode.rawValue);
//            setResult(RESULT_OK, intent);
//            finish();
//        }

        insertBarcode(barcode);
    }

    @Override
    public void onBackPressed() {
        if (adapter.getScannedList().isEmpty()) {
            if (mBarcodeReaderFragment != null) {
                mBarcodeReaderFragment.pauseScanning();
            }
           super.onBackPressed();
           return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.exit)
                .setMessage(R.string.alert_exit_scan_barcode_page)
                .setPositiveButton(android.R.string.yes, (dialogInterface, i) -> {
                    if (mBarcodeReaderFragment != null) {
                        mBarcodeReaderFragment.pauseScanning();
                    }
                    super.onBackPressed();
                })
                .setNegativeButton(android.R.string.no, null)
                .setCancelable(false)
                .create()
                .show();
    }

    @Override
    public void onScannedMultiple(List<Barcode> barcodes) {
        if (barcodes.size() != 0)
            insertBarcode(barcodes.get(0));
    }

    @Override
    public void onBitmapScanned(SparseArray<Barcode> sparseArray) {

    }

    @Override
    public void onScanError(String errorMessage) {

    }

    @Override
    public void onCameraPermissionDenied() {

    }

    @SuppressLint("SetTextI18n")
    private void insertBarcode(Barcode barcode) {
        stopScanning();
        playSoundOf();
        vibratePhone();
        if (adapter.getScannedList().contains(barcode.rawValue)) {
            Toast.makeText(this, R.string.barcode_is_already_scanned, Toast.LENGTH_LONG).show();
            return;
        }
        adapter.addItem(barcode.rawValue);
        updateUI();
    }

    @SuppressLint("SetTextI18n")
    private void updateUI() {
        if (adapter.getScannedList().isEmpty())
            lastScannedTextView.setText("N/A");
        else
            lastScannedTextView.setText("#" + adapter.getScannedList().get(adapter.getScannedList().size() - 1));
        scannedCountTextView.setText(adapter.getScannedList().size() + "");
        doneButton.setVisibility(adapter.getScannedList().isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void vibratePhone() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(200);
            }
        }
    }

    private void playSoundOf() {
        int resID = getResources().getIdentifier("beep", "raw", getApplicationContext().getPackageName());
        MediaPlayer mediaPlayer = MediaPlayer.create(this, resID);
        mediaPlayer.start();
    }

    private void setupBottomSheet() {
        // get the bottom sheet view
        LinearLayout llBottomSheet = findViewById(R.id.bottom_sheet);

        // init the bottom sheet behavior
        bottomSheetBehavior = BottomSheetBehavior.from(llBottomSheet);

        // change the state of the bottom sheet
//        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED

        // set hideable or not
        bottomSheetBehavior.setHideable(false);
    }


}

package com.silkysys.driver.app.deliverySheet.barcodeReader;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.vision.barcode.Barcode;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.silkysys.driver.R;
import com.silkysys.driver.app.utility.BaseActivity;

import java.util.List;
import java.util.Objects;

public class BarcodeReaderActivity extends BaseActivity implements BarcodeReaderFragment.BarcodeReaderListener {
    public static final int BARCODE_READER_ACTIVITY_REQUEST = 313;
    public static String KEY_CAPTURED_BARCODE = "key_captured_barcode";
    public static String KEY_CAPTURED_RAW_BARCODE = "key_captured_raw_barcode";
    private static final String KEY_AUTO_FOCUS = "key_auto_focus";
    private static final String KEY_USE_FLASH = "key_use_flash";
    private boolean autoFocus = false;
    private boolean useFlash = false;
    private BottomSheetBehavior bottomSheetBehavior;
    private FrameLayout bottomSheetLayout;
    private String type;
    public static String header;
    private BarcodeReaderFragment mBarcodeReaderFragment;
    private TextView typeTitle;
    private ImageView upAndDownBottomSheet;
    private Button actionButton;
    private EditText barcode;
     @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barcode_reader);
        upAndDownBottomSheet= findViewById(R.id.iv_hideShowBottomSheet);
        typeTitle = findViewById(R.id.tv_type);
        actionButton = findViewById(R.id.bt_startPick);
        barcode =    findViewById(R.id.et_barcode);
        bottomSheetLayout= findViewById(R.id.fl_bottomSheet);
        bottomSheetBehavior= BottomSheetBehavior.from(bottomSheetLayout);
        bottomSheetBehavior.setPeekHeight(200);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
         bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
             @Override
             public void onStateChanged(@NonNull View bottomSheet, int newState) {
             }
             @SuppressLint("UseCompatLoadingForDrawables")
             @Override
             public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                if (slideOffset>0){
                    upAndDownBottomSheet.setImageDrawable(getResources().getDrawable(R.drawable.ic_down));
                }else if(slideOffset==0) {
                    upAndDownBottomSheet.setImageDrawable(getResources().getDrawable(R.drawable.ic_up));
                }
             }
         });
        final Intent intent = getIntent();
        if (intent != null) {
            autoFocus = intent.getBooleanExtra(KEY_AUTO_FOCUS, false);
            useFlash = intent.getBooleanExtra(KEY_USE_FLASH, false);
            type = intent.getStringExtra("type");
        }
        if(type.equals("addDelivery")) {
             header = getString(R.string.add_delivery_sheet);
            typeTitle.setText(getString(R.string.add_code_manually));
            actionButton.setText(getString(R.string.add));
        }
        else{
             header = getString(R.string.scan_packages);
            typeTitle.setText(getString(R.string.add_code_manually));
            actionButton.setText(getString(R.string.add));
        }
//        else {
//             header = getString(R.string.scan_pin_location_code);
//            typeTitle.setText(getString(R.string.add_using_pin_location_code));
//            actionButton.setText(getString(R.string.add));
//        }
        actionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!Objects.requireNonNull(barcode.getText()).toString().isEmpty()) {
                    Intent intent = new Intent();
                    intent.putExtra(KEY_CAPTURED_BARCODE,barcode.getText().toString());
                    setResult(RESULT_OK, intent);
                    finish();
                }else
                    barcode.setError("Enter Barcode");
            }
        });
        mBarcodeReaderFragment = attachBarcodeReaderFragment();
//        if (getSupportActionBar() != null){
//            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//            getSupportActionBar().setTitle(getString(R.string.read_barcode));
//        }

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home){
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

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
        if (mBarcodeReaderFragment != null) {
            mBarcodeReaderFragment.pauseScanning();
        }
        if (barcode != null) {
            Intent intent = new Intent();
            intent.putExtra(KEY_CAPTURED_BARCODE, barcode);
            intent.putExtra(KEY_CAPTURED_RAW_BARCODE, barcode.rawValue);
            setResult(RESULT_OK, intent);
            finish();
        }
    }

    @Override
    public void onScannedMultiple(List<Barcode> barcodes) {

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
}

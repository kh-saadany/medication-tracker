package com.khsaadany.medtracker;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(BgActionSyncPlugin.class);
        super.onCreate(savedInstanceState);
    }
}

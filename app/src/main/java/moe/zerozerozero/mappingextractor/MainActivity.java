package moe.zerozerozero.mappingextractor;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class MainActivity extends Activity {

    private TextView statusText;
    private Button generateBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Simple UI programmatically
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);
        layout.setGravity(android.view.Gravity.CENTER);

        statusText = new TextView(this);
        statusText.setText("Ready to extract app mappings.");
        statusText.setTextSize(18);
        statusText.setGravity(android.view.Gravity.CENTER);
        layout.addView(statusText);

        generateBtn = new Button(this);
        generateBtn.setText("Generate mapping.txt");
        android.widget.LinearLayout.LayoutParams params = new android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT, 
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 50, 0, 0);
        generateBtn.setLayoutParams(params);
        
        generateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateMapping();
            }
        });
        layout.addView(generateBtn);

        setContentView(layout);
    }

    private void generateMapping() {
        PackageManager pm = getPackageManager();
        List<PackageInfo> packages = pm.getInstalledPackages(0);
        
        StringBuilder sb = new StringBuilder();
        int count = 0;

        for (PackageInfo packageInfo : packages) {
            // Only care about 3rd party apps (usually)
            if ((packageInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                String pkgName = packageInfo.packageName;
                String label = pm.getApplicationLabel(packageInfo.applicationInfo).toString();
                
                // Format for Magisk case statement
                sb.append("        ").append(pkgName).append(") echo \"").append(label).append("\" ;;\n");
                count++;
            }
        }

        saveToFile(sb.toString(), count);
    }

    private void saveToFile(String content, int count) {
        String fileName = "app_mapping_android.txt";
        // Save to public Downloads directory
        File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(path, fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(content.getBytes());
            fos.close();
            
            String msg = "Successfully saved " + count + " apps to:\n" + file.getAbsolutePath();
            statusText.setText(msg);
            Toast.makeText(this, "Export Done!", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            statusText.setText("Error saving file: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

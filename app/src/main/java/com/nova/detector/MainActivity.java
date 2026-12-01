package com.nova.detector;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.objects.ObjectDetection;
import com.google.mlkit.vision.objects.ObjectDetector;
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions;
import com.google.mlkit.vision.objects.DetectedObject;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 100;
    private ImageView imageView;
    private TextView resultView;
    private ObjectDetector detector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ObjectDetectorOptions options =
            new ObjectDetectorOptions.Builder()
                .setDetectorMode(ObjectDetectorOptions.SINGLE_IMAGE_MODE)
                .enableMultipleObjects()
                .enableClassification()
                .build();

        detector = ObjectDetection.getClient(options);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(0xFF101820);

        TextView title = new TextView(this);
        title.setText("NOVA ENEMY DETECTOR");
        title.setTextSize(24);
        title.setTextColor(0xFF00E5FF);
        layout.addView(title);

        Button chooseButton = new Button(this);
        chooseButton.setText("PILIH GAMBAR");
        layout.addView(chooseButton);

        imageView = new ImageView(this);
        imageView.setAdjustViewBounds(true);
        layout.addView(imageView);

        resultView = new TextView(this);
        resultView.setTextColor(0xFFFFFFFF);
        resultView.setTextSize(16);
        layout.addView(resultView);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);

        chooseButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            analyzeImage(data.getData());
        }
    }

    private void analyzeImage(Uri uri) {
        try {
            imageView.setImageURI(uri);
            resultView.setText("Menganalisis gambar...");

            InputImage image = InputImage.fromFilePath(this, uri);
            detector.process(image)
                .addOnSuccessListener(objects -> {
                    StringBuilder output = new StringBuilder();
                    output.append("Objek ditemukan: ")
                          .append(objects.size()).append("\n\n");

                    int number = 1;
                    for (DetectedObject object : objects) {
                        android.graphics.Rect box = object.getBoundingBox();
                        output.append("Objek ").append(number++).append("\n");
                        output.append("X: ").append(box.centerX()).append("\n");
                        output.append("Y: ").append(box.centerY()).append("\n");
                        output.append("Kotak: ").append(box.toShortString()).append("\n");

                        if (!object.getLabels().isEmpty()) {
                            output.append("Label: ")
                                .append(object.getLabels().get(0).getText()).append("\n");
                        } else {
                            output.append("Label: Tidak diketahui\n");
                        }
                        output.append("\n");
                    }

                    if (objects.isEmpty()) {
                        output.append("Tidak ada objek terdeteksi.");
                    }
                    resultView.setText(output.toString());
                })
                .addOnFailureListener(error ->
                    resultView.setText("Gagal: " + error.getMessage()));
        } catch (Exception error) {
            resultView.setText("Error: " + error.getMessage());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (detector != null) detector.close();
    }
}

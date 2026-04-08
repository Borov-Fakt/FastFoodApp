package com.example.fastfoodapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fastfoodapp.database.AppDatabase;
import com.example.fastfoodapp.database.ProductEntity;
import com.example.fastfoodapp.database.PromoEntity;

import java.util.ArrayList;
import java.util.List;

public class AddPromoActivity extends AppCompatActivity {

    private ImageView imgPromoPreview;
    private String selectedImageUri = "";
    private List<CheckBox> checkBoxes = new ArrayList<>();

    private ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        java.io.InputStream in = getContentResolver().openInputStream(uri);
                        java.io.File destDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
                        if (destDir != null && !destDir.exists()) destDir.mkdirs();
                        String fileName = "promo_" + System.currentTimeMillis() + ".png";
                        java.io.File destFile = new java.io.File(destDir, fileName);
                        java.io.OutputStream out = new java.io.FileOutputStream(destFile);
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                        in.close();
                        out.flush();
                        out.close();
                        selectedImageUri = "file://" + destFile.getAbsolutePath();
                        imgPromoPreview.setImageURI(android.net.Uri.parse(selectedImageUri));
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Ошибка загрузки фото", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_promo);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        imgPromoPreview = findViewById(R.id.imgPromoPreview);
        Button btnSelectPromoImage = findViewById(R.id.btnSelectPromoImage);
        EditText etPromoTitle = findViewById(R.id.etPromoTitle);
        LinearLayout llProductCheckboxes = findViewById(R.id.llProductCheckboxes);
        Button btnSavePromo = findViewById(R.id.btnSavePromo);

        btnSelectPromoImage.setOnClickListener(v -> mGetContent.launch("image/*"));

        List<ProductEntity> products = AppDatabase.getInstance(this).productDao().getAllProducts();
        for (ProductEntity p : products) {
            CheckBox cb = new CheckBox(this);
            cb.setText(p.title + " (" + p.price + " ₽)");
            cb.setTag(p.id);
            llProductCheckboxes.addView(cb);
            checkBoxes.add(cb);
        }

        btnSavePromo.setOnClickListener(v -> {
            String title = etPromoTitle.getText().toString().trim();
            if (title.isEmpty() || selectedImageUri.isEmpty()) {
                Toast.makeText(this, "Заполните название и выберите фото", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder selectedIds = new StringBuilder();
            for (CheckBox cb : checkBoxes) {
                if (cb.isChecked()) {
                    if (selectedIds.length() > 0) {
                        selectedIds.append(",");
                    }
                    selectedIds.append(cb.getTag().toString());
                }
            }

            PromoEntity promo = new PromoEntity();
            promo.title = title;
            promo.imageUri = selectedImageUri;
            promo.productIds = selectedIds.toString();

            AppDatabase.getInstance(this).promoDao().insert(promo);

            ProductEntity promoProduct = new ProductEntity();
            promoProduct.title = title;
            promoProduct.description = "Специальное предложение!";
            promoProduct.price = 0.0;
            promoProduct.category = "Акции";
            promoProduct.imageUri = selectedImageUri;
            AppDatabase.getInstance(this).productDao().insert(promoProduct);

            Toast.makeText(this, "Акция успешно создана!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}

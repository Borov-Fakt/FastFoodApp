package com.example.fastfoodapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.fastfoodapp.database.AppDatabase;
import com.example.fastfoodapp.database.ProductEntity;

public class AddProductActivity extends AppCompatActivity {

    private ImageView imgPreview;
    private String selectedImageUri = "";

    private ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        java.io.InputStream in = getContentResolver().openInputStream(uri);
                        java.io.File destDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
                        if (destDir != null && !destDir.exists()) destDir.mkdirs();
                        String fileName = "prod_" + System.currentTimeMillis() + ".png";
                        java.io.File destFile = new java.io.File(destDir, fileName);
                        java.io.OutputStream out = new java.io.FileOutputStream(destFile);
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
                        in.close();
                        out.flush();
                        out.close();
                        selectedImageUri = "file://" + destFile.getAbsolutePath();
                        imgPreview.setImageURI(android.net.Uri.parse(selectedImageUri));
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Ошибка загрузки фото", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        EditText etTitle = findViewById(R.id.etProdTitle);
        EditText etDesc = findViewById(R.id.etProdDesc);
        EditText etPrice = findViewById(R.id.etProdPrice);
        
        android.widget.Spinner spinnerCat = findViewById(R.id.spinnerCategory);
        String[] categories = {"Новинки", "Акции", "Бургеры", "Напитки", "Картофель и снеки", "Десерты", "Соусы"};
        android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCat.setAdapter(adapter);
        
        Button btnSelectImage = findViewById(R.id.btnSelectImage);
        Button btnSaveProduct = findViewById(R.id.btnSaveProduct);
        imgPreview = findViewById(R.id.imgPreview);

        btnSelectImage.setOnClickListener(v -> mGetContent.launch("image/*"));

        int editProductId = getIntent().getIntExtra("EDIT_PRODUCT_ID", -1);
        final boolean isEditMode = editProductId != -1;
        final ProductEntity[] editingProduct = {null};
        
        if (isEditMode) {
            editingProduct[0] = AppDatabase.getInstance(this).productDao().getProductById(editProductId);
            if (editingProduct[0] != null) {
                etTitle.setText(editingProduct[0].title);
                etDesc.setText(editingProduct[0].description);
                etPrice.setText(String.valueOf(editingProduct[0].price));
                
                String cat = editingProduct[0].category;
                for (int i=0; i<categories.length; i++) {
                    if (categories[i].equals(cat)) {
                        spinnerCat.setSelection(i);
                        break;
                    }
                }
                
                selectedImageUri = editingProduct[0].imageUri;
                if (selectedImageUri != null && !selectedImageUri.isEmpty()) {
                    imgPreview.setImageURI(android.net.Uri.parse(selectedImageUri));
                }
                btnSaveProduct.setText("Обновить товар");
            }
        }

        btnSaveProduct.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String cat = spinnerCat.getSelectedItem().toString();

            if (title.isEmpty() || priceStr.isEmpty() || selectedImageUri.isEmpty()) {
                Toast.makeText(this, "Заполните Название, Цену и выберите Фото", Toast.LENGTH_SHORT).show();
                return;
            }

            ProductEntity product = isEditMode && editingProduct[0] != null ? editingProduct[0] : new ProductEntity();
            product.title = title;
            product.description = desc;
            product.price = Double.parseDouble(priceStr);
            product.category = cat.isEmpty() ? "Новинки" : cat;
            product.imageUri = selectedImageUri;

            if (isEditMode) {
                AppDatabase.getInstance(this).productDao().update(product);
                Toast.makeText(this, "Товар успешно обновлен!", Toast.LENGTH_SHORT).show();
            } else {
                AppDatabase.getInstance(this).productDao().insert(product);
                Toast.makeText(this, "Товар добавлен в каталог!", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }
}

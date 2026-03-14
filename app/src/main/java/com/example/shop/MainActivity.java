package com.example.shop;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private Button buttonAddCar;
    private List<Car> carList;
    private CarAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listView);
        buttonAddCar = findViewById(R.id.buttonAddCar);
        carList = new ArrayList<>();

        // Инициализация списка с примерами автомобилей
        initializeCarList();

        // Настройка адаптера
        adapter = new CarAdapter();
        listView.setAdapter(adapter);

        buttonAddCar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddCarDialog();
            }
        });
    }

    private void initializeCarList() {
        carList.add(new Car(2, "BMW X6", "Премиальный внедорожник, 3.0L, полный привод", R.drawable.icon, 2, 7500000));
        carList.add(new Car(3, "Mazda EZ-6", "Гибрид заднеприводный", R.drawable.icon, 1, 4900000));
        carList.add(new Car(4, "BMW M5 F90", "Спортивный седан, 5 мест", R.drawable.icon, 2, 9000000));
    }

    private void updateCarQuantity(Car car, int newQuantity) {
        int index = carList.indexOf(car);
        if (index != -1 && newQuantity >= 0) {
            car.setQuantity(newQuantity);
            View view = listView.getChildAt(index - listView.getFirstVisiblePosition());
            if (view != null) {
                TextView textQuantity = view.findViewById(R.id.textQuantity);
                textQuantity.setText("Количество: " + newQuantity);
            }
            Toast.makeText(this,
                    "Количество " + car.getName() + " обновлено: " + newQuantity,
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteCar(final Car car) {
        new AlertDialog.Builder(this)
                .setTitle("Удаление автомобиля")
                .setMessage("Вы уверены, что хотите удалить " + car.getName() + "?")
                .setPositiveButton("Да", (dialog, which) -> {
                    carList.remove(car);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this,
                            car.getName() + " удален",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Нет", null)
                .show();
    }

    private void showAddCarDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog, null);
        EditText editTextName = dialogView.findViewById(R.id.editTextName);
        EditText editTextDescription = dialogView.findViewById(R.id.editTextDescription);
        EditText editTextPrice = dialogView.findViewById(R.id.editTextPrice);
        EditText editTextQuantity = dialogView.findViewById(R.id.editTextQuantity);
        Button buttonAdd = dialogView.findViewById(R.id.buttonAdd);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Добавить новый автомобиль")
                .setView(dialogView)
                .create();

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editTextName.getText().toString();
                String description = editTextDescription.getText().toString();
                double price = 0.0;
                int quantity = 0;

                try {
                    price = Double.parseDouble(editTextPrice.getText().toString());
                } catch (NumberFormatException e) {
                    // Используем значение по умолчанию
                }

                try {
                    quantity = Integer.parseInt(editTextQuantity.getText().toString());
                } catch (NumberFormatException e) {
                    // Используем значение по умолчанию
                }

                if (!name.isEmpty() && !description.isEmpty()) {
                    addNewCar(name, description, price, quantity);
                    dialog.dismiss();
                } else {
                    Toast.makeText(MainActivity.this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                }
            }
        });

        dialog.show();
    }

    private void addNewCar(String name, String description, double price, int quantity) {
        int maxId = 0;
        for (Car car : carList) {
            if (car.getId() > maxId) {
                maxId = car.getId();
            }
        }
        int newId = maxId + 1;

        Car newCar = new Car(newId, name, description, R.drawable.icon, quantity, price);

        carList.add(newCar);
        adapter.notifyDataSetChanged();

        Toast.makeText(this,
                name + " добавлен в каталог",
                Toast.LENGTH_SHORT).show();
    }

    // Внутренний класс Car
    public static class Car {
        private int id;
        private String name;
        private String description;
        private int imageResource;
        private int quantity;
        private double price;

        public Car(int id, String name, String description, int imageResource, int quantity, double price) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.imageResource = imageResource;
            this.quantity = quantity;
            this.price = price;
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public int getImageResource() { return imageResource; }
        public void setImageResource(int imageResource) { this.imageResource = imageResource; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }

    // Внутренний класс адаптера
    private class CarAdapter extends ArrayAdapter<Car> {

        public CarAdapter() {
            super(MainActivity.this, R.layout.item_car, carList);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = getLayoutInflater().inflate(R.layout.item_car, parent, false);
            }

            Car car = getItem(position);

            ImageView imageView = convertView.findViewById(R.id.imageView);
            TextView textName = convertView.findViewById(R.id.textName);
            TextView textDescription = convertView.findViewById(R.id.textDescription);
            TextView textPrice = convertView.findViewById(R.id.textPrice);
            TextView textQuantity = convertView.findViewById(R.id.textQuantity);
            Button buttonDecrease = convertView.findViewById(R.id.buttonDecrease);
            Button buttonIncrease = convertView.findViewById(R.id.buttonIncrease);
            Button buttonDelete = convertView.findViewById(R.id.buttonDelete);

            // Устанавливаем значения
            imageView.setImageResource(car.getImageResource());
            textName.setText(car.getName());
            textDescription.setText(car.getDescription());
            textPrice.setText(String.format("Цена: %.0f ₽", car.getPrice()));
            textQuantity.setText("Количество: " + car.getQuantity());

            // Обработчики кнопок
            buttonDecrease.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (car.getQuantity() > 0) {
                        car.setQuantity(car.getQuantity() - 1);
                        textQuantity.setText("Количество: " + car.getQuantity());
                        Toast.makeText(MainActivity.this, "Количество " + car.getName() + " уменьшено", Toast.LENGTH_SHORT).show();
                    }
                }
            });

            buttonIncrease.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    car.setQuantity(car.getQuantity() + 1);
                    textQuantity.setText("Количество: " + car.getQuantity());
                    Toast.makeText(MainActivity.this, "Количество " + car.getName() + " увеличено", Toast.LENGTH_SHORT).show();
                }
            });

            buttonDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteCar(car);
                }
            });

            return convertView;
        }
    }
}
package com.example.kanaevad_02_02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Второй экран — выбор единиц информации и конвертация.
 * 1 Килобайт = 1024 Байта, 1 Мегабайт = 1024 Килобайта и т.д.
 */
public class SecondActivity extends AppCompatActivity {

    /** Коэффициенты перевода в байты. */
    private static final double[] BYTES_IN_UNIT = {
            1d,                    // Байт
            1024d,                 // Килобайт
            1024d * 1024d,         // Мегабайт
            1024d * 1024d * 1024d  // Гигабайт
    };

    private EditText etNumber;
    private EditText etResult;
    private Spinner spFrom;
    private Spinner spTo;

    private String[] units;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        etNumber = findViewById(R.id.etNumber);
        etResult = findViewById(R.id.etResult);
        spFrom = findViewById(R.id.spFrom);
        spTo = findViewById(R.id.spTo);
        Button btnCalculate = findViewById(R.id.btnCalculate);

        units = getResources().getStringArray(R.array.units);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, units);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);

        spFrom.setAdapter(adapter);
        spTo.setAdapter(adapter);
        // По умолчанию: из байтов в килобайты.
        spFrom.setSelection(0);
        spTo.setSelection(1);

        btnCalculate.setOnClickListener(v -> calculate());
    }

    /** Обработчик кнопки «Вычислить». */
    private void calculate() {
        String rawValue = etNumber.getText().toString().trim().replace(',', '.');

        if (rawValue.isEmpty()) {
            Toast.makeText(this, R.string.enter_number, Toast.LENGTH_SHORT).show();
            return;
        }

        double value;
        try {
            value = Double.parseDouble(rawValue);
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (Double.isNaN(value) || Double.isInfinite(value)) {
            Toast.makeText(this, R.string.invalid_number, Toast.LENGTH_SHORT).show();
            return;
        }

        int fromIndex = spFrom.getSelectedItemPosition();
        int toIndex = spTo.getSelectedItemPosition();

        // Переводим в байты, затем — в нужную единицу.
        double result = value * BYTES_IN_UNIT[fromIndex] / BYTES_IN_UNIT[toIndex];

        String sourceValueText = formatValue(value);
        String resultValueText = formatValue(result);

        // Показываем результат и на этом экране.
        etResult.setText(resultValueText + " " + units[toIndex]);

        // Передаём данные о конвертации на третий экран.
        Intent intent = new Intent(this, ThirdActivity.class);
        intent.putExtra(ThirdActivity.EXTRA_SOURCE_VALUE, sourceValueText);
        intent.putExtra(ThirdActivity.EXTRA_SOURCE_UNIT, units[fromIndex]);
        intent.putExtra(ThirdActivity.EXTRA_RESULT_VALUE, resultValueText);
        intent.putExtra(ThirdActivity.EXTRA_RESULT_UNIT, units[toIndex]);
        startActivity(intent);
    }

    /**
     * Форматирует число: до 6 знаков после запятой, без лишних нулей.
     * В качестве десятичного разделителя используется запятая.
     */
    private String formatValue(double value) {
        if (value == 0d) {
            return "0";
        }

        BigDecimal decimal = BigDecimal.valueOf(value)
                .setScale(6, RoundingMode.HALF_UP)
                .stripTrailingZeros();

        if (decimal.signum() == 0) {
            return "0";
        }

        String text = decimal.toPlainString();
        if (text.contains(".")) {
            text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return text.replace('.', ',');
    }
}

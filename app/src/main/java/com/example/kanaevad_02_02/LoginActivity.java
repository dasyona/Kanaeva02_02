package com.example.kanaevad_02_02;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Первый экран — регистрация/вход пользователя.
 *
 * Логика кнопки «Начать»:
 *  - пустые поля  -> диалог «Введите логин и пароль»;
 *  - первый вход  -> логин и пароль сохраняются в SharedPreferences;
 *  - повторный вход -> значения сверяются с сохранёнными.
 */
public class LoginActivity extends AppCompatActivity {

    /** Имя файла SharedPreferences. */
    public static final String PREFS_NAME = "auth_prefs";
    /** Ключ для сохранённого логина. */
    public static final String KEY_LOGIN = "saved_login";
    /** Ключ для сохранённого пароля. */
    public static final String KEY_PASSWORD = "saved_password";

    private EditText etLogin;
    private EditText etPassword;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        Button btnStart = findViewById(R.id.btnStart);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        btnStart.setOnClickListener(v -> onStartClicked());
    }

    /** Обработчик нажатия кнопки «Начать». */
    private void onStartClicked() {
        String login = etLogin.getText().toString().trim();
        String password = etPassword.getText().toString();

        // 1. Поля не должны быть пустыми.
        if (TextUtils.isEmpty(login) || TextUtils.isEmpty(password)) {
            showMessage(R.string.enter_login_password);
            return;
        }

        String savedLogin = preferences.getString(KEY_LOGIN, null);
        String savedPassword = preferences.getString(KEY_PASSWORD, null);

        // 2. Первый вход: запоминаем логин и пароль.
        if (savedLogin == null || savedPassword == null) {
            preferences.edit()
                    .putString(KEY_LOGIN, login)
                    .putString(KEY_PASSWORD, password)
                    .apply();
            openSecondActivity();
            return;
        }

        // 3. Повторный вход: проверяем совпадение с сохранёнными данными.
        if (login.equals(savedLogin) && password.equals(savedPassword)) {
            openSecondActivity();
        } else {
            showMessage(R.string.wrong_credentials);
        }
    }

    /** Показывает всплывающее сообщение с кнопкой OK. */
    private void showMessage(int messageResId) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.error_title)
                .setMessage(messageResId)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    /** Переход на второй экран «Выбор единиц информации». */
    private void openSecondActivity() {
        startActivity(new Intent(this, SecondActivity.class));
    }
}

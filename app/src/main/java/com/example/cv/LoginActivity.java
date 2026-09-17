package com.example.cv;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private enum ScreenState {
        WELCOME, LOGIN, REGISTER
    }

    private ScreenState currentState = ScreenState.WELCOME;

    private LinearLayout welcomeCard;
    private LinearLayout loginCard;
    private LinearLayout registerCard;

    private Button btnWelcomeLogin;
    private Button btnWelcomeRegister;

    private TextView btnBackFromLogin;
    private TextView btnBackFromRegister;

    private TextView switchToRegisterFromLogin;
    private TextView switchToLoginFromRegister;

    private EditText etRegisterEmail;
    private EditText etRegisterPassword;
    private EditText etRegisterConfirmPassword;

    private EditText etLoginEmail;
    private EditText etLoginPassword;

    private TextView tvRegisterError;
    private TextView tvLoginError;

    private LinearLayout registerSuccess;

    private Button btnRegister;
    private Button btnLogin;

    private SharedPreferences preferences;

    private static final String PREFS_NAME = "FakeAuth";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REGISTERED = "registered";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.login);

        initializeViews();

        preferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        setupListeners();

        // Обработка кнопки "Назад" на устройстве
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (currentState != ScreenState.WELCOME) {
                    transitionTo(ScreenState.WELCOME);
                } else {
                    finish();
                }
            }
        });

        // Открываем стартовую страницу (WELCOME)
        showWelcomeScreen();
    }

    private void initializeViews() {
        welcomeCard = findViewById(R.id.welcomeCard);
        loginCard = findViewById(R.id.loginCard);
        registerCard = findViewById(R.id.registerCard);

        btnWelcomeLogin = findViewById(R.id.btnWelcomeLogin);
        btnWelcomeRegister = findViewById(R.id.btnWelcomeRegister);

        btnBackFromLogin = findViewById(R.id.btnBackFromLogin);
        btnBackFromRegister = findViewById(R.id.btnBackFromRegister);

        switchToRegisterFromLogin = findViewById(R.id.switchToRegisterFromLogin);
        switchToLoginFromRegister = findViewById(R.id.switchToLoginFromRegister);

        etRegisterEmail = findViewById(R.id.etRegisterEmail);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        etRegisterConfirmPassword = findViewById(R.id.etRegisterConfirmPassword);

        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);

        tvRegisterError = findViewById(R.id.tvRegisterError);
        tvLoginError = findViewById(R.id.tvLoginError);

        registerSuccess = findViewById(R.id.registerSuccess);

        btnRegister = findViewById(R.id.btnRegister);
        btnLogin = findViewById(R.id.btnLogin);
    }

    private void setupListeners() {
        // Переходы со стартового экрана
        btnWelcomeLogin.setOnClickListener(v -> transitionTo(ScreenState.LOGIN));
        btnWelcomeRegister.setOnClickListener(v -> transitionTo(ScreenState.REGISTER));

        // Кнопки назад на стартовый экран
        btnBackFromLogin.setOnClickListener(v -> transitionTo(ScreenState.WELCOME));
        btnBackFromRegister.setOnClickListener(v -> transitionTo(ScreenState.WELCOME));

        // Прямое переключение между входом и регистрацией
        switchToRegisterFromLogin.setOnClickListener(v -> transitionTo(ScreenState.REGISTER));
        switchToLoginFromRegister.setOnClickListener(v -> transitionTo(ScreenState.LOGIN));

        // Основные действия
        btnRegister.setOnClickListener(v -> registerUser());
        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void showWelcomeScreen() {
        currentState = ScreenState.WELCOME;
        welcomeCard.setVisibility(View.VISIBLE);
        loginCard.setVisibility(View.GONE);
        registerCard.setVisibility(View.GONE);
        hideRegisterError();
        hideLoginError();
    }

    // ==========================================
    // АНИМАЦИИ И ПЕРЕХОДЫ
    // ==========================================

    private void transitionTo(ScreenState targetState) {
        if (currentState == targetState) return;

        View outgoingCard = getCardView(currentState);
        View incomingCard = getCardView(targetState);

        currentState = targetState;

        hideRegisterError();
        hideLoginError();

        if (outgoingCard == null || incomingCard == null) return;

        // Определяем направление анимации
        boolean isForward = (targetState != ScreenState.WELCOME);
        float exitRotation = isForward ? -90f : 90f;
        float enterRotation = isForward ? 90f : -90f;

        // Поворот и исчезновение текущей карточки
        outgoingCard.animate()
                .rotationY(exitRotation)
                .alpha(0f)
                .setDuration(220)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .withEndAction(() -> {
                    outgoingCard.setVisibility(View.GONE);
                    outgoingCard.setRotationY(0f);
                    outgoingCard.setAlpha(1f);

                    // Подготовка появляющейся карточки
                    incomingCard.setRotationY(enterRotation);
                    incomingCard.setAlpha(0f);
                    incomingCard.setVisibility(View.VISIBLE);

                    // Поворот и появление новой карточки
                    incomingCard.animate()
                            .rotationY(0f)
                            .alpha(1f)
                            .setDuration(220)
                            .setInterpolator(new AccelerateDecelerateInterpolator())
                            .start();
                })
                .start();
    }

    private View getCardView(ScreenState state) {
        switch (state) {
            case WELCOME:
                return welcomeCard;
            case LOGIN:
                return loginCard;
            case REGISTER:
                return registerCard;
            default:
                return null;
        }
    }

    // ==========================================
    // РЕГИСТРАЦИЯ
    // ==========================================

    private void registerUser() {
        String email = etRegisterEmail.getText().toString().trim();
        String password = etRegisterPassword.getText().toString();
        String confirmPassword = etRegisterConfirmPassword.getText().toString();

        hideRegisterError();

        // Проверка email
        if (!isEmailValid(email)) {
            showRegisterError("Adresa de e-mail este invalidă.");
            return;
        }

        // Проверка пароля
        if (!isPasswordValid(password)) {
            showRegisterError("Parola trebuie să aibă cel puțin 8 caractere, litere mari, mici și cifre.");
            return;
        }

        // Проверка совпадения
        if (!password.equals(confirmPassword)) {
            showRegisterError("Parolele nu coincid.");
            return;
        }

        // Сохраняем пользователя
        preferences.edit()
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .putBoolean(KEY_REGISTERED, true)
                .apply();

        // Показываем успех
        registerSuccess.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        // Переходим к экрану входа
        registerCard.postDelayed(() -> {
            etLoginEmail.setText(email);
            etLoginPassword.setText(password);

            registerSuccess.setVisibility(View.GONE);
            btnRegister.setEnabled(true);

            transitionTo(ScreenState.LOGIN);
        }, 1500);
    }

    // ==========================================
    // ВХОД
    // ==========================================

    private void loginUser() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString();

        hideLoginError();

        boolean isRegistered = preferences.getBoolean(KEY_REGISTERED, false);
        String savedEmail = preferences.getString(KEY_EMAIL, "");
        String savedPassword = preferences.getString(KEY_PASSWORD, "");

        if (!isRegistered) {
            showLoginError("Nu există niciun cont înregistrat.");
            return;
        }

        if (!email.equals(savedEmail) || !password.equals(savedPassword)) {
            showLoginError("E-mail sau parolă incorectă.");
            return;
        }

        // Переход на MainActivity
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    // ==========================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ==========================================

    private boolean isEmailValid(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isPasswordValid(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
        }

        return hasUpper && hasLower && hasDigit;
    }

    private void showRegisterError(String message) {
        tvRegisterError.setText(message);
        tvRegisterError.setVisibility(View.VISIBLE);
    }

    private void hideRegisterError() {
        tvRegisterError.setVisibility(View.GONE);
    }

    private void showLoginError(String message) {
        tvLoginError.setText(message);
        tvLoginError.setVisibility(View.VISIBLE);
    }

    private void hideLoginError() {
        tvLoginError.setVisibility(View.GONE);
    }
}

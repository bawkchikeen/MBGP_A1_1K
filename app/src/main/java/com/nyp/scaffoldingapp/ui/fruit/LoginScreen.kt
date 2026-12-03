package com.nyp.scaffoldingapp.ui.login

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------- Validation (plain functions, easy to test) ----------

/** Returns an error message, or null if the email is valid. */
internal fun validateEmail(email: String): String? {
    val trimmed = email.trim()
    return when {
        trimmed.isBlank() -> "Email is required"
        !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> "Enter a valid email address"
        !trimmed.endsWith(".com", ignoreCase = true) -> "Email must end with .com"
        else -> null
    }
}

/** Returns an error message, or null if the password is valid. */
internal fun validatePassword(password: String): String? = when {
    password.isEmpty() -> "Password is required"
    password.length < 6 -> "Password must be at least 6 characters"
    else -> null
}

// ---------- Screen ----------

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    // Only show an error once the user has left the field or tried to submit.
    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var passwordTouched by rememberSaveable { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var loginSuccess by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val emailError = validateEmail(email)
    val passwordError = validatePassword(password)

    fun submit() {
        emailTouched = true
        passwordTouched = true
        loginSuccess = false
        if (emailError != null || passwordError != null || isLoading) return

        // Fake login: wait a moment, then accept any valid email/password.
        scope.launch {
            isLoading = true
            delay(1000)
            isLoading = false
            loginSuccess = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🍎", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "FruitLetter",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Sign up to the fruitiest newsletter",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; loginSuccess = false },
            label = { Text("Email") },
            singleLine = true,
            isError = emailTouched && emailError != null,
            supportingText = {
                if (emailTouched && emailError != null) Text(emailError)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                // Mark as touched when focus leaves the field after being focused.
                .onFocusChanged { if (!it.isFocused && email.isNotEmpty()) emailTouched = true }
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; loginSuccess = false },
            label = { Text("Password") },
            singleLine = true,
            isError = passwordTouched && passwordError != null,
            supportingText = {
                if (passwordTouched && passwordError != null) Text(passwordError)
            },
            visualTransformation =
                if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Hide" else "Show")
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (!it.isFocused && password.isNotEmpty()) passwordTouched = true }
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = ::submit,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Sign up")
            }
        }

        if (loginSuccess) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Sign up successful! Welcome, ${email.trim()}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
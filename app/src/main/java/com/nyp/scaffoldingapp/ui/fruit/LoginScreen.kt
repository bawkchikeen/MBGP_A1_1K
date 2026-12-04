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
import com.nyp.scaffoldingapp.data.FruitApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException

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
    password.length < 8 -> "Password must be at least 8 characters"
    else -> null
}

/** Returns an error message, or null if the username is valid. */
internal fun validateUsername(username: String): String? {
    val trimmed = username.trim()
    return when {
        trimmed.isEmpty() -> "Username is required"
        trimmed.length < 5 -> "Username must be at least 5 characters"
        trimmed.length > 20 -> "Username must be 20 characters or fewer"
        !trimmed.all { it.isLetterOrDigit() || it == '_' } ->
            "Use only letters, numbers and underscores"
        else -> null
    }
}

// ---------- Screen ----------

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var username by rememberSaveable { mutableStateOf("") }

    // Only show an error once the user has left the field or tried to submit.
    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var passwordTouched by rememberSaveable { mutableStateOf(false) }
    var usernameTouched by rememberSaveable { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var signUpSuccess by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val emailError = validateEmail(email)
    val passwordError = validatePassword(password)
    val usernameError = validateUsername(username)

    fun clearResult() {
        signUpSuccess = false
        errorMessage = null
    }

    fun submit() {
        usernameTouched = true
        emailTouched = true
        passwordTouched = true
        clearResult()
        if (usernameError != null || emailError != null || passwordError != null || isLoading) return

        scope.launch {
            isLoading = true
            try {
                FruitApi.submitSignUp(username.trim(), email.trim(), password)
                signUpSuccess = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: SocketTimeoutException) {
                errorMessage = "The server took too long to answer. Try again."
            } catch (e: Exception) {
                errorMessage = "Sign up failed. Check your connection."
            } finally {
                isLoading = false
            }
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
            "FruitIn",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Pre-register for the fruitiest social media platform",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; clearResult() },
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
                .onFocusChanged { if (!it.isFocused && email.isNotEmpty()) emailTouched = true }
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it; clearResult() },
            label = { Text("Username") },
            singleLine = true,
            isError = usernameTouched && usernameError != null,
            supportingText = {
                if (usernameTouched && usernameError != null) Text(usernameError)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { if (!it.isFocused && username.isNotEmpty()) usernameTouched = true }
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it; clearResult() },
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

        if (signUpSuccess) {
            Spacer(Modifier.height(16.dp))
            Text(
                "Sign up successful! Welcome, ${username.trim()}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }

        errorMessage?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}
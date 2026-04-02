package com.buildingdecc.BuildDecisions.ui.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildingdecc.BuildDecisions.ui.screens.*
import com.buildingdecc.BuildDecisions.ui.theme.BDColors
import com.buildingdecc.BuildDecisions.viewmodel.MainViewModel

// ─── Sign Up Screen ───────────────────────────────────────────────────────────
@Composable
fun SignUpScreen(viewModel: MainViewModel, onSuccess: () -> Unit, onLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val authResult by viewModel.authResult.collectAsStateWithLifecycle()

    LaunchedEffect(authResult) {
        authResult?.let { result ->
            isLoading = false
            if (result.isSuccess) {
                viewModel.clearAuthResult()
                onSuccess()
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Error"
                if (msg.contains("Email")) emailError = msg else emailError = msg
            }
        }
    }

    fun validate(): Boolean {
        var valid = true
        if (name.isBlank()) { nameError = "Name is required"; valid = false } else nameError = ""
        if (email.isBlank()) { emailError = "Email is required"; valid = false }
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { emailError = "Invalid email"; valid = false }
        else emailError = ""
        if (password.length < 6) { passwordError = "Min 6 characters"; valid = false } else passwordError = ""
        return valid
    }

    Box(modifier = Modifier.fillMaxSize().background(BDColors.Background)) {
        // Top accent
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp)
                .background(BDColors.GradientPrimary)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(Modifier.height(40.dp))

            Text("Create Account", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Start planning your renovation", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f))

            Spacer(Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    BDTextField(name, { name = it; nameError = "" }, "Full Name", leadingIcon = Icons.Default.Person, isError = nameError.isNotEmpty(), errorMessage = nameError)
                    BDTextField(email, { email = it; emailError = "" }, "Email Address", leadingIcon = Icons.Default.Email, keyboardType = androidx.compose.ui.text.input.KeyboardType.Email, isError = emailError.isNotEmpty(), errorMessage = emailError)
                    BDTextField(password, { password = it; passwordError = "" }, "Password", leadingIcon = Icons.Default.Lock, isPassword = true, isError = passwordError.isNotEmpty(), errorMessage = passwordError)

                    Spacer(Modifier.height(4.dp))

                    BDButton(
                        "Create Account", onClick = {
                            if (validate()) { isLoading = true; viewModel.register(name.trim(), email.trim(), password) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isLoading = isLoading
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Already have an account? ", color = BDColors.OnSurfaceVariant)
                Text("Log In", color = BDColors.Primary, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onLogin))
            }
        }
    }
}

// ─── Login Screen ─────────────────────────────────────────────────────────────
@Composable
fun LoginScreen(viewModel: MainViewModel, onSuccess: () -> Unit, onSignUp: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val authResult by viewModel.authResult.collectAsStateWithLifecycle()

    LaunchedEffect(authResult) {
        authResult?.let { result ->
            isLoading = false
            if (result.isSuccess) {
                viewModel.clearAuthResult()
                onSuccess()
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Error"
                if (msg.contains("not found")) emailError = msg
                else if (msg.contains("password") || msg.contains("Incorrect")) passwordError = msg
                else emailError = msg
            }
        }
    }

    fun validate(): Boolean {
        var valid = true
        if (email.isBlank()) { emailError = "Email is required"; valid = false } else emailError = ""
        if (password.isBlank()) { passwordError = "Password is required"; valid = false } else passwordError = ""
        return valid
    }

    Box(modifier = Modifier.fillMaxSize().background(BDColors.Background)) {
        Box(modifier = Modifier.fillMaxWidth().height(220.dp).background(BDColors.GradientPrimary))

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Spacer(Modifier.height(50.dp))
            Text("Welcome Back", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Log in to your account", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f))

            Spacer(Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BDColors.Surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    BDTextField(email, { email = it; emailError = "" }, "Email Address", leadingIcon = Icons.Default.Email, keyboardType = androidx.compose.ui.text.input.KeyboardType.Email, isError = emailError.isNotEmpty(), errorMessage = emailError)
                    BDTextField(password, { password = it; passwordError = "" }, "Password", leadingIcon = Icons.Default.Lock, isPassword = true, isError = passwordError.isNotEmpty(), errorMessage = passwordError)

                    Spacer(Modifier.height(4.dp))

                    BDButton(
                        "Log In",
                        onClick = {
                            if (validate()) { isLoading = true; viewModel.login(email.trim(), password) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        isLoading = isLoading
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Don't have an account? ", color = BDColors.OnSurfaceVariant)
                Text("Sign Up", color = BDColors.Primary, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onSignUp))
            }
        }
    }
}

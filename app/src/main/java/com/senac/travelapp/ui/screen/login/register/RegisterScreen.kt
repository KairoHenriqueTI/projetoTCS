package com.senac.travelapp.ui.screen.login.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.senac.travelapp.ui.theme.Gold

// Exibe a tela de cadastro de novo usuario.
@Composable
fun RegisterScreen(
    navController: NavController,
    registerViewModel: RegisterViewModel = viewModel()
) {
    val uiState by registerViewModel.uiState.collectAsState()
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    if (uiState.success) {
        LaunchedEffect(Unit) { navController.popBackStack() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF050509),
                    Color(0xFF10101A),
                    Color(0xFF181828)
                )))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "👤", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Criar Conta",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Preencha os dados abaixo",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.name,
                        onValueChange = { registerViewModel.onNameChange(it) },
                        label = { Text("Nome", color = Color.White.copy(alpha = 0.8f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        colors = inputColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.email,
                        onValueChange = { registerViewModel.onEmailChange(it) },
                        label = { Text("E-mail", color = Color.White.copy(alpha = 0.8f)) },
                        placeholder = { Text("seuemail@exemplo.com", color = Color.White.copy(alpha = 0.35f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = inputColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.phone,
                        onValueChange = { registerViewModel.onPhoneChange(it) },
                        label = { Text("Telefone", color = Color.White.copy(alpha = 0.8f)) },
                        placeholder = { Text("11999999999", color = Color.White.copy(alpha = 0.35f)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = inputColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    listOf(
                        Triple(uiState.password, { v: String -> registerViewModel.onPasswordChange(v) }, "Senha") to (passwordVisible to { passwordVisible = !passwordVisible }),
                        Triple(uiState.confirmPassword, { v: String -> registerViewModel.onConfirmPasswordChange(v) }, "Confirmar Senha") to (confirmPasswordVisible to { confirmPasswordVisible = !confirmPasswordVisible })
                    ).forEach { (field, visState) ->
                        val (value, onChange, label) = field
                        val (visible, toggle) = visState
                        OutlinedTextField(
                            value = value,
                            onValueChange = onChange,
                            label = { Text(label, color = Color.White.copy(alpha = 0.8f)) },
                            singleLine = true,
                            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = toggle) {
                                    Icon(
                                        imageVector = if (visible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Gold,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                cursorColor = Gold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (uiState.errorMessage.isNotEmpty()) {
                        Text(text = uiState.errorMessage, color = Color(0xFFFF6B6B), fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(Gold, Color(0xFF7C6DF2)))),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = { registerViewModel.register() },
                    modifier = Modifier.fillMaxSize(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF050509))
                    } else {
                        Text("Cadastrar", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF050509))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = { navController.popBackStack() }) {
                Text("Já tenho conta", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
        }
    }
}

// Executa a acao principal de inputColors.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun inputColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Gold,
    unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
    cursorColor = Gold
)

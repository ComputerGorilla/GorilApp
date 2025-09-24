package com.example.gorilapp.features.passwordmanager

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gorilapp.R
import com.example.gorilapp.features.passwordmanager.data.PasswordData
import com.example.gorilapp.features.theme.GorilAppTheme
import kotlinx.coroutines.launch

class PasswordManagerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GorilAppTheme {
                PasswordManagerScreen(
                    { finish() },
                )
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordManagerScreen(
    onBackClick: () -> Unit,
    viewModel: PasswordManagerViewModel = viewModel(
        factory = PasswordManagerViewModelFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedPlatform by viewModel.selectedPlatform.collectAsState()
    val generatedPassword by viewModel.generatedPassword.collectAsState()
    var showPasswordDialog by remember { mutableStateOf(true) }
    var passwordInput by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { error("You shall not pass") },
            title = { Text("Ingresar Contraseña") },
            text = {
                Column {
                    Text("Ingresa la contraseña para acceder al gestor.")
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Contraseña") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passwordInput == "gorila") {
                            showPasswordDialog = false
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Contraseña incorrecta")
                            }
                        }
                    }
                ) {
                    Text("Acceder")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestor de Contraseñas") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver atrás"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Selecciona una red social para ver o guardar tu contraseña",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            SocialMediaIconsRow(viewModel)

            Spacer(modifier = Modifier.height(32.dp))

            selectedPlatform?.let { platform ->
                val passwordData = when (platform) {
                    "linkedin" -> uiState?.linkedin?.lastOrNull()
                    "facebook" -> uiState?.facebook?.lastOrNull()
                    "instagram" -> uiState?.instagram?.lastOrNull()
                    else -> null
                }
                PasswordDetailView(
                    platform = platform,
                    passwordData = passwordData,
                    onSaveClick = { username, password ->
                        viewModel.addAccount(platform, username, password)
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            PasswordGeneratorSection(
                generatedPassword = generatedPassword,
                onGenerateClick = { viewModel.generatePassword() }
            )
        }
    }
}

@Composable
fun SocialMediaIconsRow(viewModel: PasswordManagerViewModel) {
    var platformToManage by remember { mutableStateOf<String?>(null) }
    val uiState by viewModel.uiState.collectAsState()

    if (platformToManage != null) {
        ManageAccountsDialog(
            platform = platformToManage!!,
            accounts = when (platformToManage) {
                "linkedin" -> uiState?.linkedin ?: emptyList()
                "facebook" -> uiState?.facebook ?: emptyList()
                "instagram" -> uiState?.instagram ?: emptyList()
                else -> emptyList()
            },
            onDismiss = { platformToManage = null },
            onEdit = { account ->
                // Aquí deberías abrir un diálogo de edición con los datos de la cuenta
                // Por simplicidad, por ahora simplemente llamamos a un log
            },
            onDelete = { accountId ->
                viewModel.deleteAccount(platformToManage!!, accountId)
            }
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        IconItem(
            drawableResId = R.drawable.ic_linkedin,
            contentDescription = "LinkedIn",
            onClick = { viewModel.selectPlatform("linkedin") },
            onLongClick = { platformToManage = "linkedin" }
        )
        IconItem(
            drawableResId = R.drawable.ic_facebook,
            contentDescription = "Facebook",
            onClick = { viewModel.selectPlatform("facebook") },
            onLongClick = { platformToManage = "facebook" }
        )
        IconItem(
            drawableResId = R.drawable.ic_instagram,
            contentDescription = "Instagram",
            onClick = { viewModel.selectPlatform("instagram") },
            onLongClick = { platformToManage = "instagram" }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IconItem(
    @DrawableRes drawableResId: Int,
    contentDescription: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .wrapContentSize(Alignment.TopStart)
    ) {
        Image(
            painter = painterResource(id = drawableResId),
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun PasswordDetailView(
    platform: String,
    passwordData: PasswordData?,
    onSaveClick: (String, String) -> Unit
) {
    var username by remember { mutableStateOf(passwordData?.username ?: "") }
    var password by remember { mutableStateOf(passwordData?.password ?: "") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Detalles de $platform",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onSaveClick(username, password) }) {
            Text("Guardar")
        }
    }
}

@Composable
fun PasswordGeneratorSection(
    generatedPassword: String,
    onGenerateClick: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Generador de Contraseñas",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = generatedPassword,
            onValueChange = {},
            label = { Text("Contraseña Generada") },
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(generatedPassword))}
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copiar al portapapeles"
                    )
                }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onGenerateClick) {
            Text("Generar Contraseña")
        }
    }
}

@Composable
fun ManageAccountsDialog(
    platform: String,
    accounts: List<PasswordData>,
    onDismiss: () -> Unit,
    onEdit: (PasswordData) -> Unit,
    onDelete: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gestionar cuentas de $platform") },
        text = {
            if (accounts.isEmpty()) {
                Text("No hay cuentas guardadas.")
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(accounts) { account ->
                        AccountItem(
                            account = account,
                            onEdit = { onEdit(account) },
                            onDelete = { onDelete(account.id) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
fun AccountItem(
    account: PasswordData,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = account.username, style = MaterialTheme.typography.titleMedium)
            Text(text = account.password, style = MaterialTheme.typography.bodySmall)
        }
        IconButton(onClick = onDelete) {
            Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PasswordManagerScreenPreview() {
    GorilAppTheme {
        PasswordManagerScreen(onBackClick = {})
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun SocialMediaIconsRowPreview() {
    GorilAppTheme {
        SocialMediaIconsRow(viewModel = PasswordManagerViewModel(LocalContext.current))
    }
}

@Preview(showBackground = true)
@Composable
fun PasswordDetailViewPreview() {
    GorilAppTheme {
        PasswordDetailView(
            platform = "LinkedIn",
            passwordData = PasswordData("username123", "password456"),
            onSaveClick = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PasswordGeneratorSectionPreview() {
    GorilAppTheme {
        PasswordGeneratorSection(
            generatedPassword = "GeneratedPassword123!",
            onGenerateClick = {}
        )
    }
}
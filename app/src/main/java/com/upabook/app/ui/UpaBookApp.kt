package com.upabook.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.Manifest
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.os.Build

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpaBookApp(viewModel: UpaBookViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    if (state.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (!state.signedIn) {
        SignInScreen(state.error) { email, password -> viewModel.signIn(email, password) }
        return
    }
    var selected by remember { mutableIntStateOf(0) }
    Scaffold(
        topBar = { TopAppBar(title = { Text("UpaBook") }) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = selected == 0, onClick = { selected = 0 }, icon = {}, label = { Text("Properties") })
                NavigationBarItem(selected = selected == 1, onClick = { selected = 1 }, icon = {}, label = { Text("Meters") })
                NavigationBarItem(selected = selected == 2, onClick = { selected = 2 }, icon = {}, label = { Text("Payments") })
                NavigationBarItem(selected = selected == 3, onClick = { selected = 3 }, icon = {}, label = { Text("Tenants") })
                NavigationBarItem(selected = selected == 4, onClick = { selected = 4 }, icon = {}, label = { Text("More") })
            }
        },
    ) { padding ->
        if (selected == 0) PropertiesScreen(state.properties, state.error, padding, onRefresh = { viewModel.refreshData() }, onProperty = { property -> viewModel.loadMetersForProperty(property.id) })
        else if (selected == 1) MeterRoundScreen(state.meters, padding)
        else if (selected == 2) PaymentScreen(padding) { tenancyId, date, amount -> viewModel.recordPayment(tenancyId, date, amount) }
        else if (selected == 3) TenantsScreen(state.tenants, padding) { viewModel.signOut() }
        else StageFiveScreen(state, padding, viewModel)
    }
}

@Composable
private fun SignInScreen(error: String?, onSignIn: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text("Sign in")
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        if (error != null) Text(error)
        Button(onClick = { onSignIn(email, password) }, modifier = Modifier.fillMaxWidth()) { Text("Sign in") }
    }
}

@Composable
private fun MeterRoundScreen(meters: List<com.upabook.app.data.Meter>, padding: PaddingValues) {
    val context = LocalContext.current
    var cameraEnabled by remember { mutableStateOf(false) }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraEnabled = granted
    }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Meter round") }
        items(meters) { meter ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(meter.name)
                    Text(meter.kind)
                }
            }
        }
        item {
            Button(onClick = { cameraPermission.launch(Manifest.permission.CAMERA) }) { Text("Open camera") }
        }
        if (cameraEnabled) item { CameraPreview(Modifier.fillMaxWidth().padding(vertical = 8.dp)) }
    }
}

@Composable
private fun CameraPreview(modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            val previewView = PreviewView(viewContext)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(viewContext)
            cameraProviderFuture.addListener({
                val provider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
            }, ContextCompat.getMainExecutor(viewContext))
            previewView
        },
    )
}

@Composable
private fun StageFiveScreen(state: AppUiState, padding: PaddingValues, viewModel: UpaBookViewModel) {
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var unitId by remember { mutableStateOf("") }
    var tenantName by remember { mutableStateOf("") }
    var moveDate by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    var dueDay by remember { mutableStateOf("") }
    var tenancyId by remember { mutableStateOf("") }
    var moveOutDate by remember { mutableStateOf("") }
    var propertyId by remember { mutableStateOf("") }
    var expenseDescription by remember { mutableStateOf("") }
    var expenseDate by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Move in") }
        item { OutlinedTextField(unitId, { unitId = it }, Modifier.fillMaxWidth(), label = { Text("Unit ID") }) }
        item { OutlinedTextField(tenantName, { tenantName = it }, Modifier.fillMaxWidth(), label = { Text("Tenant name") }) }
        item { OutlinedTextField(moveDate, { moveDate = it }, Modifier.fillMaxWidth(), label = { Text("Move-in date") }) }
        item { OutlinedTextField(rent, { rent = it }, Modifier.fillMaxWidth(), label = { Text("Monthly rent (₱)") }) }
        item { OutlinedTextField(dueDay, { dueDay = it }, Modifier.fillMaxWidth(), label = { Text("Rent due day") }) }
        item { Button(onClick = { viewModel.startTenancy(unitId, tenantName, moveDate, rent, dueDay) }) { Text("Move tenant in") } }
        item { Text("Move out") }
        item { OutlinedTextField(tenancyId, { tenancyId = it }, Modifier.fillMaxWidth(), label = { Text("Tenancy ID") }) }
        item { OutlinedTextField(moveOutDate, { moveOutDate = it }, Modifier.fillMaxWidth(), label = { Text("Move-out date") }) }
        item { Button(onClick = { viewModel.moveOut(tenancyId, moveOutDate) }) { Text("Record move-out") } }
        item { Text("Expense") }
        item { OutlinedTextField(propertyId, { propertyId = it }, Modifier.fillMaxWidth(), label = { Text("Property ID") }) }
        item { OutlinedTextField(expenseDescription, { expenseDescription = it }, Modifier.fillMaxWidth(), label = { Text("Description") }) }
        item { OutlinedTextField(expenseDate, { expenseDate = it }, Modifier.fillMaxWidth(), label = { Text("Expense date") }) }
        item { OutlinedTextField(expenseAmount, { expenseAmount = it }, Modifier.fillMaxWidth(), label = { Text("Amount (₱)") }) }
        item { Button(onClick = { viewModel.recordExpense(propertyId, expenseDate, expenseDescription, expenseAmount) }) { Text("Record expense") } }
        item { Text("Reports") }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("${state.properties.size} properties"); Text("${state.tenants.size} tenants") } } }
        item { Text("Plan") }
        item { Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text(state.plan?.planId?.uppercase() ?: "FREE"); Text("${state.plan?.unitLimit ?: 5} units") } } }
        item {
            Button(onClick = {
                val text = "UpaBook report: ${state.properties.size} properties, ${state.tenants.size} tenants"
                val share = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }, "Share report")
                context.startActivity(share)
            }) { Text("Share report") }
        }
        item {
            Button(onClick = {
                if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }) { Text("Enable reminders") }
        }
        if (state.error != null) item { Text(state.error) }
    }
}

@Composable
private fun PaymentScreen(padding: PaddingValues, onRecord: (String, String, String) -> Unit) {
    val context = LocalContext.current
    var tenancyId by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Record a payment")
        OutlinedTextField(tenancyId, { tenancyId = it }, Modifier.fillMaxWidth(), label = { Text("Tenancy ID") })
        OutlinedTextField(date, { date = it }, Modifier.fillMaxWidth(), label = { Text("Date received") })
        OutlinedTextField(amount, { amount = it }, Modifier.fillMaxWidth(), label = { Text("Amount (₱)") })
        Button(onClick = { onRecord(tenancyId, date, amount) }, modifier = Modifier.fillMaxWidth()) { Text("Record payment") }
        Button(onClick = {
            val text = "Payment: ₱$amount on $date"
            val share = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }, "Share payment")
            context.startActivity(share)
        }, modifier = Modifier.fillMaxWidth()) { Text("Share payment") }
    }
}

@Composable
private fun PropertiesScreen(
    properties: List<com.upabook.app.data.Property>,
    error: String?,
    padding: PaddingValues,
    onRefresh: () -> Unit,
    onProperty: (com.upabook.app.data.Property) -> Unit,
) {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("${properties.size} properties") }
        if (error != null) item { Text(error) }
        items(properties) { property ->
            Card(onClick = { onProperty(property) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(property.name)
                    if (property.address.isNotBlank()) Text(property.address)
                    Button(onClick = {
                        val share = Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${property.name}${if (property.address.isBlank()) "" else " — " + property.address}")
                        }, "Share property")
                        context.startActivity(share)
                    }) { Text("Share") }
                }
            }
        }
        item { Button(onClick = onRefresh) { Text("Refresh") } }
    }
}

@Composable
private fun TenantsScreen(tenants: List<com.upabook.app.data.Tenant>, padding: PaddingValues, onSignOut: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("${tenants.size} tenants") }
        items(tenants) { tenant ->
            Card(Modifier.fillMaxWidth()) { Text(tenant.fullName, Modifier.padding(16.dp)) }
        }
        item { Button(onClick = onSignOut) { Text("Sign out") } }
    }
}

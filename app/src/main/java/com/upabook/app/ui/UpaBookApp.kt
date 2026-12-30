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
                NavigationBarItem(selected = selected == 1, onClick = { selected = 1 }, icon = {}, label = { Text("Tenants") })
            }
        },
    ) { padding ->
        if (selected == 0) PropertiesScreen(state.properties, state.error, padding) { viewModel.refreshData() }
        else TenantsScreen(state.tenants, padding) { viewModel.signOut() }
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
private fun PropertiesScreen(properties: List<com.upabook.app.data.Property>, error: String?, padding: PaddingValues, onRefresh: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("${properties.size} properties") }
        if (error != null) item { Text(error) }
        items(properties) { property ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(property.name)
                    if (property.address.isNotBlank()) Text(property.address)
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

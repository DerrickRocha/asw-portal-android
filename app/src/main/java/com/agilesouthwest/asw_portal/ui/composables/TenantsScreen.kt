package com.agilesouthwest.asw_portal.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agilesouthwest.asw_portal.R
import com.agilesouthwest.asw_portal.data.models.Tenant
import com.agilesouthwest.asw_portal.ui.viewmodels.TenantsScreenState
import com.agilesouthwest.asw_portal.ui.viewmodels.TenantsScreenViewModel

@Composable
fun TenantsScreen(
    viewmodel: TenantsScreenViewModel = viewModel(),
    onItemClicked: (Int) -> Unit,
    onAddTenantClicked: () -> Unit
) {
    val state by viewmodel.tenantsState.collectAsStateWithLifecycle()
    TenantsScreenContent(state, onItemClicked, viewmodel::retry, onAddTenantClicked)
}

@Composable
fun TenantsScreenContent(
    state: TenantsScreenState,
    onItemClicked: (Int) -> Unit = {},
    onRetryClicked: () -> Unit = {},
    onAddTenantClicked: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TenantsScreenTopBar()
        },
        floatingActionButton = {
            AddTenantButton(onAddTenantClicked)
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when(state) {
                is TenantsScreenState.Error -> ErrorSection(state.message, onRetryClicked)
                TenantsScreenState.Loading -> CircularProgressIndicator()
                is TenantsScreenState.Tenants -> TenantsSection(state.tenants, onItemClicked)
            }
        }
    }
}

@Composable
fun AddTenantButton(onAddTenantClicked: () -> Unit) {
    FloatingActionButton(onClick = onAddTenantClicked) {
        Icon(
            painter = painterResource(id = R.drawable.ic_add),
            contentDescription = "Add new company"
        )
    }
}

@Composable
fun TenantsSection(tenants: List<Tenant>, onItemClicked: (Int) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
    ) {

        if (tenants.isNotEmpty()) {
            Text("Please select a Company")
            Spacer(Modifier.height(16.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(items = tenants, key = { it.tenantId }) {
                    TenantListItem(tenant = it, onItemClicked)
                }
            }
        } else {
            Text(text = "Please add a company to get started.")
        }

    }
}

@Composable
fun ErrorSection(errorMessage: String, onRetryClicked: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = errorMessage)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetryClicked) {
            Text("Retry")
        }
    }
}

@Composable
fun TenantListItem(tenant: Tenant, onItemClicked: (Int) -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth(),
        onClick = {
            onItemClicked(tenant.tenantId)
        }
    ) {
        Row(modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)) {
            Text(text = tenant.name)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantsScreenTopBar() {
    TopAppBar(
        title = { Text(text = "Home") }
    )
}

@Composable
@Preview(showSystemUi = true)
fun HomeScreenPreview() {
    TenantsScreenContent(TenantsScreenState.Tenants(emptyList()))
}
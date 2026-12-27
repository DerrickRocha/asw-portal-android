package com.agilesouthwest.asw_portal.ui.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agilesouthwest.asw_portal.data.models.Tenant
import com.agilesouthwest.asw_portal.ui.viewmodels.TenantsScreenViewModel
import com.agilesouthwest.asw_portal.ui.viewmodels.TenantsState

@Composable
fun TenantsScreen(viewmodel: TenantsScreenViewModel = viewModel(), onItemClicked: (Int) -> Unit) {
    val state by viewmodel.tenantsState.collectAsState()
    TenantsScreenContent(state, onItemClicked)
}

@Composable
fun TenantsScreenContent(state: TenantsState, onItemClicked: (Int) -> Unit = {}) {
    Scaffold(
        topBar = {
            TenantsScreenTopBar()
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize(),
            ) {
                Text("Please select a Tenant")
                Spacer(Modifier.height(16.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(items = state.tenantsList, key = { it.tenantId }) {
                        TenantListItem(tenant = it, onItemClicked)
                    }
                }
            }
        }
    }
}

@Composable
fun TenantListItem(tenant: Tenant, onItemClicked: (Int) -> Unit) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .clickable(onClick = {
            onItemClicked(tenant.tenantId)
        })) {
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
        modifier = Modifier.fillMaxWidth(),
        title = { Text(text = "Home") }
    )
}

@Composable
@Preview(showSystemUi = true)
fun HomeScreenPreview() {
    TenantsScreenContent(TenantsState())
}
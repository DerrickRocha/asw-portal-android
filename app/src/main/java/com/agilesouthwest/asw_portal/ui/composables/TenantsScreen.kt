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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun TenantsScreen() {
    TenantsScreenContent()
}

@Composable
fun TenantsScreenContent() {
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        TenantListItem()
                    }

                    item {
                        TenantListItem()
                    }
                }
            }
        }

    }
}

@Composable
fun TenantListItem() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Smiling Moon Farm")
        }
    }
}

@Composable
fun HomeScreenDisplay(padding: PaddingValues) {
    Text("Kiss my Black Ass", modifier = Modifier.padding(padding))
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
fun HomeScreenPreview(){
    TenantsScreenContent()
}
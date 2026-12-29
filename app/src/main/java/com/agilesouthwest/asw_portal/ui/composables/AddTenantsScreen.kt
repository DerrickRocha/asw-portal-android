package com.agilesouthwest.asw_portal.ui.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agilesouthwest.asw_portal.ui.theme.AswPortalTheme
import com.agilesouthwest.asw_portal.ui.viewmodels.AddTenantScreenState
import com.agilesouthwest.asw_portal.ui.viewmodels.AddTenantScreenViewModel

@Composable
fun AddTenantScreen(
    viewModel: AddTenantScreenViewModel = viewModel(),
    onCompanyAdded: () -> Unit
) {
    val currentCompanyAdded by rememberUpdatedState(onCompanyAdded)
    LaunchedEffect(viewModel.events) {
        viewModel.events.collect { onAdded ->
            if (onAdded)
                currentCompanyAdded()
        }
    }
    val state by viewModel.addTenantScreenState.collectAsStateWithLifecycle()
    AddTenantContent(
        state = state,
        nameState = viewModel.nameState,
        subDomainState = viewModel.subdomainState,
        customDomainState = viewModel.customDomainState,
        notificationEmailState = viewModel.notificationEmailState,
        onAddTenantClicked = viewModel::onAddTenantClicked,
    )
}

@Composable
fun AddTenantContent(
    state: AddTenantScreenState = AddTenantScreenState(),
    nameState: TextFieldState = rememberTextFieldState(),
    subDomainState: TextFieldState = rememberTextFieldState(),
    customDomainState: TextFieldState = rememberTextFieldState(),
    notificationEmailState: TextFieldState = rememberTextFieldState(),
    onAddTenantClicked: () -> Unit = {}
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AswTopAppBar("Add New Company")
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                state = nameState,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = "Company Name")
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    showKeyboardOnFocus = true,
                    imeAction = ImeAction.Next
                ),
            )

            OutlinedTextField(
                state = subDomainState,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = "Subdomain")
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    showKeyboardOnFocus = true,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Uri,
                    autoCorrectEnabled = false
                ),
            )

            OutlinedTextField(
                state = customDomainState,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = "Custom Domain")
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    showKeyboardOnFocus = true,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Uri,
                    autoCorrectEnabled = false
                ),
            )

            OutlinedTextField(
                state = notificationEmailState,
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text(text = "Notification Email")
                },
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    showKeyboardOnFocus = true,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { onAddTenantClicked() },
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddTenantClicked,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),

            ) {
                Text(text = if(state.error != null) "Retry" else "Add Company")
                if (state.isLoading) {
                    Spacer(modifier = Modifier.width(8.dp))
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }

            if(state.error != null)
                Text(text = state.error, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun AddTenantScreenPreview() {
    AswPortalTheme() {
        AddTenantContent(AddTenantScreenState(isLoading = false, error = "error Adding data"))
    }
}
package com.agilesouthwest.asw_portal.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.agilesouthwest.asw_portal.R
import com.agilesouthwest.asw_portal.ui.theme.AswPortalTheme

@Composable
fun AddTenantScreen(onCompanyAdded: () -> Unit) {
    AddTenantContent()
}

@Composable
fun AddTenantContent(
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
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTenantClicked) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_add),
                    contentDescription = "Add new company"
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxWidth()
            .padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
            ) {
                OutlinedTextField(
                    state = nameState,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(text = "Company Name")
                    },
                    keyboardOptions = KeyboardOptions(
                        showKeyboardOnFocus = true,
                        imeAction = ImeAction.Next
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    state = subDomainState,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(text = "Subdomain")
                    },
                    keyboardOptions = KeyboardOptions(
                        showKeyboardOnFocus = true,
                        imeAction = ImeAction.Next
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    state = customDomainState,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(text = "Custom Domain")
                    },
                    keyboardOptions = KeyboardOptions(
                        showKeyboardOnFocus = true,
                        imeAction = ImeAction.Next
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    state = notificationEmailState,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(text = "Notification Email")
                    },
                    keyboardOptions = KeyboardOptions(
                        showKeyboardOnFocus = true,
                        imeAction = ImeAction.Next
                    ),
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

}

@Preview(showSystemUi = true)
@Composable
fun AddTenantScreenPreview() {
    AswPortalTheme() {
        AddTenantContent()
    }
}
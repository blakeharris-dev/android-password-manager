package dev.blakeharris.credential.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import dev.blakeharris.designsystem.component.input.AppTextField
import dev.blakeharris.designsystem.component.input.SecretField
import dev.blakeharris.designsystem.component.input.SwitchField

@Composable
internal fun CredentialForm(
    state: CredentialFormState,
    onStateChange: (CredentialFormState) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppTextField(
            value = state.name,
            onValueChange = { onStateChange(state.copy(name = it)) },
            label = "Name",
            readOnly = readOnly
        )
        AppTextField(
            value = state.username,
            onValueChange = { onStateChange(state.copy(username = it)) },
            label = "Username",
            optional = true,
            readOnly = readOnly
        )
        AppTextField(
            value = state.emailAddress,
            onValueChange = { onStateChange(state.copy(emailAddress = it)) },
            label = "Email address",
            readOnly = readOnly
        )
        SecretField(
            value = state.password,
            onValueChange = { onStateChange(state.copy(password = it)) },
            label = "Password",
            readOnly = readOnly
        )
        SecretField(
            value = state.servicePin,
            onValueChange = { onStateChange(state.copy(servicePin = it)) },
            label = "Service PIN",
            optional = true,
            keyboardType = KeyboardType.NumberPassword,
            readOnly = readOnly
        )
        SwitchField(
            label = "Two-factor authentication",
            checked = state.twoFactorEnabled,
            onCheckedChange = { onStateChange(state.copy(twoFactorEnabled = it)) },
            enabled = !readOnly
        )
        AppTextField(
            value = state.notes,
            onValueChange = { onStateChange(state.copy(notes = it)) },
            label = "Notes",
            optional = true,
            minLines = 3,
            readOnly = readOnly
        )
    }
}

internal data class CredentialFormState(
    val name: String = "",
    val username: String = "",
    val emailAddress: String = "",
    val password: String = "",
    val servicePin: String = "",
    val twoFactorEnabled: Boolean = false,
    val notes: String = ""
)

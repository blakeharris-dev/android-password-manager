package dev.blakeharris.credential.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.blakeharris.designsystem.component.state.ErrorMessage

@Composable
internal fun CredentialContent(
    state: CredentialFormState,
    onStateChange: (CredentialFormState) -> Unit,
    heading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    readOnly: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        heading()

        error?.let { message ->
            ErrorMessage(
                text = message,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        CredentialForm(
            state = state,
            onStateChange = onStateChange,
            modifier = Modifier.padding(16.dp),
            readOnly = readOnly
        )

        Spacer(modifier = Modifier.height(80.dp))
    }
}

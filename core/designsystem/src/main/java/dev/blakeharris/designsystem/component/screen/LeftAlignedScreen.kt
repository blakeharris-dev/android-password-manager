package dev.blakeharris.designsystem.component.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.blakeharris.designsystem.component.button.PrimaryButton
import dev.blakeharris.designsystem.component.button.SecondaryButton

data class ScreenAction(val text: String, val onClick: () -> Unit, val enabled: Boolean = true)

sealed interface ScreenBodyItem {
    data class Paragraph(val text: String) : ScreenBodyItem
}

@Composable
fun LeftAlignedScreen(
    title: String,
    body: List<ScreenBodyItem>,
    modifier: Modifier = Modifier,
    primaryAction: ScreenAction? = null,
    secondaryAction: ScreenAction? = null,
    tertiaryAction: ScreenAction? = null
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.padding(top = 8.dp))
            body.forEach { item ->
                when (item) {
                    is ScreenBodyItem.Paragraph -> Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        val hasActions = listOfNotNull(primaryAction, secondaryAction, tertiaryAction).isNotEmpty()
        if (hasActions) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                primaryAction?.let {
                    PrimaryButton(
                        text = primaryAction.text,
                        onClick = primaryAction.onClick,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = primaryAction.enabled
                    )
                }
                secondaryAction?.let {
                    SecondaryButton(
                        text = secondaryAction.text,
                        onClick = secondaryAction.onClick,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = secondaryAction.enabled
                    )
                }
                tertiaryAction?.let {
                    TextButton(
                        onClick = tertiaryAction.onClick,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = tertiaryAction.enabled
                    ) {
                        Text(tertiaryAction.text)
                    }
                }
            }
        }
    }
}

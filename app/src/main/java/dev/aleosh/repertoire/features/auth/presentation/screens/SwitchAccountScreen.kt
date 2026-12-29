package dev.aleosh.repertoire.features.auth.presentation.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.auth.presentation.components.AuthScreenScaffold
import dev.aleosh.repertoire.features.auth.presentation.components.OtherAccountsSection
import dev.aleosh.repertoire.features.auth.presentation.components.SelectedAccountHero
import dev.aleosh.repertoire.features.auth.presentation.model.AuthMockData
import dev.aleosh.repertoire.features.auth.presentation.model.UserAccount

@Composable
fun SwitchAccountScreen(
    accounts: List<UserAccount> = AuthMockData.savedAccounts,
    activeAccountId: String = AuthMockData.savedAccounts.first().id,
    onAccountSwitched: (UserAccount) -> Unit = {},
    onAddAccountClick: () -> Unit = {}
) {
    var selectedAccountId by rememberSaveable(activeAccountId) {
        mutableStateOf(activeAccountId)
    }

    val selectedAccount = remember(accounts, selectedAccountId) {
        accounts.firstOrNull { it.id == selectedAccountId } ?: accounts.first()
    }
    val listedOtherAccounts = remember(accounts, activeAccountId) {
        accounts.filterNot { it.id == activeAccountId }
    }

    AuthScreenScaffold(
        primaryActionText = "Continuar",
        onPrimaryActionClick = { onAccountSwitched(selectedAccount) }
    ) {
        SelectedAccountHero(account = selectedAccount)

        Spacer(modifier = Modifier.height(28.dp))

        OtherAccountsSection(
            accounts = listedOtherAccounts,
            selectedAccountId = selectedAccountId,
            onAccountRowClick = { account ->
                selectedAccountId = if (selectedAccountId == account.id) {
                    activeAccountId
                } else {
                    account.id
                }
            },
            onAddAccountClick = onAddAccountClick
        )
    }
}

@Preview(name = "SWITCH ACCOUNT 01", showBackground = true, widthDp = 430, heightDp = 932)
@Composable
private fun SwitchAccountScreenPreview() {
    RepertoireTheme {
        SwitchAccountScreen()
    }
}

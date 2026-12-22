package dev.aleosh.repertoire.features.auth.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aleosh.repertoire.core.theme.RepertoireTheme
import dev.aleosh.repertoire.features.auth.presentation.components.AddAnotherAccountCard
import dev.aleosh.repertoire.features.auth.presentation.components.AuthCardBorder
import dev.aleosh.repertoire.features.auth.presentation.components.AuthDividerColor
import dev.aleosh.repertoire.features.auth.presentation.components.AuthMutedText
import dev.aleosh.repertoire.features.auth.presentation.components.AuthPrimaryActionButton
import dev.aleosh.repertoire.features.auth.presentation.components.CenteredBrandEmblem
import dev.aleosh.repertoire.features.auth.presentation.components.OtherAccountRowItem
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    CenteredBrandEmblem()

                    Spacer(modifier = Modifier.height(20.dp))

                    // Perfil actualmente seleccionado (actualiza en vivo al tocar otra cuenta)
                    SelectedAccountHero(account = selectedAccount)

                    Spacer(modifier = Modifier.height(24.dp))

                    // Sección OTRAS CUENTAS + Agregar otra cuenta en tarjetas negras #000000
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "OTRAS CUENTAS",
                            color = AuthMutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        )

                        if (listedOtherAccounts.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.Black)
                                    .border(1.dp, AuthCardBorder, RoundedCornerShape(16.dp))
                                    .padding(vertical = 4.dp)
                            ) {
                                listedOtherAccounts.forEachIndexed { index, account ->
                                    val isChosen = selectedAccountId == account.id
                                    OtherAccountRowItem(
                                        account = account,
                                        isSelected = isChosen,
                                        onClick = {
                                            selectedAccountId = if (isChosen) {
                                                activeAccountId
                                            } else {
                                                account.id
                                            }
                                        }
                                    )
                                    if (index < listedOtherAccounts.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                                            thickness = 1.dp,
                                            color = AuthDividerColor
                                        )
                                    }
                                }
                            }
                        }

                        AddAnotherAccountCard(onClick = onAddAccountClick)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                AuthPrimaryActionButton(
                    text = "Continuar",
                    onClick = { onAccountSwitched(selectedAccount) },
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Preview(name = "Switch account", showBackground = true, widthDp = 428, heightDp = 926)
@Composable
private fun SwitchAccountScreenPreview() {
    RepertoireTheme {
        SwitchAccountScreen()
    }
}

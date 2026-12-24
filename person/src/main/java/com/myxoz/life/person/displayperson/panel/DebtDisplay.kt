package com.myxoz.life.person.displayperson.panel

import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.person.displayperson.ProfileInfoModel
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.R

@Composable
internal fun FlowRowScope.DebtDisplay(viewModel: ProfileInfoModel) {
    val debts by viewModel.debt.collectAsState()
    val debt = debts ?: return
    val total = remember(debt) {
        debt.sumOf { snyc ->
            snyc.parts.find { it.person == viewModel.inspectedPersonId }?.amount ?: 0
        }
    }
    if(debt.isNotEmpty()){
        val nav = LocalNavigation.current
        FlowRowItem(
            if(total > 0) "Schulde ich" else if(total < 0) "Schuldet mir" else "Sind quit",
            R.drawable.cash,
            total.formatCents(showSign = false)
        ) {
            nav.navigate(NavPath.Menu.Contacts.SpecificPerson.DebtFeed(viewModel.inspectedPersonId))
        }
    }
}

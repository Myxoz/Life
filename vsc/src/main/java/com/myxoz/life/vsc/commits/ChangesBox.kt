package com.myxoz.life.vsc.commits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.android.openLink
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.storage.api.syncables.CommitSyncable


@Composable
internal fun ChangesBox(displayCommit: CommitSyncable) {
    val context = LocalContext.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Theme.surfaceContainer, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .rippleClick{
                openLink(context, displayCommit.commitUrl?:return@rippleClick)
            }
            .padding(vertical = 10.dp)
    ) {
        AddDelItem("Additions", displayCommit.additions?:0, OldColors.Commits.ADDITION)
        VerticalDivider(color = Theme.outlineVariant)
        AddDelItem("Deletion", displayCommit.deletions?:0, OldColors.Commits.DELETION)
    }
}
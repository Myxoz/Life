package com.myxoz.life.person.displayperson

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.myxoz.life.lifecore.android.image.ImagePicker
import com.myxoz.life.lifeui.components.ActionBar
import com.myxoz.life.lifeui.components.UnmodalBottomSheet
import com.myxoz.life.lifeui.modifiers.SCREENMAXWIDTH
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.datePickerColors
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.person.displayperson.panel.BirthdayPanel
import com.myxoz.life.person.displayperson.panel.DebtDisplay
import com.myxoz.life.person.displayperson.panel.LastAndNextInteracted
import com.myxoz.life.presentation.R
import java.time.Instant
import java.time.ZoneId

@Composable
fun ProfileFullScreen(
    imagePicker: ImagePicker,
    profileInfoModel: ProfileInfoModel
) {
    var isPickingBirthDay by remember { mutableStateOf(false) }
    val verticalScrollState = rememberScrollState()
    val displayPerson by profileInfoModel.displayPerson.collectAsState()
    Box(
        Modifier
            .background(Theme.background)
        ,
        contentAlignment = Alignment.TopCenter
    ){
        val fontSize = FontSize.XLARGE.size.toDp() + 20.dp
        val conf = LocalWindowInfo.current.containerDpSize
        val screenWidth = min(conf.width, SCREENMAXWIDTH)
        val smallerScreenDimension = min(screenWidth, conf.height)
        val isProfilePictureFullScreen by profileInfoModel.isProfilePictureFullScreen.collectAsState()
        val maxPbSize by animateDpAsState(smallerScreenDimension * if(isProfilePictureFullScreen) 1f else 0.5f)
        val topBarHeight = 100.dp + maxPbSize + fontSize
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(verticalScrollState)
            ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier
                    .setMaxTabletWidth()
                ,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Spacer(Modifier.height(topBarHeight+ windowPadding.calculateTopPadding()))
                ProfileInfo(profileInfoModel)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    FlowRow(
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(15.dp),
                        verticalArrangement = Arrangement.spacedBy(15.dp)
                    ) {
                        BirthdayPanel(displayPerson?.birthday) { isPickingBirthDay = true }
                        LastAndNextInteracted(profileInfoModel)
                        DebtDisplay(profileInfoModel)
                    }
                }
                TimeChart(profileInfoModel)
                Spacer(Modifier.height(windowPadding.calculateBottomPadding()))
            }
        }
        val scrollLength = with(LocalDensity.current){ verticalScrollState.value.toDp() }
        Box(
            Modifier
                .background(Theme.background)
                .padding(top = windowPadding.calculateTopPadding())
        ){
            ProfilePictureWithText(
                imagePicker,
                profileInfoModel,
                scrollLength,
                fontSize,
                topBarHeight
            )
        }
    }
    UnmodalBottomSheet(isPickingBirthDay, {isPickingBirthDay=false}) {
        val birthday = displayPerson?.birthday
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = birthday?.let { birthday ->
                birthday.atStartOfDay(ZoneId.of("UTC")).toEpochSecond()*1000L
            }
        )
        DatePicker(datePickerState, colors = datePickerColors())
        ActionBar({
            isPickingBirthDay = false
            profileInfoModel.edit {
                it.birthday = null // Remove birthday on delete press
            }
        }, {
            Icon(painterResource(R.drawable.delete), "Remove Birthday", Modifier.fillMaxSize(), Theme.onSecondaryContainer)
        }, Theme.primaryContainer, {
            profileInfoModel.edit {
                it.birthday = datePickerState.selectedDateMillis?.let { millis ->
                    Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.of("UTC"))
                        .toLocalDate()
                }
            }
            isPickingBirthDay = false
        }) {
            Text(
                "Eintragen",
                style = TypoStyle(
                    Theme.primary,
                    FontSize.LARGE
                ).copy(fontWeight = FontWeight.W900)
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painterResource(R.drawable.arrow_right),
                "Continue",
                tint = Theme.primary,
                modifier = Modifier.height(20.dp)
            )
        }
    }
}


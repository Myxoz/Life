package com.myxoz.life.streak

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun EditStreaksScreen(streakApplicationState: StreakApplicationState) {
    Text("Add in the future")
    /*
    val rawStreak by streakApplicationState.editingStreak.collectAsState()
    val streak = rawStreak ?: return
    val nav = LocalNavigation.current
    Box(
        Modifier.background(Theme.background)
        ,
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            Modifier
                .setMaxTabletWidth()
            ,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                ,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Spacer(Modifier.height(windowPadding.calculateTopPadding()))
                InputField(
                    streak.title.nullIfEmpty(),
                    "Titel"
                ) {
                    streakApplicationState.editingStreak.value = rawStreak?.copy(title = it) ?: return@InputField
                }
                InputField(
                    streak.smallTitle?.nullIfEmpty(),
                    "Kurzer Titel (Widgets)"
                ) {
                    streakApplicationState.editingStreak.value = streak.copy(smallTitle = it.nullIfEmpty())
                }
                ButtonGroup(
                    StreakExtendable.Timespan.entries.map { it.displayName },
                    getMaxTabletScreenWidth(),
                    remember { MutableStateFlow(streak.timespan.ordinal) }
                ) { newTimespan ->
                    streakApplicationState.editingStreak.value =
                        rawStreak?.copy(timespan = StreakExtendable.Timespan.entries.first { it.ordinal == newTimespan })
                }
                ButtonGroup(
                    listOf("Mindestens", "Maximal"),
                    getMaxTabletScreenWidth(),
                    remember { MutableStateFlow(if (streak.atLeast) 0 else 1) }
                ) {
                    streakApplicationState.editingStreak.value = rawStreak?.copy(atLeast = it == 0)
                }
                InputField(
                    streak.target.thresholdToString(streak.threshold),
                    "Grenze",
                    visualTransformation = streak.target.visualTransformation.value,
                    keyboardType = KeyboardType.Number
                ) {
                    streakApplicationState.editingStreak.value = rawStreak?.copy(threshold = streak.target.stringToThreshold(it))
                }
                ButtonGroup(
                    listOf("Event", "Tageszusammenfassung"),
                    getMaxTabletScreenWidth(),
                    remember { MutableStateFlow(if (streak.target is StreakExtendable.StreakTarget.EventTarget) 0 else 1) }
                ) {
                    streakApplicationState.editingStreak.value = rawStreak?.copy(
                        target =
                            if (it == 0)
                                StreakExtendable.StreakTarget.EventTarget(
                                    false,
                                    EventType.Empty,
                                    listOf(),
                                    listOf(),
                                    null
                                )
                            else
                                StreakExtendable.StreakTarget.DayTarget(
                                    StreakExtendable.DayTargetType.Steps
                                )
                    )
                }
                when(streak.target) {
                    is StreakExtendable.StreakTarget.DayTarget -> {
                        ButtonGroup(
                            StreakExtendable.DayTargetType.entries.map { it.displayName },
                            getMaxTabletScreenWidth(),
                            remember { MutableStateFlow(StreakExtendable.DayTargetType.Steps.ordinal) }
                        ) { target ->
                            streakApplicationState.editingStreak.value = rawStreak?.copy(
                                target = StreakExtendable.StreakTarget.DayTarget(StreakExtendable.DayTargetType.entries.first { it.ordinal == target })
                            )
                        }
                    }
                    is StreakExtendable.StreakTarget.EventTarget -> {
                        ButtonGroup(
                            listOf("Eventlänge", "Eventanzahl"),
                            getMaxTabletScreenWidth(),
                            remember { MutableStateFlow(if (streak.target.searchEventAmount) 1 else 0) }
                        ) {
                            streakApplicationState.editingStreak.value =
                                rawStreak?.copy(target = streak.target.copy(searchEventAmount = it == 1))
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (type in FormattableEvent.entries) {
                                CalendarChip(
                                    type,
                                    streak.target.type == type
                                ) {
                                    rawStreak =
                                        rawStreak?.copy(target = streak.target.copy(type = type))
                                }
                            }
                        }
                        TagsBar(streak.target.tags) {
                            rawStreak = rawStreak?.copy(target = streak.target.copy(tags = it))
                        }
                        PersonBar(
                            streak.target.people,
                            false,
                            false,
                            { nav.navigate(NavPath.Menu.Contacts.List) }
                        ) { people, _ ->
                            rawStreak =
                                rawStreak?.copy(target = streak.target.copy(people = people))
                        }
                        com.myxoz.life.ui.feed.fullscreenevent.InputField(
                            streak.target.title,
                            "Eventtitel"
                        ) {
                            rawStreak =
                                rawStreak?.copy(target = streak.target.copy(title = it.nullIfEmpty()))
                        }
                    }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                ,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val nav = LocalNavController.current
                Box(
                    Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .rippleClick{
                            nav.popBackStack()
                        }
                        .padding(vertical = 20.dp)
                    ,
                    contentAlignment = Alignment.Center
                ) {
                    Text("Abbrechen", style = TypoStyle(Theme.primary, FontSize.LARGE))
                }
                val coroutineScope = rememberCoroutineScope()
                val context = LocalContext.current
                Box(
                    Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .background(Theme.primary)
                        .rippleClick {
                            val invalid = streak.getInvalidReason()
                            if(invalid != null) {
                                Toast.makeText(context, invalid, Toast.LENGTH_SHORT).show()
                                return@rippleClick
                            }
                            coroutineScope.launch {
                                streakApplicationState.saveAndSyncStreak(rawStreak ?: return@launch)
                            }
                            nav.popBackStack()
                        }
                        .padding(vertical = 20.dp)
                    ,
                    contentAlignment = Alignment.Center
                ) {
                    Text("Speichern", style = TypoStyle(Theme.onPrimary, FontSize.LARGE, FontFamily.Display))
                }
            }
            Spacer(height(windowPadding.calculateBottomPadding()))
        }
        val coroutineScope = rememberCoroutineScope()
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(windowPadding)
                .padding(10.dp)
                .background(Theme.secondaryContainer, CircleShape)
                .border(1.dp, Theme.outline, CircleShape)
                .clip(CircleShape)
                .rippleClick {
                    coroutineScope.launch {
                        streakApplicationState.saveAndSyncStreak(streak, true)
                        nav.popBackStack(NavPath.Menu.STREAK, false)
                    }
                }
                .padding(10.dp)
        ) {
            Icon(
                painterResource(R.drawable.delete),
                "Toggle Icons",
                Modifier.size(20.dp),
                Theme.onSecondaryContainer
            )
        }
    }
     */
}
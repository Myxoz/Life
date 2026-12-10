package com.myxoz.life.lifecore

import kotlin.time.Duration.Companion.hours

object Goals {
    val screenTimeGoal = 3.hours
    /*
    Yeah, I'm fucking citing the US-Government, no one is stopping me
    And no, I'm not just citing to not need to make it a setting
    https://pmc.ncbi.nlm.nih.gov/articles/PMC3197470/
    "Normative data indicate that healthy adults typically take between 4,000 and 18,000
     steps/day, and that 10,000 steps/day is reasonable for this population"
     */
    const val stepsGoal = 10_000.0
}
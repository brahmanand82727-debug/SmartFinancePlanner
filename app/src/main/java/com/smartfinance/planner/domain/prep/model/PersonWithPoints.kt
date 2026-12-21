package com.smartfinance.planner.domain.prep.model

data class PersonWithPoints(
    val person: Person,
    val talkingPoints: List<TalkingPoint>
)
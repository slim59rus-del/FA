package com.analyzer.football

import com.google.gson.annotations.SerializedName

data class MatchModel(
    @SerializedName("id") val id: String,
    @SerializedName("league") val league: String,
    @SerializedName("kickoff") val kickoff: String,
    @SerializedName("home_team") val homeTeam: String,
    @SerializedName("away_team") val awayTeam: String,
    @SerializedName("prob_home") val probHome: Float,
    @SerializedName("prob_draw") val probDraw: Float,
    @SerializedName("prob_away") val probAway: Float,
    @SerializedName("expected_goals") val expectedGoals: String,
    @SerializedName("ai_summary") val aiSummary: String
)

package com.bereydev.donogi.data.network.model.places

data class GooglePrediction(
    val description: String,
    val terms: List<GooglePredictionTerm>
)
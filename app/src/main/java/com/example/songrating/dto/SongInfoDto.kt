package com.example.songrating.dto

data class SongInfoDto(
    val graphRank: Int,
    val eloRank: Int,
    val eloScore: Double,
    val nbUpvotes: Int,
    val nbDownvotes: Int,
    val certitude: Double
)

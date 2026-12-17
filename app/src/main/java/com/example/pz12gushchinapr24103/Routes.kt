package com.example.pz12gushchinapr24103

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
data class DetailRoute(val productId: Int)

@Serializable
object FavoritesRoute

@Serializable
object CartRoute

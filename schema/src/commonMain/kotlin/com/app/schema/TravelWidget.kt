package com.app.schema

import app.cash.zipline.Zipline
import app.cash.zipline.ZiplineService
import kotlinx.serialization.Serializable

@Serializable
data class Flight(
    val airline: String,
    val flightNumber: String,
    val departureTime: String,
    val arrivalTime: String,
    val price: Double
)

@Serializable
data class Destination(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String
)

interface TravelWidget: ZiplineService{
    fun getFlightSearchUi(): UiNode
    fun getDestinationsUi(): UiNode
}

@Serializable
sealed class UiNode {
    @Serializable
    data class Column(val children: List<UiNode> = emptyList()) : UiNode()

    @Serializable
    data class Row(val children: List<UiNode> = emptyList()) : UiNode()

    @Serializable
    data class Text(val text: String, val style: String = "body") : UiNode()

    @Serializable
    data class Button(val text: String, val actionId: String) : UiNode()

    @Serializable
    data class Image(val url: String) : UiNode()

    @Serializable
    data class Card(val content: UiNode) : UiNode()
}
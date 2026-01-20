package com.app.presenter

import com.app.schema.TravelWidget
import com.app.schema.UiNode

class TravelWidgetService: TravelWidget {
    override fun getFlightSearchUi(): UiNode {
        return UiNode.Column(
            children = listOf(
                UiNode.Text("Find your next adventure", "h1"),
                UiNode.Text("Search for flights to popular destinations", "body"),
                UiNode.Row(
                    children = listOf(
                        UiNode.Button("Round Trip", "btn_round_trip"),
                        UiNode.Button("One Way", "btn_one_way")
                    )
                ),
                UiNode.Button("Search Flights", "btn_search")
            )
        )
    }

    override fun getDestinationsUi(): UiNode {
        return UiNode.Column(
            children = listOf(
                UiNode.Text("Featured Destinations", "h2"),
               /* UiNode.Row(
                    children = listOf(
                        UiNode.Card(
                            UiNode.Column(
                                children = listOf(
                                    UiNode.Image("https://example.com/paris.jpg"),
                                    UiNode.Text("Paris, France"),
                                    UiNode.Button("Book Now", "book_paris")
                                )
                            )
                        ),
                        UiNode.Card(
                            UiNode.Column(
                                children = listOf(
                                    UiNode.Image("https://example.com/tokyo.jpg"),
                                    UiNode.Text("Tokyo, Japan"),
                                    UiNode.Button("Book Now", "book_tokyo")
                                )
                            )
                        )
                    )
                )*/
            )
        )
    }
}
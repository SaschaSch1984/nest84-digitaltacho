package de.nest84.digitaltacho.utils

fun formatRideTime(

    seconds: Long

): String {

    val hours =

        seconds / 3600


    val minutes =

        (

                seconds % 3600

                ) / 60


    val secs =

        seconds % 60


    return "%02d:%02d:%02d".format(
        hours,
        minutes,
        secs
    )


}
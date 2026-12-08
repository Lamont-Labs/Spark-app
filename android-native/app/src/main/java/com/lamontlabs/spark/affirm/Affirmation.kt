package com.lamontlabs.spark.affirm

import java.time.LocalDate

internal data class Affirmation(val id: String, val words: String, val theme: String, val art: Int)

private const val Growth = "Growth"
private const val Courage = "Courage"
private const val Calm = "Calm"
private const val Kindness = "Self-kindness"
private const val Joy = "Joy"

internal val affirmations = listOf(
    Affirmation("own-pace", "I can grow at my own pace.", Growth, 0),
    Affirmation("effort", "My effort matters, even when progress feels small.", Courage, 0),
    Affirmation("kind-learning", "I can be kind to myself while I learn.", Kindness, 2),
    Affirmation("start-again", "Today offers another chance to begin.", Growth, 0),
    Affirmation("small-victories", "I am allowed to celebrate small victories.", Joy, 2),
    Affirmation("ask-help", "I can ask for help when I need it.", Courage, 0),
    Affirmation("notice-good", "I notice the good without ignoring what is hard.", Joy, 2),
    Affirmation("put-down", "I can put something down before I pick something up.", Calm, 1),
    Affirmation("room-for-beauty", "There is room in this day to notice one beautiful thing.", Joy, 2),
    Affirmation("unfinished-thought", "I can let an unfinished thought rest.", Calm, 1),
    Affirmation("next-step", "I can take the next small step with what I know today.", Courage, 0),
    Affirmation("belonging", "I can be myself in the company of people who care.", Kindness, 2),
    Affirmation("change-mind", "I can change my mind when I learn something new.", Growth, 0),
    Affirmation("breath", "I can give myself one full breath before I answer.", Calm, 1),
    Affirmation("make-space", "I can make space for what brings me joy.", Joy, 2),
    Affirmation("still-worthy", "I deserve care on days when I get very little done.", Kindness, 2),
    Affirmation("practice", "I can come back to what I want to practice.", Growth, 0),
    Affirmation("new-and-nervous", "I can feel nervous and still try something new.", Courage, 0),
    Affirmation("little-pleasures", "Small pleasures deserve my attention.", Joy, 2),
    Affirmation("earlier-bed", "I can end the day before everything is finished.", Calm, 1),
    Affirmation("a-boundary", "I can say no and still be a caring person.", Courage, 0),
    Affirmation("gentle-voice", "I can speak to myself with the warmth I give a friend.", Kindness, 2),
    Affirmation("choose-what-fits", "I can keep what helps and make room for what fits now.", Growth, 0),
    Affirmation("light-with-company", "I can share good news while it is still small.", Joy, 2),
    Affirmation("one-thing", "I can give this one thing my full attention.", Calm, 1),
    Affirmation("take-up-space", "My presence belongs in the room.", Courage, 0),
    Affirmation("good-enough", "I can leave something at good enough for today.", Kindness, 2),
    Affirmation("curiosity", "I can get curious about what comes next.", Growth, 0),
    Affirmation("feelings", "There is room for more than one feeling today.", Calm, 1),
    Affirmation("let-in-joy", "I can enjoy a good moment while it's here.", Joy, 2)
)

internal val affirmationThemes = listOf(Calm, Courage, Kindness, Growth, Joy)


internal fun dailyCard(date: LocalDate): Affirmation =
    affirmations[Math.floorMod(date.toEpochDay(), affirmations.size.toLong()).toInt()]

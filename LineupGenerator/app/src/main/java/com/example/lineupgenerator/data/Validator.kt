package com.example.lineupgenerator.data

val maxContextLength = 550
val minContextLength = 15

fun isOwnContextTooLong(teamDetails: TeamDetails): Boolean {
    val isOwnTeamContextNotBlank = teamDetails.ownTeamContext.isNotBlank()
    return isOwnTeamContextNotBlank && teamDetails.ownTeamContext.length > maxContextLength
}

fun isOpponentsContextTooLong(teamDetails: TeamDetails): Boolean {
    val isOpponentsTeamContextNotBlank = teamDetails.opponentsTeamContext.isNotBlank()
    return isOpponentsTeamContextNotBlank && teamDetails.opponentsTeamContext.length > maxContextLength
}

fun isOwnContextTooShort(teamDetails: TeamDetails): Boolean {
    val isOwnTeamContextNotBlank = teamDetails.ownTeamContext.isNotBlank()
    return isOwnTeamContextNotBlank && teamDetails.ownTeamContext.length < minContextLength
}

fun isOpponentsContextTooShort(teamDetails: TeamDetails): Boolean {
    val isOpponentsTeamContextNotBlank = teamDetails.opponentsTeamContext.isNotBlank()
    return isOpponentsTeamContextNotBlank && teamDetails.opponentsTeamContext.length < minContextLength
}

fun isContextValid(teamDetails: TeamDetails): Boolean {
    return !isOwnContextTooLong(teamDetails) &&
            !isOpponentsContextTooLong(teamDetails) &&
            !isOwnContextTooShort(teamDetails) &&
            !isOpponentsContextTooShort(teamDetails)
}
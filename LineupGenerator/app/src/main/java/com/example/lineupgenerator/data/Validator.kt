package com.example.lineupgenerator.data


// first screen
const val minNameLength = 2
const val maxNameLength = 10


fun isNameTooShort(currentPlayer: Player): Boolean {
    return currentPlayer.name.isNotBlank() && !currentPlayer.name.any {it.isDigit()}
            && currentPlayer.name.length < minNameLength
}

fun isNameTooLong(currentPlayer: Player): Boolean {
    return currentPlayer.name.isNotBlank() && currentPlayer.name.length > maxNameLength
}

fun nameHasNumber(currentPlayer: Player): Boolean {
    return currentPlayer.name.any {it.isDigit()}
}

fun lineupDetailsCorrect(players: List<Player>): Boolean {
    val maleCount = players.count { it.gender == "m" && it.name.isNotBlank() }
    val femaleCount = players.count { it.gender == "f" && it.name.isNotBlank() }

    return maleCount >= 3 && femaleCount >= 2
}

fun playerNamesCorrect(players: List<Player>): Boolean {
    val invalidNames = players.count {
        isNameTooShort(it) || isNameTooLong(it) ||
                nameHasNumber(it)
    }
    return invalidNames == 0
}

fun hasDuplicateNames(players: List<Player>): Boolean {
    val names = players.map { it.name.trim().lowercase() }.filter { it.isNotEmpty() }
    return names.size != names.toSet().size
}


// second screen
const val minContextLength = 15
const val maxContextLength = 550

fun isOwnContextTooLong(teamDetails: TeamDetails): Boolean {
    val isOwnTeamContextNotBlank = teamDetails.ownTeamContext.isNotBlank()
    return isOwnTeamContextNotBlank && teamDetails.ownTeamContext.length > maxContextLength
}

fun isOpponentsContextTooLong(teamDetails: TeamDetails): Boolean {
    val isOpponentsTeamContextNotBlank = teamDetails.opponentsTeamContext.isNotBlank()
    return isOpponentsTeamContextNotBlank &&
            teamDetails.opponentsTeamContext.length > maxContextLength
}

fun isOwnContextTooShort(teamDetails: TeamDetails): Boolean {
    val isOwnTeamContextNotBlank = teamDetails.ownTeamContext.isNotBlank()
    return isOwnTeamContextNotBlank && teamDetails.ownTeamContext.length < minContextLength
}

fun isOpponentsContextTooShort(teamDetails: TeamDetails): Boolean {
    val isOpponentsTeamContextNotBlank = teamDetails.opponentsTeamContext.isNotBlank()
    return isOpponentsTeamContextNotBlank &&
            teamDetails.opponentsTeamContext.length < minContextLength
}

fun isContextValid(teamDetails: TeamDetails): Boolean {
    return !isOwnContextTooLong(teamDetails) &&
            !isOpponentsContextTooLong(teamDetails) &&
            !isOwnContextTooShort(teamDetails) &&
            !isOpponentsContextTooShort(teamDetails)
}
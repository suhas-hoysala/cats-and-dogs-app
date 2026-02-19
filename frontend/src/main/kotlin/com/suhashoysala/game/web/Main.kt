package com.suhashoysala.game.web

import com.suhashoysala.game.core.GameEngine
import com.suhashoysala.game.model.GuessFactory
import com.suhashoysala.game.state.GameState
import com.suhashoysala.game.web.firebase.FirebaseClient
import kotlinx.browser.document
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import react.FC
import react.Props
import react.create
import react.dom.client.createRoot
import react.dom.html.ReactHTML
import react.useState
import web.dom.Element
import kotlin.js.Date
import kotlin.js.json

val App = FC<Props> {
    fun cn(value: String): dynamic = value

    // initialize a game
    if (kotlin.runCatching { GameState.getSecretWord() }.isFailure) {
        GameState.initialize("AUTO", null)
    }

    val guesses = GameState.getGuesses().toMutableList()
    val (input, setInput) = useState("")
    val (entries, setEntries) = useState(guesses.map { it })
    val (localError, setLocalError) = useState<String?>(null)
    val (matchStatus, setMatchStatus) = useState("Not connected")
    val (myUid, setMyUid) = useState<String?>(null)
    val (matchId, setMatchId) = useState<String?>(null)
    val (matchObj, setMatchObj) = useState<dynamic?>(null)
    val scope = MainScope()
    val (bestOf, setBestOf) = useState(3)

    with(ReactHTML) {
        div {
            className = cn("app")
            div {
                className = cn("hero")
                h1 {
                    className = cn("title")
                    +"Cats & Dogs"
                }
                p {
                    className = cn("subtitle")
                    +"A quickfire word duel for two players. Set a secret, trade guesses, and rack up cats and dogs."
                }
                div {
                    className = cn("pill-row")
                    span { className = cn("pill"); +"Realtime multiplayer" }
                    span { className = cn("pill"); +"Best of $bestOf rounds" }
                    span { className = cn("pill"); +"Built with Kotlin/JS" }
                }
            }

            div {
                className = cn("grid")
                div {
                    className = cn("card")
                    h2 { +"Local round" }
                    p { className = cn("muted"); +"Warm up locally. Your guesses are logged below." }
                    div {
                        className = cn("control-row")
                        input {
                            className = cn("input")
                            value = input
                            onChange = { ev -> setInput(ev.target.asDynamic().value as String) }
                            placeholder = "Enter guess"
                        }
                        select {
                            className = cn("select")
                            onChange = { ev -> setBestOf((ev.target.asDynamic().value as String).toInt()) }
                            option { value = "3"; +"Best of 3" }
                            option { value = "5"; +"Best of 5" }
                            option { value = "7"; +"Best of 7" }
                        }
                        button {
                            className = cn("button")
                            onClick = {
                                try {
                                    val last = entries.lastOrNull()
                                    val g = GuessFactory.createAndRegister(input, last)
                                    setEntries(entries + g)
                                    setInput("")
                                    setLocalError(null)
                                } catch (e: Throwable) {
                                    setLocalError(e.message ?: "Could not register guess")
                                }
                            }
                            +"Guess"
                        }
                    }
                    localError?.let { err ->
                        p {
                            className = cn("muted")
                            +err
                        }
                    }
                    div {
                        className = cn("log")
                        if (entries.isEmpty()) {
                            div { className = cn("muted"); +"No guesses yet." }
                        }
                        entries.forEach { g ->
                            div {
                                className = cn("log-item")
                                +"#${g.guessNumber} ${g.guess} -> ${g.cats} cats, ${g.dogs} dogs"
                            }
                        }
                    }
                }

                div {
                    className = cn("card")
                    h2 { +"Matchmaker" }
                    p { className = cn("muted"); +"Join matchmaking to find a partner. Firebase required." }
                    div {
                        className = cn("status")
                        +"$matchStatus"
                    }
                    div {
                        className = cn("control-row")
                        button {
                            className = cn("button secondary")
                            onClick = {
                                scope.launch {
                                    try {
                                        setMatchStatus("Signing in...")
                                        val uid = FirebaseClient.signInAnonymously()
                                        setMyUid(uid)
                                        setMatchStatus("Joined as " + uid + ", searching...")
                                        // push waiting entry
                                        FirebaseClient.pushWaitingEntry(uid)
                                        // listen to waiting list; when two available, create a match and initialize it
                                        FirebaseClient.onWaiting { snap ->
                                            val valObj = snap.`val`()
                                            try {
                                                val keys = js("Object.keys(valObj || {})") as Array<String>
                                                if (keys.size >= 2) {
                                                    val p1 = valObj[keys[0]]
                                                    val p2 = valObj[keys[1]]
                                                    val p1Uid = p1.uid as String
                                                    val p2Uid = p2.uid as String
                                                    if (p1Uid != p2Uid) {
                                                        val ref = FirebaseClient.createMatch(arrayOf(p1Uid, p2Uid), bestOf)
                                                        val newMatchId = ref.key as String
                                                        // initialize scores and bestOf and currentRound
                                                        FirebaseClient.updateMatch(
                                                            newMatchId,
                                                            json(
                                                                "scores" to json(p1Uid to 0, p2Uid to 0),
                                                                "bestOf" to bestOf,
                                                                "currentRound" to 0,
                                                                "state" to "ongoing"
                                                            )
                                                        )
                                                        // push initial round with setter = first player
                                                        FirebaseClient.pushRound(
                                                            newMatchId,
                                                            json(
                                                                "setter" to p1Uid,
                                                                "secret" to null,
                                                                "winner" to null,
                                                                "guesses" to json()
                                                            )
                                                        )
                                                        FirebaseClient.removeWaiting(keys[0])
                                                        FirebaseClient.removeWaiting(keys[1])
                                                        setMatchId(newMatchId)
                                                        setMatchStatus("Matched: " + newMatchId)
                                                        FirebaseClient.onMatch(newMatchId) { mSnap -> setMatchObj(mSnap.`val`()) }
                                                    }
                                                }
                                            } catch (e: Throwable) {
                                            }
                                        }
                                    } catch (e: Throwable) {
                                        setMatchStatus("Error: " + (e.message ?: e.toString()))
                                    }
                                }
                            }
                            +"Join Match"
                        }
                    }
                    matchObj?.let { m ->
                        div {
                            className = cn("score")
                            val players = m.players as Array<String>
                            val scores = m.scores
                            val bestOf = (m.bestOf as Int?) ?: 3
                            val currentRound = (m.currentRound as Int?) ?: 0
                            h3 { +"Match: ${matchId ?: "-"}" }
                            p { className = cn("muted"); +"Players: ${players.joinToString(", ")}" }
                            p { +"Score: ${players[0]}=${scores?.get(players[0]) ?: 0}  ${players[1]}=${scores?.get(players[1]) ?: 0}" }

                            val roundObj = m.rounds?.get(currentRound)
                            val setter = (roundObj?.setter as String?) ?: players[currentRound % players.size]
                            val isSetter = myUid == setter
                            p { className = cn("muted"); +"Round: ${currentRound + 1} / Best of $bestOf" }

                            if (m.state == "finished") {
                                val a = players[0]
                                val b = players[1]
                                val sa = (scores?.get(a) as Int?) ?: 0
                                val sb = (scores?.get(b) as Int?) ?: 0
                                val winnerUid = if (sa > sb) a else b
                                h3 { +"Winner: $winnerUid" }
                                button {
                                    className = cn("button")
                                    onClick = {
                                        FirebaseClient.updateMatch(matchId!!, json("state" to "restarted"))
                                    }
                                    +"Play again"
                                }
                            } else {
                                val secret = roundObj?.secret as String?
                                if (isSetter) {
                                    if (secret == null || secret == "null") {
                                        var secretInput = ""
                                        div {
                                            className = cn("control-row")
                                            input {
                                                className = cn("input")
                                                onChange = { ev -> secretInput = ev.target.asDynamic().value as String }
                                                placeholder = "Enter secret four-letter word"
                                            }
                                            button {
                                                className = cn("button")
                                                onClick = {
                                                    FirebaseClient.setRoundSecret(matchId!!, currentRound, secretInput, myUid!!)
                                                    setMatchStatus("Secret set. Waiting for guesser...")
                                                }
                                                +"Set Secret"
                                            }
                                        }
                                    } else {
                                        p { className = cn("muted"); +"You set the secret. Waiting for guesses." }
                                    }
                                } else {
                                    if (secret == null || secret == "null") {
                                        p { className = cn("muted"); +"Waiting for setter to set a secret..." }
                                    } else {
                                        var guessInput = ""
                                        div {
                                            className = cn("control-row")
                                            input {
                                                className = cn("input")
                                                onChange = { ev -> guessInput = ev.target.asDynamic().value as String }
                                                placeholder = "Enter guess"
                                            }
                                            button {
                                                className = cn("button")
                                                onClick = {
                                                    try {
                                                        val res = GameEngine.evaluate(secret!!, guessInput)
                                                        val guessObj = json(
                                                            "uid" to myUid!!,
                                                            "guess" to guessInput,
                                                            "cats" to res.cats,
                                                            "dogs" to res.dogs,
                                                            "ts" to Date().getTime()
                                                        )
                                                        FirebaseClient.pushGuess(matchId!!, currentRound, guessObj)
                                                        if (res.cats == secret.length) {
                                                            FirebaseClient.setRoundWinner(matchId!!, currentRound, myUid!!)
                                                            val myScore = ((m.scores?.get(myUid) as Int?) ?: 0) + 1
                                                            val opponent = players.first { it != myUid }
                                                            val needed = bestOf / 2 + 1
                                                            if (myScore >= needed) {
                                                                FirebaseClient.updateMatch(matchId!!, json("state" to "finished"))
                                                            } else {
                                                                val nextSetter = opponent
                                                                val nextIdx = currentRound + 1
                                                                FirebaseClient.pushRound(
                                                                    matchId!!,
                                                                    json("setter" to nextSetter, "secret" to null, "winner" to null, "guesses" to json())
                                                                )
                                                                FirebaseClient.updateMatch(matchId!!, json("currentRound" to nextIdx))
                                                            }
                                                        }
                                                    } catch (e: Throwable) {
                                                    }
                                                }
                                                +"Submit Guess"
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun main() {
    val container = (document.getElementById("root") ?: document.body!!.appendChild(document.createElement("div")))
        .unsafeCast<Element>()
    createRoot(container).render(App.create())
}

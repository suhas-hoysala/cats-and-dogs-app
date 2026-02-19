package com.suhashoysala.game.web.firebase

import kotlin.js.Promise
import kotlinx.coroutines.await

@JsModule("firebase/compat/app")
@JsNonModule
private external object firebaseAll {
    fun initializeApp(config: dynamic): dynamic
    fun auth(): dynamic
    fun database(): dynamic
}

object FirebaseClient {
    private var initialized = false

    // Replace with your Firebase project config
    var firebaseConfig: dynamic = js("({})")

    fun initIfNeeded() {
        if (!initialized) {
            firebaseAll.initializeApp(firebaseConfig)
            initialized = true
        }
    }

    suspend fun signInAnonymously(): String {
        initIfNeeded()
        val auth = firebaseAll.auth()
        val result = auth.signInAnonymously()
        val cred = result.unsafeCast<Promise<dynamic>>().await()
        return cred.user.uid as String
    }

    fun onMatches(callback: (dynamic) -> Unit) {
        initIfNeeded()
        val db = firebaseAll.database()
        val matchesRef = db.ref("matches")
        matchesRef.on("child_added", { snap: dynamic ->
            callback(snap)
        })
    }

    fun pushWaitingEntry(uid: String): dynamic {
        initIfNeeded()
        val db = firebaseAll.database()
        val waitingRef = db.ref("waiting")
        return waitingRef.push(js("({ uid: uid, ts: firebaseAll.database.ServerValue.TIMESTAMP })"))
    }

    fun onWaiting(callback: (dynamic) -> Unit) {
        initIfNeeded()
        val db = firebaseAll.database()
        val waitingRef = db.ref("waiting")
        waitingRef.on("value", { snap: dynamic -> callback(snap) })
    }

    fun removeWaiting(key: String) {
        initIfNeeded()
        val db = firebaseAll.database()
        db.ref("waiting").child(key).remove()
    }

    fun createMatch(players: Array<String>, bestOf: Int): dynamic {
        initIfNeeded()
        val db = firebaseAll.database()
        val initial = js("({ players: players, ts: firebaseAll.database.ServerValue.TIMESTAMP, bestOf: bestOf, scores: {}, rounds: [], currentRound: 0, state: 'ongoing' })")
        val matchRef = db.ref("matches").push(initial)
        return matchRef
    }

    fun onMatch(matchId: String, callback: (dynamic) -> Unit) {
        initIfNeeded()
        val db = firebaseAll.database()
        db.ref("matches").child(matchId).on("value", { snap: dynamic -> callback(snap) })
    }

    fun updateMatch(matchId: String, obj: dynamic) {
        initIfNeeded()
        val db = firebaseAll.database()
        db.ref("matches").child(matchId).update(obj)
    }

    fun setRoundSecret(matchId: String, roundIdx: Int, secret: String, setterUid: String) {
        initIfNeeded()
        val db = firebaseAll.database()
        val path = "matches/" + matchId + "/rounds/" + roundIdx
        db.ref(path).update(js("({ secret: secret, setter: setterUid })"))
    }

    fun pushGuess(matchId: String, roundIdx: Int, guessObj: dynamic) {
        initIfNeeded()
        val db = firebaseAll.database()
        val path = "matches/" + matchId + "/rounds/" + roundIdx + "/guesses"
        db.ref(path).push(guessObj)
    }

    fun pushRound(matchId: String, roundObj: dynamic) {
        initIfNeeded()
        val db = firebaseAll.database()
        val path = "matches/" + matchId + "/rounds"
        return db.ref(path).push(roundObj)
    }

    fun setRoundWinner(matchId: String, roundIdx: Int, winnerUid: String) {
        initIfNeeded()
        val db = firebaseAll.database()
        val path = "matches/" + matchId + "/rounds/" + roundIdx
        db.ref(path).update(js("({ winner: winnerUid })"))
        // increment score with transaction
        val scoreRef = db.ref("matches").child(matchId).child("scores").child(winnerUid)
        scoreRef.transaction({ current: dynamic ->
            if (current == null) return@transaction 1
            return@transaction (current as Int) + 1
        }, js("null"))
    }

    fun advanceRound(matchId: String, nextSetterUid: String) {
        initIfNeeded()
        val db = firebaseAll.database()
        val matchRef = db.ref("matches").child(matchId)
        matchRef.child("currentRound").transaction({ cur: dynamic ->
            val next = (if (cur == null) 0 else cur as Int) + 1
            next
        }, js("null"))
        // create empty next round
        val roundsRef = db.ref("matches").child(matchId).child("rounds")
        roundsRef.child("" + (js("Object.keys({})") as String)).push(js("({ setter: nextSetterUid })"))
    }
}

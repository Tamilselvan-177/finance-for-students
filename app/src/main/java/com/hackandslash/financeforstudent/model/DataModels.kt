package com.hackandslash.financeforstudent.model

import com.google.gson.annotations.SerializedName

// User state
data class UserState(
    val id: String,
    val name: String,
    val level: Int,
    val zone: Int,           // 1, 2, 3, or 4
    val xp: Int,
    val xpToNext: Int,
    val hp: Int,             // 0–100
    val streak: Int,
    val phase: Int,
    val monthlySaved: Int,
    val monthlyIncome: Int,
    val monthlySpent: Int,
    val budgetLeft: Int
)

// Home screen
data class HomeData(
    val user: UserState,
    val streakDays: List<StreakDay>,
    val coachMessage: String,
    val stats: List<StatCard>,
    val zoneQuest: ZoneQuest,
    val missions: List<Mission>,
    val badges: List<Badge>,
    val leaderboard: List<LeaderboardEntry> = emptyList()
)

data class StreakDay(
    val dayLabel: String,     // "M", "T", "W" etc
    val status: String        // "done", "today", "missed", "future"
)

data class StatCard(
    val label: String,
    val value: String,
    val icon: String,
    val accentZone: String    // "teal", "rose", "plum", "gold"
)

data class ZoneQuest(
    val title: String,
    val description: String,
    val progressPercent: Int,
    val condition1Label: String,
    val condition1Done: Boolean,
    val condition2Label: String,
    val condition2Done: Boolean
)

data class Mission(
    val id: String,
    val title: String,
    val xpReward: Int,
    val progressPercent: Int,
    val icon: String,
    val accentZone: String,
    val completed: Boolean
)

data class Badge(
    val id: String,
    val name: String,
    val icon: String,
    val subtitle: String,
    val earned: Boolean
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val xp: Int,
    val isCurrentUser: Boolean = false
)

// Track screen
data class PendingSMSTransaction(
    val id: String,
    @SerializedName("raw_sms")
    val rawSMS: String,
    val amount: Int,
    val merchant: String,
    val category: String,
    val type: String          // "debit" or "credit"
)

data class ParsedTransaction(
    val amount: Int,
    val category: String,
    val type: String,
    val note: String
)

data class ManualEntry(
    val amount: Int,
    val category: String,
    val type: String,
    val note: String
)

data class TransactionHistoryItem(
    val id: Int,
    val amount: Int,
    val category: String,
    val type: String,
    val source: String,
    val merchant: String = "",
    val note: String = "",
    val date: String = "",
    val confirmed: Boolean = true
)

data class TransactionHistoryPage(
    val results: List<TransactionHistoryItem> = emptyList(),
    val page: Int = 1,
    val pageSize: Int = 20,
    val hasMore: Boolean = false
)

// Levels screen
data class LevelMap(
    val user: UserState,
    val zones: List<ZoneData>
)

data class ZoneData(
    val zoneNumber: Int,
    val title: String,
    val theme: String,        // "rose", "gold", "teal", "plum"
    val status: String,       // "active", "locked", "complete"
    val levels: List<LevelNode>
)

data class LevelNode(
    @SerializedName("level_number")
    val levelNumber: Int,
    val status: String,       // "complete", "current", "unlocked", "locked"
    val title: String
)

// Level detail screen
data class LevelDetail(
    @SerializedName("level_number")
    val levelNumber: Int,
    val zone: Int,
    val title: String,
    @SerializedName("lesson_text")
    val lessonText: String,
    @SerializedName("example_template")
    val exampleText: String,
    @SerializedName("quiz_questions")
    val quiz: List<QuizQuestion>,
    val mission: MissionDetail? = null,
    @SerializedName("is_gate_level")
    val isGateLevel: Boolean = false,
    val practical: PracticalTask?,
    @SerializedName("xp_reward")
    val xpReward: Int
)

data class QuizQuestion(
    val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = -1,
    val explanation: String = ""
)

data class MissionDetail(
    val title: String = "",
    val description: String = "",
    val xpReward: Int = 0,
    val completed: Boolean = false
)

data class PracticalTask(
    val prompt: String = "",
    val scenarioText: String = "",
    val inputFields: List<InputField> = emptyList(),
    val rubric: String = ""
)

data class InputField(
    val id: String = "",
    val label: String = "",
    val placeholder: String = "",
    val type: String = "text"          // "number", "text", "select"
)

data class QuizSubmitRequest(
    val answers: List<Int>
)

// Coach screen
data class CoachMessage(
    val id: String,
    val role: String,         // "ai" or "user"
    val text: String,
    val xpEarned: Int
)

data class CoachData(
    val zone: Int,
    val focusArea: String,
    val chatHistory: List<CoachMessage>,
    val quickChips: List<String>
)

data class CoachChatRequest(
    val message: String
)

// Zone unlock
data class ZoneUnlockData(
    val unlockedZone: Int,
    val title: String,
    val subtitle: String,
    val xpEarned: Int,
    val nextZonePreview: String
)

// XP and HP events
data class ActionResult(
    @SerializedName("xp_earned")
    val xpEarned: Int = 0,
    @SerializedName("hp_changed")
    val hpChange: Int = 0,
    @SerializedName("new_xp")
    val newXP: Int = 0,
    @SerializedName("new_hp")
    val newHP: Int = 0,
    @SerializedName("level_up")
    val levelUp: Boolean = false,
    @SerializedName("zone_unlock")
    val zoneUnlock: Boolean = false,
    val message: String = ""
)

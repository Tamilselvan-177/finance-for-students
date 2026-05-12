package com.hackandslash.financeforstudent.mock

import com.hackandslash.financeforstudent.model.ActionResult
import com.hackandslash.financeforstudent.model.Badge
import com.hackandslash.financeforstudent.model.CoachData
import com.hackandslash.financeforstudent.model.CoachMessage
import com.hackandslash.financeforstudent.model.HomeData
import com.hackandslash.financeforstudent.model.InputField
import com.hackandslash.financeforstudent.model.LevelDetail
import com.hackandslash.financeforstudent.model.LevelMap
import com.hackandslash.financeforstudent.model.LevelNode
import com.hackandslash.financeforstudent.model.LeaderboardEntry
import com.hackandslash.financeforstudent.model.Mission
import com.hackandslash.financeforstudent.model.MissionDetail
import com.hackandslash.financeforstudent.model.PendingSMSTransaction
import com.hackandslash.financeforstudent.model.PracticalTask
import com.hackandslash.financeforstudent.model.QuizQuestion
import com.hackandslash.financeforstudent.model.StatCard
import com.hackandslash.financeforstudent.model.StreakDay
import com.hackandslash.financeforstudent.model.UserState
import com.hackandslash.financeforstudent.model.ZoneData
import com.hackandslash.financeforstudent.model.ZoneQuest
import com.hackandslash.financeforstudent.model.ZoneUnlockData

object MockData {

    val homeData = HomeData(
        user = UserState(
            id = "u1",
            name = "Arun",
            level = 12,
            zone = 1,
            xp = 620,
            xpToNext = 1000,
            hp = 82,
            streak = 7,
            phase = 1,
            monthlySaved = 3190,
            monthlyIncome = 8400,
            monthlySpent = 5210,
            budgetLeft = 790
        ),
        streakDays = listOf(
            StreakDay("M", "done"),
            StreakDay("T", "done"),
            StreakDay("W", "done"),
            StreakDay("T", "done"),
            StreakDay("F", "done"),
            StreakDay("S", "done"),
            StreakDay("S", "today")
        ),
        coachMessage = "You are 76% to Zone 2. Save ₹1,010 more and keep your streak for 8 more days. Cut one food delivery to get there faster.",
        stats = listOf(
            StatCard("Income", "₹8,400", "💰", "teal"),
            StatCard("Spent", "₹5,210", "🛒", "rose"),
            StatCard("Saved", "₹3,190", "🏦", "plum"),
            StatCard("Budget left", "₹790", "🎯", "gold")
        ),
        zoneQuest = ZoneQuest(
            title = "Zone 2 unlock quest",
            description = "Save ₹4,200 + 15-day streak",
            progressPercent = 76,
            condition1Label = "₹3,190 / ₹4,200 saved",
            condition1Done = false,
            condition2Label = "7 / 15 streak days",
            condition2Done = false
        ),
        missions = listOf(
            Mission("m1", "Log 3 expenses today", 80, 66, "📝", "plum", false),
            Mission("m2", "Stay under food budget", 100, 60, "🥗", "teal", false),
            Mission("m3", "Chat with coach", 50, 0, "💬", "gold", false)
        ),
        badges = listOf(
            Badge("b1", "Streak keeper", "🌿", "7 days", true),
            Badge("b2", "First save", "💰", "₹1,000", true),
            Badge("b3", "Budget boss", "🎯", "7d under", true),
            Badge("b4", "Zone 2 hero", "⚔️", "Locked", false),
            Badge("b5", "Investor", "📈", "Locked", false)
        ),
        leaderboard = listOf(
            LeaderboardEntry(rank = 1, name = "Nisha", xp = 1820),
            LeaderboardEntry(rank = 2, name = "Rahul", xp = 1490),
            LeaderboardEntry(rank = 3, name = "Arun", xp = 620, isCurrentUser = true),
            LeaderboardEntry(rank = 4, name = "Meena", xp = 540),
            LeaderboardEntry(rank = 5, name = "Kiran", xp = 410)
        )
    )

    val pendingSMS = listOf(
        PendingSMSTransaction(
            id = "s1",
            rawSMS = "HDFC Bank: ₹180 debited at Swiggy",
            amount = 180,
            merchant = "Swiggy",
            category = "Food",
            type = "debit"
        ),
        PendingSMSTransaction(
            id = "s2",
            rawSMS = "UPI: ₹500 credited from Rahul",
            amount = 500,
            merchant = "Rahul",
            category = "Income",
            type = "credit"
        )
    )

    val levelMap = LevelMap(
        user = homeData.user,
        zones = listOf(
            ZoneData(
                zoneNumber = 1,
                title = "Money Awareness",
                theme = "rose",
                status = "active",
                levels = buildZoneLevels(start = 1, end = 25, current = 12, locked = false)
            ),
            ZoneData(
                zoneNumber = 2,
                title = "Career Launchpad",
                theme = "gold",
                status = "locked",
                levels = buildZoneLevels(start = 26, end = 50, current = 0, locked = true)
            ),
            ZoneData(
                zoneNumber = 3,
                title = "Investing Basics",
                theme = "teal",
                status = "locked",
                levels = buildZoneLevels(start = 51, end = 75, current = 0, locked = true)
            ),
            ZoneData(
                zoneNumber = 4,
                title = "Financial Freedom",
                theme = "plum",
                status = "locked",
                levels = buildZoneLevels(start = 76, end = 100, current = 0, locked = true)
            )
        )
    )

    val levelDetailsByNumber: Map<Int, LevelDetail> = listOf(
        levelDetail1(),
        levelDetail2(),
        levelDetail3(),
        levelDetail4(),
        levelDetail5()
    ).associateBy { it.levelNumber }

    val coachData = CoachData(
        zone = 1,
        focusArea = "Zone 1 · Expense awareness",
        chatHistory = listOf(
            CoachMessage(
                id = "c1",
                role = "ai",
                text = "Hey Arun! 🔥 7-day streak is incredible. You've saved ₹3,190 — just ₹1,010 more to unlock Zone 2: Career Launchpad!",
                xpEarned = 0
            ),
            CoachMessage(
                id = "c2",
                role = "ai",
                text = "Your top spend this week: 🍜 Food 40% · 🚌 Transport 18% · 🛍️ Shopping 12%",
                xpEarned = 0
            )
        ),
        quickChips = listOf(
            "How do I save more?",
            "What is Zone 2?",
            "Analyse my food spend",
            "How to earn from skills?"
        )
    )

    val zoneUnlockData = ZoneUnlockData(
        unlockedZone = 2,
        title = "Zone 2 unlocked!",
        subtitle = "Skill income · 15-day streak · saved ₹4,200",
        xpEarned = 280,
        nextZonePreview = "Next: Career Launchpad — skills, resume builder, internships"
    )

    fun actionResult(
        xpEarned: Int,
        hpChange: Int = 0,
        currentXP: Int = homeData.user.xp,
        currentHP: Int = homeData.user.hp,
        xpToNext: Int = homeData.user.xpToNext,
        level: Int = homeData.user.level,
        zone: Int = homeData.user.zone,
        message: String = "+$xpEarned XP earned!"
    ): ActionResult {
        val newXP = (currentXP + xpEarned).coerceAtMost(xpToNext)
        val newHP = (currentHP + hpChange).coerceIn(0, 100)
        val levelUp = currentXP < xpToNext && newXP >= xpToNext
        val zoneUnlock = (zone == 1 && level >= 25) // placeholder; real logic lives in backend
        return ActionResult(
            xpEarned = xpEarned,
            hpChange = hpChange,
            newXP = newXP,
            newHP = newHP,
            levelUp = levelUp,
            zoneUnlock = zoneUnlock,
            message = message
        )
    }

    private fun buildZoneLevels(
        start: Int,
        end: Int,
        current: Int,
        locked: Boolean
    ): List<LevelNode> {
        return (start..end).map { level ->
            val status = when {
                locked -> "locked"
                level < current -> "complete"
                level == current -> "current"
                else -> "unlocked"
            }
            LevelNode(
                levelNumber = level,
                status = status,
                title = when (level % 5) {
                    0 -> "Gate: Practical"
                    else -> "Lesson"
                }
            )
        }
    }

    private fun levelDetail1(): LevelDetail = LevelDetail(
        levelNumber = 1,
        zone = 1,
        title = "Why tracking matters",
        lessonText = "Tracking is the foundation of financial freedom.\n\nIf you don’t track, you can’t see patterns. If you can’t see patterns, you can’t change them.\n\nToday, your only goal is to log one real expense — no judgement, just awareness.",
        exampleText = "Example: If you spend ₹120/day on snacks, that’s ~₹3,600/month — enough for a basic SIP later.",
        quiz = listOf(
            QuizQuestion(
                id = "q1",
                question = "What is the #1 reason students fail to save money?",
                options = listOf("Low income", "No tracking", "No investment knowledge", "No bank account"),
                correctIndex = 1,
                explanation = "Without tracking, spending stays invisible — and invisible spending always wins."
            ),
            QuizQuestion(
                id = "q2",
                question = "Which action builds awareness fastest?",
                options = listOf("Buying stocks", "Watching finance videos", "Logging expenses daily", "Opening a credit card"),
                correctIndex = 2,
                explanation = "Daily logging creates immediate feedback loops that change behaviour."
            ),
            QuizQuestion(
                id = "q3",
                question = "Tracking first helps you…",
                options = listOf("Earn more instantly", "Spend without guilt", "See where money leaks", "Avoid all problems"),
                correctIndex = 2,
                explanation = "You can’t fix what you can’t measure."
            )
        ),
        mission = MissionDetail(
            title = "Log one expense today",
            description = "Open Track and add one real expense (any amount).",
            xpReward = 100,
            completed = false
        ),
        isGateLevel = false,
        practical = null,
        xpReward = 80
    )

    private fun levelDetail2(): LevelDetail = LevelDetail(
        levelNumber = 2,
        zone = 1,
        title = "Categories that make sense",
        lessonText = "Categories remove confusion.\n\nWhen you group spends (Food/Transport/Shopping/Study/Fun/Health), patterns become obvious.\n\nKeep categories simple. The goal is consistency, not perfection.",
        exampleText = "Your top category this week is Food. Try splitting it into meals vs snacks to see the real driver.",
        quiz = listOf(
            QuizQuestion(
                id = "q1",
                question = "Swiggy spend should be categorised as…",
                options = listOf("Study", "Food", "Transport", "Income"),
                correctIndex = 1,
                explanation = "Food delivery and restaurants always go under Food."
            ),
            QuizQuestion(
                id = "q2",
                question = "Why keep categories simple?",
                options = listOf("It looks nicer", "It reduces decision fatigue", "It increases income", "It removes taxes"),
                correctIndex = 1,
                explanation = "Simple categories make it easy to log every time."
            ),
            QuizQuestion(
                id = "q3",
                question = "Which is the best starting set of categories?",
                options = listOf("20 detailed categories", "Only one category", "6–8 broad categories", "No categories"),
                correctIndex = 2,
                explanation = "Broad categories are enough to reveal patterns without friction."
            )
        ),
        mission = MissionDetail(
            title = "Log 3 expenses across 3 categories",
            description = "Food, Transport, and Fun are great starters.",
            xpReward = 100,
            completed = false
        ),
        isGateLevel = false,
        practical = null,
        xpReward = 80
    )

    private fun levelDetail3(): LevelDetail = LevelDetail(
        levelNumber = 3,
        zone = 1,
        title = "Cash vs UPI vs card",
        lessonText = "Different payment modes feel different.\n\nCash feels painful, UPI feels instant, card feels delayed.\n\nTracking removes the illusion — every payment becomes real again.",
        exampleText = "Try logging one cash expense and one UPI expense today. You’ll notice which one you forget more often.",
        quiz = listOf(
            QuizQuestion(
                id = "q1",
                question = "Which mode is easiest to forget?",
                options = listOf("Cash", "UPI", "Card", "All equally"),
                correctIndex = 2,
                explanation = "Card spending is delayed and often feels less ‘real’."
            ),
            QuizQuestion(
                id = "q2",
                question = "Tracking helps because it…",
                options = listOf("Stops spending", "Makes every spend visible", "Doubles income", "Removes fees"),
                correctIndex = 1,
                explanation = "Visibility changes behaviour."
            ),
            QuizQuestion(
                id = "q3",
                question = "If you can track only one thing, start with…",
                options = listOf("Big spends only", "Random spends", "Every spend", "Only income"),
                correctIndex = 2,
                explanation = "Small daily spends compound into big leaks."
            )
        ),
        mission = MissionDetail(
            title = "Log 1 cash + 1 UPI spend",
            description = "Record two expenses using different payment modes.",
            xpReward = 100,
            completed = false
        ),
        isGateLevel = false,
        practical = null,
        xpReward = 80
    )

    private fun levelDetail4(): LevelDetail = LevelDetail(
        levelNumber = 4,
        zone = 1,
        title = "Invisible spends under ₹50",
        lessonText = "The real enemy is the invisible spend.\n\nSmall purchases feel harmless, but they repeat.\n\nYour goal: spot and write down 3 tiny spends from today.",
        exampleText = "₹30 chai + ₹20 snack + ₹40 recharge = ₹90/day → ~₹2,700/month.",
        quiz = listOf(
            QuizQuestion(
                id = "q1",
                question = "Why do small spends hurt the most?",
                options = listOf("They are always unnecessary", "They repeat daily", "They are taxed more", "They are illegal"),
                correctIndex = 1,
                explanation = "Frequency makes small amounts powerful."
            ),
            QuizQuestion(
                id = "q2",
                question = "The best fix for invisible spends is…",
                options = listOf("Ignore them", "Track them for 7 days", "Borrow money", "Invest immediately"),
                correctIndex = 1,
                explanation = "Once you see them clearly, you naturally reduce them."
            ),
            QuizQuestion(
                id = "q3",
                question = "A ₹40/day habit costs about…",
                options = listOf("₹400/month", "₹800/month", "₹1,200/month", "₹2,000/month"),
                correctIndex = 2,
                explanation = "₹40 × 30 ≈ ₹1,200/month."
            )
        ),
        mission = MissionDetail(
            title = "List 3 invisible spends",
            description = "Anything under ₹50 counts. Log them if possible.",
            xpReward = 100,
            completed = false
        ),
        isGateLevel = false,
        practical = null,
        xpReward = 80
    )

    private fun levelDetail5(): LevelDetail = LevelDetail(
        levelNumber = 5,
        zone = 1,
        title = "Review: your first week",
        lessonText = "This is your first checkpoint.\n\nYou’ve tracked enough to see your patterns.\n\nNow prove it: categorise transactions correctly and set the habit.",
        exampleText = "Your biggest pattern: Food is 40% this week. Cutting just 10% saves ~₹90/week.",
        quiz = listOf(
            QuizQuestion(
                id = "q1",
                question = "A budget is…",
                options = listOf("A punishment", "A plan for your money", "A bank feature", "A loan"),
                correctIndex = 1,
                explanation = "A budget is simply a plan — it gives your money a job."
            ),
            QuizQuestion(
                id = "q2",
                question = "The best weekly review habit is…",
                options = listOf("Ignore expenses", "Check totals by category", "Only track income", "Spend leftover"),
                correctIndex = 1,
                explanation = "Category totals show exactly where to adjust."
            ),
            QuizQuestion(
                id = "q3",
                question = "If you miss tracking for 1 day, you should…",
                options = listOf("Quit", "Double spend", "Log again tomorrow", "Delete the app"),
                correctIndex = 2,
                explanation = "Consistency beats perfection — restart immediately."
            )
        ),
        mission = MissionDetail(
            title = "Do a 5-minute weekly review",
            description = "Open Home → check your top category and set one small cut for next week.",
            xpReward = 100,
            completed = false
        ),
        isGateLevel = true,
        practical = PracticalTask(
            prompt = "Gate — categorise 10 transactions",
            scenarioText = "Categorise 10 transactions correctly. You need 7/10 to pass.\n\n(We’ll simulate this with a short form for now.)",
            inputFields = listOf(
                InputField("t1", "Swiggy ₹180", "Select category", "select"),
                InputField("t2", "Uber ₹120", "Select category", "select"),
                InputField("t3", "College notes ₹60", "Select category", "select")
            ),
            rubric = "Score higher when categories match common sense: Swiggy=Food, Uber=Transport, Notes=Study."
        ),
        xpReward = 200
    )
}


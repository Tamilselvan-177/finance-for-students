from django.core.management.base import BaseCommand
from levels.models import Level


def build_lesson_text(title: str, zone_name: str) -> str:
    return (
        f"{title} is part of the {zone_name} journey.\n\n"
        f"This lesson explains why {title.lower()} matters for students and how to apply it in daily money decisions.\n\n"
        "Focus on one practical action you can use this week so the concept becomes a habit, not just theory."
    )


def build_example_text(title: str, zone_idx: int) -> str:
    examples = [
        f"For example, after learning {title.lower()}, you might notice a small daily expense pattern and reduce it before it becomes a monthly leak.",
        f"For example, {title.lower()} can help you turn a student skill into a small income stream with a clearer plan and better execution.",
        f"For example, {title.lower()} helps you compare risk, consistency, and long-term growth before putting money into an investment.",
        f"For example, {title.lower()} can improve how you build wealth, evaluate opportunities, and avoid avoidable mistakes."
    ]
    return examples[zone_idx]


def build_quiz_questions(title: str, zone_idx: int) -> list[dict]:
    if zone_idx == 0:
        return [
            {
                "id": "q1",
                "question": f"What is the best first step when learning '{title}'?",
                "options": [
                    "Observe your current money habits clearly",
                    "Ignore small expenses",
                    "Wait until next month"
                ],
                "correctIndex": 0,
                "explanation": "Awareness comes first. You need to see your real pattern before you can improve it."
            },
            {
                "id": "q2",
                "question": f"How does '{title}' usually help a student most?",
                "options": [
                    "By hiding spending problems",
                    "By making decisions visible and measurable",
                    "By increasing fees automatically"
                ],
                "correctIndex": 1,
                "explanation": "Most zone 1 lessons work by making money behaviour visible so you can correct it early."
            },
            {
                "id": "q3",
                "question": f"What should you do after understanding '{title}'?",
                "options": [
                    "Take one small repeatable action this week",
                    "Delete old transactions",
                    "Stop checking your budget"
                ],
                "correctIndex": 0,
                "explanation": "Student finance improves through small repeatable actions, not one-time motivation."
            }
        ]

    if zone_idx == 1:
        return [
            {
                "id": "q1",
                "question": f"Why is '{title}' important for student earning?",
                "options": [
                    "It helps you build income with structure",
                    "It removes the need for effort",
                    "It guarantees instant placement"
                ],
                "correctIndex": 0,
                "explanation": "Zone 2 focuses on earning systems, clarity, and consistent execution."
            },
            {
                "id": "q2",
                "question": f"What is the strongest mindset for '{title}'?",
                "options": [
                    "Apply randomly",
                    "Show value clearly and keep improving",
                    "Wait for luck"
                ],
                "correctIndex": 1,
                "explanation": "Career growth comes from clear value, iteration, and steady follow-through."
            },
            {
                "id": "q3",
                "question": f"When using '{title}', what should a student track?",
                "options": [
                    "Only failures",
                    "Progress, quality, and outcomes",
                    "Nothing at all"
                ],
                "correctIndex": 1,
                "explanation": "Tracking progress helps you improve your earning strategy over time."
            }
        ]

    if zone_idx == 2:
        return [
            {
                "id": "q1",
                "question": f"What is the safest takeaway from '{title}' for a beginner investor?",
                "options": [
                    "Understand the concept before investing",
                    "Invest without a plan",
                    "Chase only quick returns"
                ],
                "correctIndex": 0,
                "explanation": "Zone 3 is about disciplined learning before committing money."
            },
            {
                "id": "q2",
                "question": f"Which habit supports '{title}' best?",
                "options": [
                    "Consistency and patience",
                    "Emotional panic",
                    "Copying rumors"
                ],
                "correctIndex": 0,
                "explanation": "Good investing habits are usually slow, steady, and repeatable."
            },
            {
                "id": "q3",
                "question": f"Why does '{title}' matter in long-term wealth building?",
                "options": [
                    "It helps reduce informed decision-making",
                    "It improves risk-aware decisions over time",
                    "It guarantees profit every month"
                ],
                "correctIndex": 1,
                "explanation": "These lessons improve the quality of long-term investment decisions."
            }
        ]

    return [
        {
            "id": "q1",
            "question": f"What is the smart way to approach '{title}'?",
            "options": [
                "Use strategy and long-term thinking",
                "Act without understanding",
                "Ignore consequences"
            ],
            "correctIndex": 0,
            "explanation": "Zone 4 lessons build mature decision-making around wealth and freedom."
        },
        {
            "id": "q2",
            "question": f"What does '{title}' usually require most?",
            "options": [
                "Short-term excitement only",
                "Clarity, discipline, and review",
                "No planning"
            ],
            "correctIndex": 1,
            "explanation": "Advanced finance topics reward careful planning and disciplined execution."
        },
        {
            "id": "q3",
            "question": f"What is the best student habit after learning '{title}'?",
            "options": [
                "Apply it in one realistic personal plan",
                "Forget it immediately",
                "Take random risks"
            ],
            "correctIndex": 0,
            "explanation": "A realistic plan turns advanced concepts into practical financial progress."
        }
    ]


class Command(BaseCommand):
    help = "Seeds the database with 100 levels as per product documentation"

    def handle(self, *args, **options):
        self.stdout.write("Seeding levels...")

        # Level data simplified for seeding
        zones = [
            ("Money Awareness", "rose"),
            ("Career Launchpad", "gold"),
            ("Investing Basics", "teal"),
            ("Financial Freedom", "plum")
        ]

        topics = [
            # Zone 1 (1-25)
            "Why tracking matters", "Categories", "Cash vs UPI", "The invisible spend", "Review: Awareness",
            "What is a budget", "The 50-30-20 rule", "Setting limits", "Going over budget", "Budget mastery",
            "Pay yourself first", "Daily savings habit", "Emergency fund", "Short-term goals", "Savings review",
            "Ordering vs Cooking", "FOMO spending", "Impulse buying", "Needs vs wants", "Psychology review",
            "What is inflation", "Interest vs Inflation", "Future value", "Cost of waiting", "Zone 1 Final Gate",
            # Zone 2 (26-50)
            "Skill identification", "Job types", "Student earning", "Time management", "Skill review",
            "ATS Resumes", "STAR method", "LinkedIn for students", "Portfolio vs Resume", "Resume gate",
            "Job platforms", "Cold emailing", "Filtering jobs", "Referrals", "Application gate",
            "Freelance profiles", "Pricing work", "Client communication", "Delivery checklist", "Freelance gate",
            "Freelance income", "TDS basics", "Invoicing", "20% rule", "Zone 2 Final Gate",
            # Zone 3 (51-75)
            "Savings vs Investing", "Asset classes", "Risk and return", "Mutual fund basics", "Investing intro",
            "SIP power", "Fund types", "Starting a SIP", "Market crashes", "SIP gate",
            "What is Nifty 50", "Index vs Active", "Performance review", "Expense ratio", "Index fund gate",
            "Fixed deposits", "Recurring deposits", "Liquid funds", "Government bonds", "Fixed income gate",
            "Diversification", "Asset allocation", "Rebalancing", "Portfolio health", "Zone 3 Final Gate",
            # Zone 4 (76-100)
            "What is a stock", "Exchanges", "Stock charts", "P/E and Cap", "Stock basics",
            "What is an IPO", "Applying for IPO", "GMP signals", "IPO strategies", "IPO gate",
            "Tax slabs", "Section 80C", "LTCG vs STCG", "ITR basics", "Tax gate",
            "What is FIRE", "FIRE number", "4% rule", "Net worth", "FIRE gate",
            "Passive income types", "Dividend portfolio", "Digital products", "Freedom milestone", "Freedom Gate"
        ]

        for i in range(1, 101):
            zone_idx = (i - 1) // 25
            zone_name = zones[zone_idx][0]
            title = topics[i-1] if i-1 < len(topics) else f"Topic for level {i}"

            Level.objects.update_or_create(
                level_number=i,
                defaults={
                    "zone": zone_idx + 1,
                    "title": title,
                    "lesson_text": build_lesson_text(title, zone_name),
                    "example_template": build_example_text(title, zone_idx),
                    "quiz_questions": build_quiz_questions(title, zone_idx),
                    "xp_reward": 80 + (i * 2),
                    "hp_penalty_fail": 20 if i % 5 == 0 else 0
                }
            )

        self.stdout.write(self.style.SUCCESS(f"Successfully seeded 100 levels!"))

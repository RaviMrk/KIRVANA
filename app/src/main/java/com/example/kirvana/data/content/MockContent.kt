package com.example.kirvana.data.content

import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.ArticleSection
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.data.model.GalleryImage
import com.example.kirvana.data.model.TranscriptLine
import com.example.kirvana.data.model.Video

object MockContent {

    private const val REVIEWER = "Dr. Priya Raman, MD, FACC"
    private const val CARDIOLOGIST = "Dr. Priya Raman, cardiologist"
    private const val NUTRITION_CREDIT = "KIRVANA Nutrition Team · Reviewed by a registered dietitian"

    private val bpExplained = ContentItem(
        id = "bp-explained",
        type = ContentType.ARTICLE,
        category = Category.HEART_HEALTH,
        title = "Your blood pressure numbers, explained",            // verbatim S-15a
        meta = "6 min read · American Heart Association",            // verbatim S-15a
        imageCaption = "nurse checking blood pressure",              // verbatim S-15a
        featured = true,
        keywords = listOf("blood pressure", "heart", "systolic", "diastolic", "hypertension", "numbers", "reading"),
    )
    private val gentleExercises = ContentItem(
        id = "gentle-exercises",
        type = ContentType.VIDEO,
        category = Category.EXERCISE,
        title = "5 gentle exercises for a stronger heart",           // verbatim S-15a
        meta = "4 min watch · KIRVANA Care Team",                    // verbatim S-15a
        imageCaption = "seated arm raises",                          // verbatim S-17
        keywords = listOf("exercise", "chair", "seated", "stretch", "movement", "arms"),
    )
    private val bpAtHome = ContentItem(
        id = "bp-at-home",
        type = ContentType.ARTICLE,
        category = Category.HEART_HEALTH,
        title = "How to take your blood pressure at home",          // verbatim S-16b
        meta = "5 min read",                                         // verbatim S-16b
        imageCaption = "arm in a blood pressure cuff at a kitchen table",
        keywords = listOf("blood pressure", "monitor", "cuff", "measure", "home", "reading"),
    )
    private val heartMeals = ContentItem(
        id = "heart-meals",
        type = ContentType.GALLERY,
        category = Category.NUTRITION,
        title = "A week of heart-healthy meals",                    // verbatim S-18
        meta = "8 photos · KIRVANA Nutrition Team",
        imageCaption = "oatmeal, berries, walnuts",
        keywords = listOf("meals", "food", "recipes", "breakfast", "lunch", "dinner", "oats", "berries", "fibre", "cholesterol"),
    )
    private val potassiumFoods = ContentItem(
        id = "potassium-foods",
        type = ContentType.ARTICLE,
        category = Category.NUTRITION,
        title = "Swap some salt for potassium-rich foods",
        meta = "4 min read · KIRVANA Nutrition Team",
        imageCaption = "bananas, beans and spinach on a counter",
        keywords = listOf("potassium", "salt", "banana", "sodium", "food", "diet"),
    )
    private val walkPlan = ContentItem(
        id = "walk-plan",
        type = ContentType.ARTICLE,
        category = Category.EXERCISE,
        title = "A 10-minute walking plan for beginners",
        meta = "3 min read · KIRVANA Care Team",
        imageCaption = "two people walking in a park",
        keywords = listOf("walking", "walk", "exercise", "steps", "beginner", "activity"),
    )
    private val sleepHeart = ContentItem(
        id = "sleep-heart",
        type = ContentType.ARTICLE,
        category = Category.LIFESTYLE,
        title = "How sleep affects your heart",
        meta = "5 min read · KIRVANA Care Team",
        imageCaption = "bedroom in soft morning light",
        keywords = listOf("sleep", "rest", "snoring", "sleep apnea", "habits"),
    )

    /** Catalogue order. Mental Wellbeing intentionally has no items (empty-category state). */
    val items: List<ContentItem> = listOf(
        bpExplained, gentleExercises, bpAtHome, heartMeals, potassiumFoods, walkPlan, sleepHeart,
    )

    val articles: Map<String, Article> = listOf(
        Article(
            item = bpExplained,
            shortTitle = "Blood pressure, explained",                                      // verbatim S-16b
            dek = "What the top and bottom numbers mean, and when a reading is worth calling your doctor about.", // verbatim S-16a
            reviewer = REVIEWER,                                                           // verbatim S-16a
            sourceLine = "American Heart Association · Sep 2026 · 6 min",                  // verbatim S-16a
            heroCaption = "home blood pressure cuff",                                      // verbatim S-16a
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "A blood pressure reading has two numbers, like 128 over 82. Both tell your doctor how hard your heart is working.", // verbatim S-16a
                        "You don't need to remember every detail. Knowing what the numbers mean helps you notice changes and ask good questions at your next visit.",
                    ),
                ),
                ArticleSection(
                    heading = "What do the two numbers mean?",                                // verbatim S-16b
                    paragraphs = listOf(
                        "The top number is the pressure when your heart beats. The bottom number is the pressure when your heart rests between beats.", // verbatim S-16b
                        "Doctors call the top number systolic and the bottom number diastolic. Both matter, and either one can be too high.",
                    ),
                ),
                ArticleSection(
                    heading = "What is a healthy reading?",
                    paragraphs = listOf(
                        "For most adults, a reading under 120 over 80 is in the normal range. A top number from 120 to 129 is called elevated.",
                        "Readings of 130 over 80 or higher, when they happen again and again, may mean high blood pressure. Your doctor will look at your readings over time before deciding anything.",
                        "Your own goal may be different because of your age, health or medicines. Ask your doctor which numbers are right for you.",
                    ),
                ),
                ArticleSection(
                    heading = "When should I call my doctor?",
                    paragraphs = listOf(
                        "Call your doctor if your readings are higher than usual for several days in a row, or if they are often above the goal you agreed on.",
                        "If a reading is higher than 180 over 120, wait five minutes and check again. If it is still that high, call your doctor right away.",
                        "Call 911 if a high reading comes with chest pain, shortness of breath, back pain, numbness, weakness, a change in vision or trouble speaking.",
                    ),
                ),
            ),
            pullQuote = "One high reading isn't a diagnosis. What matters is the pattern over a few weeks.", // verbatim S-16b
            pullQuoteBy = CARDIOLOGIST,                                                    // verbatim S-16b
            relatedIds = listOf("bp-at-home"),
        ),
        Article(
            item = bpAtHome,
            shortTitle = "Blood pressure at home",
            dek = "A few simple habits make your home readings more accurate and more useful to your doctor.",
            reviewer = REVIEWER,
            sourceLine = "KIRVANA Care Team · Aug 2026 · 5 min",
            heroCaption = "upper-arm blood pressure monitor on a table",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Checking your blood pressure at home shows your doctor how your numbers look in everyday life, not just at the clinic.",
                    ),
                ),
                ArticleSection(
                    heading = "Before you start",
                    paragraphs = listOf(
                        "Use an upper-arm cuff that fits your arm. If you're not sure about the size, ask your pharmacist or care team to check it.",
                        "Avoid caffeine, exercise and smoking for 30 minutes before you measure. Use the bathroom first.",
                    ),
                ),
                ArticleSection(
                    heading = "How to sit",
                    paragraphs = listOf(
                        "Sit in a chair with your back supported and both feet flat on the floor. Don't cross your legs.",
                        "Rest your arm on a table so the cuff is at the level of your heart. Put the cuff on bare skin, not over a sleeve.",
                        "Sit quietly for five minutes before you start, and don't talk while the cuff is working.",
                    ),
                ),
                ArticleSection(
                    heading = "Take two readings",
                    paragraphs = listOf(
                        "Take two readings, one minute apart, in the morning and again in the evening. Write down both numbers, or let your monitor save them.",
                        "Bring your log or your monitor to your next visit so your doctor can see the pattern.",
                    ),
                ),
            ),
            pullQuote = "Sit still, feet flat, arm at heart level. Small habits make your numbers more accurate.",
            pullQuoteBy = CARDIOLOGIST,
            relatedIds = listOf("bp-explained"),
        ),
        Article(
            item = potassiumFoods,
            shortTitle = "Potassium-rich foods",
            dek = "Eating less salt and more potassium can help keep your blood pressure in a healthy range.",
            reviewer = "Dana Ortiz, RD, registered dietitian",
            sourceLine = "KIRVANA Nutrition Team · Jul 2026 · 4 min",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Most of the salt we eat comes from packaged and restaurant food, not from the salt shaker. Cutting back on salt and adding potassium-rich foods can help your heart.",
                    ),
                ),
                ArticleSection(
                    heading = "Why potassium helps",
                    paragraphs = listOf(
                        "Potassium helps your body get rid of extra sodium. It also helps ease tension in the walls of your blood vessels.",
                    ),
                ),
                ArticleSection(
                    heading = "Foods to try",
                    paragraphs = listOf(
                        "Bananas, oranges, potatoes with the skin on, beans, lentils, spinach, tomatoes and plain yogurt are all good sources.",
                        "Choose fresh or frozen vegetables without added sauces. Rinse canned beans to wash away some of the salt.",
                        "Season food with herbs, lemon, garlic or pepper instead of salt. Your taste buds adjust in a few weeks.",
                    ),
                ),
                ArticleSection(
                    heading = "Check with your doctor first",
                    paragraphs = listOf(
                        "If you have kidney disease or take certain blood pressure or heart medicines, too much potassium can be harmful. Ask your doctor before making big changes to what you eat.",
                    ),
                ),
            ),
            pullQuote = "Small swaps add up. Start with one meal a day.",
            pullQuoteBy = "Dana Ortiz, registered dietitian",
            relatedIds = listOf("heart-meals", "bp-explained"),
        ),
        Article(
            item = walkPlan,
            shortTitle = "10-minute walking plan",
            dek = "Start small and build up. Ten minutes a day is a good first step for your heart.",
            reviewer = REVIEWER,
            sourceLine = "KIRVANA Care Team · Jun 2026 · 3 min",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Walking is one of the easiest ways to be more active. You don't need special equipment, just comfortable shoes and a safe place to walk.",
                    ),
                ),
                ArticleSection(
                    heading = "Weeks 1 and 2",
                    paragraphs = listOf(
                        "Walk for 10 minutes on most days at a pace where you can still talk. If 10 minutes feels like too much, start with 5 and add a minute each day.",
                    ),
                ),
                ArticleSection(
                    heading = "Weeks 3 and 4",
                    paragraphs = listOf(
                        "Add a second 10-minute walk on a few days, or make one walk a little longer. Walking after meals is a good habit to build.",
                        "Track your steps or minutes so you can see your progress over time.",
                    ),
                ),
                ArticleSection(
                    heading = "Stay safe",
                    paragraphs = listOf(
                        "Warm up with a slow first few minutes and cool down at the end.",
                        "Stop and rest if you feel chest pain, dizziness or shortness of breath. Call your doctor if it happens again.",
                        "Talk to your doctor before starting a new activity plan, especially if you have a heart condition.",
                    ),
                ),
            ),
            pullQuote = "The best exercise is the one you'll keep doing.",
            pullQuoteBy = CARDIOLOGIST,
            relatedIds = listOf("gentle-exercises"),
        ),
        Article(
            item = sleepHeart,
            shortTitle = "Sleep and your heart",
            dek = "Good sleep gives your heart time to rest and recover.",
            reviewer = REVIEWER,
            sourceLine = "KIRVANA Care Team · May 2026 · 5 min",
            sections = listOf(
                ArticleSection(
                    heading = null,
                    paragraphs = listOf(
                        "Most adults need 7 to 9 hours of sleep a night. Regularly getting less can raise your risk of high blood pressure and heart disease.",
                    ),
                ),
                ArticleSection(
                    heading = "What happens while you sleep",
                    paragraphs = listOf(
                        "During deep sleep, your heart rate slows and your blood pressure drops. This gives your heart and blood vessels a break.",
                        "When sleep is short or broken, your blood pressure may stay higher for longer.",
                    ),
                ),
                ArticleSection(
                    heading = "Habits that help",
                    paragraphs = listOf(
                        "Go to bed and get up at the same time each day, even on weekends.",
                        "Keep your bedroom cool, dark and quiet. Put screens away 30 minutes before bed.",
                        "Avoid caffeine in the afternoon and large meals late in the evening.",
                    ),
                ),
                ArticleSection(
                    heading = "When to talk to your doctor",
                    paragraphs = listOf(
                        "Loud snoring, gasping during sleep or feeling very tired during the day can be signs of sleep apnea. It can be treated, so mention it at your next visit.",
                    ),
                ),
            ),
            pullQuote = "Sleep is not lost time. It's when your heart gets to slow down.",
            pullQuoteBy = CARDIOLOGIST,
            relatedIds = listOf("walk-plan", "bp-explained"),
        ),
    ).associateBy { it.item.id }

    val videos: Map<String, Video> = listOf(
        Video(
            item = gentleExercises,
            durationSec = 270,
            metaLine = "4 min 30 s · KIRVANA Care Team · Reviewed by Dr. Priya Raman", // verbatim S-17
            description = "Easy moves you can do from a chair. Stop if you feel chest pain, dizziness or shortness of breath.", // verbatim S-17
            transcript = listOf(
                TranscriptLine(0, "Welcome. Today we'll do five gentle moves you can do from a chair."),
                TranscriptLine(12, "Sit near the front of a sturdy chair with your feet flat on the floor."),
                TranscriptLine(26, "Go at your own pace. If you feel chest pain, dizziness or shortness of breath, stop and rest."),
                TranscriptLine(42, "Let's warm up with a few slow, deep breaths."),
                TranscriptLine(58, "Breathe in through your nose."),                // verbatim S-17
                TranscriptLine(65, "Breathe out slowly through your mouth."),
                TranscriptLine(72, "Sit tall and raise both arms slowly."),         // verbatim S-17
                TranscriptLine(90, "Lower them back down. Let's do that five more times."),
                TranscriptLine(120, "Next, march your feet in place, one at a time."),
                TranscriptLine(160, "Now roll your shoulders forward, then backward."),
                TranscriptLine(195, "Straighten one leg, hold for three seconds, then lower it. Switch legs."),
                TranscriptLine(235, "Finish with three slow breaths. Well done."),
                TranscriptLine(255, "Try these moves most days, and talk to your doctor before starting anything new."),
            ),
        ),
    ).associateBy { it.item.id }

    val galleries: Map<String, Gallery> = listOf(
        Gallery(
            item = heartMeals,
            images = listOf(
                GalleryImage(
                    title = "Start with the plate method",
                    body = "Fill half your plate with vegetables, a quarter with whole grains and a quarter with lean protein like fish, beans or chicken.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "plate with vegetables, brown rice and fish",
                ),
                GalleryImage(
                    title = "Shopping list basics",
                    body = "Stock up on oats, beans, frozen vegetables, fruit, unsalted nuts and plain yogurt. Check labels and choose lower-sodium options.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "grocery basket with vegetables and fruit",
                ),
                GalleryImage(
                    title = "Breakfast: oats with berries",                                    // verbatim S-18
                    body = "Oats have fibre that helps lower cholesterol. Add berries for sweetness instead of sugar, and a few walnuts for healthy fats.", // verbatim S-18
                    credit = NUTRITION_CREDIT,                                                 // verbatim S-18
                    imageCaption = "oatmeal, berries, walnuts",                                // verbatim S-18
                ),
                GalleryImage(
                    title = "Lunch: bean and vegetable soup",
                    body = "Make a big pot on Sunday for easy lunches. Use low-sodium broth and add herbs and garlic for flavour.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "bowl of bean and vegetable soup",
                ),
                GalleryImage(
                    title = "Snack: fruit and unsalted nuts",
                    body = "An apple or a handful of unsalted almonds keeps you going between meals without extra salt or sugar.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "apple slices and almonds",
                ),
                GalleryImage(
                    title = "Dinner: baked salmon with greens",
                    body = "Oily fish like salmon has omega-3 fats that are good for your heart. Aim for fish twice a week.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "baked salmon with green beans",
                ),
                GalleryImage(
                    title = "Dinner: chicken and vegetable stir-fry",
                    body = "Use lots of colourful vegetables and a little low-sodium soy sauce. Serve with brown rice for extra fibre.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "chicken and vegetable stir-fry in a pan",
                ),
                GalleryImage(
                    title = "Dessert: yogurt with fruit",
                    body = "Plain yogurt topped with sliced fruit is a sweet finish without added sugar. A little cinnamon adds flavour.",
                    credit = NUTRITION_CREDIT,
                    imageCaption = "yogurt topped with sliced peaches",
                ),
            ),
        ),
    ).associateBy { it.item.id }
}

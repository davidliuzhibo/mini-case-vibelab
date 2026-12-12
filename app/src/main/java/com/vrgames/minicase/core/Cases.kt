package com.vrgames.minicase.core

import com.vrgames.minicase.core.Action.EXAMINE
import com.vrgames.minicase.core.Action.LIFT
import com.vrgames.minicase.core.Action.OPEN
import com.vrgames.minicase.core.ClueKind.DEDUCTION
import com.vrgames.minicase.core.ClueKind.EVIDENCE
import com.vrgames.minicase.core.ClueKind.TESTIMONY

/**
 * The four cases, easiest first. All people, places and firms are invented; the settings (a
 * 1930s Shanghai lane house, a late-Qing water-town inn, a 1930s night train, a 1930s Peiping
 * theatre's backstage) are only backdrops.
 * Prop ids are node names in the case's model (tools/make_case*.py).
 */
object Cases {
    val all: List<Case> by lazy { listOf(wutong(), inn(), train(), opera()) }

    fun byId(id: String) = all.first { it.id == id }

    private fun e(id: String, title: String, text: String) = Clue(id, EVIDENCE, title, text)
    private fun t(id: String, title: String, text: String) = Clue(id, TESTIMONY, title, text)
    private fun d(id: String, title: String, text: String) = Clue(id, DEDUCTION, title, text)

    // ---- 1. 梧桐里的怀表 -------------------------------------------------------------------------

    private fun wutong() = Case(
        id = "wutong",
        number = 1,
        title = "The Wutong Lane Watch",
        place = "7 Wutong Lane, Shanghai",
        time = "Winter 1935",
        brief = "Mr. Zhou locked his heirloom gold watch in the parlor desk at nine last night. By nine this morning it was gone. The front door was barred overnight. No outsider came in. " +
            "The house is shared by Mrs. Lin, a seamstress in the back room, Mr. Chen, a painter upstairs at the front, and a young helper called Fu.",
        props = listOf(
            Prop("drawer", "Desk drawer", OPEN, gives = listOf("pry"), where = "Parlor desk drawer"),
            Prop("watchbox", "Empty watch case", EXAMINE, gives = listOf("paint"), needs = listOf("drawer"), hiddenSide = Side.BOTTOM, where = "Empty case in drawer (check bottom)", look = "Red velvet"),
            Prop("rentbook", "Rent book", EXAMINE, gives = listOf("rent"), where = "Rent book on parlor desk", look = "Accounts"),
            Prop("easel", "Oil painting", EXAMINE, gives = listOf("blue"), where = "Painting on front room easel", look = "An oil study"),
            Prop("knife", "Palette knife", EXAMINE, gives = listOf("knife"), hiddenSide = Side.RIGHT, where = "Front room table (turn to inspect edge)", look = "Mixing tool"),
            Prop("coat", "Old suit", EXAMINE, gives = listOf("ticket"), hiddenSide = Side.BACK, where = "Front room rack (check pocket)", look = "Worn garment"),
            Prop("sewing", "Sewing machine", EXAMINE, gives = listOf("order"), where = "Back room sewing machine", look = "Lin’s tool"),
            Prop("lamp", "Oil lamp", EXAMINE, gives = listOf("lamp"), where = "Back room lamp", look = "Kerosene"),
            Prop("shoes", "Cloth shoes", EXAMINE, gives = listOf("mud"), hiddenSide = Side.BOTTOM, where = "Fu’s kitchen shoes (check soles)", look = "Fu’s pair"),
            Prop("herbs", "Medicine", EXAMINE, gives = listOf("medicine"), where = "Parcel on kitchen stove", look = "Twine parcel"),
        ),
        people = listOf(
            Person(
                "zhou", "Mr. Zhou", "Landlord", "60, owner of the house. He winds his father’s watch each morning at nine.",
                suspect = false,
                questions = listOf(
                    Question("zhou_when", "When did you put away the watch?", "Nine last night. I wound it, put it in its case and locked the drawer. The key hangs at my waist, even in bed.", gives = listOf("zhou_key")),
                    Question("zhou_keys", "Who holds the keys here?", "Fu has the front door and room keys for cleaning. There’s only one desk key, and I keep it.", gives = listOf("keys")),
                    Question("zhou_rent", "Does Mr. Chen owe rent?", "Three months! Pay by month’s end or leave, I told him. He begged for more time yesterday. I refused.", needs = listOf("rent")),
                ),
            ),
            Person(
                "lin", "Mrs. Lin", "Back room seamstress", "40, makes qipaos for a living. The whole lane knows her work.",
                questions = listOf(
                    Question("lin_night", "What did you do last night?", "I put out the lamp at ten and slept. I heard nothing."),
                    Question("lin_lamp", "Your lamp is nearly dry. Did you really turn in at ten?", "…Fine. The Zhangs were collecting their dresses at nine this morning. I worked until one. " +
                        "At about eleven thirty I heard the parlor door creak. Then quiet footsteps went upstairs toward the front room.", needs = listOf("lamp"), gives = listOf("creak")),
                    Question("lin_order", "What is this order?", "Two qipaos for the Zhangs, due at nine. Miss that deadline and I’d never work again.", needs = listOf("order")),
                ),
            ),
            Person(
                "afu", "Fu", "Young helper", "16, a country boy working in Shanghai. He sleeps in the downstairs kitchen and carries the room keys.",
                questions = listOf(
                    Question("afu_night", "Where were you last night?", "I… I went to bed just after nine and slept until dawn."),
                    Question("afu_mud", "Where did the fresh mud on your shoes come from?", "…All right. Mother’s cough was bad. I slipped out after ten to buy medicine at Tongrentang. I was back before eleven. " +
                        "I don’t have a desk key. It wasn’t me!", needs = listOf("mud"), gives = listOf("afu_out")),
                    Question("afu_pry", "Someone forced the drawer. What do you know?", "Forced it? I don’t even have the key… I never touch Mr. Zhou’s things.", needs = listOf("pry")),
                ),
            ),
            Person(
                "chen", "Mr. Chen", "Front room painter", "30, an art school graduate who lives upstairs. His paintings aren’t selling.",
                questions = listOf(
                    Question("chen_night", "What did you do last night?", "Painting in the front room all night. I never went out. Inspiration comes at night."),
                    Question("chen_rent", "You owe Mr. Zhou three months’ rent?", "What artist isn’t poor? He’ll evict me if I don’t pay by the end of the month.", needs = listOf("rent")),
                    Question("chen_ticket", "Why was this pawn ticket in your suit?", "Th-that was my own watch! …I’ve said enough.", needs = listOf("ticket")),
                ),
            ),
        ),
        clues = listOf(
            e("pry", "Pry marks", "Fresh splinters by the latch. Someone forced the drawer without a key."),
            e("paint", "Paint on the case", "A smear of cobalt blue paint underneath is still tacky."),
            e("rent", "Rent book", "Chen upstairs owes August, September and October. Zhou added a note to evict him if he fails to pay by month’s end."),
            e("blue", "Cobalt sky", "Only Chen in this lane uses the costly imported cobalt blue that fills the sky on this canvas."),
            e("knife", "Bent palette knife", "A dark sliver of wood is caught on the bent tip."),
            e("ticket", "Hengchang pawn ticket", "Hengchang, 8:15 this morning. One gold pocket watch, forty silver dollars. Signed Chen."),
            e("order", "Zhang order", "An order on the sewing machine for two qipaos, pickup at nine this morning."),
            e("lamp", "Dry lamp", "Almost no fuel remains. The sooty glass shows it burned late into the night."),
            e("mud", "Fresh mud", "Fresh mud cakes the soles. It rained last night. Someone went out."),
            e("medicine", "Tongrentang medicine", "Cough remedy from Tongrentang, dispensed at 10:30 last night."),
            t("zhou_key", "Zhou kept the key", "Zhou locked the watch away at nine. The only key stayed on his belt."),
            t("keys", "Zhou on the keys", "Fu has door keys but no desk key."),
            t("creak", "Lin heard steps at 11:30", "Lin worked until one. Around 11:30 she heard the parlor door, then soft steps toward the front room upstairs."),
            t("afu_out", "Fu bought medicine", "Fu left after ten to buy medicine for his mother. He returned before eleven."),
            d("forced", "The thief had no key", "The drawer was forced. Zhou had the only key, leaving the thief no choice."),
            d("paint_chen", "Chen’s paint", "The mark matches a costly paint only Chen uses here. Someone touched both that paint and the watch case."),
            d("knife_pry", "The palette knife fits", "The bent edge and dark splinter match the fresh damage to the drawer. Chen’s palette knife forced it open."),
            d("night_route", "Who went upstairs?", "Fu was asleep by eleven and Lin was sewing. Only Chen could have gone upstairs to the front room at 11:30."),
        ),
        deductions = listOf(
            Deduction("pry", "zhou_key", "forced"),
            Deduction("paint", "blue", "paint_chen"),
            Deduction("knife", "pry", "knife_pry"),
            Deduction("creak", "afu_out", "night_route"),
        ),
        solution = Solution(
            culprit = "chen",
            motive = setOf("rent"),
            proof = setOf("ticket", "paint_chen", "knife_pry", "night_route"),
            wrong = mapOf(
                "lin" to "Lin worked in the back room and heard someone heading upstairs from the parlor at 11:30.",
                "afu" to "Fu had no desk key, but the lock was forced. He returned before eleven. Mud alone cannot tie him to the drawer.",
            ),
        ),
        truth = "Three months behind on rent, Chen faced eviction. At 11:30 he crept into the parlor, forced the drawer with his palette knife and took the watch. " +
            "He left cobalt paint on the case. At 8:15 he pawned the watch at Hengchang to pay his rent. " +
            "Zhou used the ticket to recover his watch. He asked Chen to leave and kept the police out of it.",
    )

    // ---- 2. 听雨客栈 ---------------------------------------------------------------------------

    private fun inn() = Case(
        id = "inn",
        number = 2,
        title = "The Missing Banknotes",
        place = "Rainfall Inn · Jiangnan",
        time = "A rainy night in the Guangxu era",
        brief = "Salt merchant Zhao locked three notes worth 3,000 taels in a camphorwood chest in Room 2. He went down for dinner and a story at seven. By 8:30 the notes were gone. " +
            "Rain fell all night. Both entrances stayed shut. Inside were Qian the innkeeper, Liu the waiter, Wu the storyteller and Miss Zheng, a student in Room 3.",
        props = listOf(
            Prop("roof", "Guest room roof", LIFT, where = "Lift the rear roof to see upstairs."),
            Prop("trunk", "Camphorwood chest", OPEN, gives = listOf("trunk"), needs = listOf("roof"), where = "Chest in Room 2"),
            Prop("letter", "Letter", EXAMINE, gives = listOf("letter"), needs = listOf("roof"), where = "Letter on Room 3 desk", look = "Desk note"),
            Prop("keyboard", "Key board", EXAMINE, gives = listOf("hook"), where = "Board behind counter", look = "Wooden pegs"),
            Prop("winelog", "Wine ledger", EXAMINE, gives = listOf("winelog"), where = "Ledger on counter", look = "Sales tally"),
            Prop("counterdrawer", "Counter drawer", OPEN, where = "Drawer under counter"),
            Prop("loan", "IOU", EXAMINE, gives = listOf("loan"), needs = listOf("counterdrawer"), where = "IOU in counter drawer", look = "Folded paper"),
            Prop("board", "Show board", EXAMINE, gives = listOf("program"), where = "Board by storyteller’s stage", look = "Wooden sign"),
            Prop("sandal", "Straw sandal", EXAMINE, gives = listOf("steps"), hiddenSide = Side.BOTTOM, where = "Back stair landing (check sole)", look = "Worn straw"),
            Prop("stove", "Stove door", OPEN, where = "Kitchen stove door"),
            Prop("tinbox", "Tin box", EXAMINE, gives = listOf("notes"), needs = listOf("stove"), where = "Box under cold stove ashes", look = "Rusty metal"),
            Prop("pillow", "Pillow", EXAMINE, gives = listOf("iou"), hiddenSide = Side.BOTTOM, where = "Liu’s bedding in kitchen (turn over)", look = "Buckwheat"),
        ),
        people = listOf(
            Person(
                "zhao", "Mr. Zhao", "Salt merchant", "50, here from Yangzhou to collect debts. His boat leaves tomorrow morning.",
                suspect = false,
                questions = listOf(
                    Question("zhao_when", "When did the notes go missing?", "I locked them up at seven, went down for supper and a story, then came back at 8:30. Empty! The key was on my belt.", gives = listOf("zhao_key")),
                    Question("zhao_spare", "Can any other key open your room and chest?", "Every room has a spare behind the counter. One key fits both door and chest.", gives = listOf("spare")),
                    Question("zhao_loan", "Does Qian owe you money?", "Two hundred taels, due after the harvest. He always pays. I’ve never pressed him.", needs = listOf("loan")),
                ),
            ),
            Person(
                "qian", "Mr. Qian", "Innkeeper", "55, a shrewd man proud of thirty years in business here.",
                questions = listOf(
                    Question("qian_night", "Where were you this evening?", "Behind the counter the whole time, I swear."),
                    Question("qian_wine", "The wine ledger says you went for wine at eight.", "Ah, yes. I went down for rice wine at eight. A quarter hour at most. Liu watched the counter. I forgot about that.", needs = listOf("winelog"), gives = listOf("cellar")),
                    Question("qian_loan", "You owe Zhao two hundred taels?", "Yes, due after the harvest. Risk thirty years of good standing over two hundred taels? Hardly.", needs = listOf("loan")),
                ),
            ),
            Person(
                "xiaoliu", "Liu", "Waiter", "18, quick on his feet. He sleeps in a corner of the kitchen.",
                questions = listOf(
                    Question("xl_night", "What did you do this evening?", "Serving tea. I never left the hall while Mr. Wu told his story."),
                    Question("xl_steps", "Is that your sandal on the back stairs?", "I… I went for the laundry. It was pouring, so I took the back stairs from the kitchen… I never went upstairs!", needs = listOf("steps")),
                    Question("xl_iou", "What about this debt slip?", "…That has nothing to do with the notes! Stop guessing!", needs = listOf("iou")),
                ),
            ),
            Person(
                "wu", "Mr. Wu", "Storyteller", "60, a traveling storyteller performing in the inn’s hall this week.",
                questions = listOf(
                    Question("wu_night", "What did you do this evening?", "I was on stage telling The Three Heroes and Five Gallants from 7:30 until 8:30. No time for tea."),
                    Question("wu_saw", "Did you notice anything in the hall?", "A storyteller sees everything. Just after eight, Qian took an empty jar down to the cellar. Liu had the counter. " +
                        "Soon Liu vanished too. Much later he came back through the kitchen with wet trousers. Qian returned after fifteen minutes carrying a full jar.", needs = listOf("program"), gives = listOf("wu_saw")),
                ),
            ),
            Person(
                "zheng", "Miss Zheng", "Student", "20, visiting family from the provincial capital. Staying next door to Zhao in Room 3.",
                questions = listOf(
                    Question("zheng_night", "What did you do this evening?", "Reading in my room. I never left."),
                    Question("zheng_letter", "The letter mentions eight tonight beneath the willow.", "…Please don’t tell Father. I waited on the terrace at eight. Just after eight, a light moved in Room 2. " +
                        "Mr. Zhao was downstairs. I thought someone had gone in to bring tea.", needs = listOf("letter"), gives = listOf("light")),
                ),
            ),
        ),
        clues = listOf(
            e("trunk", "Intact lock", "No damage to the brass lock. Someone used a key."),
            e("letter", "Unsigned letter", "“Meet under the willow tonight at eight. I’ll be waiting.”"),
            e("hook", "Misplaced key", "The spare for Room 2 hangs on the hook for Room 3. Someone put it back in a hurry."),
            e("winelog", "Wine ledger", "Last entry, eight tonight. The innkeeper fetched one jar of rice wine."),
            e("loan", "IOU", "Qian owes Zhao 200 taels of silver, due after the harvest."),
            e("program", "Show board", "The Three Heroes and Five Gallants tonight, 7:30 to 8:30."),
            e("steps", "Muddy sandal", "Yellow courtyard mud coats the sole. Matching tracks lead up the back stairs from the kitchen."),
            e("notes", "Notes in the ashes", "In a tin under the cold ashes lie three banknotes, their corners stained with soot."),
            e("iou", "Debt slip", "Under Liu’s pillow. He owes 30 taels to a gambling den behind the temple, due in three days."),
            t("zhao_key", "Zhao kept the key", "Zhao locked the notes away at seven and kept the key on his belt."),
            t("spare", "Zhao on spare keys", "Each spare behind the counter opens both a room and its chest."),
            t("cellar", "Qian in the cellar", "Qian went for wine at eight. Liu watched the counter for fifteen minutes."),
            t("wu_saw", "Wu saw Liu leave", "Just after eight, Qian went to the cellar and Liu soon vanished. Liu returned through the kitchen with wet trousers. Qian came back with a full jar after fifteen minutes."),
            t("light", "Zheng saw a light", "Just after eight Zheng saw a light move in Room 2 while Zhao was downstairs."),
            d("spare_used", "The spare key", "The lock is intact. Zhao kept his key. Whoever opened the chest used the spare from the board."),
            d("when", "Fifteen minutes", "Someone entered Room 2 just after eight. Qian was in the cellar. Only Liu was watching the keys."),
            d("route", "Liu’s route", "Liu left the hall during those fifteen minutes. Tracks from his sandal lead upstairs through the kitchen."),
            d("qian_out", "Qian’s alibi", "The ledger confirms Wu’s account. Qian was in the cellar and came back with a full jar. He never went upstairs."),
        ),
        deductions = listOf(
            Deduction("trunk", "spare", "spare_used"),
            Deduction("light", "cellar", "when"),
            Deduction("wu_saw", "steps", "route"),
            Deduction("winelog", "wu_saw", "qian_out"),
        ),
        solution = Solution(
            culprit = "xiaoliu",
            motive = setOf("iou"),
            proof = setOf("route", "notes", "when"),
            wrong = mapOf(
                "qian" to "Wu saw Qian return from the cellar with wine. His debt was due after harvest. Why ruin his good name?",
                "wu" to "Wu stayed on stage from 7:30 to 8:30. The entire audience saw him.",
                "zheng" to "Zheng was waiting on the terrace. She saw the light of someone searching next door.",
            ),
        ),
        truth = "Liu faced a beating unless he paid 30 taels in three days. At eight, Qian left him the counter. He took the spare key to Room 2, " +
            "crossed the kitchen, climbed the back stairs in the rain and took the notes. He hid them in cold ashes and hurriedly returned the key to the wrong hook. " +
            "The tracks, Zheng’s glimpse of light and Wu’s account of Liu’s absence fill in those fifteen minutes.",
    )

    // ---- 3. 夜车上的翡翠 -----------------------------------------------------------------------

    private fun train() = Case(
        id = "train",
        number = 3,
        title = "Jade on the Night Train",
        place = "Shanghai–Nanjing · First class",
        time = "Autumn 1936",
        brief = "Jeweler Shen is delivering a jade Guanyin pendant to Nanjing. Before arrival, he opens the jewelry case and discovers a fake. " +
            "Four compartments. Shen in 1, Dr. Xu in 2, Shen’s secretary Miss Su in 3 and magician Bai in 4. Meng, the attendant, was on duty all night.",
        props = listOf(
            Prop("roof", "Carriage roof", LIFT, where = "Lift the roof to see the compartments."),
            Prop("jewelbox", "Jewel case", EXAMINE, gives = listOf("fake"), needs = listOf("roof"), hiddenSide = Side.BOTTOM, where = "Case in compartment 1 (check pendant base)", look = "Soft velvet"),
            Prop("teacup", "Teacup", EXAMINE, gives = listOf("tea"), needs = listOf("roof"), hiddenSide = Side.TOP, where = "Compartment 1 table (check bottom)", look = "Porcelain"),
            Prop("medcase", "Medical bag", OPEN, needs = listOf("roof"), where = "Bag in compartment 2"),
            Prop("vials", "Medicine rack", EXAMINE, gives = listOf("vial"), needs = listOf("medcase"), where = "Rack inside medical bag", look = "Small vials"),
            Prop("trenchcoat", "Beige coat", EXAMINE, gives = listOf("receipt"), needs = listOf("roof"), hiddenSide = Side.LEFT, where = "Compartment 2 coat (check pocket)", look = "Outerwear"),
            Prop("bankletter", "Bank letter", EXAMINE, gives = listOf("debt"), needs = listOf("roof"), where = "Letter by pillow in 2", look = "Bedside mail"),
            Prop("telegram", "Telegram", EXAMINE, gives = listOf("telegram"), needs = listOf("roof"), where = "Telegram in 3", look = "Two folds"),
            Prop("propbox", "Prop trunk", OPEN, gives = listOf("props"), needs = listOf("roof"), where = "Trunk in 4"),
            Prop("timetable", "Timetable", EXAMINE, gives = listOf("timetable"), needs = listOf("roof"), where = "Timetable in corridor", look = "Schedule"),
            Prop("patrol", "Patrol log", EXAMINE, gives = listOf("patrol"), needs = listOf("roof"), where = "Log on attendant’s desk at end of car", look = "Round book"),
        ),
        people = listOf(
            Person(
                "shen", "Mr. Shen", "Jeweler", "55, owns an established Shanghai jewelry shop. A longtime Nanjing client ordered the jade Guanyin.",
                suspect = false,
                questions = listOf(
                    Question("shen_night", "When did you last see the jade?", "I showed it to Miss Su at ten, put it back and locked it in my briefcase. At 10:30 Dr. Xu, an old friend, brought me some calming tea. " +
                        "I slept soundly until we were nearly in Nanjing.", gives = listOf("shen_tea")),
                    Question("shen_xu", "Do you know Dr. Xu well?", "Twenty years now. I hear her clinic has struggled lately, but she’s never asked me for help."),
                ),
            ),
            Person(
                "meng", "Meng", "Attendant", "50, a quiet man with twenty years on this line.",
                questions = listOf(
                    Question("meng_night", "What did you do overnight?", "I checked the car every hour and logged each round."),
                    Question("meng_patrol", "Your log mentions someone leaving 1 at 11:40?", "We’d stopped in Zhenjiang and the lights were low. Someone in a beige coat left 1 and entered 2. " +
                        "Looked like a woman. I thought she’d been visiting and let it be.", needs = listOf("patrol"), gives = listOf("meng_saw")),
                    Question("meng_dark", "Why dim the lights at a stop?", "Night train rules. Keeps passengers asleep. Zhenjiang was ten minutes, the darkest ten of the night.", needs = listOf("timetable")),
                ),
            ),
            Person(
                "bai", "Mr. Bai", "Magician", "35, performs at Shanghai’s Great World. Traveling to a show in Nanjing.",
                questions = listOf(
                    Question("bai_night", "What did you do overnight?", "Doing tricks in the dining car from eleven to half past midnight. They never stopped clapping!"),
                    Question("bai_props", "What are the gems in your trunk?", "Red and blue glass. Convincing at a distance. But I could never make jade that lifelike.", needs = listOf("props")),
                ),
            ),
            Person(
                "xu", "Dr. Xu", "Physician", "40, runs a private clinic in Shanghai. Attending a conference in Nanjing.",
                questions = listOf(
                    Question("xu_night", "What did you do overnight?", "I went to bed at eleven and never left my compartment."),
                    Question("xu_tea", "Sleeping powder in Shen’s cup?", "…Yes, I added a little. He said he couldn’t sleep on trains. I’m his doctor. What’s wrong with that?", needs = listOf("tea"), gives = listOf("xu_tea")),
                    Question("xu_debt", "Why is the bank demanding payment?", "A private matter, unrelated to this case.", needs = listOf("debt")),
                    Question("xu_receipt", "And the Ruihua Glass receipt in your pocket?", "Dr. Xu falls silent and gives no answer.", needs = listOf("receipt")),
                ),
            ),
            Person(
                "su", "Miss Su", "Secretary", "28, Shen’s secretary for five years. She has an excellent memory.",
                questions = listOf(
                    Question("su_night", "What did you do overnight?", "I watched Mr. Bai perform in the dining car from eleven to half past midnight. I saw every trick.", gives = listOf("su_dining")),
                    Question("su_telegram", "A telegram says you start a new job next month?", "Yes, I’m leaving. Mr. Shen knows. He even wrote me a reference.", needs = listOf("telegram")),
                ),
            ),
        ),
        clues = listOf(
            e("fake", "Glass replica", "Tiny bubbles in the pendant. A brittle ring when tapped. Glass. A tiny mark underneath reads Ruihua Glass."),
            e("tea", "White residue", "Fine white powder in the cup, faintly bitter, like sleeping medicine."),
            e("vial", "Empty slot", "The sleeping powder slot is empty. Its label warns against taking too much."),
            e("receipt", "Glass shop receipt", "Ruihua Glass. One custom imitation jade Guanyin for Ms. Xu, collected September 12."),
            e("debt", "Payment due", "Xu Clinic owes 5,000 dollars by month’s end. The bank will repossess the clinic if unpaid."),
            e("telegram", "Su’s telegram", "Miss Su, your application is accepted. Report to the trading firm on the first of next month."),
            e("props", "Stage gems", "Red, blue and yellow glass gems. None green."),
            e("timetable", "Timetable", "Night train to Nanjing. Zhenjiang arrival 23:35, departure 23:45. Ten minutes."),
            e("patrol", "Patrol log", "Meng’s log, 23:40. At Zhenjiang a person in a beige coat left 1 and went into 2."),
            t("shen_tea", "Shen’s bedtime tea", "Jade intact at ten. Dr. Xu brought tea at 10:30. Shen slept until the approach to Nanjing."),
            t("meng_saw", "Meng saw a beige coat", "In the dim light at Zhenjiang, Meng saw a woman in a beige coat go from 1 into 2."),
            t("xu_tea", "Xu on the tea", "Xu admits adding sleeping powder to Shen’s tea."),
            t("su_dining", "Su watched the show", "Su watched Bai from 11 to 12:30 in the dining car. They could see each other."),
            d("drugged", "Shen was put to sleep", "The residue matches the missing medicine in Xu’s bag. Someone meant for Shen to sleep deeply."),
            d("swap_time", "Ten minutes at Zhenjiang", "The carriage was darkest during the stop. Someone left 1 at 23:40. That was the window for the swap."),
            d("maker", "Xu ordered the fake", "The replica bears the same maker’s mark as the receipt in Xu’s pocket. She ordered it in advance."),
            d("alibi", "Two in the dining car", "Bai and Su saw each other throughout the show. Neither went to compartment 1."),
        ),
        deductions = listOf(
            Deduction("tea", "vial", "drugged"),
            Deduction("patrol", "timetable", "swap_time"),
            Deduction("fake", "receipt", "maker"),
            Deduction("su_dining", "props", "alibi"),
        ),
        solution = Solution(
            culprit = "xu",
            motive = setOf("debt"),
            proof = setOf("maker", "drugged", "swap_time", "meng_saw"),
            wrong = mapOf(
                "meng" to "Meng was patrolling. His log identifies someone leaving compartment 1.",
                "bai" to "Su and the other diners watched Bai throughout. He had no green prop gems.",
                "su" to "Su was in the dining car from 11 to 12:30. Her new job tells us nothing about the jade.",
            ),
        ),
        truth = "Xu faced losing her clinic over a 5,000-dollar debt. She knew about her friend’s delivery and ordered a replica at Ruihua Glass in September. " +
            "She served Shen tea with sleeping powder. When the lights dimmed for ten minutes at Zhenjiang, she slipped into 1 and swapped the pendant. " +
            "The receipt was still in the pocket of the beige coat Meng saw.",
    )

    // ---- 4. 戏园后台的凤冠 ---------------------------------------------------------------------

    private fun opera() = Case(
        id = "opera",
        number = 4,
        title = "The Phoenix Crown",
        place = "Chunhe Theater · Beiping",
        time = "Spring 1934 · Evening show",
        brief = "Troupe leader Huo inherited a pearl phoenix crown inlaid with kingfisher feathers. Just before curtain at nine he watched Ge lock it in the headdress chest. " +
            "At 10:15, Yun came for it for the finale, The Drunken Concubine. Gone! The show was still on and both doors guarded. The crown must be backstage. " +
            "Present were wardrobe keeper Ge, martial actor Ma, hairdresser Yun and musician Zhong.",
        props = listOf(
            Prop("kuitou", "Headdress chest", OPEN, gives = listOf("unlocked"), where = "Red lacquer chest in wardrobe room"),
            Prop("crownbox", "Empty brocade box", EXAMINE, gives = listOf("hair"), needs = listOf("kuitou"), hiddenSide = Side.BACK, where = "Inside chest (inspect brass clasp on back)", look = "Silk lining"),
            Prop("guazi", "Ge’s jacket", EXAMINE, gives = listOf("keyrosin"), hiddenSide = Side.LEFT, where = "Wardrobe room hook (check pocket)", look = "Blue cotton"),
            Prop("playbill", "Playbill", EXAMINE, gives = listOf("playbill"), where = "Music room wall", look = "Red poster"),
            Prop("jinghu", "Jinghu fiddle", EXAMINE, gives = listOf("bow"), hiddenSide = Side.RIGHT, where = "Music room table (check bow)", look = "Two strings"),
            Prop("qinbox", "Fiddle case", OPEN, where = "Case in music room"),
            Prop("huaigu", "Letter", EXAMINE, gives = listOf("letter"), needs = listOf("qinbox"), where = "Letter in case", look = "Hidden mail"),
            Prop("ledger", "Ledger", EXAMINE, gives = listOf("ledger"), where = "Ledger on director’s desk", look = "Blue binding"),
            Prop("boots", "Platform boots", EXAMINE, gives = listOf("boots"), hiddenSide = Side.BOTTOM, where = "Ma’s boots by dressing room stool (check soles)", look = "Footwear"),
            Prop("combbox", "Hair kit", OPEN, gives = listOf("feathers"), where = "Yun’s kit on dressing table"),
        ),
        people = listOf(
            Person(
                "huo", "Mr. Huo", "Troupe leader", "55, director of Chunhe. The family crown stays locked away until the finale.",
                suspect = false,
                questions = listOf(
                    Question("huo_when", "When did you last see the crown?", "Before nine I saw Ge box it and lock the chest. At 10:15 Yun found the lock secure and the crown gone.", gives = listOf("huo_seen")),
                    Question("huo_key", "Who has the key?", "Ge has the only one. He leaves it in his jacket on the wardrobe room hook so it won’t get in his way.", gives = listOf("huo_key")),
                    Question("huo_ledger", "Why is Zhong crossed out in your ledger?", "His hands have grown unsteady. I hired someone else for next season. I haven’t told him yet… Anyone could read that ledger on my desk.", needs = listOf("ledger"), gives = listOf("huo_fire")),
                ),
            ),
            Person(
                "ge", "Ge", "Wardrobe keeper", "60, in charge of costumes, headdresses and stage props for thirty years.",
                questions = listOf(
                    Question("ge_night", "Where were you after curtain?", "At the stage entrance handling props and moving furniture. I barely had a moment."),
                    Question("ge_key", "You leave the keys in your jacket?", "Yes, on the hook. If I ran around with those keys, the audience would hear them jangle.", needs = listOf("huo_key")),
                    Question("ge_rosin", "Why is there rosin on the key?", "Rosin? I never touch it… Wait! At 9:20, during the action in At the Crossroads, I came back for props. " +
                        "Someone in black slipped out toward the music room. Too dark to see a face. I thought Ma was changing.", needs = listOf("keyrosin"), gives = listOf("ge_saw")),
                ),
            ),
            Person(
                "ma", "Ma", "Martial actor", "19, the company’s leading martial actor. Opens tonight in At the Crossroads.",
                questions = listOf(
                    Question("ma_night", "What did you do tonight?", "On stage from nine to 9:40 for the fight in the dark. I never left. Ask the whole theater!", gives = listOf("ma_stage")),
                    Question("ma_boots", "Why is there rosin on your soles?", "Every martial actor uses it for grip. Anyone can take a little backstage.", needs = listOf("boots")),
                    Question("ma_black", "Ge saw someone in black at 9:20. He thought it was you.", "At 9:20? I was on stage with Liu Lihua! Other people wear black too.", needs = listOf("ge_saw")),
                ),
            ),
            Person(
                "yun", "Yun", "Hairdresser", "35, styles the leads’ hair and fits every headdress backstage.",
                questions = listOf(
                    Question("yun_night", "What did you do tonight?", "I stayed in the dressing room doing the lead’s hair. At 10:15 I went for the crown. I couldn’t believe my eyes."),
                    Question("yun_feathers", "Why the blue feather scraps in your kit?", "Repairs. Huo knows. The crown has whole sections of feathers on copper. My little scraps wouldn’t fit.", needs = listOf("feathers")),
                    Question("yun_black", "Who wore black backstage tonight?", "Ma wore black on stage. Zhong wears that long black silk gown all year. " +
                        "I saw him lingering by the music room after nine. At the Crossroads only needs percussion. He had nothing to do.", needs = listOf("ge_saw"), gives = listOf("yun_black")),
                ),
            ),
            Person(
                "zhong", "Mr. Zhong", "Fiddle player", "45, a quiet musician who has played jinghu at Chunhe for twelve years.",
                questions = listOf(
                    Question("zhong_night", "What did you do tonight?", "I was tuning in the music room during At the Crossroads. I played The Jade Bracelet from 9:40 until 10:15."),
                    Question("zhong_bow", "A tuft of hair broke on your bow?", "Bow hairs break all the time.", needs = listOf("bow")),
                    Question("zhong_letter", "Explain this letter from Huaigu Antiques.", "Zhong takes off his glasses. He polishes them again and again without a word.", needs = listOf("letter")),
                ),
            ),
        ),
        clues = listOf(
            e("unlocked", "Undamaged lock", "No pry marks. A key opened the chest. A blue feather lies beside the empty box."),
            e("hair", "Horsehair on clasp", "A stiff white horsehair caught on the brass clasp carries yellow rosin dust."),
            e("keyrosin", "Rosin on key", "In Ge’s jacket, the brass headdress key is dusted with yellow rosin."),
            e("playbill", "Tonight’s program", "9:00 At the Crossroads, percussion only. 9:40 The Jade Bracelet, jinghu. 10:15 The Drunken Concubine."),
            e("bow", "Broken bow hair", "A tuft has just snapped on Zhong’s bow. Rosin covers the stick."),
            e("letter", "Huaigu’s letter", "“Mr. Zhong, we offer 2,000 silver dollars for the crown. Noon, outside Qianmen, two days from now. Huaigu Antiques.”"),
            e("ledger", "Director’s ledger", "Next season’s schedule. Zhong’s name is crossed out. Beside it, “Replace”."),
            e("boots", "Rosin on soles", "Rosin on Ma’s boots gives martial actors grip on stage."),
            e("feathers", "Blue feather scraps", "Feather scraps and glue in Yun’s kit for repairing headdresses."),
            t("huo_seen", "Huo saw it at nine", "Locked inside before nine. Gone by 10:15."),
            t("huo_key", "Huo on the key", "Ge leaves the only key in his jacket in the wardrobe room."),
            t("huo_fire", "Zhong to be replaced", "Huo hired another musician. Zhong hasn’t been told, but the ledger lay open."),
            t("ge_saw", "Ge saw black at 9:20", "At 9:20 Ge saw someone in black leave the wardrobe room for the music room."),
            t("ma_stage", "Ma stayed on stage", "The audience saw Ma on stage from 9 to 9:40."),
            t("yun_black", "Yun saw two in black", "Only Ma and Zhong wore black. Yun saw Zhong lingering by the music room after nine."),
            d("keyed", "Rosin on the thief’s hands", "The intact lock and rosin on the key tell us someone with rosin on their hands took the key from Ge’s jacket."),
            d("hair_bow", "Hair from Zhong’s bow", "The white hair and rosin on the clasp match the fresh break on Zhong’s bow."),
            d("free_man", "Who was free at 9:20?", "Only percussion played. Ma was on stage and Ge handled props. The musician alone had time to slip away."),
            d("ma_clear", "Ma’s rosin ruled out", "His boots carried rosin but he never left the stage between nine and 9:40."),
        ),
        deductions = listOf(
            Deduction("unlocked", "keyrosin", "keyed"),
            Deduction("hair", "bow", "hair_bow"),
            Deduction("ge_saw", "playbill", "free_man"),
            Deduction("boots", "ma_stage", "ma_clear"),
        ),
        solution = Solution(
            culprit = "zhong",
            motive = setOf("ledger", "huo_fire"),
            proof = setOf("letter", "hair_bow", "free_man", "yun_black"),
            wrong = mapOf(
                "ge" to "Ge was handling props. Someone borrowed his key. He even saw the figure in black.",
                "ma" to "Everyone saw Ma on stage from nine to 9:40. Rosin is standard on his boots.",
                "yun" to "Yun was styling hair. Her repair scraps do not match the crown’s whole feathers.",
            ),
        ),
        truth = "Zhong read the ledger and learned he would lose his place next season. The owner of Huaigu Antiques had offered him 2,000 silver dollars for the crown. " +
            "At 9:20, while the drums sounded, he slipped into wardrobe. He took Ge’s key and opened the chest, leaving rosin on the key. " +
            "A broken bow hair snagged on the clasp. He hid the crown in the lining of an old fiddle case. At 9:40 he stepped out to play as usual. " +
            "The crown was recovered. The Drunken Concubine began half an hour late.",
    )
}

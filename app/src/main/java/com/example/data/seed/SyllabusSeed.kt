package com.example.data.seed

import com.example.data.local.ContactChannelEntity
import com.example.data.local.FinalExamQuestionEntity
import com.example.data.local.LessonDayEntity
import com.example.data.local.ReviewEntity
import com.example.data.local.StaffMemberEntity
import com.example.data.local.StudentEntity
import com.example.data.model.WorksheetCodec
import com.example.data.model.WorksheetQuestion

object SyllabusSeed {

    fun lessonDays(): List<LessonDayEntity> = listOf(
        // Phase 1: Core Engine & Sentence Architecture (Days 1–5)
        day(
            1, 1, "Core Engine & Sentence Architecture",
            "Language Foundations, SVO Structure & 'Be' Family", "A1–A2",
            "Sentence foundations, MPTFP intro, Persons & Number, am/is/are/was/were/be/being/been, Basic Yes/No & WH.",
            "SVO Word Order, MPTFP Intro, Persons & Number, The 'Be' Family, Yes/No & WH Questions",
            "Think of English like a reliable three-part engine: Subject, Verb, Object (SVO). Always place the doer before the action, and remember the 'Be' family shifts cleanly by person and time (am/is/are in the present, was/were in the past, being for ongoing states, been after have/has/had). When building questions, simply move the 'Be' verb before the subject—no extra helper needed.",
            listOf(
                WorksheetQuestion("Choose the correct 'be' form: 'She ___ ready for the interview yesterday.'", listOf("is", "was", "were", "been"), 1, "Yesterday marks past time, and the singular subject 'She' pairs with 'was'."),
                WorksheetQuestion("Which sentence follows natural English SVO word order?", listOf("Read the book every night she.", "Every night the book she reads.", "She reads the book every night.", "Reads she every night the book."), 2, "Subject ('She') + Verb ('reads') + Object ('the book') followed by time ('every night')."),
                WorksheetQuestion("Pick the natural Yes/No question:", listOf("Are they happy with the result?", "They are happy with the result?", "Do they are happy with the result?", "Is they happy with the result?"), 0, "Invert the 'be' verb ('Are') in front of the plural subject ('they').")
            )
        ),
        day(
            2, 1, "Core Engine & Sentence Architecture",
            "Primary Auxiliaries (Do, Have, Be) & Singular–Plural Shifts", "A1–B1",
            "Auxiliary matrix, Do-support, Have/Has got vs Have/Has, Emphatic Do.",
            "Do/Does/Did Support, Have/Has vs Have Got, Be as Auxiliary, Emphatic Do, Subject-Number Shifts",
            "When a sentence has no modal or 'be' verb, English calls in 'do-support' (do/does/did) for questions and negatives. Notice the verb after do/does/did always returns to its bare base form (V1): 'Does she work?' never 'Does she works?'. Emphatic 'do' adds warm certainty: 'I do appreciate your clarity.'",
            listOf(
                WorksheetQuestion("Choose the grammatically clean question:", listOf("Does he attends the seminar?", "Does he attend the seminar?", "Do he attend the seminar?", "Is he attend the seminar?"), 1, "After 'does', the main verb must return to base form V1 ('attend')."),
                WorksheetQuestion("Which sentence uses emphatic 'do' correctly?", listOf("She does knows the rule.", "They did finished early.", "I do understand your concern.", "He do likes tea."), 2, "'I do understand' uses 'do' + V1 to emphasize sincerity."),
                WorksheetQuestion("Select the correct plural shift:", listOf("Each student have a workbook.", "The students has a workbook.", "Both students have workbooks.", "Neither student have a workbook."), 2, "'Both students' is plural, so it takes 'have'.")
            )
        ),
        day(
            3, 1, "Core Engine & Sentence Architecture",
            "Parts of Speech (1/8) — Nouns, Gender, Plurals & Animacy", "A1–C2",
            "Noun types, Number & Gender, foreign plurals, 's vs of, double genitives, Noun phrases & nominalization intro.",
            "Proper/Abstract/Collective Nouns, Foreign Plurals, 's vs of-Genitive, Double Genitives, Nominalization Intro",
            "Nouns name the architecture of your thoughts. Watch classical foreign plurals in formal prose: phenomenon → phenomena, criterion → criteria, analysis → analyses. Use possessive 's primarily for animate beings and time expressions ('tomorrow's session'), and prefer 'of' for inanimate objects ('the cover of the book').",
            listOf(
                WorksheetQuestion("What is the standard plural of 'criterion'?", listOf("criterions", "criteria", "criterias", "criterium"), 1, "'Criterion' is Greek in origin; its plural is 'criteria'."),
                WorksheetQuestion("Which double genitive is natural English?", listOf("a friend of my brother's", "a friend of my brother", "my brother's a friend", "friend of mine's"), 0, "The double genitive combines 'of' + possessive ('a friend of my brother's')."),
                WorksheetQuestion("Choose the most idiomatic possessive phrase:", listOf("the table's leg", "the leg of the table", "leg's table", "tables' leg"), 1, "For inanimate objects, formal style prefers the 'of' construction.")
            )
        ),
        day(
            4, 1, "Core Engine & Sentence Architecture",
            "Articles Mechanics (A, An, The) & Zero Article Mastery", "A1–C2",
            "Sound vs Letter, definite 'the', zero article & purpose shift, determiners/quantifiers.",
            "Vowel Sound vs Letter, Definite Reference, Zero Article Shifts, Quantifiers & Determiners",
            "Always listen to the opening *sound*, never the spelling: 'an hour', 'a university', 'an MBA'. Use the zero article when speaking of institutions in their primary purpose ('go to school' to learn) and add 'the' when visiting the building itself ('go to the school' to meet the principal).",
            listOf(
                WorksheetQuestion("Pick the right article: 'She completed ___ university degree in ___ hour-long exam.'", listOf("an / a", "a / an", "a / a", "an / an"), 1, "'University' starts with a /j/ consonant sound ('a'), while 'hour' starts with a vowel sound ('an')."),
                WorksheetQuestion("Which phrase means someone is a patient there?", listOf("in the hospital", "in hospital", "at a hospital", "on hospital"), 1, "Zero article ('in hospital') highlights primary institutional purpose (UK standard)."),
                WorksheetQuestion("Choose the correct quantifier for uncountable nouns:", listOf("many advice", "several informations", "much progress", "a few luggage"), 2, "'Progress' is uncountable, so it pairs with 'much', not 'many'.")
            )
        ),
        day(
            5, 1, "Core Engine & Sentence Architecture",
            "Parts of Speech (2/8) — Verbs, V1–V5 & Classification", "A1–C2",
            "Transitive/Intransitive/Ditransitive/Ergative/Delexical, V1–V5 forms, regular/irregular drills, lie/lay, rise/raise, sit/set, found/find.",
            "Verb Classes, V1–V5 Matrix, Lie vs Lay, Rise vs Raise, Sit vs Set, Find vs Found",
            "Action precision lives inside verb pairs. Intransitive verbs happen by themselves (lie, rise, sit); transitive verbs act on an object (lay, raise, set). Remember: you *lie* down on the sofa, and you *lay* your pen on the desk.",
            listOf(
                WorksheetQuestion("Select the correct verb: 'Please ___ the documents on the table.'", listOf("lie", "lay", "lain", "lying"), 1, "'Lay' is transitive and requires an object ('the documents')."),
                WorksheetQuestion("Which verb pair distinguishes 'discover' from 'establish'?", listOf("find/found vs found/founded", "rise vs raise", "sit vs set", "lend vs borrow"), 0, "'Find → found' means discover; 'found → founded' means establish an institution."),
                WorksheetQuestion("Choose the right verb: 'Temperatures are expected to ___ this afternoon.'", listOf("raise", "rise", "raised", "rising"), 1, "'Rise' is intransitive—no direct object follows it.")
            )
        ),
        // Phase 2: Pronouns, Adjectives, Adverbs & Connectors (Days 6–10)
        day(
            6, 2, "Pronouns, Adjectives, Adverbs & Connectors",
            "Parts of Speech (3/8) — Pronouns Universe & Referencing", "A1–C2",
            "Pronoun families, dummy subjects it/there, relative pronouns preview, anaphoric/cataphoric referencing.",
            "Personal/Reflexive/Reciprocal, Dummy It & There, Relative Intro, Anaphoric & Cataphoric Cohesion",
            "Pronouns keep prose smooth by preventing repetition. Use 'it' as a dummy subject for weather, time, and distance ('It is essential to revise'), and 'there' to introduce new existence ('There are three options'). Keep every pronoun's antecedent unmistakable.",
            listOf(
                WorksheetQuestion("Pick the right reflexive/reciprocal pair: 'The two editors helped ___ check the draft.'", listOf("themselves", "each other", "it", "whose"), 1, "'Each other' signals reciprocal mutual action between two people."),
                WorksheetQuestion("Choose the accurate objective pronoun:", listOf("Between you and I, this works.", "Between you and me, this works.", "Between yours and mine, this works.", "Between yourself and I, this works."), 1, "Prepositions like 'between' always govern object pronouns ('you and me')."),
                WorksheetQuestion("Which sentence uses dummy 'it' correctly?", listOf("There is raining outside.", "It is raining outside.", "This is raining outside.", "Rain is it outside."), 1, "Weather expressions require dummy subject 'it'.")
            )
        ),
        day(
            7, 2, "Pronouns, Adjectives, Adverbs & Connectors",
            "Parts of Speech (4/8) — Adjectives, Royal Order & Degrees", "A1–C2",
            "Attributive/predicative/substantive, degrees of comparison, double comparatives, OSASCOMP Royal Order, -ed/-ing, compound & extreme adjectives.",
            "OSASCOMP Order, -ed vs -ing, Double Comparatives, Gradable vs Extreme, Substantive Adjectives",
            "When stacking adjectives before a noun, native ears follow the Royal Order — OSASCOMP: Opinion, Size, Age, Shape, Colour, Origin, Material, Purpose. Say 'a lovely small antique French wooden box', never the reverse. And remember: -ed describes how a person feels; -ing describes what causes the feeling.",
            listOf(
                WorksheetQuestion("Which phrase respects the OSASCOMP Royal Order?", listOf("a leather black stylish Italian bag", "a stylish black Italian leather bag", "an Italian stylish leather black bag", "a black stylish leather Italian bag"), 1, "Opinion (stylish) → Colour (black) → Origin (Italian) → Material (leather)."),
                WorksheetQuestion("Pick the correct participle adjective: 'The lecture was deeply ___, leaving everyone ___.'", listOf("fascinated / fascinating", "fascinating / fascinated", "fascinating / fascinating", "fascinate / fascinated"), 1, "The lecture causes the feeling ('fascinating'); the listeners feel it ('fascinated')."),
                WorksheetQuestion("Complete the double comparative: 'The ___ you practise, the ___ you speak.'", listOf("more / fluently", "most / more fluently", "more / more fluently", "much / fluent"), 2, "Parallel comparative structure: 'The + comparative..., the + comparative...'.")
            )
        ),
        day(
            8, 2, "Pronouns, Adjectives, Adverbs & Connectors",
            "Parts of Speech (5/8) — Adverbs, MPTFP & Focus Shifts", "A1–C2",
            "Types & stance adverbs, MPTFP canonical order, hard/hardly, late/lately, high/highly, focus adverbs only/even/just.",
            "MPTFP Order, Stance Adverbs, Hard/Hardly Pairs, Focus Adverbs Placement",
            "Adverbs at the end of a clause flow gracefully in MPTFP order: Manner, Place, Time, Frequency, Purpose. Be vigilant with meaning-split pairs: 'work hard' means intense effort, whereas 'hardly work' means almost never.",
            listOf(
                WorksheetQuestion("Which sentence keeps MPTFP order?", listOf("She sang yesterday beautifully in the hall.", "She sang beautifully in the hall yesterday.", "She sang in the hall yesterday beautifully.", "Yesterday beautifully she sang in the hall."), 1, "Manner (beautifully) → Place (in the hall) → Time (yesterday)."),
                WorksheetQuestion("Choose the intended meaning for 'barely':", listOf("She worked hard all week.", "She hardly worked all week.", "She worked lately all week.", "She worked highly all week."), 1, "'Hardly' means almost not at all."),
                WorksheetQuestion("Where does 'only' go to emphasize 'Tuesday'?", listOf("Only I met him on Tuesday.", "I only met him on Tuesday.", "I met him on Tuesday only.", "I met only him on Tuesday."), 2, "Placing 'only' right next to 'Tuesday' restricts the time specifically.")
            )
        ),
        day(
            9, 2, "Pronouns, Adjectives, Adverbs & Connectors",
            "Parts of Speech (6/8) — Prepositions & Spatial/Temporal Logic", "A1–C2",
            "Core prepositions, time/place precision, dependent prepositions, phrasal/idiomatic links.",
            "At/On/In Precision, Dependent Prepositions, Since vs For, Phrasal Links",
            "Picture time as a zoom lens: IN for broad containers (years, months, centuries), ON for flat surfaces (days, dates), AT for exact pinpoints (clock times, noon). Pair dependent prepositions from memory as single units: 'interested in', 'capable of', 'insist on', 'depend on'.",
            listOf(
                WorksheetQuestion("Fill the blanks: 'The summit opens ___ Monday ___ 9:00 AM ___ June.'", listOf("in / on / at", "on / at / in", "at / in / on", "on / in / at"), 1, "ON (day) + AT (exact clock time) + IN (month)."),
                WorksheetQuestion("Choose the natural dependent preposition: 'She is deeply committed ___ clarity.'", listOf("with", "for", "to", "at"), 2, "The adjective 'committed' takes 'to' + noun/gerund."),
                WorksheetQuestion("Select the correct duration pair:", listOf("since five years", "for 2021", "for five years", "since a long time"), 2, "Use 'for' with a duration of time and 'since' with a starting point.")
            )
        ),
        day(
            10, 2, "Pronouns, Adjectives, Adverbs & Connectors",
            "Parts of Speech (7/8 & 8/8) — Conjunctions, Connectors & Interjections", "A1–C2",
            "FANBOYS, subordinating, correlative, advanced connectors despite/whereas/albeit/notwithstanding, so/such, too/enough, interjections & register.",
            "FANBOYS, Correlative Pairs, Despite vs Although, So/Such & Too/Enough, Register-Safe Interjections",
            "Remember the structural rule that catches even fluent speakers: 'Although / even though' introduces a full clause (subject + verb), whereas 'despite / in spite of' introduces a noun phrase or gerund — never say 'despite of'.",
            listOf(
                WorksheetQuestion("Pick the grammatically sound sentence:", listOf("Despite of the rain, we marched.", "Although the rain, we marched.", "Despite the rain, we marched.", "Whereas it rained, we marched."), 2, "'Despite' takes a noun phrase directly with no 'of'."),
                WorksheetQuestion("Complete the correlative pair: 'Not only ___ she fluent, ___ she is also persuasive.'", listOf("is / but", "was / and", "does / or", "has / nor"), 0, "'Not only' triggers subject-verb inversion and pairs with 'but (also)'."),
                WorksheetQuestion("Select the correct so/such pattern:", listOf("It was so clear explanation.", "It was such a clear explanation.", "It was such clear explanation.", "It was very a clear explanation."), 1, "'Such + a/an + adjective + singular countable noun'.")
            )
        ),
        // Phase 3: Tenses, Modals & Sentence Forms (Days 11–16)
        day(
            11, 3, "Tenses, Modals & Sentence Forms",
            "Present Tenses Mastery & Stative Verb Shifts", "A1–C2",
            "4 present tenses, Simple vs Continuous, Present Perfect vs Simple Past, stative vs dynamic, historical present.",
            "Present Simple/Continuous, Present Perfect vs Past, Stative vs Dynamic, Historical Present",
            "Present Perfect links the past to right now ('I have lived here since 2020'); Simple Past locks an event inside a finished past window ('I lived there in 2018'). Stative verbs like 'know', 'believe', and 'belong' resist -ing unless they shift to an active dynamic sense ('I am thinking about the offer').",
            listOf(
                WorksheetQuestion("Choose the correct tense: 'She ___ three books so far this year.'", listOf("wrote", "has written", "is writing", "had wrote"), 1, "'So far this year' signals an unfinished time window — Present Perfect."),
                WorksheetQuestion("Which sentence uses 'have' dynamically?", listOf("I am having a car.", "I am having lunch with the dean.", "She is knowing the answer.", "They are believing us."), 1, "'Have lunch' means 'eat', which is dynamic and accepts continuous form."),
                WorksheetQuestion("Fix the error: 'I have seen him yesterday.'", listOf("I saw him yesterday.", "I had seen him yesterday.", "I see him yesterday.", "I was seeing him yesterday."), 0, "A finished time marker ('yesterday') requires Simple Past.")
            )
        ),
        day(
            12, 3, "Tenses, Modals & Sentence Forms",
            "Past Tenses Mastery & Narrative Integration", "A2–C2",
            "4 past tenses, sequence/backshift, used to / would / be/get used to, narrative integration.",
            "Past Simple/Continuous/Perfect, Narrative Timeline, Used To vs Would, Be Used To",
            "Think of Past Perfect ('had + V3') as the flashback camera: use it only when you want to step earlier than another past anchor. Contrast 'used to live' (past state) with 'be used to living' (accustomed now).",
            listOf(
                WorksheetQuestion("Pick the right past sequence: 'By the time we arrived, the speaker ___.'", listOf("began", "has begun", "had begun", "was begin"), 2, "The speaking started earlier than 'arrived', so Past Perfect is needed."),
                WorksheetQuestion("Choose the form meaning 'accustomed to':", listOf("She used to wake early.", "She is used to waking early.", "She would wake early.", "She uses to wake early."), 1, "'Be used to' + gerund (-ing) expresses current familiarity."),
                WorksheetQuestion("Which verb cannot pair with 'would' for past habits?", listOf("play", "visit", "own", "walk"), 2, "Stative verbs like 'own' require 'used to', not 'would', for past states.")
            )
        ),
        day(
            13, 3, "Tenses, Modals & Sentence Forms",
            "Future Tenses, Preferences & Future-in-the-Past", "A2–C1",
            "4 future tenses, will vs going to vs Present Continuous vs timetables, would rather/sooner/prefer/shall, future in the past.",
            "Will vs Going To, Timetable Present, Future Perfect, Preferences & Future-in-the-Past",
            "English expresses future through intention and certainty: spontaneous decision → 'will', prior plan → 'be going to', fixed calendar arrangement → Present Continuous, official schedule → Present Simple ('The train departs at 6:15').",
            listOf(
                WorksheetQuestion("Pick the best form for a fixed train timetable:", listOf("The train will leaving at 8.", "The train departs at 8:00.", "The train is going depart at 8.", "The train shall departed at 8."), 1, "Fixed public schedules take Present Simple."),
                WorksheetQuestion("Choose the right Future Perfect form: 'By Friday, I ___ the report.'", listOf("will finish", "will have finished", "am finishing", "finish"), 1, "'By Friday' marks a deadline before which an action completes."),
                WorksheetQuestion("Which preference expression is correct?", listOf("I would rather to stay home.", "I would rather stay home.", "I prefer stay home than go.", "I would sooner going now."), 1, "'Would rather' takes a bare infinitive (V1) with no 'to'.")
            )
        ),
        day(
            14, 3, "Tenses, Modals & Sentence Forms",
            "Complete Modals System & Epistemic Nuances", "A1–C2",
            "Core modals, functions, present/past deduction, needn't have done vs didn't need to do.",
            "Ability/Permission/Obligation, Epistemic Deduction, Needn't Have vs Didn't Need To",
            "Modals never take -s, -ed, or 'to', and always lead to bare V1 (or 'have + V3' for past deduction). Notice the subtle gem: 'didn't need to go' = wasn't necessary (probably didn't go); 'needn't have gone' = went anyway, though it turned out unnecessary!",
            listOf(
                WorksheetQuestion("Choose the strong past deduction: 'The grass is soaked; it ___ heavily overnight.'", listOf("must have rained", "must rain", "can have rained", "should rained"), 0, "'Must have + V3' expresses near-certain logical deduction about the past."),
                WorksheetQuestion("Which sentence means 'I bought milk unnecessarily'?", listOf("I didn't need to buy milk.", "I needn't have bought milk.", "I mustn't buy milk.", "I couldn't buy milk."), 1, "'Needn't have + V3' indicates an action performed that wasn't needed."),
                WorksheetQuestion("Select the polite formal request:", listOf("Could you possibly share the slide deck?", "May you share me the deck?", "Must you share it?", "Will you can share it?"), 0, "'Could you possibly...' strikes a refined, polite C1 register.")
            )
        ),
        day(
            15, 3, "Tenses, Modals & Sentence Forms",
            "Questions Mastery (Yes/No, WH) & Question Tags", "A1–B2",
            "Inversion, subject vs object WH, preposition stranding vs fronting, tags & exceptions, indirect questions.",
            "Subject vs Object WH, Preposition Fronting, Question Tag Exceptions, Indirect Questions",
            "Indirect questions turn a direct question back into statement word order: say 'Could you tell me where the office is?' — never 'where is the office?'. Master famous tags too: 'I am right, aren't I?' and 'Let's start, shall we?'.",
            listOf(
                WorksheetQuestion("Choose the correct tag: 'I am on schedule, ___?'", listOf("amn't I", "aren't I", "isn't it", "don't I"), 1, "Standard English uses 'aren't I?' as the negative tag for 'I am'."),
                WorksheetQuestion("Pick the natural indirect question:", listOf("Do you know what time does it start?", "Do you know what time it starts?", "Do you know when starts it?", "Can you tell is it open?"), 1, "Indirect questions keep affirmative statement word order ('it starts')."),
                WorksheetQuestion("Which tag pairs with 'Let's begin'?", listOf("will we", "shall we", "don't we", "can we"), 1, "Suggestions with 'Let's' always close with 'shall we?'.")
            )
        ),
        day(
            16, 3, "Tenses, Modals & Sentence Forms",
            "Sentence Classifications & Clause Architecture", "A2–B2",
            "Functional & structural types, imperative mechanics, basic synthesis.",
            "Simple/Compound/Complex/Compound-Complex, Functional Types, Imperatives & Synthesis",
            "Varied sentence length creates editorial rhythm. Blend short Simple sentences for punch, Compound sentences (FANBOYS) for equal ideas, and Complex sentences (subordinating conjunctions) to highlight cause, contrast, and hierarchy.",
            listOf(
                WorksheetQuestion("Identify the sentence type: 'Although he was tired, he finished the draft, and he sent it.'", listOf("Simple", "Compound", "Complex", "Compound-Complex"), 3, "One dependent clause ('Although...') plus two independent clauses makes it compound-complex."),
                WorksheetQuestion("Which punctuation joins two closely related independent clauses?", listOf("comma alone", "semicolon", "apostrophe", "exclamation only"), 1, "A semicolon links two complete clauses cleanly without a comma splice."),
                WorksheetQuestion("Choose the clean synthesis:", listOf("She studied hard, she passed.", "Because she studied hard, she passed.", "Studying hard, passed she.", "She studied hard; because she passed."), 1, "A subordinating clause eliminates the comma splice gracefully.")
            )
        ),
        // Phase 4: Voice, Speech, Conditionals & Clauses (Days 17–22)
        day(
            17, 4, "Voice, Speech, Conditionals & Clauses",
            "Active & Passive Voice (Complete + Impersonal)", "B1–C1",
            "8/12 passifiable tenses, modals/infinitives/gerunds/ditransitive passive, causatives have/get/make/let/help, impersonal passive.",
            "Passifiable Tenses, Ditransitive Passive, Causatives (Have/Get/Make), Impersonal Reporting Passive",
            "Use the passive deliberately when the action or receiver matters more than the doer: 'The treaty was signed at dawn.' For formal reporting, use the impersonal passive: 'It is widely believed that...' or 'The manuscript is thought to date back to 1820.'",
            listOf(
                WorksheetQuestion("Convert to natural passive: 'They repaired the bridge last night.'", listOf("The bridge repaired last night.", "The bridge was repaired last night.", "The bridge has repaired last night.", "The bridge is being repaired last night."), 1, "Past simple passive = was/were + V3."),
                WorksheetQuestion("Choose the causative structure: 'I ___ my car serviced yesterday.'", listOf("made", "had", "let", "helped"), 1, "'Have + object + V3' expresses arranging for a service to be done."),
                WorksheetQuestion("Pick the accurate impersonal passive:", listOf("She is said to speak five languages.", "She said to speak five languages.", "It says she speaks five languages.", "She is saying to speak five languages."), 0, "Subject + be said + to-infinitive forms the formal reporting passive.")
            )
        ),
        day(
            18, 4, "Voice, Speech, Conditionals & Clauses",
            "Reported Speech & Reporting Verb Patterns", "B1–C1",
            "Backshift rules/exceptions, 4 sentence categories, reporting verb patterns, free indirect style.",
            "Backshift Matrix, Exceptions for Timeless Truths, Reporting Verb Patterns, Free Indirect Style",
            "When the reporting verb is in the past ('She said'), tenses step one notch back — except for universal truths or facts that remain true. Elevate your vocabulary past 'said': use 'insist on + -ing', 'advise someone to + V1', and 'deny + -ing'.",
            listOf(
                WorksheetQuestion("Select the proper verb pattern: 'He denied ___ the confidential file.'", listOf("to copy", "copying", "copied", "copy"), 1, "'Deny' governs the gerund (-ing) form."),
                WorksheetQuestion("Report accurately: She asked, 'Do you speak French?'", listOf("She asked did I speak French.", "She asked if I spoke French.", "She asked if I speak did French.", "She asked whether do I speak French."), 1, "Yes/No reported questions use 'if/whether' + statement order + backshift."),
                WorksheetQuestion("Which sentence resists backshift naturally?", listOf("He said water boils at 100°C.", "He said water had boiled at 100°C.", "He said water would boil tomorrow.", "He said he was leaving then."), 0, "Universal scientific facts stay in Present Simple.")
            )
        ),
        day(
            19, 4, "Voice, Speech, Conditionals & Clauses",
            "Conditionals (Zero–Third), Mixed & Inverted", "B1–C1",
            "Classic 4, mixed conditionals, inverted conditionals, unless/provided that/as long as/suppose/in case.",
            "Zero to Third Conditionals, Mixed Conditionals, Inverted Should/Were/Had, Advanced Linkers",
            "Avoid placing 'would' inside the 'if' clause in standard conditionals. When aiming for crisp formal polish, invert the auxiliary and drop 'if': 'Had I known earlier, I would have called' or 'Should you need assistance, reply here.'",
            listOf(
                WorksheetQuestion("Choose the clean mixed conditional (past cause → present result):", listOf("If I had taken the course, I would speak fluently now.", "If I took the course, I would have spoken now.", "If I would take the course, I speak now.", "If I had taken the course, I will speak now."), 0, "Past Perfect in the if-clause + 'would + V1' in the main clause."),
                WorksheetQuestion("Select the inverted Third Conditional:", listOf("If I knew, I had acted.", "Had I known, I would have acted.", "Did I know, I would act.", "Should I knew, I would act."), 1, "Drop 'if' and invert 'had' before the subject."),
                WorksheetQuestion("Pick the right linker meaning 'if not':", listOf("unless", "in case", "provided", "suppose"), 0, "'Unless' replaces 'if ... not' cleanly.")
            )
        ),
        day(
            20, 4, "Voice, Speech, Conditionals & Clauses",
            "Moods & Unreal Past Structures", "B2–C1",
            "Wish/If only, mandative subjunctive, unreal past it's high time/would rather/as if/as though, mood contrast.",
            "Wish/If Only, Mandative Subjunctive, It's High Time, As If / As Though",
            "Formal English retains the mandative subjunctive after verbs of urgency or recommendation ('recommend', 'insist', 'essential'): use the bare infinitive for every subject — 'The board insisted that he *be* present.'",
            listOf(
                WorksheetQuestion("Choose the formal mandative subjunctive:", listOf("It is vital that she attends the briefing.", "It is vital that she attend the briefing.", "It is vital that she will attend.", "It is vital that she attended."), 1, "Mandative subjunctive uses the bare base verb ('attend') even for third-person singular."),
                WorksheetQuestion("Pick the accurate unreal past phrase:", listOf("It's high time we leave.", "It's high time we left.", "It's high time we have left.", "It's high time we will leave."), 1, "'It's high time' pairs with the past simple to express urgency."),
                WorksheetQuestion("Select the past regret form:", listOf("I wish I studied harder last year.", "I wish I had studied harder last year.", "I wish I would study harder last year.", "I wish I study harder last year."), 1, "Regrets about the past take 'wish + Past Perfect'.")
            )
        ),
        day(
            21, 4, "Voice, Speech, Conditionals & Clauses",
            "Subordinate & Relative Clauses Mastery", "B1–C2",
            "Noun/adjective/adverb clauses, defining vs non-defining, advanced relatives, reduced & zero relatives.",
            "Defining vs Non-Defining, Comma Rules, Whom/Whose/Which, Reduced Relative Clauses",
            "Defining relative clauses restrict identity and take NO commas; non-defining clauses add bonus commentary between commas and never use 'that'. Trim wordiness gracefully with reduced clauses: 'The report *submitted yesterday* is clear.'",
            listOf(
                WorksheetQuestion("Choose the correct non-defining relative clause:", listOf("Paris, that is famous for art, welcomes millions.", "Paris, which is famous for art, welcomes millions.", "Paris which is famous for art welcomes millions.", "Paris, who is famous for art, welcomes millions."), 1, "Non-defining clauses between commas require 'which', never 'that'."),
                WorksheetQuestion("Pick the possessive relative pronoun:", listOf("The author whose novel won the prize spoke tonight.", "The author who's novel won spoke tonight.", "The author which novel won spoke tonight.", "The author whom novel won spoke tonight."), 0, "'Whose' shows possession; 'who's' means 'who is'."),
                WorksheetQuestion("Select the cleanest reduced clause:", listOf("The students who waiting outside.", "The students waiting outside.", "The students waited outside are early.", "The students which wait outside."), 1, "Drop 'who are' to form a brisk present-participle reduction.")
            )
        ),
        day(
            22, 4, "Voice, Speech, Conditionals & Clauses",
            "Non-Finite Verbs (Infinitives, Gerunds & Participles)", "B1–C2",
            "To-infinitive/bare/gerund, meaning-shift verbs, perception verbs, participle clauses.",
            "Gerund vs Infinitive, Remember/Stop/Regret Shifts, Perception Verbs, Participle Clauses",
            "Watch the classic meaning-shift verbs: 'stop smoking' (quit the habit) vs 'stop to smoke' (pause in order to smoke); 'remember locking the door' (recall a past memory) vs 'remember to lock the door' (don't forget a future task).",
            listOf(
                WorksheetQuestion("Choose the sentence meaning 'I paused another task in order to call him':", listOf("I stopped calling him.", "I stopped to call him.", "I stopped call him.", "I stopped for calling him."), 1, "'Stop + to-infinitive' expresses purpose for pausing."),
                WorksheetQuestion("Select the correct gerund after 'look forward to':", listOf("I look forward to meet you.", "I look forward to meeting you.", "I look forward meeting you.", "I look forward to have met you."), 1, "'To' is a preposition here, so it governs the gerund (-ing)."),
                WorksheetQuestion("Pick the sentence recalling a past event:", listOf("I remember to meet the director in 2019.", "I remember meeting the director in 2019.", "I remembered meet the director.", "I remember met the director."), 1, "'Remember + -ing' refers to a memory of an earlier action.")
            )
        ),
        // Phase 5: Advanced Syntax, Style & Master Finish (Days 23–30)
        day(
            23, 5, "Advanced Syntax, Style & Master Finish",
            "Inversion Mechanics (Negative & Locative)", "C1–C2",
            "Negative inversion, hardly/scarcely/no sooner pairs, locative inversion, auxiliary/agreement pitfalls.",
            "Negative Adverbial Fronting, No Sooner...Than, Hardly...When, Locative Inversion",
            "Opening a sentence with a negative adverbial ('Never', 'Seldom', 'Only when', 'Not until') pulls the auxiliary before the subject for commanding emphasis: 'Never have I witnessed such poise.' Pair 'No sooner' with 'than', and 'Hardly/Scarcely' with 'when'.",
            listOf(
                WorksheetQuestion("Complete the inverted sentence: 'Never ___ such precision in an essay.'", listOf("I have read", "have I read", "I read have", "did I read have"), 1, "Fronted 'Never' requires auxiliary-before-subject inversion."),
                WorksheetQuestion("Choose the accurate correlative pair:", listOf("No sooner had we started when it rained.", "No sooner had we started than it rained.", "Hardly had we started than it rained.", "Scarcely we had started when it rained."), 1, "'No sooner' pairs strictly with 'than'."),
                WorksheetQuestion("Identify the clean locative inversion:", listOf("At the end of the corridor stood an old globe.", "At the end of the corridor an old globe did stood.", "Under the oak tree did sits the bench.", "Up went did the curtain."), 0, "Place phrase + main verb + subject works elegantly in literary English.")
            )
        ),
        day(
            24, 5, "Advanced Syntax, Style & Master Finish",
            "Emphasis, Cleft Sentences & Fronting", "C1–C2",
            "It-clefts, Wh-clefts, fronting & dislocation, emphatic structures, literary/archaic forms.",
            "It-Clefts, What/All Pseudo-Clefts, Topical Fronting, Emphatic Focus",
            "Cleft sentences put a spotlight on exactly one element: 'It was *clarity* that won the room' (It-cleft) or 'What we need most is *consistent rhythm*' (Wh-cleft). Use them sparingly so emphasis keeps its weight.",
            listOf(
                WorksheetQuestion("Choose the well-formed It-cleft:", listOf("It was Tuesday which we met.", "It was on Tuesday that we met.", "It was Tuesday what we met.", "It is Tuesday whom we met."), 1, "It-clefts highlight time/place phrases using 'that'."),
                WorksheetQuestion("Pick the natural Wh-cleft (pseudo-cleft):", listOf("What matters most is clarity.", "That matters most is clarity.", "Which matters most is clarity.", "What matters most are clarity."), 0, "'What + clause + is + focused element'."),
                WorksheetQuestion("Which structure conveys deliberate spoken fronting?", listOf("Brilliant, that lecture was.", "That was lecture brilliant.", "Lecture brilliant was that.", "Was brilliant lecture that."), 0, "Moving the complement to the front spotlights the evaluation.")
            )
        ),
        day(
            25, 5, "Advanced Syntax, Style & Master Finish",
            "Ellipsis, Substitution & Absolute Structures", "C1–C2",
            "Omission, do so/so do I/neither do I/one(s), absolute structures, conciseness drills.",
            "Clausal Ellipsis, Do So / So Do I / Neither Do I, One/Ones Substitution, Absolute Phrases",
            "Great editors delete surplus words. Substitute entire verb phrases with 'do so', echo affirmative agreement with 'So do I' and negative agreement with 'Neither do I', and use concise absolute phrases ('Weather permitting, we dine outdoors').",
            listOf(
                WorksheetQuestion("Respond cleanly to 'I don't enjoy vague instructions.'", listOf("So do I.", "Neither do I.", "Neither don't I.", "Me too not."), 1, "Echo negative agreement with 'Neither + auxiliary + subject'."),
                WorksheetQuestion("Pick the right noun substitution:", listOf("I prefer the blue jacket to the red one.", "I prefer the blue jacket to the red it.", "I prefer the blue one jacket.", "I prefer blue to red ones."), 0, "'One' substitutes for a singular countable noun."),
                WorksheetQuestion("Choose the crisp absolute construction:", listOf("All things considering, the launch succeeded.", "All things considered, the launch succeeded.", "All things to consider, the launch succeeded.", "Considering all things were, the launch succeeded."), 1, "'All things considered' uses a passive past participle.")
            )
        ),
        day(
            26, 5, "Advanced Syntax, Style & Master Finish",
            "Nominalization, Information Flow & Cohesion", "C1–C2",
            "Nominalization, given-to-new flow, cohesion devices, avoiding over-nominalization.",
            "Academic Nominalization, Given-to-New Principle, Theme-Rheme Flow, De-cluttering Prose",
            "Start sentences with familiar (given) information and save new, weighty ideas for the end. Nominalization creates formal density ('the committee's decision'), but overdoing it drains energy — let strong verbs breathe whenever clarity wins.",
            listOf(
                WorksheetQuestion("Which revision removes heavy over-nominalization?", listOf("We made an implementation of the policy.", "We conducted a review of the essay.", "We implemented the policy.", "The policy had an implementation done."), 2, "Replace noun-heavy filler ('made an implementation of') with the direct verb ('implemented')."),
                WorksheetQuestion("What makes prose feel cohesive?", listOf("Placing random new ideas at every sentence start", "Linking the end of one sentence to the opening of the next", "Repeating the same word four times", "Dropping all subjects"), 1, "Given-to-new progression carries the reader smoothly forward."),
                WorksheetQuestion("Pick the nominalized noun form of 'evaluate':", listOf("evaluative", "evaluation", "evaluatingly", "evaluates"), 1, "The suffix '-tion' converts the verb into an abstract noun.")
            )
        ),
        day(
            27, 5, "Advanced Syntax, Style & Master Finish",
            "Agreement Exceptions, Parallelism & Modifiers", "B2–C2",
            "Subject-verb exceptions, parallelism, dangling/misplaced/squinting modifiers, double negatives.",
            "Agreement Traps, Parallel Structure, Dangling & Misplaced Modifiers, Double Negatives",
            "Check two silent pitfalls before publishing anything: (1) Items in a list must wear the same grammatical uniform (parallelism), and (2) an opening participle phrase must attach to the exact doer immediately after the comma (no dangling modifiers).",
            listOf(
                WorksheetQuestion("Fix the dangling modifier: 'Walking down the street, the trees looked tall.'", listOf("Walking down the street, tall trees looked.", "Walking down the street, I noticed the tall trees.", "The trees, walking down the street, looked tall.", "Down the street walking, trees were tall."), 1, "The subject right after the comma must be the one doing the walking ('I')."),
                WorksheetQuestion("Choose the parallel sentence:", listOf("She likes reading, to swim, and jogging.", "She likes reading, swimming, and jogging.", "She likes to read, swimming, and to jog.", "She likes read, swim, and jogging."), 1, "All three coordinated items share the gerund (-ing) form."),
                WorksheetQuestion("Pick the correct subject-verb agreement: 'Neither the teacher nor the students ___ absent.'", listOf("is", "was", "were", "has been"), 2, "With 'neither...nor', the verb agrees with the nearer subject ('the students').")
            )
        ),
        day(
            28, 5, "Advanced Syntax, Style & Master Finish",
            "Punctuation, Hyphenation & Orthographic Norms", "A1–C2",
            "Core marks, semicolon/colon/em-dash/en-dash/Oxford comma, hyphenation, UK vs US quotation rules.",
            "Colon vs Semicolon, Em-Dash vs En-Dash, Compound Hyphens, Oxford Comma, UK vs US Quotes",
            "Hyphenate compound modifiers sitting *before* a noun ('a well-crafted argument'), and drop the hyphen afterward ('the argument is well crafted'). Use an en-dash (–) for ranges (Days 1–5) and an em-dash (—) for crisp editorial breaks.",
            listOf(
                WorksheetQuestion("Choose the correctly hyphenated phrase:", listOf("a well known author", "a well-known author", "the author is well-known.", "an author well-known."), 1, "Hyphenate compound modifiers before the noun they modify."),
                WorksheetQuestion("Which dash expresses a number range?", listOf("hyphen (-)", "en-dash (–)", "em-dash (—)", "underscore (_)"), 1, "The en-dash connects spans such as 'pp. 14–28' or 'Days 1–5'."),
                WorksheetQuestion("Pick the best mark to introduce a formal list after a complete clause:", listOf("semicolon", "colon", "apostrophe", "comma only"), 1, "A colon announces a list, summary, or direct elaboration.")
            )
        ),
        day(
            29, 5, "Advanced Syntax, Style & Master Finish",
            "Global Varieties, Register & Nuance Atlas", "C1–C2",
            "Register shifting, UK vs US grammar, phonetics-grammar interface/word stress/ablaut reduplication/morphology, top 25 trap pairs.",
            "UK vs US Grammar, Register Calibration, Ablaut Reduplication, Top Trap Pairs",
            "International mastery respects nuance without losing consistency. Notice how English naturally orders ablaut reduplications I → A → O ('tick-tock', 'criss-cross', 'flip-flop'), and stick to one consistent spelling standard (UK or US) inside a single document.",
            listOf(
                WorksheetQuestion("Choose the natural ablaut reduplication order:", listOf("tock-tick", "tick-tock", "flop-flip", "cross-criss"), 1, "English vowel ordering prefers I → A → O ('tick-tock', 'flip-flop')."),
                WorksheetQuestion("Which collective verb pairing is strictly standard US usage?", listOf("The team are winning.", "The team is winning.", "The team were wins.", "The team have winning."), 1, "US English treats singular collective nouns with singular verbs."),
                WorksheetQuestion("Pick the precise trap-pair word: 'The policy will ___ every department.'", listOf("effect", "affect", "affection", "effective"), 1, "'Affect' is typically the verb meaning 'influence'; 'effect' is typically the noun.")
            )
        ),
        day(
            30, 5, "Advanced Syntax, Style & Master Finish",
            "Grand Revision, Diagnostic Master Test & Certification Blueprint", "A1–C2",
            "30-day concept map, IELTS/TOEFL/CPE-style diagnostic test, CEFR score mapping, post-course action plan.",
            "Complete 30-Day Synthesis, CEFR Mapping, Diagnostic Self-Check, Certification Readiness",
            "You have traversed the entire architecture of modern English—from SVO foundations and the 'Be' family on Day 1 to inversion, cleft sentences, cohesion, and global nuance on Day 29. Review any phase where your worksheet score felt shaky, then step into the Final Exam with calm confidence.",
            listOf(
                WorksheetQuestion("Pick the completely error-free C2 sentence:", listOf("Had I realized the deadline, I would submit it earlier.", "Had I realized the deadline, I would have submitted it earlier.", "Despite of the tight deadline, I submitted it.", "It is vital that she submits the form immediately."), 1, "Inverted Third Conditional uses 'Had + S + V3, S + would have + V3'."),
                WorksheetQuestion("Which sentence combines parallel structure and clear pronoun reference?", listOf("The editor checked grammar, tone, and how cohesive it was.", "The editor checked grammar, tone, and cohesion.", "Between you and I, its ready.", "Neither the manager nor the staff was told."), 1, "Three balanced nouns: grammar, tone, and cohesion."),
                WorksheetQuestion("Choose the cleanest punctuation for an appositive aside:", listOf("Lexora, a 30-day course builds clarity.", "Lexora, a 30-day course, builds clarity.", "Lexora a 30-day course, builds clarity.", "Lexora; a 30-day course, builds clarity."), 1, "Non-essential appositives require matching commas on both sides.")
            )
        )
    )

    private fun day(
        num: Int,
        phase: Int,
        phaseTitle: String,
        title: String,
        cefr: String,
        summary: String,
        topics: String,
        notes: String,
        questions: List<WorksheetQuestion>
    ) = LessonDayEntity(
        dayNumber = num,
        phaseNumber = phase,
        phaseTitle = phaseTitle,
        title = title,
        cefrRange = cefr,
        summary = summary,
        topicsCsv = topics,
        videoUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        pdfTitle = "Lexora Day $num — Study Guide",
        pdfUrl = "",
        classNotes = notes,
        worksheetData = WorksheetCodec.encode(questions)
    )

    fun workingStaff(): List<StaffMemberEntity> = listOf(
        StaffMemberEntity(code = "A", name = "Ananya Menon", role = "WORKING", staffIdLabel = "WRK-01", password = "workA2027"),
        StaffMemberEntity(code = "B", name = "Bilal Rahman", role = "WORKING", staffIdLabel = "WRK-02", password = "workB2027"),
        StaffMemberEntity(code = "C", name = "Claire Thomas", role = "WORKING", staffIdLabel = "None", password = "workC2027"),
        StaffMemberEntity(code = "D", name = "Devika Nair", role = "WORKING", staffIdLabel = "WRK-04", password = "workD2027")
    )

    fun marketingStaff(): List<StaffMemberEntity> = listOf(
        StaffMemberEntity(code = "ALX", name = "Arjun Das", role = "MARKETING", staffIdLabel = "MKT-101", password = "mktALX2027"),
        StaffMemberEntity(code = "BLX", name = "Bina Joseph", role = "MARKETING", staffIdLabel = "None", password = "mktBLX2027"),
        StaffMemberEntity(code = "CLX", name = "Cyrus Varma", role = "MARKETING", staffIdLabel = "MKT-103", password = "mktCLX2027")
    )

    fun initialStudents(): List<StudentEntity> {
        val thirtyOneDaysAgo = System.currentTimeMillis() - (31L * 24L * 60L * 60L * 1000L)
        return listOf(
            StudentEntity(
                name = "Amina Farooq",
                password = "lexora123",
                studentCodeId = "LXR-104",
                addedByStaffCode = "A",
                firstLoginAt = thirtyOneDaysAgo,
                completedDaysCsv = (1..30).joinToString(","),
                examPassed = false,
                examScorePercent = 0,
                certificateId = ""
            ),
            StudentEntity(
                name = "Rohan Kulkarni",
                password = "learn2027",
                studentCodeId = "None",
                addedByStaffCode = "B",
                firstLoginAt = System.currentTimeMillis() - (2L * 24L * 60L * 60L * 1000L),
                completedDaysCsv = "1,2"
            ),
            StudentEntity(
                name = "Maya Krishnan",
                password = "maya2027",
                studentCodeId = "LXR-109",
                addedByStaffCode = "A",
                firstLoginAt = 0L,
                completedDaysCsv = ""
            ),
            StudentEntity(
                name = "Nikhil George",
                password = "nikhil2027",
                studentCodeId = "None",
                addedByStaffCode = "C",
                firstLoginAt = 0L,
                completedDaysCsv = ""
            )
        )
    }

    fun initialContacts(): List<ContactChannelEntity> = listOf(
        ContactChannelEntity(
            label = "WhatsApp Admissions",
            platform = "WHATSAPP",
            valueText = "+91 98470 00123",
            url = "https://wa.me/919847000123?text=Hello%20Lexora%2C%20I%20would%20like%20my%20student%20login%20password.",
            orderIndex = 0
        ),
        ContactChannelEntity(
            label = "Instagram",
            platform = "INSTAGRAM",
            valueText = "@lexora.grammar",
            url = "https://instagram.com/lexora.grammar",
            orderIndex = 1
        ),
        ContactChannelEntity(
            label = "Telegram Desk",
            platform = "TELEGRAM",
            valueText = "@lexora_academy",
            url = "https://t.me/lexora_academy",
            orderIndex = 2
        ),
        ContactChannelEntity(
            label = "Email Support",
            platform = "EMAIL",
            valueText = "admissions@lexora.academy",
            url = "mailto:admissions@lexora.academy?subject=Lexora%20Student%20Access",
            orderIndex = 3
        )
    )

    fun initialExamQuestions(): List<FinalExamQuestionEntity> = listOf(
        FinalExamQuestionEntity(
            type = "MCQ",
            prompt = "Choose the correctly structured sentence using inverted Third Conditional:",
            optionsCsv = "Had I noticed the error, I would have corrected it.||If I would have noticed the error, I corrected it.||Did I noticed the error, I would correct it.||Had I noticed the error, I will correct it.",
            correctAnswer = "0",
            points = 15,
            orderIndex = 1
        ),
        FinalExamQuestionEntity(
            type = "MCQ",
            prompt = "Which phrase observes the OSASCOMP Royal Order of Adjectives?",
            optionsCsv = "a wooden lovely small antique desk||a lovely small antique wooden desk||an antique wooden lovely small desk||a small wooden lovely antique desk",
            correctAnswer = "1",
            points = 15,
            orderIndex = 2
        ),
        FinalExamQuestionEntity(
            type = "MCQ",
            prompt = "Select the formal mandative subjunctive sentence:",
            optionsCsv = "The chair requested that the report is filed today.||The chair requested that the report be filed today.||The chair requested that the report was filed today.||The chair requested that the report will be filed today.",
            correctAnswer = "1",
            points = 15,
            orderIndex = 3
        ),
        FinalExamQuestionEntity(
            type = "MCQ",
            prompt = "Identify the natural correlative pair with negative inversion:",
            optionsCsv = "No sooner had she finished when applause broke out.||Hardly had she finished than applause broke out.||No sooner had she finished than applause broke out.||Never she had finished than applause broke out.",
            correctAnswer = "2",
            points = 15,
            orderIndex = 4
        ),
        FinalExamQuestionEntity(
            type = "MULTI",
            prompt = "Select ALL sentences that are grammatically sound:",
            optionsCsv = "Despite the heavy rain, the symposium proceeded.||Between you and me, the proposal needs trimming.||She insisted to attend the workshop alone.||The committee recommends that he arrive early.",
            correctAnswer = "0,1,3",
            points = 20,
            orderIndex = 5
        ),
        FinalExamQuestionEntity(
            type = "TEXT",
            prompt = "Write one sentence illustrating a cleft sentence ('It was...' or 'What...') to emphasize clarity in communication.",
            optionsCsv = "",
            correctAnswer = "Award full credit for a well-punctuated It-cleft or Wh-cleft highlighting clarity.",
            points = 20,
            orderIndex = 6
        )
    )

    fun initialReviews(): List<ReviewEntity> = listOf(
        ReviewEntity(
            authorKey = "seed_1",
            authorName = "Meera Subramanian",
            rating = 5,
            comment = "Finally understood OSASCOMP, mandative subjunctive, and negative inversion without memorizing dry charts. The daily rhythm keeps you honest."
        ),
        ReviewEntity(
            authorKey = "seed_2",
            authorName = "Faisal Kareem",
            rating = 5,
            comment = "Day 14 modals and Day 19 mixed conditionals alone transformed how I write client emails. Feels like sitting across from a calm veteran professor."
        ),
        ReviewEntity(
            authorKey = "seed_3",
            authorName = "Hannah Matthew",
            rating = 4,
            comment = "Clear editorial layout, sharp worksheet fixes, and the certificate design genuinely feels worthy of framing."
        )
    )
}

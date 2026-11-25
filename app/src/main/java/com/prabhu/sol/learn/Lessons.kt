package com.prabhu.sol.learn

/** Built-in learning content (works offline). */
object Lessons {

    data class Fix(val wrong: String, val right: String, val why: String)
    data class Pair2(val title: String, val explain: String, val examples: List<String>)
    data class PrepGroup(val word: String, val rule: String, val examples: List<String>)
    data class Question(val sentence: String, val options: List<String>, val answer: Int, val why: String)
    data class Word(val word: String, val meaning: String, val example: String)
    data class Lesson(val id: String, val emoji: String, val title: String, val subtitle: String)

    val lessons = listOf(
        Lesson("mistakes", "🚫", "Common mistakes", "Sentence corrections Indians often need"),
        Lesson("indian", "🇮🇳", "Indian English vs standard", "\"Do the needful\", \"revert back\", \"prepone\"…"),
        Lesson("confusing", "🔀", "Confusing words", "its/it's, then/than, advice/advise…"),
        Lesson("prepositions", "📍", "Prepositions", "at · in · on · by · for · of"),
        Lesson("articles", "🅰️", "Articles", "a · an · the"),
        Lesson("tenses", "⏱️", "Tenses at a glance", "All 12 tenses with examples"),
        Lesson("email", "✉️", "Office email phrases", "Polite openers, follow-ups and sign-offs"),
    )

    val commonMistakes = listOf(
        Fix("I became 24 years old.", "I turned 24.", "We \"turn\" an age. \"Became\" is not used for birthdays."),
        Fix("I need one advice.", "I need some advice. / I need a piece of advice.", "\"Advice\" is uncountable — no \"one\" or \"an\", no plural \"advices\"."),
        Fix("He cooks good.", "He cooks well.", "\"Well\" describes how you do something (adverb). \"Good\" describes a noun."),
        Fix("That bike is belongs to me.", "That bike belongs to me.", "Don't use \"is\" with another main verb."),
        Fix("Can I come in, Mam?", "May I come in, Ma'am?", "\"May\" asks permission politely; the word is \"Ma'am\"."),
        Fix("I am having two brothers.", "I have two brothers.", "\"Have\" for owning/relations is not used in the -ing form."),
        Fix("I am knowing him for five years.", "I have known him for five years.", "\"Know\" isn't used in -ing; \"for + time\" needs present perfect."),
        Fix("He is working here since 2020.", "He has been working here since 2020.", "\"Since/for\" with an action still going on needs present perfect continuous."),
        Fix("She don't like coffee.", "She doesn't like coffee.", "He/she/it → does / doesn't."),
        Fix("Myself Prabhu.", "I am Prabhu. / My name is Prabhu.", "\"Myself\" can't be the subject of a sentence."),
        Fix("Please tell me your good name.", "May I know your name?", "\"Good name\" is a direct translation; just say \"name\"."),
        Fix("I didn't went there.", "I didn't go there.", "After did / didn't, use the base verb."),
        Fix("Where you are going?", "Where are you going?", "In questions, the helping verb comes before the subject."),
        Fix("He is elder than me.", "He is older than me.", "Use \"older than\". \"Elder\" is used before a noun: \"my elder brother\"."),
        Fix("I have completed my studies in 2015.", "I completed my studies in 2015.", "A finished time (in 2015, yesterday) needs simple past."),
        Fix("Each of the students have a book.", "Each of the students has a book.", "\"Each\" is singular."),
        Fix("The furnitures are new.", "The furniture is new.", "Furniture, luggage, information, equipment, stationery are uncountable."),
        Fix("Send me the informations.", "Send me the information.", "\"Information\" has no plural."),
        Fix("Discuss about the plan.", "Discuss the plan.", "\"Discuss\" already means \"talk about\"."),
        Fix("We reached to Chennai.", "We reached Chennai.", "\"Reach\" takes no \"to\"."),
        Fix("Return back the book.", "Return the book.", "\"Return\" already means \"go/give back\"."),
        Fix("Let us discuss about it tomorrow morning at 10 am in the morning.", "Let's discuss it tomorrow at 10 a.m.", "Avoid repeating the same idea (10 am = morning)."),
        Fix("He is more taller than me.", "He is taller than me.", "Don't use \"more\" with -er words."),
        Fix("I am agree with you.", "I agree with you.", "\"Agree\" is a verb; don't add \"am\"."),
        Fix("One of my friend is a doctor.", "One of my friends is a doctor.", "\"One of\" + plural noun + singular verb."),
        Fix("I will call you once I will reach.", "I will call you once I reach.", "After when/once/after/if, use present tense for the future."),
        Fix("Today morning I went to the shop.", "This morning I went to the shop.", "Say \"this morning / this evening\", not \"today morning\"."),
        Fix("Yesterday night it rained.", "Last night it rained.", "Say \"last night\"."),
        Fix("He gave me a lift till the station.", "He gave me a lift to the station.", "\"Till\" is for time; \"to\" is for place."),
        Fix("I have a doubt in this bill.", "I have a question about this bill.", "\"Doubt\" means you don't believe something. Use \"question\"."),
        Fix("Kindly do the needful.", "Please do what's needed. / Please arrange this.", "Say exactly what you need; \"do the needful\" sounds old-fashioned."),
        Fix("The price of this pen is cheap.", "The price of this pen is low. / This pen is cheap.", "Prices are high or low; things are cheap or expensive."),
        Fix("I am in Tirupur since 10 years.", "I have been in Tirupur for 10 years.", "\"For\" with a length of time; present perfect for something still true."),
        Fix("Both of them are not coming.", "Neither of them is coming.", "Use \"neither\" for a negative about two people."),
        Fix("Off the lights.", "Switch off the lights. / Turn off the lights.", "\"Off\" isn't a verb on its own."),
    )

    val indianEnglish = listOf(
        Fix("Do the needful.", "Please take care of this.", "Clearer and more natural worldwide."),
        Fix("Please revert back.", "Please reply. / Please get back to me.", "\"Revert\" means go back to an earlier state; \"back\" repeats it."),
        Fix("Prepone the meeting.", "Bring the meeting forward.", "\"Prepone\" is understood in India but not elsewhere."),
        Fix("My cousin brother.", "My cousin.", "\"Cousin\" covers both; add \"(male)\" only if needed."),
        Fix("Pass out of college in 2015.", "Graduated in 2015.", "\"Pass out\" means faint in other countries."),
        Fix("I'll do it and all.", "I'll do it and the rest.", "\"And all\" is casual Indian usage."),
        Fix("Updation / Intimation.", "Update / Notice (or \"letting you know\").", "\"Updation\" isn't standard English."),
        Fix("Out of station.", "Out of town / Travelling.", "Clearer for non-Indian readers."),
        Fix("Same to same.", "Exactly the same.", "Standard English phrase."),
        Fix("Tell me one thing.", "Can I ask you something?", "Softer and more natural."),
        Fix("What is your good name?", "What's your name?", "Direct translation of \"shubh naam\"."),
        Fix("I am having fever.", "I have a fever.", "\"Have\" for illnesses."),
        Fix("Kindly find the attached file.", "Please find the file attached. / I've attached the file.", "Simpler and modern."),
        Fix("Wishing you a happy married life.", "Wishing you both a lifetime of happiness.", "Both are fine — the second sounds warmer."),
        Fix("Timepass.", "Just for fun / to pass the time.", "Slang outside India."),
    )

    val confusing = listOf(
        Pair2("its / it's", "its = belonging to it · it's = it is / it has", listOf("The shop changed its timings.", "It's raining.")),
        Pair2("your / you're", "your = belonging to you · you're = you are", listOf("Your order is ready.", "You're welcome.")),
        Pair2("their / there / they're", "their = belonging to them · there = place · they're = they are", listOf("Their shop is there.", "They're coming today.")),
        Pair2("then / than", "then = after that · than = comparing", listOf("Pay first, then collect.", "A4 is bigger than A5.")),
        Pair2("advice / advise", "advice = noun · advise = verb", listOf("Thanks for the advice.", "I advise you to wait.")),
        Pair2("lose / loose", "lose = not have anymore · loose = not tight", listOf("Don't lose the bill.", "This screw is loose.")),
        Pair2("affect / effect", "affect = verb (to change) · effect = noun (the result)", listOf("Rain affected sales.", "The effect was small.")),
        Pair2("borrow / lend", "borrow = take for a while · lend = give for a while", listOf("Can I borrow your pen?", "Can you lend me your pen?")),
        Pair2("stationary / stationery", "stationary = not moving · stationery = pens, paper, notebooks", listOf("The car was stationary.", "We sell stationery.")),
        Pair2("principal / principle", "principal = head of school / main · principle = rule or belief", listOf("The principal called me.", "It's against my principles.")),
        Pair2("accept / except", "accept = agree to take · except = not including", listOf("We accept UPI.", "Open every day except Sunday.")),
        Pair2("bring / take", "bring = towards here · take = away from here", listOf("Bring the files here.", "Take this to the office.")),
        Pair2("since / for", "since = starting point · for = length of time", listOf("since 2019 · since Monday", "for 5 years · for two hours")),
        Pair2("say / tell", "tell needs a person · say doesn't", listOf("He told me the price.", "He said the price was ₹50.")),
        Pair2("fewer / less", "fewer = can count · less = can't count", listOf("fewer customers", "less time")),
        Pair2("who / whom", "who = does the action · whom = receives it", listOf("Who called?", "To whom should I send it?")),
        Pair2("compliment / complement", "compliment = praise · complement = goes well with", listOf("Thanks for the compliment.", "The cover complements the book.")),
        Pair2("council / counsel", "council = a group · counsel = advice", listOf("City council", "Legal counsel")),
    )

    val prepositions = listOf(
        PrepGroup("at", "Exact point: a specific place, time or address.", listOf("at home", "at school", "at work", "at the door", "at the airport", "at night", "at noon", "at the moment", "at the bus stop", "at 5 p.m.")),
        PrepGroup("in", "Inside / enclosed: rooms, cities, months, years, parts of day.", listOf("in the room", "in the city", "in the car", "in the box", "in the morning", "in January", "in 2026", "in the past", "in my opinion", "in a hurry")),
        PrepGroup("on", "Surface, days and dates, transport you can stand in.", listOf("on the table", "on the floor", "on the wall", "on the bus", "on Monday", "on my birthday", "on 5 March", "on the phone", "on the left", "on time", "on sale")),
        PrepGroup("by", "How, who, deadline, next to.", listOf("by car", "by hand", "by chance", "by mistake", "by myself", "by the door", "by tomorrow", "by the sea", "by email", "by 5 p.m.")),
        PrepGroup("for", "Purpose, receiver, length of time.", listOf("for you", "for me", "for fun", "for work", "for a moment", "for a while", "for help", "for example", "for life", "for free")),
        PrepGroup("of", "Belonging, part of, made of.", listOf("of course", "of all places", "of use", "of the two", "of his age", "of the group", "of these", "of all people", "a cup of tea", "the price of paper")),
        PrepGroup("to / into / onto", "Movement towards / entering / onto a surface.", listOf("go to Chennai", "walk into the shop", "jump onto the stage", "talk to him", "listen to music")),
        PrepGroup("with / without", "Together, using, having.", listOf("with my friend", "write with a pen", "tea without sugar", "a shop with good prices")),
    )

    val articles = listOf(
        Pair2("a", "Before a consonant SOUND, for one thing not mentioned before.", listOf("a pen", "a university (sounds 'you')", "a one-rupee coin (sounds 'won')")),
        Pair2("an", "Before a vowel SOUND.", listOf("an apple", "an hour (h is silent)", "an MBA (sounds 'em')", "an honest man")),
        Pair2("the", "Something specific, already known, or only one exists.", listOf("the pen I gave you", "the sun", "the Indian Ocean", "the best shop in Tirupur")),
        Pair2("no article", "General plural or uncountable things, names, most cities and countries.", listOf("Books are useful.", "I like coffee.", "She lives in Chennai.", "He goes to work by bus.")),
    )

    data class Tense(val name: String, val form: String, val example: String, val use: String)

    val tenses = listOf(
        Tense("Simple present", "do / does", "She works in HR.", "Habits, facts"),
        Tense("Present continuous", "am/is/are + -ing", "She is working now.", "Happening now"),
        Tense("Present perfect", "have/has + V3", "She has finished the report.", "Past action, result now"),
        Tense("Present perfect continuous", "have/has been + -ing", "She has been working since 9.", "Started in past, still going"),
        Tense("Simple past", "V2 (did)", "She worked yesterday.", "Finished at a known time"),
        Tense("Past continuous", "was/were + -ing", "She was working when I called.", "In progress in the past"),
        Tense("Past perfect", "had + V3", "She had left before I arrived.", "Earlier of two past actions"),
        Tense("Past perfect continuous", "had been + -ing", "She had been working for hours.", "Duration before a past point"),
        Tense("Simple future", "will + V1", "She will call you.", "Decisions, predictions"),
        Tense("Future continuous", "will be + -ing", "She will be travelling tomorrow.", "In progress in the future"),
        Tense("Future perfect", "will have + V3", "She will have finished by 5.", "Done before a future time"),
        Tense("Future perfect continuous", "will have been + -ing", "By June she will have been working here 3 years.", "Duration up to a future point"),
    )

    val emailPhrases = listOf(
        Pair2("Opening", "Start politely and get to the point.", listOf("I hope you're doing well.", "Thank you for your quick reply.", "I'm writing to ask about…", "Following up on our call yesterday,")),
        Pair2("Asking", "Polite requests.", listOf("Could you please share…?", "Would it be possible to…?", "I'd appreciate it if you could…", "Please let me know if…")),
        Pair2("Attachments", "Instead of \"PFA\".", listOf("I've attached the invoice.", "Please find the report attached.", "The file is attached for your reference.")),
        Pair2("Follow-up", "Gentle reminders.", listOf("Just following up on my last email.", "Could you give me an update on…?", "I wanted to check if you had a chance to look at…")),
        Pair2("Delay / sorry", "Own it simply.", listOf("Sorry for the late reply.", "Apologies for the inconvenience.", "Thank you for your patience.")),
        Pair2("Closing", "End warmly.", listOf("Please let me know if you have any questions.", "Looking forward to hearing from you.", "Thanks and regards,", "Best regards,")),
    )

    val quiz = listOf(
        Question("I ___ 24 years old last week.", listOf("became", "turned", "become", "was turn"), 1, "We \"turn\" an age."),
        Question("I need ___ advice.", listOf("one", "an", "some", "a"), 2, "Advice is uncountable."),
        Question("He cooks very ___.", listOf("good", "well", "nicely good", "better good"), 1, "Adverb \"well\" describes how he cooks."),
        Question("___ I come in, Ma'am?", listOf("Can", "May", "Will", "Shall be"), 1, "\"May\" for polite permission."),
        Question("She ___ like tea.", listOf("don't", "doesn't", "not", "isn't"), 1, "He/she/it → doesn't."),
        Question("I have been working here ___ 2019.", listOf("for", "since", "from", "at"), 1, "\"Since\" + a starting point."),
        Question("I have lived in Chennai ___ ten years.", listOf("since", "from", "for", "by"), 2, "\"For\" + length of time."),
        Question("The meeting is ___ Monday.", listOf("in", "at", "on", "by"), 2, "Days take \"on\"."),
        Question("I'll see you ___ 6 p.m.", listOf("on", "in", "at", "for"), 2, "Clock times take \"at\"."),
        Question("We met ___ 2020.", listOf("on", "at", "in", "by"), 2, "Years take \"in\"."),
        Question("Please send me the ___.", listOf("informations", "information", "an information", "informations details"), 1, "\"Information\" has no plural."),
        Question("Each of the boxes ___ labelled.", listOf("are", "were", "is", "have"), 2, "\"Each\" is singular."),
        Question("I didn't ___ the bill.", listOf("paid", "pay", "pays", "paying"), 1, "Did/didn't + base verb."),
        Question("Where ___ going?", listOf("you are", "are you", "you", "is you"), 1, "Question order: helping verb + subject."),
        Question("We reached ___ the office late.", listOf("to", "at", "—(nothing)", "in"), 2, "\"Reach\" needs no preposition."),
        Question("He is ___ than his brother.", listOf("more tall", "more taller", "taller", "tallest"), 2, "Short adjectives: -er."),
        Question("She is ___ honest woman.", listOf("a", "an", "the", "—"), 1, "\"Honest\" starts with a vowel sound."),
        Question("He studies at ___ university in Coimbatore.", listOf("an", "a", "the a", "—"), 1, "\"University\" starts with a \"you\" sound."),
        Question("I will call you once I ___ home.", listOf("will reach", "reach", "reached", "reaching"), 1, "Present tense after \"once/when\" for the future."),
        Question("Thanks for the ___.", listOf("advise", "advice", "advices", "adviced"), 1, "Advice = noun."),
        Question("The car was ___ at the signal.", listOf("stationery", "stationary", "station", "stationed by"), 1, "Stationary = not moving."),
        Question("___ going to rain today.", listOf("Its", "It's", "Its'", "It"), 1, "It's = it is."),
        Question("Is this ___ bag?", listOf("you're", "your", "yours'", "you"), 1, "Your = belonging to you."),
        Question("Can you ___ me ₹500 till Friday?", listOf("borrow", "lend", "loan from", "lent"), 1, "Lend = give for a while."),
        Question("Let's ___ the plan.", listOf("discuss about", "discuss", "discuss on", "discussing about"), 1, "Discuss takes no \"about\"."),
        Question("One of my friends ___ a teacher.", listOf("are", "is", "were", "be"), 1, "\"One of\" takes a singular verb."),
        Question("___ morning I went to the bank.", listOf("Today", "This", "In today", "At this"), 1, "\"This morning\"."),
        Question("I ___ him since college.", listOf("know", "am knowing", "have known", "knew"), 2, "Present perfect with \"since\"."),
        Question("If it rains, we ___ at home.", listOf("will stay", "would stayed", "stayed", "staying"), 0, "First conditional: if + present, will + verb."),
        Question("There are ___ customers today than yesterday.", listOf("less", "fewer", "lesser", "little"), 1, "Countable → fewer."),
        Question("She ___ me the price.", listOf("said", "told", "spoke", "talked"), 1, "Tell + person."),
        Question("We sell pens, paper and other ___.", listOf("stationary", "stationery", "stationeries", "stationarys"), 1, "Stationery = writing materials."),
        Question("The new rules will ___ everyone.", listOf("effect", "affect", "affects to", "effecting"), 1, "Affect = verb."),
        Question("I am ___ with your idea.", listOf("agree", "agreed", "in agreement", "agreeing to"), 2, "\"I agree\" or \"I am in agreement\"."),
        Question("He had left ___ I arrived.", listOf("after", "before", "since", "until that"), 1, "Past perfect shows the earlier action."),
    )

    val words = listOf(
        Word("Concise", "Short and clear, without extra words.", "Keep your email concise."),
        Word("Diligent", "Hard-working and careful.", "She is a diligent accountant."),
        Word("Feasible", "Possible and practical to do.", "Is next-day delivery feasible?"),
        Word("Meticulous", "Very careful about small details.", "He keeps meticulous stock records."),
        Word("Prompt", "Quick, without delay.", "Thank you for your prompt reply."),
        Word("Clarify", "Make something clear.", "Could you clarify the price?"),
        Word("Tentative", "Not final yet.", "The meeting date is tentative."),
        Word("Comprehensive", "Including everything.", "A comprehensive price list."),
        Word("Reluctant", "Not willing; hesitant.", "He was reluctant to pay in advance."),
        Word("Pragmatic", "Practical, dealing with things sensibly.", "We need a pragmatic solution."),
        Word("Inevitable", "Certain to happen.", "Price changes are inevitable."),
        Word("Versatile", "Useful in many ways.", "A versatile notebook for office and school."),
        Word("Acknowledge", "Accept or confirm you received something.", "Please acknowledge this email."),
        Word("Allocate", "Give out for a purpose.", "Allocate budget for new stock."),
        Word("Consensus", "General agreement.", "We reached a consensus."),
        Word("Discrepancy", "A difference that shouldn't be there.", "There's a discrepancy in the invoice."),
        Word("Expedite", "Make something happen faster.", "Can you expedite the shipment?"),
        Word("Leverage", "Use something to get the best result.", "Leverage your loyal customers."),
        Word("Mitigate", "Make less harmful.", "Mitigate the risk of stock loss."),
        Word("Optimise", "Make as good as possible.", "Optimise your shelf space."),
        Word("Proactive", "Acting early, before problems happen.", "Be proactive about reorders."),
        Word("Reconcile", "Make two records agree.", "Reconcile the cash book daily."),
        Word("Streamline", "Make simpler and faster.", "Streamline the billing process."),
        Word("Viable", "Able to work successfully.", "Is a second shop viable?"),
        Word("Candid", "Honest and direct.", "Thanks for your candid feedback."),
        Word("Eloquent", "Speaking or writing well.", "An eloquent speech."),
        Word("Frugal", "Careful with money.", "A frugal budget."),
        Word("Gratitude", "Feeling of being thankful.", "With gratitude to our customers."),
        Word("Hectic", "Very busy.", "Diwali week is hectic."),
        Word("Impeccable", "Perfect, without faults.", "Impeccable service."),
        Word("Jeopardise", "Put at risk.", "Don't jeopardise the deal."),
        Word("Lucrative", "Making a lot of money.", "A lucrative bulk order."),
        Word("Novice", "A beginner.", "A novice at accounting."),
        Word("Obsolete", "No longer used.", "Floppy disks are obsolete."),
        Word("Persevere", "Keep trying despite difficulty.", "Persevere and you'll improve."),
        Word("Resilient", "Recovers quickly from problems.", "A resilient small business."),
        Word("Scrutinise", "Examine carefully.", "Scrutinise every bill."),
        Word("Ubiquitous", "Found everywhere.", "UPI is ubiquitous in India."),
        Word("Vigilant", "Watchful, alert.", "Stay vigilant against fake notes."),
        Word("Wholesale", "Selling in large amounts to shops.", "Wholesale prices for schools."),
    )

    fun wordOfTheDay(): Word {
        val day = (System.currentTimeMillis() / 86_400_000L).toInt()
        return words[Math.floorMod(day, words.size)]
    }
}

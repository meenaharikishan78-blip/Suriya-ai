package com.example.data

import com.example.model.ChatMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Clearly labeled placeholder implementation used while Firebase setup is declined.
 * Never embeds API keys or performs direct Gemini REST calls.
 */
class PlaceholderAiRepository : AiRepository {

    override val isPlaceholderMode: Boolean = true

    override fun streamReply(prompt: String, history: List<ChatMessage>): Flow<String> = flow {
        val fullReply = buildSampleResponse(prompt)
        // Brief pause so the animated golden thinking dots are visible cleanly
        delay(550L)

        // Stream word-by-word to deliver a natural typing cadence
        val tokens = fullReply.split(Regex("(?<=\\s)"))
        val buffer = StringBuilder()
        for (token in tokens) {
            buffer.append(token)
            emit(buffer.toString())
            val pause = when {
                token.contains("\n") -> 42L
                token.endsWith("। ") || token.endsWith(". ") -> 38L
                else -> 18L
            }
            delay(pause)
        }
    }

    private enum class DetectedLanguage { HINDI, HINGLISH, ENGLISH }

    private fun detectLanguage(text: String): DetectedLanguage {
        if (text.any { it in '\u0900'..'\u097F' }) {
            return DetectedLanguage.HINDI
        }
        val lower = text.lowercase()
        val hinglishSignals = listOf(
            "kya", "kaise", "karo", "karoon", "batao", "mujhe", "mera", "meri",
            "nahi", "haan", "bhai", "dost", "yaar", "hai", "hain", "accha",
            "shukriya", "namaste", "likho", "padhai", "kaam", "paisa", "aaj",
            "kab", "kahan", "kyun", "samjhao", "bana", "de", "do", "mein", "se",
        )
        val padded = " $lower "
        val hits = hinglishSignals.count { padded.contains(" $it ") }
        return if (hits >= 1) DetectedLanguage.HINGLISH else DetectedLanguage.ENGLISH
    }

    private fun buildSampleResponse(rawPrompt: String): String {
        val prompt = rawPrompt.trim()
        val lower = prompt.lowercase()
        val language = detectLanguage(prompt)

        return when {
            lower.containsAny("शायरी", "shayari", "कविता", "poem", "स्टोरी", "story", "कहानी", "kahani") ->
                sampleShayariAndStory(language)

            lower.containsAny("पढ़ाई", "padhai", "study", "exam", "एग्जाम", "upsc", "jee", "neet", "ssc", "board", "बोर्ड", "notes", "timetable") ->
                sampleStudyHelp(language)

            lower.containsAny("यूट्यूब", "youtube", "रील्स", "reels", "shorts", "शॉर्ट्स", "instagram", "creator", "कंटेंट", "content", "viral") ->
                sampleContentIdeas(language)

            lower.containsAny("बिज़नेस", "बिजनेस", "business", "startup", "स्टार्टअप", "कमाई", "earning", "side hustle", "दुकान", "निवेश", "invest") ->
                sampleBusinessIdeas(language)

            lower.containsAny("namaste", "hello", "hi", "hey", "नमस्ते", "प्रणाम", "hii") && prompt.length < 40 ->
                sampleGreeting(language)

            lower.containsAny("chai", "चाय", "recipe", "रेसिपी", "khana", "खाना", "paneer", "पनीर", "biryani", "बिरयानी", "dosa") ->
                sampleRecipe(language)

            else -> sampleGeneralReply(prompt, language)
        }
    }

    private fun sampleShayariAndStory(language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            सुप्रभात! यहाँ आपके लिए एक दिल छू लेने वाली शायरी और छोटी प्रेरक कहानी है:

            **शायरी — सूरज और उम्मीद:**
            • *“अंधेरे कितने भी गहरे हों, एक किरण काफी होती है,*
            • *जो खुद पर भरोसा रखे, उसकी सुबह सबसे प्यारी होती है।”*
            • *“मंज़िलें उन्हें नहीं मिलतीं जो रास्तों से डर जाते हैं,*
            • *हौसलों के पंख हों तो तूफ़ान भी झुक जाते हैं।”*

            **छोटी कहानी — कुम्हार का दीया:**
            • बनारस की एक संकरी गली में एक बूढ़ा कुम्हार रोज़ मिट्टी के दीये बनाता था।
            • एक दिन किसी बच्चे ने पूछा, “बाबा, इन छोटे दीयों से इतना बड़ा अंधेरा कैसे हटेगा?”
            • कुम्हार ने मुस्कुराकर दीया जलाया और कहा: **“बेटा, एक दीया पूरे शहर को रोशन नहीं करता, पर अपने हिस्से का अंधेरा ज़रूर मिटा देता है।”**

            **सीख:** शुरुआत छोटी ही सही, पर रोज़ की गई मेहनत बड़ा बदलाव लाती है।
        """.trimIndent()

        DetectedLanguage.HINGLISH -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Zaroor! Yeh rahi ek dil ko chhoo lene wali Shayari aur chhoti si motivational kahani:

            **Shayari:**
            • *“Andhere kitne bhi gehre hon, ek kiran kaafi hoti hai,*
            • *Jo khud par bharosa rakhe, uski subah sabse pyaari hoti hai.”*

            **Mini Story — Ek Chhota Diya:**
            • Banaras ke ek chhote mohalle mein ek kumhar roz mitti ke diye banata tha.
            • Ek bachche ne poocha, “Dada, itne chhote diye se itna bada andhera kaise jaayega?”
            • Unhone muskurakar kaha: **“Beta, ek diya poore shehar ko roshan nahi karta, par apne hisse ka andhera zaroor mita deta hai.”**

            **Takeaway:** Chhoti si consistent shuruaat bhi zindagi badal sakti hai!
        """.trimIndent()

        DetectedLanguage.ENGLISH -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Here is a warm piece of Hindi-inspired poetry and a short uplifting story:

            **Shayari (with translation):**
            • *“Andhere kitne bhi gehre hon, ek kiran kaafi hoti hai...”*
            • No matter how deep the night, a single ray of sunlight is enough to begin a brighter morning.

            **Short Story — The Potter’s Lamp:**
            • In a quiet lane of Varanasi, an elderly potter shaped tiny clay diyas every evening before Diwali.
            • A curious child asked how such a small flame could challenge the darkness.
            • The potter lit one and smiled: **“One lamp does not illuminate the whole city, yet it completely erases the darkness around itself.”**

            **Moral:** Small, steady efforts always outweigh hesitation.
        """.trimIndent()
    }

    private fun sampleStudyHelp(language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            पढ़ाई में शानदार प्रदर्शन के लिए यह स्मार्ट रणनीति अपनाएँ:

            **1. 50-10 पोमोडोरो नियम**
            • 50 मिनट बिना मोबाइल देखे पूरी एकाग्रता से पढ़ाई करें।
            • अगले 10 मिनट पानी पिएँ, टहलें और आँखों को आराम दें।

            **2. एक्टिव रिकॉल और PYQs**
            • सिर्फ़ पढ़ने के बजाय हर टॉपिक के बाद किताब बंद कर मुख्य बातें अपने शब्दों में लिखें।
            • बोर्ड/SSC/UPSC/JEE/NEET में पिछले **5 साल के प्रश्न पत्र** ज़रूर हल करें।

            **3. आसान डेली टाइम-टेबल**
            • **सुबह (6:00 – 8:30):** सबसे कठिन विषय (जैसे Maths, Physics या Polity)
            • **दोपहर (2:00 – 4:00):** हल्के नोट्स, डायग्राम या रिवीज़न
            • **रात (8:00 – 9:30):** मॉक टेस्ट और दिनभर पढ़े हुए का तेज़ दोहराव

            अगर आप अपनी क्लास या एग्जाम का नाम लिखेंगे, तो Firebase AI Logic जुड़ने के बाद मैं आपके लिए **कस्टम स्टडी प्लान** बना दूँगा!
        """.trimIndent()

        DetectedLanguage.HINGLISH -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Smart padhai ke liye yeh tried-and-tested plan follow karo:

            **1. 50-10 Focus Formula**
            • 50 minutes phone door rakh kar deep focus study.
            • 10 minutes break — paani piyo, stretch karo, reels nahi!

            **2. Active Recall + PYQs**
            • Sirf highlight mat karo — topic khatam hone ke baad bina dekhe 5 bullet points likho.
            • Boards, JEE, NEET, SSC ya UPSC ke last **5 years ke PYQs** solve karna game-changer hai.

            **3. Balanced Indian Routine**
            • **Subah (6:00–8:30):** Tough subject (Maths / Science / Core theory)
            • **Dopahar (2:00–4:00):** Short notes & diagrams
            • **Raat (8:00–9:30):** Practice questions + quick revision

            Tip: Live Gemini AI (via Firebase) enable karne ke baad main aapko topic-wise quiz aur exact answers bhi de sakunga!
        """.trimIndent()

        DetectedLanguage.ENGLISH -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Here is a practical study blueprint tailored for Indian board and competitive exams:

            **1. Use the 50–10 Focus Cycle**
            • Study deeply for 50 minutes with notifications silenced.
            • Recharge for 10 minutes away from screens.

            **2. Prioritize Active Recall & Past Papers**
            • After finishing a chapter, summarize key formulas or concepts from memory.
            • Practice at least **5 years of Previous Year Questions (PYQs)** to spot high-weightage patterns.

            **3. Sample Daily Schedule**
            • **Morning (6:00–8:30 AM):** High-effort subjects when your mind is freshest.
            • **Afternoon (2:00–4:00 PM):** Diagrams, notes consolidation, or NCERT revision.
            • **Evening (8:00–9:30 PM):** Timed mock tests and quick recap.
        """.trimIndent()
    }

    private fun sampleContentIdeas(language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            भारतीय दर्शकों के लिए यूट्यूब शॉर्ट्स और इंस्टाग्राम रील्स के 5 हाई-एंगेजमेंट आइडिया:

            • **1. “60 सेकंड में सरकारी योजनाएँ/फाइनेंस”:** छात्रवृत्ति, SIP, UPI सुरक्षा और बचत टिप्स आसान हिंदी में समझाएँ।
            • **2. “छोटे शहर से बड़े सपने”:** भारत के Tier-2/Tier-3 शहरों के मेहनती लोगों या स्टार्टअप की असली कहानियाँ।
            • **3. “AI से रोज़मर्रा के काम आसान करें”:** मोबाइल पर 30 सेकंड में काम होने वाले स्मार्ट AI टिप्स दिखाएँ।
            • **4. “बजट ट्रैवल गाइड (₹2000 में वीकेंड)”:** लोकल ट्रेन, स्ट्रीट फ़ूड और सस्ते घूमने के विकल्प।
            • **5. “5-मिनट देसी हैक्स / कुकिंग”:** हॉस्टल या बैचलर्स के लिए झटपट बनने वाली टेस्टी रेसिपी।

            **प्रो टिप:** वीडियो के पहले **3 सेकंड** में दमदार सवाल पूछें और स्क्रीन पर साफ़ हिंदी/हिंग्लिश कैप्शन लगाएँ।
        """.trimIndent()

        else -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Here are 5 high-retention YouTube Shorts & Instagram Reels ideas for Indian audiences:

            • **1. “60-Second Smart Finance”:** Break down SIPs, UPI safety, tax saving, and student budgeting in crisp Hinglish.
            • **2. “Local Gems Under ₹100”:** Quick street-food or hidden café reviews in your city with natural reaction hooks.
            • **3. “Real AI Tools for Daily Life”:** Practical phone workflows that save students and office-goers time.
            • **4. “Tier-2 / Tier-3 Startup Stories”:** Spotlight relatable Indian founders building profitable small businesses.
            • **5. “Quick Desi Challenges”:** Fast 5-minute hostel recipes, desk makeovers, or study resets.

            **Growth Tip:** Lead with a punchy hook in the first **3 seconds** and add clean bold captions for sound-off viewers.
        """.trimIndent()
    }

    private fun sampleBusinessIdeas(language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            कम निवेश में भारत में शुरू करने लायक 5 प्रैक्टिकल बिज़नेस आइडिया:

            • **1. होम-स्टाइल टिफिन / क्लाउड किचन:** कॉलेज स्टूडेंट्स और वर्किंग प्रोफेशनल्स के लिए साफ-सुथरा घर जैसा खाना (मंथली सब्सक्रिप्शन मॉडल)।
            • **2. लोकल सोशल मीडिया एजेंसी:** अपने शहर के कैफे, जिम, बुटीक और डॉक्टर्स के लिए Instagram रील्स व Google Maps प्रोफाइल मैनेज करें।
            • **3. कस्टम गिफ्टिंग व फेस्टिव हैंपर्स:** राखी, दिवाली, शादी और कॉर्पोरेट गिफ्टिंग के लिए पर्सनलाइज़्ड बॉक्स।
            • **4. ऑर्गेनिक मसाले / मिलेट्स पैकेजिंग:** सीधे किसानों से जुड़कर शुद्ध हल्दी, मिर्च या रागी-ज्वार के छोटे पैक लोकल स्टोर्स व WhatsApp से बेचें।
            • **5. ऑनलाइन ट्यूशन / स्किल वर्कशॉप:** इंग्लिश स्पीकिंग, कोडिंग, एक्सल या बोर्ड एग्जाम गाइडेंस की वीकेंड लाइव क्लास।

            **शुरू करने से पहले:** पहले **5 असली ग्राहकों** से फीडबैक लें, फिर धीरे-धीरे बढ़ाएँ।
        """.trimIndent()

        else -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Here are 5 low-investment business ideas well-suited for the Indian market:

            • **1. Home-Style Tiffin / Cloud Kitchen:** Monthly meal subscriptions targeting college hostels and IT/office parks.
            • **2. Local Reels & Google Maps Service:** Help neighborhood cafés, gyms, salons, and clinics grow online presence.
            • **3. Festive & Custom Hampers:** Curated gift boxes around Diwali, Rakhi, weddings, and corporate events.
            • **4. Direct-to-Consumer Spices or Millets:** Small-batch organic turmeric, masala blends, or millet snacks sold via WhatsApp Business.
            • **5. Weekend Skill Cohorts:** Live coaching in spoken English, Excel, coding, or board exam readiness.

            **Smart First Step:** Validate with **5 paying customers** before spending heavily on branding or inventory.
        """.trimIndent()
    }

    private fun sampleGreeting(language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            नमस्ते! मैं **Surya AI** हूँ — आपका भरोसेमंद डिजिटल साथी।
            आप मुझसे **हिंदी, English या Hinglish** में कुछ भी पूछ सकते हैं:

            • शायरी, कहानियाँ और क्रिएटिव राइटिंग
            • पढ़ाई और एग्जाम की तैयारी
            • यूट्यूब/रील्स और कंटेंट आइडिया
            • बिज़नेस, करियर और रोज़मर्रा के सुझाव

            बताइए, आज किस विषय में मदद करूँ?
        """.trimIndent()

        else -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Namaste! Main **Surya AI** hoon — aapka friendly digital companion.
            Feel free to ask in **Hindi, English, or Hinglish** about:

            • Shayari, stories & creative writing
            • Exam prep & study schedules
            • YouTube Shorts & Reels ideas
            • Business ideas & everyday tips

            Aaj kis cheez mein madad karoon?
        """.trimIndent()
    }

    private fun sampleRecipe(language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            **परफेक्ट अदरक-इलायची मसाला चाय (2 कप):**
            • **सामग्री:** 1 कप पानी, 1 कप फुल-क्रीम दूध, 2 चम्मच चाय पत्ती, स्वादानुसार चीनी, कुटी हुई अदरक, 2 हरी इलायची, 1 चुटकी लौंग।
            • **तरीका 1:** पानी में कुटी अदरक व इलायची डालकर 2 मिनट अच्छी तरह उबालें।
            • **तरीका 2:** चाय पत्ती और चीनी डालकर 1 मिनट धीमी आँच पर पकाएँ।
            • **तरीका 3:** दूध मिलाकर 2-3 उबाल आने दें ताकि बढ़िया रंग और खुशबू आ जाए। छानकर गरमा-गरम परोसें!
        """.trimIndent()

        else -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            **Classic Adrak-Elaichi Masala Chai (2 cups):**
            • **Ingredients:** 1 cup water, 1 cup full-cream milk, 2 tsp loose tea leaves, crushed ginger, 2 green cardamoms, sugar to taste.
            • **Step 1:** Simmer crushed ginger and cardamom in water for 2 minutes.
            • **Step 2:** Add tea leaves and sugar; let it steep for 1 minute until aromatic.
            • **Step 3:** Pour in milk, bring to 2 gentle boils for rich color, strain, and serve hot with Parle-G or mathri!
        """.trimIndent()
    }

    private fun sampleGeneralReply(prompt: String, language: DetectedLanguage): String = when (language) {
        DetectedLanguage.HINDI -> """
            **[सैंपल उत्तर — लाइव Gemini AI के लिए Firebase सक्षम करें]**

            आपका सवाल मिल गया: *“$prompt”*

            चूँकि अभी Firebase सेटअप स्वीकार नहीं किया गया है, **Surya AI प्रीव्यू मोड** में सैंपल उत्तर दिखा रहा है।
            • **क्या काम कर रहा है:** हिंदी/अंग्रेज़ी वॉइस इनपुट, चैट एनिमेशन, कॉपी, शेयर और क्विक प्रॉम्प्ट चिप्स।
            • **लाइव उत्तर कैसे पाएँ:** इस प्रोजेक्ट में Firebase AI Logic सक्षम करते ही मैं आपके हर सवाल का रियल-टाइम **Gemini AI** उत्तर दे पाऊँगा।

            तब तक ऊपर दिए गए त्वरित सुझाव जैसे *शायरी*, *पढ़ाई*, *रील्स आइडिया* या *बिज़नेस आइडिया* ज़रूर आज़माएँ!
        """.trimIndent()

        DetectedLanguage.HINGLISH -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            Mujhe aapka sawaal mila: *“$prompt”*

            Abhi Firebase enable nahi hua hai, isliye **Surya AI Preview Mode** mein sample responses dikha raha hai:
            • **Working right now:** Hindi & English voice input, streaming chat bubbles, Copy & Share, and quick-action chips.
            • **For live AI answers:** Enable Firebase AI Logic in AI Studio to connect real-time **Gemini** replies in Hindi, English, or Hinglish.

            Aap abhi quick topics try kar sakte hain jaise *Shayari*, *Padhai*, *Reels ideas*, ya *Business ideas*!
        """.trimIndent()

        DetectedLanguage.ENGLISH -> """
            **[Sample Response — Enable Firebase for live Gemini AI]**

            I received your prompt: *“$prompt”*

            Because Firebase setup was declined, **Surya AI is running in preview mode** with sample responses instead of live Gemini calls:
            • **Available right now:** Hindi/English voice dictation, smooth streaming UI, Copy & Share actions, and curated Indian starter prompts.
            • **To unlock live answers:** Enable Firebase so Surya AI can connect securely to Gemini via Firebase AI Logic (no API key needed).

            In the meantime, try the quick prompts for *Shayari*, *Studies*, *YouTube/Reels Ideas*, or *Business Ideas*!
        """.trimIndent()
    }

    private fun String.containsAny(vararg keywords: String): Boolean =
        keywords.any { keyword -> this.contains(keyword) }
}

package com.koledev.aircob.data

/** Stable IDs keep saved profiles compatible while the catalogue grows. */
data class InterestCategory(
    val id: String,
    val title: String,
    val hobbies: List<InterestHobby>,
    val emoji: String
)

data class InterestHobby(
    val id: String,
    val title: String,
    val icon: String,
    val sizeDp: Int
)

object InterestCatalog {
    private fun h(id: String, title: String, emoji: String, size: Int = 104) =
        InterestHobby(id, title, emoji, size)

    val categories: List<InterestCategory> = listOf(
        InterestCategory("music_songwriting", "Music & Sound", listOf(
            h("songwriting","Songwriting","✍️"), h("music_production","Music production","🎛️",112),
            h("singing","Singing","🎤"), h("instrument_playing","Playing instruments","🎸",112),
            h("music_discovery","Discovering music","🎧"), h("music_business","Music business","🎼"),
            h("music_theory","Music theory","🎹"), h("djing","DJing","🎚️"),
            h("sound_engineering","Sound engineering","🎚️",112), h("music_criticism","Music reviews","🎵"),
            h("beatmaking","Beat making","🥁"), h("live_performance","Live performance","🎙️")
        ), "🎵"),
        InterestCategory("technology_coding", "Technology", listOf(
            h("programming","Programming","💻"), h("artificial_intelligence","Artificial intelligence","🤖",112),
            h("app_development","App development","📱"), h("web_development","Web development","🌐"),
            h("cybersecurity","Cybersecurity","🔐"), h("robotics","Robotics","🦾"),
            h("electronics","Electronics","🔌"), h("gaming_technology","Gaming technology","🎮"),
            h("open_source","Open-source projects","🧩",112), h("tech_innovation","Tech innovation","💡"),
            h("cloud_computing","Cloud computing","☁️"), h("data_analytics","Data analytics","📊")
        ), "💻"),
        InterestCategory("building_business", "Business", listOf(
            h("entrepreneurship","Entrepreneurship","🚀",112), h("startup_development","Startups","🏗️"),
            h("marketing","Marketing","📣"), h("branding","Branding","🎨"),
            h("sales","Sales","🤝"), h("business_strategy","Business strategy","♟️",112),
            h("ecommerce","E-commerce","🛍️"), h("leadership","Leadership","🧭"),
            h("business_management","Management","📋"), h("networking","Networking","🌐"),
            h("customer_experience","Customer experience","💬"), h("freelancing","Freelancing","🧑‍💻")
        ), "💼"),
        InterestCategory("money_monetisation", "Money & Finance", listOf(
            h("budgeting","Budgeting","🧾"), h("saving","Saving","🐷"), h("investing","Investing","📈"),
            h("financial_literacy","Financial literacy","💡"), h("stock_market_research","Stock market","📊",112),
            h("accounting","Accounting","🧮"), h("tax_planning","Tax planning","📑"),
            h("credit_management","Credit management","💳"), h("business_finance","Business finance","🏦"),
            h("income_planning","Income planning","💰"), h("personal_finance","Personal finance","👛"),
            h("side_hustles","Side hustles","🛠️")
        ), "💰"),
        InterestCategory("music_industry_artist_growth", "Creativity & Design", listOf(
            h("illustration","Illustration","🖌️"), h("photography","Photography","📸"),
            h("graphic_design","Graphic design","🎨"), h("creative_writing","Creative writing","📝"),
            h("filmmaking","Filmmaking","🎬"), h("crafting","Crafting","🧶"),
            h("animation","Animation","🪄"), h("fashion_design","Fashion design","👗"),
            h("digital_art","Digital art","🖼️"), h("creative_projects","Creative projects","✨"),
            h("ui_ux_design","UI / UX design","📐"), h("content_creation","Content creation","📹")
        ), "🎨"),
        InterestCategory("entertainment_trending_gist", "Entertainment", listOf(
            h("film_analysis","Film analysis","🎬"), h("tv_series","TV series","📺"), h("anime","Anime","🌸"),
            h("comedy","Comedy","😂"), h("pop_culture","Pop culture","⭐"), h("celebrity_news","Celebrity news","🌟"),
            h("streaming_discovery","Streaming picks","🍿"), h("podcasting","Podcasting","🎙️"),
            h("event_discovery","Events","🎟️"), h("fan_communities","Fan communities","💬"),
            h("documentaries","Documentaries","🎞️"), h("gaming","Gaming","🕹️")
        ), "🍿"),
        InterestCategory("sports", "Sports & Fitness", listOf(
            h("football","Football","⚽"), h("basketball","Basketball","🏀"), h("athletics","Athletics","🏃"),
            h("swimming","Swimming","🏊"), h("fitness_training","Fitness training","🏋️",112),
            h("cycling","Cycling","🚴"), h("tennis","Tennis","🎾"), h("combat_sports","Combat sports","🥊"),
            h("sports_analysis","Sports analysis","📊"), h("coaching","Coaching","📣"),
            h("yoga","Yoga","🧘"), h("outdoor_adventures","Outdoor adventures","🥾")
        ), "⚽"),
        InterestCategory("learning_education", "Learning", listOf(
            h("reading","Reading","📚"), h("online_courses","Online courses","🧑‍🏫"),
            h("language_learning","Languages","🗣️"), h("research","Research","🔎"),
            h("note_taking","Note-taking","📓"), h("teaching","Teaching","🍎"),
            h("public_speaking","Public speaking","🎤"), h("history","History","🏛️"),
            h("science_learning","Science","🧪"), h("skill_building","New skills","🧠"),
            h("career_development","Career growth","🪜"), h("critical_thinking","Critical thinking","💭")
        ), "📚"),
        InterestCategory("everyday_life_personal_growth", "Lifestyle", listOf(
            h("cooking","Cooking","🍳"), h("travel","Travel","✈️"), h("wellness","Wellness","🌿"),
            h("fashion","Fashion","👟"), h("journaling","Journaling","📔"), h("gardening","Gardening","🪴"),
            h("home_improvement","Home improvement","🪚"), h("mindfulness","Mindfulness","🧘"),
            h("parenting","Parenting","🫶"), h("personal_development","Personal growth","🌱",112),
            h("minimalism","Minimalism","🧺"), h("organisation","Organisation","🗂️")
        ), "🌱"),
        InterestCategory("science_random_discoveries", "Science & Discovery", listOf(
            h("astronomy","Astronomy","🔭"), h("biology","Biology","🧬"), h("physics","Physics","⚛️"),
            h("chemistry","Chemistry","⚗️"), h("psychology","Psychology","🧠"),
            h("environmental_science","Environment","🌍"), h("space_exploration","Space exploration","🚀"),
            h("science_experiments","Experiments","🥼"), h("data_science","Data science","📊"),
            h("scientific_discoveries","Discoveries","💡"), h("geography","Geography","🗺️"),
            h("engineering","Engineering","⚙️")
        ), "🔬"),
        InterestCategory("health_wellbeing", "Health & Wellbeing", listOf(
            h("nutrition","Nutrition","🥑"), h("mental_wellbeing","Mental wellbeing","💚"),
            h("sleep_health","Better sleep","🌙"), h("healthy_cooking","Healthy cooking","🥗"),
            h("strength_training","Strength training","🏋️"), h("running","Running","👟"),
            h("meditation","Meditation","🧘"), h("stress_management","Stress management","🌤️"),
            h("healthy_habits","Healthy habits","✅"), h("body_care","Body care","🧴")
        ), "🧘"),
        InterestCategory("writing_communication", "Writing & Communication", listOf(
            h("blogging","Blogging","✍️"), h("copywriting","Copywriting","📝"), h("storytelling","Storytelling","📖"),
            h("poetry","Poetry","🪶"), h("public_relations","Public relations","📢"),
            h("debate","Debate","🗣️"), h("journalism","Journalism","📰"),
            h("technical_writing","Technical writing","⌨️"), h("scriptwriting","Scriptwriting","🎬"),
            h("communication_skills","Communication","💬")
        ), "✍️"),
        InterestCategory("travel_culture", "Travel & Culture", listOf(
            h("local_travel","Local exploring","🧭"), h("international_travel","International travel","🌍"),
            h("food_culture","Food culture","🍜"), h("languages_culture","World cultures","🌏"),
            h("architecture","Architecture","🏙️"), h("museums","Museums","🏺"),
            h("history_places","Historic places","🏛️"), h("road_trips","Road trips","🚗"),
            h("nature_travel","Nature trips","🏞️"), h("photography_travel","Travel photography","📷")
        ), "🌍"),
        InterestCategory("home_family", "Home & Family", listOf(
            h("interior_design","Interior design","🛋️"), h("diy_projects","DIY projects","🧰"),
            h("home_organisation","Home organisation","🧺"), h("family_activities","Family activities","👨‍👩‍👧"),
            h("relationships","Relationships","❤️"), h("pet_care","Pet care","🐾"),
            h("gardening_home","Home gardening","🪴"), h("home_cooking","Home cooking","🍲"),
            h("home_technology","Smart home","🏠"), h("celebrations","Celebrations","🎉")
        ), "🏡"),
        InterestCategory("fashion_beauty", "Fashion & Style", listOf(
            h("personal_style","Personal style","👔"), h("streetwear","Streetwear","👟"),
            h("skincare","Skincare","🧴"), h("grooming","Grooming","🪒"),
            h("makeup","Makeup","💄"), h("sneaker_culture","Sneaker culture","👟"),
            h("fashion_history","Fashion history","🧵"), h("accessories","Accessories","🕶️"),
            h("outfit_planning","Outfit planning","👕"), h("sustainable_fashion","Sustainable fashion","♻️")
        ), "👕"),
        InterestCategory("gaming_esports", "Gaming & Esports", listOf(
            h("mobile_gaming","Mobile gaming","📱"), h("pc_gaming","PC gaming","🖥️"),
            h("console_gaming","Console gaming","🎮"), h("esports","Esports","🏆"),
            h("game_development","Game development","👾"), h("game_design","Game design","🧩"),
            h("strategy_games","Strategy games","♟️"), h("indie_games","Indie games","🕹️"),
            h("gaming_news","Gaming news","📰"), h("game_streaming","Game streaming","📹")
        ), "🎮"),
        InterestCategory("community_social_impact", "Community & Impact", listOf(
            h("volunteering","Volunteering","🤲"), h("mentoring","Mentoring","🧑‍🤝‍🧑"),
            h("community_building","Community building","🏘️"), h("charity","Giving back","💝"),
            h("environmental_action","Environmental action","🌳"), h("youth_development","Youth development","🌱"),
            h("social_innovation","Social innovation","💡"), h("accessibility","Accessibility","♿"),
            h("local_initiatives","Local initiatives","📍"), h("knowledge_sharing","Knowledge sharing","📚")
        ), "🤝"),
        InterestCategory("automotive_transport", "Cars & Transport", listOf(
            h("car_culture","Car culture","🚘"), h("car_reviews","Car reviews","🚗"),
            h("motorcycles","Motorcycles","🏍️"), h("electric_vehicles","Electric vehicles","🔋"),
            h("automotive_tech","Automotive technology","⚙️"), h("motorsport","Motorsport","🏎️"),
            h("aviation","Aviation","✈️"), h("public_transport","Public transport","🚆"),
            h("vehicle_design","Vehicle design","🚙"), h("road_safety","Road safety","🛣️")
        ), "🚘")
    )

    private val categoryIds = categories.mapTo(mutableSetOf()) { it.id }
    private val hobbiesByCategory = categories.associate { category ->
        category.id to category.hobbies.mapTo(mutableSetOf()) { it.id }
    }

    fun normaliseLegacyInterests(ids: Set<String>): Set<String> = buildSet {
        ids.forEach { id ->
            when (id) {
                "movies_series" -> add("entertainment_trending_gist")
                "fitness_general_wellness" -> add("everyday_life_personal_growth")
                else -> if (id in categoryIds) add(id)
            }
        }
    }

    fun isValidHobbySelection(categoryId: String, hobbyIds: Set<String>): Boolean =
        categoryId in categoryIds && hobbyIds.all { it in hobbiesByCategory[categoryId].orEmpty() }

    fun isValidHobbyMap(selections: Map<String, Set<String>>): Boolean =
        selections.all { (categoryId, hobbyIds) -> isValidHobbySelection(categoryId, hobbyIds) }
}

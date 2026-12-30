package com.example.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.example.R
import com.kolab.data.UiMessage
import com.kolab.data.UiNotification
import com.kolab.data.UiUser
import com.kolab.data.api.dto.ChallengeResponse
import com.kolab.data.api.dto.ProfileViewerResponse

/**
 * Bundled live-demo dataset.
 *
 * Kolab ships with a realistic, picture-rich creator community so the demo
 * feels alive immediately — even before a backend account is connected or
 * when the server is asleep. Live API data always takes priority when the
 * server responds with real content.
 *
 * All imagery is bundled in res/drawable-nodpi so every screen loads offline.
 */
data class DemoTransaction(
    val title: String,
    val subtitle: String,
    val amount: String,
    val amountColor: Long,
    val status: String,
    val time: String
)

object DemoData {
    private var pkg = "com.aistudio.kolab.creatives"

    fun init(context: Context) {
        pkg = context.packageName
    }

    fun res(@DrawableRes id: Int): String = "android.resource://$pkg/$id"

    private val AVATARS = intArrayOf(
        R.drawable.av_1,
        R.drawable.av_2,
        R.drawable.av_3,
        R.drawable.av_4,
        R.drawable.av_5,
        R.drawable.av_6,
        R.drawable.av_7,
        R.drawable.av_8,
        R.drawable.av_9,
        R.drawable.av_10,
        R.drawable.av_11,
        R.drawable.av_12,
        R.drawable.av_13,
        R.drawable.av_14,
        R.drawable.av_15,
        R.drawable.av_16,
        R.drawable.av_17,
        R.drawable.av_18,
        R.drawable.av_19,
        R.drawable.av_20,
    )

    private val PHOTOS = intArrayOf(
        R.drawable.demo_01,
        R.drawable.demo_02,
        R.drawable.demo_03,
        R.drawable.demo_04,
        R.drawable.demo_05,
        R.drawable.demo_06,
        R.drawable.demo_07,
        R.drawable.demo_08,
        R.drawable.demo_09,
        R.drawable.demo_10,
        R.drawable.demo_11,
        R.drawable.demo_12,
        R.drawable.demo_13,
        R.drawable.demo_14,
        R.drawable.demo_15,
        R.drawable.demo_16,
        R.drawable.demo_17,
        R.drawable.demo_18,
        R.drawable.demo_19,
        R.drawable.demo_20,
        R.drawable.demo_21,
        R.drawable.demo_22,
        R.drawable.demo_23,
        R.drawable.demo_24,
        R.drawable.demo_25,
        R.drawable.demo_26,
        R.drawable.demo_27,
        R.drawable.demo_28,
        R.drawable.demo_29,
        R.drawable.demo_30,
        R.drawable.demo_31,
        R.drawable.demo_32,
        R.drawable.demo_33,
        R.drawable.demo_34,
        R.drawable.demo_35,
        R.drawable.demo_36,
        R.drawable.demo_37,
        R.drawable.demo_38,
        R.drawable.demo_39,
        R.drawable.demo_40,
        R.drawable.demo_41,
        R.drawable.demo_42,
        R.drawable.demo_43,
        R.drawable.demo_44,
        R.drawable.demo_45,
        R.drawable.demo_46,
        R.drawable.demo_47,
        R.drawable.demo_48,
    )

    fun avatar(index: Int): String = res(AVATARS[Math.floorMod(index, AVATARS.size)])
    fun photo(index: Int): String = res(PHOTOS[Math.floorMod(index, PHOTOS.size)])

    // ── Creators ─────────────────────────────────────────────────────────
    private data class CreatorSeed(
        val name: String, val role: String, val location: String, val category: String,
        val rate: String, val rating: Double, val reviews: Int, val followers: String,
        val collabs: Int, val verified: Boolean, val bio: String, val badges: List<String>
    )

    private val CREATOR_SEEDS = listOf(
        CreatorSeed("Thandiwe Mokoena", "MODEL", "Johannesburg", "Fashion & Editorial", "R3,200/hr", 4.9, 312, "48.2K", 142, true, "Editorial model & creative director. Shot for Vogue Africa, Woolworths and local luxury labels.", listOf("Verified", "Top Creator", "Fast Responder")),
        CreatorSeed("Sipho Ndlovu", "CREATOR", "Cape Town", "Lifestyle & Travel", "R2,800/hr", 5.0, 189, "36.7K", 98, true, "Cape Town storyteller capturing food, nightlife and coastal culture. Always chasing golden hour.", listOf("Verified", "Trending")),
        CreatorSeed("Lerato Dlamini", "MODEL", "Durban", "Beauty & Swimwear", "R2,600/hr", 4.9, 247, "52.1K", 176, true, "Durban-born beauty model. Available for campaigns, lookbooks and brand ambassador work.", listOf("Verified", "Top Creator")),
        CreatorSeed("Kagiso Radebe", "PHOTOGRAPHER", "Johannesburg", "Portrait & Fashion", "R4,500/hr", 4.8, 164, "21.4K", 211, true, "Street-style and editorial photographer. 8 years shooting across Jozi, Soweto and Pretoria.", listOf("Verified", "Pro")),
        CreatorSeed("Naledi Khumalo", "CREATOR", "Pretoria", "Food & Lifestyle", "R1,900/hr", 4.9, 203, "29.8K", 87, false, "Foodie, recipe developer and micro-influencer bringing Mzansi flavours to the feed.", listOf("Trending")),
        CreatorSeed("Aiden Botha", "MODEL", "Cape Town", "Menswear & Fitness", "R3,000/hr", 4.8, 141, "19.6K", 74, true, "Camps Bay based model focused on activewear, fitness campaigns and commercial work.", listOf("Verified")),
        CreatorSeed("Zanele Mbatha", "STYLIST", "Johannesburg", "Fashion Styling", "R3,800/hr", 5.0, 176, "33.5K", 134, true, "Stylist for music videos, editorial covers and celebrity closets. Let's make a statement.", listOf("Verified", "Top Creator")),
        CreatorSeed("Mpumelelo Zulu", "VIDEOGRAPHER", "Durban", "Film & Reels", "R4,200/hr", 4.9, 132, "27.3K", 165, true, "Cinematic reels, brand films and amapiano music video director. Drone + gimbal + lighting.", listOf("Verified", "Pro")),
        CreatorSeed("Anika van der Merwe", "MODEL", "Stellenbosch", "Editorial & Wine", "R2,400/hr", 4.7, 98, "14.8K", 63, false, "Winelands model and content creator. Love outdoor shoots, wine estates and slow mornings.", listOf("Fast Responder")),
        CreatorSeed("Tebogo Maseko", "CREATOR", "Soweto", "Streetwear & Music", "R2,100/hr", 4.9, 286, "61.4K", 193, true, "Soweto creative documenting streetwear, amapiano culture and the next generation of makers.", listOf("Verified", "Trending", "Top Creator")),
        CreatorSeed("Amara Okafor", "MODEL", "Johannesburg", "Commercial & Beauty", "R3,600/hr", 5.0, 224, "44.9K", 158, true, "Commercial model with a clean studio look. Reliable, punctual, full portfolio on request.", listOf("Verified", "Top Creator")),
        CreatorSeed("Ryan Jacobs", "PHOTOGRAPHER", "Cape Town", "Architecture & Travel", "R3,900/hr", 4.8, 119, "18.2K", 102, false, "Landscape, architecture and brand photographer. Table Mountain is my second office.", listOf("Pro")),
        CreatorSeed("Palesa Molefe", "MAKEUP ARTIST", "Johannesburg", "Beauty & Glam", "R2,200/hr", 5.0, 198, "25.6K", 187, true, "Celebrity MUA specialising in glowing skin, bridal glam and editorial beauty.", listOf("Verified", "Fast Responder")),
        CreatorSeed("Sibusiso Mahlangu", "CREATOR", "Pretoria", "Tech & Gaming", "R1,800/hr", 4.7, 89, "16.3K", 52, false, "Tech creator reviewing phones, cameras and gadgets for the South African market.", listOf()),
        CreatorSeed("Keabetswe Motsa", "MODEL", "Bloemfontein", "Fashion & Lifestyle", "R1,950/hr", 4.8, 112, "12.9K", 48, false, "Free State model travelling to Joburg and Cape Town for editorial and commercial bookings.", listOf("Rising Star")),
        CreatorSeed("Dylan Adams", "VIDEOGRAPHER", "Cape Town", "Commercial Film", "R5,000/hr", 4.9, 155, "31.2K", 204, true, "Full-service video production for brands. 4K cinema cameras, colour grading, sound design.", listOf("Verified", "Pro")),
        CreatorSeed("Nomsa Dube", "CREATOR", "Durban", "Travel & Culture", "R2,000/hr", 4.9, 167, "23.1K", 91, true, "Exploring KZN hidden gems, beach spots and local artisans. Open to tourism campaigns.", listOf("Trending")),
        CreatorSeed("Tumelo Sithole", "MODEL", "Johannesburg", "Street & Activewear", "R2,700/hr", 4.8, 143, "28.4K", 118, true, "Streetwear model with strong movement and editorial presence. Based in Rosebank.", listOf("Verified")),
        CreatorSeed("Michaela Coetzee", "STYLIST", "Cape Town", "Wardrobe & Editorial", "R3,100/hr", 4.9, 121, "17.7K", 96, false, "Fashion stylist and creative consultant for boutique labels and lifestyle shoots.", listOf("Fast Responder")),
        CreatorSeed("Bongani Nkosi", "CREATOR", "Johannesburg", "Amapiano & Nightlife", "R2,900/hr", 5.0, 344, "74.8K", 229, true, "Amapiano culture, club nights and artist features. Jozi's nightlife insider.", listOf("Verified", "Top Creator", "Trending")),
        CreatorSeed("Ingrid Moyo", "MODEL", "Cape Town", "Bridal & Luxury", "R3,400/hr", 4.9, 138, "22.5K", 84, false, "Bridal, luxury resort and lifestyle campaigns. Sea Point based, available nationwide.", listOf("Verified")),
        CreatorSeed("Kabelo Motaung", "PHOTOGRAPHER", "Pretoria", "Events & Portrait", "R2,500/hr", 4.7, 104, "11.8K", 77, false, "Portrait, matric dance and corporate event photographer with fast turnaround.", listOf()),
        CreatorSeed("Refilwe Tsotetsi", "CREATOR", "Johannesburg", "Wellness & Fitness", "R2,300/hr", 4.9, 215, "38.6K", 129, true, "Pilates, running and holistic wellness content. Building a stronger Mzansi, one rep at a time.", listOf("Verified", "Trending")),
        CreatorSeed("Siyabonga Dlamini", "MODEL", "Umhlanga", "Commercial & Surf", "R2,500/hr", 4.8, 97, "15.2K", 61, false, "Surfwear and lifestyle model. Comfortable in water, on set and in front of live crowds.", listOf()),
        CreatorSeed("Zozibini Nqweniso", "MAKEUP ARTIST", "Cape Town", "Editorial & Bridal", "R2,400/hr", 5.0, 174, "20.1K", 146, true, "Soft-glam and melanin-first makeup artistry for weddings, editorials and campaigns.", listOf("Verified")),
        CreatorSeed("Wian de Jager", "CREATOR", "Stellenbosch", "Outdoors & Adventure", "R1,700/hr", 4.8, 83, "13.4K", 44, false, "Hiking, mountain biking and Winelands adventure reels. Drone footage included.", listOf("Rising Star")),
        CreatorSeed("Tlhogi Mooketsi", "MODEL", "Johannesburg", "Runway & Editorial", "R3,100/hr", 4.9, 158, "26.9K", 112, true, "Runway and print model. SA Fashion Week alum, open to international representation.", listOf("Verified")),
        CreatorSeed("Riclone Petersen", "CREATOR", "Cape Town", "Food & Restaurant", "R2,200/hr", 4.9, 192, "41.3K", 151, true, "Cape Town food critic and reels creator. From Bo-Kaap kitchens to fine dining.", listOf("Verified", "Top Creator")),
        CreatorSeed("Nkosinathi Mkhize", "VIDEOGRAPHER", "Johannesburg", "Music & Documentary", "R4,000/hr", 4.9, 126, "19.9K", 173, true, "Documentary and music video cinematographer. Story-first visuals with raw emotion.", listOf("Verified", "Pro")),
        CreatorSeed("Bianca Ferreira", "MODEL", "Port Elizabeth", "Lifestyle & Fitness", "R1,850/hr", 4.7, 76, "10.6K", 39, false, "Gqeberha model and dance instructor. Available for coastal campaigns and brand shoots.", listOf()),
        CreatorSeed("Tshepiso Moloi", "CREATOR", "Soweto", "Art & Design", "R2,000/hr", 4.8, 118, "18.9K", 68, false, "Visual artist, muralist and design storyteller putting Soweto creativity on the map.", listOf("Trending")),
        CreatorSeed("Hlumelo Jako", "MODEL", "Cape Town", "Editorial & Denim", "R2,800/hr", 4.8, 109, "24.7K", 95, true, "Editorial model with a distinct look. Available for lookbooks and lifestyle campaigns.", listOf("Verified")),
        CreatorSeed("Kalpna Naidoo", "PHOTOGRAPHER", "Durban", "Wedding & Lifestyle", "R3,200/hr", 5.0, 231, "32.8K", 182, true, "Durban wedding and family photographer. Natural light, honest moments, fast delivery.", listOf("Verified", "Top Creator")),
        CreatorSeed("Morne van Wyk", "CREATOR", "Pretoria", "Automotive & Tech", "R2,400/hr", 4.8, 94, "21.7K", 72, false, "Car culture, reviews and weekend road trips across Mzansi.", listOf()),
        CreatorSeed("Luyanda Qwabe", "STYLIST", "Durban", "Streetwear & Styling", "R2,600/hr", 4.9, 142, "19.3K", 88, true, "Styling amapiano artists, streetwear drops and editorial campaigns in KZN.", listOf("Verified")),
        CreatorSeed("Cassidy Karn", "CREATOR", "Cape Town", "Nightlife & Events", "R2,500/hr", 4.8, 163, "35.9K", 121, true, "Cape Town events, boat parties and city nightlife. Always first to the good spots.", listOf("Trending")),
        CreatorSeed("Tatenda Chikwava", "MODEL", "Johannesburg", "Commercial & Fitness", "R2,900/hr", 4.9, 131, "30.4K", 104, true, "Commercial and sportswear model, based in Sandton. Available for global remote bookings.", listOf("Verified")),
        CreatorSeed("Noluthando Cele", "CREATOR", "Durban", "Fashion & Thrift", "R1,600/hr", 4.9, 255, "47.2K", 137, true, "Sustainable fashion, thrift flips and local designer spotlights from Durban.", listOf("Verified", "Trending")),
        CreatorSeed("Ruan Coulomb", "VIDEOGRAPHER", "Johannesburg", "Reels & Social", "R3,300/hr", 4.9, 148, "28.1K", 159, true, "Short-form video strategist for creators and brands. Hooks, edits and growth that converts.", listOf("Verified", "Fast Responder")),
        CreatorSeed("Puleng Sekhukhune", "MODEL", "Pretoria", "Beauty & Commercial", "R2,300/hr", 4.8, 117, "16.8K", 66, false, "Beauty model and brand ambassador with a warm on-camera presence.", listOf("Rising Star")),
        CreatorSeed("Sanele Mthembu", "CREATOR", "Johannesburg", "Comedy & Culture", "R2,700/hr", 5.0, 302, "89.4K", 203, true, "Skits, satirical takes and Mzansi pop culture. Collabs with top amapiano artists.", listOf("Verified", "Top Creator", "Trending")),
        CreatorSeed("Emilie du Plessis", "PHOTOGRAPHER", "Cape Town", "Food & Product", "R3,500/hr", 4.9, 152, "22.8K", 124, true, "Product, packaging and food photography for hospitality and e-commerce brands.", listOf("Verified", "Pro")),
        CreatorSeed("Kgomotso Moalusi", "BRAND", "Johannesburg", "Streetwear Label", "R5,000/hr", 4.9, 86, "43.6K", 178, true, "Independent Mzansi streetwear label booking creators for seasonal drops.", listOf("Verified", "Brand")),
        CreatorSeed("Cape Town Apparel", "BRAND", "Cape Town", "Fashion Brand", "R5,500/hr", 4.8, 74, "38.2K", 162, true, "Locally made resort and lifestyle apparel. Casting for Summer '27 lookbook.", listOf("Verified", "Brand")),
    )

    val creatives: List<CreativeProfile> by lazy {
        CREATOR_SEEDS.mapIndexed { i, c ->
            val av = avatar(i)
            CreativeProfile(
                id = "demo_creator_${i + 1}",
                name = c.name,
                role = c.role,
                location = c.location,
                category = c.category,
                rate = c.rate,
                rating = c.rating,
                reviewCount = c.reviews,
                imageUrl = photo((i * 3 + 1) % 48),
                avatarUrl = av,
                bio = c.bio,
                followers = c.followers,
                collabsCount = c.collabs,
                measurements = Measurements(
                    height = listOf("176 cm / 5'9\"", "182 cm / 6'0\"", "171 cm / 5'7\"", "179 cm / 5'10\"")[i % 4],
                    bust = listOf("84 cm / 33\"", "88 cm / 34\"", "81 cm / 32\"", "90 cm / 35\"")[i % 4],
                    waist = listOf("61 cm / 24\"", "66 cm / 26\"", "59 cm / 23\"", "70 cm / 27\"")[i % 4],
                    hips = listOf("89 cm / 35\"", "94 cm / 37\"", "87 cm / 34\"", "98 cm / 38\"")[i % 4]
                ),
                availabilityStatus = if (i % 3 == 0) "Booked" else "Open",
                nextAvailableDate = listOf("Dec 31", "Jan 3", "Jan 5", "Jan 8", "Jan 12")[i % 5],
                startingRateHourly = c.rate,
                portfolioImages = listOf(
                    photo((i * 3 + 1) % 48),
                    photo((i * 3 + 7) % 48),
                    photo((i * 3 + 13) % 48),
                    photo((i * 3 + 19) % 48)
                ),
                isFollowing = i % 4 == 0,
                availableForCollab = i % 3 != 0,
                isVerified = c.verified,
                badges = c.badges
            )
        }
    }

    val risingCreators: List<CreativeProfile> by lazy {
        listOf(9, 24, 14, 35, 0, 15, 36, 2, 19, 39, 27, 3).map { creatives[it % creatives.size] }
    }

    // ── Feed Frames ──────────────────────────────────────────────────────
    private data class PostSeed(
        val caption: String, val authorIdx: Int, val photoIdx: Int,
        val location: String, val likes: Int, val views: Int,
        val commentCount: Int, val time: String
    )

    private val POST_SEEDS = listOf(
        PostSeed("Golden hour at Maboneng never misses. Shot on location with @kagiso.radebe ✨ #KolabFrames #JoburgGoldenHour #MzansiCreatives", 0, 1, "Maboneng, Johannesburg", 12480, 184200, 342, "2m"),
        PostSeed("New drop alert 🚨 Our Summer '27 lookbook is live. Huge thanks to every creator who made this happen #StreetwearSA #KolabCollab", 41, 2, "Rosebank, Johannesburg", 8920, 129400, 218, "6m"),
        PostSeed("Early morning shoot at Camps Bay. Salt air, clean light, zero filter needed 🌊 #CapeTown #KolabFrames", 1, 15, "Camps Bay, Cape Town", 15630, 241800, 487, "11m"),
        PostSeed("Behind the scenes from today's amapiano video set. The energy in Soweto was unreal 🔥 #Amapiano #Soweto #BehindTheScenes", 9, 33, "Soweto, Johannesburg", 21340, 386500, 691, "18m"),
        PostSeed("Golden hour glow up with @palesa.mua ✨ Full glam breakdown in the comments #BeautySA #KolabFrames", 2, 3, "Umhlanga, Durban", 9820, 142600, 274, "24m"),
        PostSeed("Found the most unreal hidden rooftop in Braamfontein. Perfect for your next editorial shoot 📸 #JoburgSpots #Rooftop", 3, 31, "Braamfontein, Johannesburg", 7420, 98400, 186, "32m"),
        PostSeed("Brunch and content with the Cape Town crew ☕️🥐 @riclone.eats @cassidy.k #CapeTownFood #CreatorLife", 27, 20, "Bree Street, Cape Town", 11720, 176300, 329, "41m"),
        PostSeed("Studio day: testing 3 new film looks for the winter campaign. Which one wins? 🎞️ #FilmPhotography #StudioDay", 10, 5, "Sandton, Johannesburg", 6310, 88700, 154, "53m"),
        PostSeed("Sunset drive up Chapman's Peak with the crew. Stopped for 40 photos, zero regrets 🚗🌅 #ChapmansPeak #CapeTown", 5, 10, "Chapman's Peak, Cape Town", 18940, 298100, 512, "1h"),
        PostSeed("Wedding season starts NOW. Nothing beats natural light on the South Coast 💍 #DurbanWeddings #LoveMzansi", 32, 8, "Ballito, KZN", 8460, 112900, 203, "1h"),
        PostSeed("New episode: I tried 5 local streetwear labels and one of them completely blew me away 🧵 #SowetoStyle #FashionSA", 39, 4, "Soweto, Johannesburg", 14210, 219400, 398, "2h"),
        PostSeed("Hot take: the best photo spots in Joburg aren't on Google. Drop a 📍 if you want the secret list #JoburgCreatives", 19, 7, "Johannesburg", 16890, 263800, 624, "2h"),
        PostSeed("Shoots like this remind me why I fell in love with fashion. Full reel on my profile 🤍 #Editorial #MzansiFashion", 6, 40, "Melrose Arch, Johannesburg", 10350, 157200, 267, "3h"),
        PostSeed("Amplify your sound: new collab with @bongani.nkosi drops Friday. Tag someone who needs to see this 🔊 #AmapianoCulture", 28, 22, "Johannesburg", 19470, 312900, 538, "3h"),
        PostSeed("Morning run along the Durban beachfront before the shoot. 8km, one coffee, endless ideas 🏃‍♀️🌊 #Durban #FitnessCreator", 22, 16, "Durban Beachfront", 5780, 79200, 121, "4h"),
        PostSeed("Behind the lens on a commercial set today. Big love to the whole crew for making 14 hours feel like 2 ⚡️ #BTS #ProductionLife", 15, 37, "Cape Town", 7640, 108300, 198, "4h"),
        PostSeed("Thrift flip challenge: turned a R120 jacket into a R2,500 campaign piece 👗♻️ #SustainableFashion #ThriftFlipSA", 36, 42, "Durban", 13620, 204700, 412, "5h"),
        PostSeed("Styling for the Winelands editorial today. Earth tones, linen and a whole lot of golden light 🍇 #Stellenbosch #Style", 18, 43, "Stellenbosch", 6120, 86100, 143, "5h"),
        PostSeed("POV: you booked a Kolab creator and they showed up 30 min early with full moodboards 💼✨ #CreatorEconomy #Kolab", 7, 39, "Pretoria", 11280, 168900, 291, "6h"),
        PostSeed("Table Mountain from a different angle. Worth the 5am alarm ⛰️ #CapeTownMagic #GoldenHour", 11, 28, "Table Mountain, Cape Town", 22410, 351600, 704, "7h"),
        PostSeed("Studio lighting breakdown: one key light, one rim, one reflector. You don't need a huge budget to look expensive 💡 #PhotoTips", 3, 44, "Johannesburg", 9850, 145300, 356, "8h"),
        PostSeed("First look at our Soweto streetwear pop-up. The community showed up in numbers 🙌🏾 #PopUp #MzansiStreetwear", 41, 6, "Soweto, Johannesburg", 15170, 229100, 447, "9h"),
        PostSeed("Wine estate content day with @anika.vdm 🍷 Swipe for the outtakes #Winelands #LifestyleShoot", 8, 45, "Franschhoek", 5490, 74300, 117, "10h"),
        PostSeed("Creator of the week: @thandiwe.mokoena went from 2K to 48K followers on Kolab in 6 months 🚀 #CreatorSpotlight", 0, 1, "Johannesburg", 18760, 287400, 521, "11h"),
        PostSeed("Late night edit sessions fueled by rooibos and amapiano 🎧🎬 #CreatorLife #Editing", 29, 23, "Johannesburg", 6890, 94200, 184, "12h"),
        PostSeed("Matric dance season looks that actually belong on a magazine cover 💃🏾 #MUA #GlamSA", 12, 3, "Pretoria", 9240, 134800, 263, "14h"),
        PostSeed("New camera unboxing + first test shots in Cape Town Botanical Gardens 🌿 #CameraGear #Photography", 11, 47, "Cape Town", 8100, 119600, 211, "16h"),
        PostSeed("Collab payout just landed 💰 Nothing beats getting paid to create with people who get your vision #KolabDeals", 4, 12, "Pretoria", 13840, 198700, 389, "18h"),
        PostSeed("Weekend road trip: Joburg → Dullstroom → Nelspruit. Drop your favourite stops for the next one 🛣️ #RoadTripSA", 33, 46, "Mpumalanga", 10720, 158300, 302, "20h"),
        PostSeed("Beachfront golden hour with the Durban creative collective 🌅 #KZN #BeachShoot", 16, 16, "Umhlanga", 9120, 132500, 228, "Yesterday"),
        PostSeed("How I built a 6-figure creator business in Mzansi using Kolab deals (full thread) 🧵 #CreatorEconomy #Business", 19, 32, "Johannesburg", 24380, 412900, 812, "Yesterday"),
        PostSeed("Fresh cuts, fresh fits, fresh energy. New reel out now ✂️ #StreetStyle #Joburg", 17, 4, "Johannesburg", 7650, 108400, 176, "Yesterday"),
        PostSeed("Brand + creator match made in heaven: @capetownapparel × @aiden.botha 🔥 #KolabCollab #Menswear", 42, 24, "Cape Town", 11490, 172600, 315, "Yesterday"),
        PostSeed("Drone footage of the Wild Coast still gives me chills. Nature does the heavy lifting 🌊 #WildCoast #DroneSA", 7, 13, "Wild Coast, Eastern Cape", 17210, 268300, 469, "Yesterday"),
        PostSeed("Behind the scenes of our music video shoot with @sanele.mthembu. 3AM wrap, worth every second 🎥 #MusicVideo", 28, 22, "Johannesburg", 14680, 224100, 394, "2d"),
        PostSeed("Fitness campaign wrap! 6 looks, 1 studio, 0 drama 💪 #Activewear #FitnessModel", 5, 25, "Cape Town", 6410, 89900, 148, "2d"),
        PostSeed("This is your sign to book that shoot you've been postponing. Your portfolio will thank you 📸 #BookACreator", 32, 29, "Durban", 10870, 161200, 276, "2d"),
        PostSeed("Johannesburg skyline from 50 floors up. City that never stops creating 🏙️ #Joburg #Skyline", 9, 30, "Sandton, Johannesburg", 19820, 301400, 552, "2d"),
        PostSeed("Sneaker drop styling with @kgomotso.model 👟 Full fit details below #SneakerCulture #StreetwearSA", 25, 42, "Pretoria", 8230, 117800, 209, "3d"),
        PostSeed("Bridal glam that lasted 14 hours through dancing, tears and Cape Town wind 💍✨ #BridalBeauty", 24, 18, "Cape Town", 12140, 183500, 341, "3d"),
        PostSeed("Kolab Challenge #52 is LIVE: Joburg Golden Hour. R10,000 prize pool + featured placement 🏆 #KolabChallenge", 0, 1, "Johannesburg", 28640, 498200, 1042, "3d"),
        PostSeed("Filmed the entire shoot on a phone + one LED panel. Proof that vision > gear 📱💡 #MobileFilmmaking", 37, 37, "Cape Town", 9340, 138900, 287, "4d"),
    )

    val feedPosts: List<FeedPost> by lazy {
        POST_SEEDS.mapIndexed { i, p ->
            val author = creatives[p.authorIdx % creatives.size]
            FeedPost(
                id = "demo_post_${i + 1}",
                author = author.name,
                location = p.location,
                description = p.caption,
                imageUrl = photo(p.photoIdx % 48),
                isStudioOrGear = i % 7 == 0,
                likes = p.likes,
                isLiked = i % 9 == 0,
                timestamp = p.time,
                authorId = author.id,
                authorAvatar = author.avatarUrl,
                filter = listOf("clean", "golden", "noir", "warm", "amapiano", "film")[i % 6],
                views = p.views,
                comments = p.commentCount,
                createdAtIso = "2026-12-30T${String.format("%02d", 23 - (i % 22))}:${String.format("%02d", (i * 7) % 60)}:00Z"
            )
        }
    }

    val challengeLeaderboard: List<FeedPost> by lazy { feedPosts.take(10) }

    // ── Comments ─────────────────────────────────────────────────────────
    private val COMMENT_TEXT = listOf(
        "This lighting is unreal 😍",
        "Okay the composition though 🔥",
        "Need this whole look broken down!",
        "Bookmarking for my next shoot 📌",
        "Mzansi creatives are on another level 🇿🇦",
        "What camera did you shoot this on?",
        "The colours here are immaculate ✨",
        "Who's the stylist? Asking for a friend 👀",
        "This is the exact vibe I want for my campaign",
        "Cleanest reel I've seen all week",
        "Drop the location please!! 📍",
        "Obsessed with the golden hour tones 🌅",
        "The energy in this frame 💥",
        "SO much talent in one place",
        "Can we collab on my next drop? 😎",
        "Pure artistry right here 🤍",
        "That transition at the end got me",
        "10/10 would book immediately",
        "This belongs on a billboard",
        "Saved + shared, well deserved 👏",
        "The details in the styling 👗",
        "How long did this shoot take?",
        "That smile is whole campaign material 😄",
        "Edit is buttery smooth 🎬",
        "Mzansi representation done right 💫",
        "Wait... is that Maboneng? Looks incredible",
        "Adding this to my moodboard immediately",
        "Creator economy is thriving on Kolab 🚀",
        "The colour grade is chef's kiss 🤌",
        "Who did the makeup? Flawless",
        "Need the presets!! 😭",
        "This made my whole scroll stop",
        "Such a good reminder to book that shoot",
        "The shadows are doing so much work here",
        "Professional, punctual AND talented — rare combo",
        "Coming from Cape Town to shoot with you soon!",
        "That fit is everything 🔥",
        "You always deliver magic ✨",
        "Cant stop rewatching this",
        "The framing tells a whole story",
        "Big up the whole crew 👊",
        "Where can I book you for a brand shoot?",
        "This is why I love Kolab 💜",
        "Absolute masterclass in natural light",
        "The vibe is immaculate, no notes",
        "Sending this to my art director right now",
        "That's going straight to my portfolio inspiration",
        "Clean, bold, unmistakably Mzansi",
        "Can't wait for the next collab 🙌",
    )

    val comments: List<FeedComment> by lazy {
        val result = mutableListOf<FeedComment>()
        feedPosts.forEachIndexed { pIdx, post ->
            val count = 5 + (pIdx % 6)
            for (j in 0 until count) {
                val cIdx = (pIdx * 7 + j * 11) % COMMENT_TEXT.size
                val author = creatives[(pIdx * 3 + j * 5) % creatives.size]
                result.add(
                    FeedComment(
                        id = "demo_comment_${pIdx + 1}_${j + 1}",
                        postId = post.id,
                        authorId = author.id,
                        authorName = author.name,
                        authorAvatar = author.avatarUrl,
                        content = COMMENT_TEXT[cIdx],
                        timestamp = listOf("1m", "4m", "12m", "27m", "1h", "2h", "5h")[j % 7],
                        isMine = false
                    )
                )
            }
        }
        result
    }

    fun commentsFor(postId: String): List<FeedComment> = comments.filter { it.postId == postId }

    val bookmarkedPostIds: List<String> by lazy {
        listOf(0, 2, 3, 7, 11, 19, 23, 29, 31, 39).map { feedPosts[it].id }
    }

    // ── Places & Leaderboard ─────────────────────────────────────────────
    private data class HotspotSeed(
        val name: String, val location: String, val rating: Double, val tip: String,
        val checkIns: Int, val category: String, val photoIdx: Int
    )

    private val HOTSPOT_SEEDS = listOf(
        HotspotSeed("Maboneng Precinct", "Johannesburg", 4.9, "Best light between 16:30–18:00. Rooftops along Fox Street are gold for streetwear.", 4820, "BEST FOR PHOTOSHOOTS", 1),
        HotspotSeed("V&A Waterfront", "Cape Town", 4.8, "Docker road and the Clock Tower quadrant give clean architectural lines.", 6210, "COLLAB HUB", 15),
        HotspotSeed("Table Mountain", "Cape Town", 4.9, "Book the cableway 30 min before sunset. Wind can change fast — bring a jacket.", 5940, "SCENIC", 28),
        HotspotSeed("Bree Street", "Cape Town", 4.7, "Café facades, colourful doors and brunch content in one walkable strip.", 3480, "LIFESTYLE", 20),
        HotspotSeed("Camps Bay Beach", "Cape Town", 4.8, "Mountain + ocean in one frame. Arrive before 8am to beat the crowds.", 5130, "BEST FOR PHOTOSHOOTS", 16),
        HotspotSeed("Umhlanga Rocks", "Durban", 4.8, "Lighthouse at sunrise is unbeatable. Great for swimwear and fitness reels.", 2970, "BEACH & LIFESTYLE", 16),
        HotspotSeed("Soweto Vilakazi Street", "Johannesburg", 4.9, "Authentic street portraits and culture-rich backdrops. Always ask before shooting locals.", 4360, "CULTURE & STREET", 33),
        HotspotSeed("Braamfontein Rooftops", "Johannesburg", 4.7, "Graffiti walls and city skyline. Best on weekday mornings when it's quiet.", 2640, "URBAN & STREET", 31),
        HotspotSeed("Rosebank Art & Coffee", "Johannesburg", 4.6, "Gallery walls + minimalist interiors for clean editorial and product shots.", 1890, "STUDIO & INTERIORS", 39),
        HotspotSeed("Franschhoek Wine Estates", "Stellenbosch", 4.9, "Lush vineyards and Cape Dutch architecture. Permits required for commercial shoots.", 3210, "EDITORIAL & TRAVEL", 45),
        HotspotSeed("Chapman's Peak Drive", "Cape Town", 4.9, "Pull-offs 3 and 7 have the best ocean views. Permit needed for tripods.", 4120, "SCENIC & TRAVEL", 10),
        HotspotSeed("Durban Beachfront Promenade", "Durban", 4.7, "Golden mile works for fitness, skate and sunrise content.", 2380, "FITNESS & BEACH", 16),
        HotspotSeed("Sandton Sky Deck", "Johannesburg", 4.6, "Skyline backdrops and luxury interiors for corporate and fashion campaigns.", 1740, "LUXURY & BUSINESS", 30),
        HotspotSeed("Bo-Kaap", "Cape Town", 4.8, "Brightly painted houses and cobblestone streets. Respect residents — no drones.", 4680, "CULTURE & COLOUR", 20),
        HotspotSeed("Walter & Albert Sisulu Square", "Soweto", 4.7, "Architectural geometry and wide open plazas for movement and dance reels.", 1520, "URBAN & DANCE", 33),
        HotspotSeed("Ballito tidal pools", "Durban", 4.8, "Natural rock pools at low tide make dreamy lifestyle frames.", 2060, "BEACH & LIFESTYLE", 16),
    )

    val hotspots: List<Hotspot> by lazy {
        HOTSPOT_SEEDS.mapIndexed { i, h ->
            Hotspot(
                id = "demo_hotspot_${i + 1}",
                name = h.name,
                location = h.location,
                rating = h.rating,
                creatorTip = h.tip,
                imageUrl = photo(h.photoIdx % 48),
                checkInsCount = h.checkIns,
                isCheckedIn = i % 4 == 0,
                category = h.category
            )
        }
    }

    val leaderboard: List<LeaderboardItem> by lazy {
        listOf(
            LeaderboardItem(1, "Gauteng", "48219", TrendDirection.UP),
            LeaderboardItem(2, "Western Cape", "37640", TrendDirection.UP),
            LeaderboardItem(3, "KwaZulu-Natal", "28950", TrendDirection.UP),
            LeaderboardItem(4, "Eastern Cape", "16420", TrendDirection.STEADY),
            LeaderboardItem(5, "Northern Cape", "14280", TrendDirection.STEADY),
            LeaderboardItem(6, "Free State", "9860", TrendDirection.DOWN),
            LeaderboardItem(7, "Mpumalanga", "8420", TrendDirection.UP),
            LeaderboardItem(8, "Limpopo", "6790", TrendDirection.STEADY),
            LeaderboardItem(9, "North West", "5340", TrendDirection.DOWN),
        )
    }

    // ── Discovery ────────────────────────────────────────────────────────
    val currentChallenge: ChallengeResponse = ChallengeResponse(
        tag = "#JoburgGoldenHour",
        title = "Kolab Challenge #52: Joburg Golden Hour",
        city = "Johannesburg",
        brief = "Capture the city in its best 30 minutes. Street, fashion, food or film — post a Frame with #JoburgGoldenHour for a shot at the R10,000 prize pool and a featured spot on Discover.",
        week = 52,
        year = 2026,
        endsAt = "2027-01-03T23:59:59Z"
    )

    // ── Deals & Chats ────────────────────────────────────────────────────
    private data class DealSeed(
        val brand: String, val campaign: String, val type: String,
        val status: String, val amount: String, val iconType: String
    )

    private val DEAL_SEEDS = listOf(
        DealSeed("Cape Town Apparel", "Summer '27 Lookbook — Cape Town", "PHOTOSHOOT", "ACTIVE", "R6,500.00", "camera"),
        DealSeed("Kgomotso Studio", "Soweto Streetwear Drop Vol. 4", "CAMPAIGN", "IN_PROGRESS", "R12,000.00", "sparkles"),
        DealSeed("Mzansi Brew Co.", "Golden Hour Amapiano Sessions", "BRAND_DEAL", "ESCROW_HELD", "R8,400.00", "music"),
        DealSeed("Aroma Skincare", "Glow Ritual Product Launch", "CONTENT", "ACTIVE", "R4,200.00", "palette"),
        DealSeed("Joburg Food Week", "Chef Collab Reels Series", "CONTENT", "REVIEWING", "R3,800.00", "restaurant"),
        DealSeed("Nike SA (Agency)", "Run Club Campaign — Durban", "CAMPAIGN", "COMPLETED", "R15,000.00", "fitness"),
        DealSeed("Woolworths Beauty", "Summer Beauty Edit", "BRAND_DEAL", "ESCROW_HELD", "R9,600.00", "sparkles"),
        DealSeed("Table Mountain Coffee", "Winelands Morning Reel", "CONTENT", "ACTIVE", "R2,900.00", "coffee"),
        DealSeed("Soweto Fashion Week", "Runway Backstage Access", "PHOTOSHOOT", "IN_PROGRESS", "R7,500.00", "camera"),
        DealSeed("Vodacom Mzansi", "Creator Spotlight Series", "CAMPAIGN", "COMPLETED", "R18,000.00", "star"),
        DealSeed("Local is Lekka", "Hidden Gems Travel Series", "CONTENT", "ACTIVE", "R5,200.00", "travel"),
        DealSeed("Amplify Studios", "Amapiano Visualizer Shoot", "PHOTOSHOOT", "ESCROW_HELD", "R11,000.00", "music"),
    )

    val activeDeals: List<ActiveDeal> by lazy {
        DEAL_SEEDS.mapIndexed { i, d ->
            ActiveDeal(
                id = "demo_deal_${i + 1}",
                brand = d.brand,
                campaign = d.campaign,
                type = d.type,
                status = d.status,
                amount = d.amount,
                iconType = d.iconType
            )
        }
    }

    val DEMO_USER_ID = "demo_me"

    val demoMe: UiUser = UiUser(
        id = DEMO_USER_ID,
        name = "Alex Mokoena",
        email = "demo@kolab.co.za",
        role = "CREATOR",
        location = "Johannesburg, South Africa",
        avatar = avatar(0),
        bio = "Visual storyteller & Kolab demo creator. Fashion, street culture and golden-hour Frames.",
        isVerified = true,
        followersCount = 12480,
        followingCount = 342,
        postsCount = 86,
        rate = "R2,800/hr",
        availableForCollab = true
    )

    fun dealPeer(dealId: String): UiUser {
        val idx = dealId.removePrefix("demo_deal_").toIntOrNull() ?: 1
        val brand = DEAL_SEEDS[(idx - 1).coerceIn(0, DEAL_SEEDS.lastIndex)]
        val c = creatives[(idx * 3 + 2) % creatives.size]
        return UiUser(
            id = "demo_peer_$idx",
            name = brand.brand,
            role = "BRAND",
            location = "Johannesburg, South Africa",
            avatar = c.avatarUrl,
            isVerified = true,
            followersCount = 38200 + idx * 1200
        )
    }

    val chatThreads: Map<String, List<UiMessage>> by lazy {
        CHAT_TEXT.mapIndexed { idx, msgs ->
            val dealId = "demo_deal_${idx + 1}"
            val peerId = "demo_peer_${idx + 1}"
            dealId to msgs.mapIndexed { mIdx, text ->
                UiMessage(
                    id = "demo_msg_${idx + 1}_${mIdx + 1}",
                    content = text,
                    senderId = if (mIdx % 2 == 0) peerId else DEMO_USER_ID,
                    createdAt = "2026-12-30T${String.format("%02d", 20 - (idx % 12))}:${String.format("%02d", (mIdx * 9) % 60)}:00Z"
                )
            }
        }.toMap()
    }

    fun messagesFor(dealId: String): List<UiMessage> = chatThreads[dealId] ?: emptyList()

    // ── Notifications, Viewers, Wallet & Live Pulse ──────────────────────
    val notifications: List<UiNotification> by lazy {
        NOTIF_SEEDS.mapIndexed { i, n ->
            UiNotification(
                id = "demo_notif_${i + 1}",
                type = n[0],
                title = n[1],
                message = n[2],
                isRead = i >= 4,
                createdAt = "2026-12-30T${String.format("%02d", 22 - (i % 20))}:15:00Z"
            )
        }
    }

    val profileViewers: List<ProfileViewerResponse> by lazy {
        VIEWER_SEEDS.mapIndexed { i, v ->
            ProfileViewerResponse(
                id = "demo_viewer_${i + 1}",
                name = v[0],
                avatar = avatar(i),
                role = v[2],
                location = v[3],
                visits = v[1].toInt(),
                lastViewedAt = v[4]
            )
        }
    }

    val transactions: List<DemoTransaction> by lazy {
        TX_SEEDS.map { DemoTransaction(it[0], it[1], it[2], it[3].removePrefix("0x").toLong(16), it[4], it[5]) }
    }

    val onlineCount: Int = 2847
    val totalCreators: Int = 18420
    val totalFrames: Int = 1248600
    val dealsClosedToday: Int = 312
    val payoutsTodayZar: Int = 184200

    fun liveToast(seed: Long): String = LIVE_TOASTS[Math.floorMod(seed, LIVE_TOASTS.size.toLong()).toInt()]

    // ── Raw seed arrays ──────────────────────────────────────────────────
    val CHAT_TEXT: List<List<String>> = listOf(
        listOf(
            "Hey! Loved your recent Maboneng set — we'd love you for our Summer '27 lookbook 🌞",
            "Hi! Thank you so much, that means a lot. What dates are you looking at?",
            "We're thinking next Thursday, full day in Cape Town. Location is Camps Bay + a studio.",
            "That works perfectly for me. Could you share the moodboard and usage terms?",
            "Sending the brief over now. 3 looks, 12 edited images + 2 reels, 30-day paid usage.",
            "Rate is R6,500 with escrow on Kolab — released on delivery approval.",
            "Sounds good! I'll confirm my availability and send a few references tonight.",
            "Amazing. Adding you to the call sheet now. Can't wait to create together ✨",
        ),
        listOf(
            "Yo! The Soweto drop visuals are fire 🔥",
            "Appreciate it! We're going even bigger for Vol. 4.",
            "We want to shoot 8 looks across 2 days, street + studio. Interested?",
            "100%. What's the budget and deliverable split?",
            "R12,000 total: 16 stills, 1 teaser reel, behind-the-scenes frames.",
            "Let's lock it. I can bring my stylist and lighting tech too.",
            "Perfect — sending the deposit to escrow now so we can book the crew.",
            "Confirmed! See you on set, this one's going to be iconic 🚀",
        ),
        listOf(
            "Hi there! We loved your amapiano reels and want to collab on the Golden Hour Sessions.",
            "Wow, thank you! That's literally my favourite kind of project.",
            "We're hosting 3 artists at a rooftop in Jozi. Need 1 teaser + live clips.",
            "R8,400 is in escrow already. Schedule is Saturday 16:00–22:00.",
            "Count me in. I'll bring the gimbal and a second camera for coverage.",
            "Legal cleared the usage terms — 60 days across socials.",
            "Everything looks solid. Signed and ready to roll 🎥",
            "Let's make some magic this weekend!",
        ),
        listOf(
            "Hello! We're launching a new glow serum and your skin look is exactly the vibe.",
            "Thanks for reaching out! Happy to chat details.",
            "We're looking for 1 tutorial reel + 3 stills, posted to your feed.",
            "What's the timeline and usage?",
            "Delivery in 7 days, 90-day paid usage, R4,200 via Kolab escrow.",
            "That works for me. Can I try the product before the shoot?",
            "Of course — couriering the full kit to you today with the brief.",
            "Received! Shooting Thursday, delivering Friday evening ✨",
        ),
        listOf(
            "Hey! Joburg Food Week starts soon — would you cover 3 restaurants for us?",
            "Definitely! I've been wanting to hit those spots anyway.",
            "Reels + stories across the weekend, R3,800 total.",
            "Can I bring my food photographer? He's fast and knows the city.",
            "Absolutely, just add him as a collaborator on the deal.",
            "Sent over the shortlist and schedule. First stop is at 12pm Saturday.",
            "Looks epic. See you there 🍽️",
        ),
        listOf(
            "Quick note: payout for the Run Club campaign just cleared 🎉",
            "That's awesome! It was such a fun shoot in Durban.",
            "Thanks for delivering ahead of schedule — client already wants you for the next one.",
            "I'd love that! Send the brief whenever it's ready.",
            "Will do. Leaving a 5-star review on your profile now ⭐⭐⭐⭐⭐",
            "Appreciate it! Same for your team — smoothest production I've worked with.",
        ),
        listOf(
            "Hi! Woolworths Beauty wants you for the Summer Beauty Edit.",
            "Oh wow, yes! Tell me more.",
            "6-hour studio day, 4 looks, R9,600 in escrow. Usage is 30 days digital.",
            "Perfect. Do they have a makeup artist or should I bring Palesa?",
            "They're booking Palesa separately. You just bring your prep kit.",
            "Brilliant. Sending my availability and portfolio link now.",
            "Confirmed for Tuesday 9am. Brief attached to the deal 💄",
        ),
        listOf(
            "Morning! Loved your Table Mountain drone reel. Want a follow-up for our coffee brand ☕",
            "Morning! That sounds right up my alley.",
            "Short sunrise reel at a Winelands estate, 2 stills, R2,900.",
            "Easy. I can shoot it next Friday if the weather holds.",
            "Forecast looks clear. Escrow is funded so you're good to go.",
            "Sent the shot list — lots of steam, pours and golden light.",
            "On it! Delivering by Sunday evening 🌅",
        ),
        listOf(
            "Hey! Backstage pass for Soweto Fashion Week is confirmed 👗",
            "Incredible, thank you! What coverage do you need?",
            "Runway clips, designer interviews and 10 backstage stills. R7,500.",
            "I'll bring my gimbal and a mic for the interviews.",
            "Perfect. Call time is 15:00 Friday at the Civic Centre.",
            "Got it. I'll tag the designers on every frame we shoot.",
            "Can't wait — this is going to be a big one for Mzansi fashion ✨",
        ),
        listOf(
            "Hi! Just wanted to say your Creator Spotlight episode got 90K views overnight 🚀",
            "No way! That's wild. Thank you for the platform.",
            "Your rate card is now updated and featured in the Vodacom creator directory.",
            "That means so much. Grateful for Kolab for making these connections happen.",
            "We've got another 3 episodes lined up for next month if you're keen.",
            "Absolutely — let's lock those in!",
        ),
        listOf(
            "Hey! We're filming the Hidden Gems travel series through KZN and Mpumalanga.",
            "Count me in! I've got a list of spots most people miss.",
            "R5,200 for 2 reels + 8 stills per episode. Escrow on delivery milestones.",
            "Love that structure. Can we start with the Wild Coast?",
            "Yes! First shoot date is the 14th, transport covered.",
            "Confirming now. See you on the road 🛣️",
        ),
        listOf(
            "The Amplify visualizer shoot is a go 🎧",
            "Let's go! Send the track list and reference visuals.",
            "3 tracks, 1 location, full night shoot. R11,000 in escrow.",
            "I'll bring my cinema camera and RGB tubes for the colour pops.",
            "Artist arrives at 19:00, we wrap by 02:00. Catering included.",
            "Locked in. This one's going to look unreal 🔥",
        ),
    )

    private val NOTIF_SEEDS: List<List<String>> = listOf(
        listOf("COLLAB", "New deal offer", "Cape Town Apparel invited you to Summer '27 Lookbook — R6,500"),
        listOf("PAYMENT", "Payment released", "R8,400.00 from Mzansi Brew Co. is now in your wallet"),
        listOf("LIKE", "Your Frame is trending", "Golden hour at Maboneng passed 12K likes 🔥"),
        listOf("VIEW", "Profile viewed", "Bongani Nkosi viewed your profile 4 times today"),
        listOf("BOOKMARK", "Saved by a brand", "Kgomotso Studio bookmarked your editorial Frame"),
        listOf("CHALLENGE", "Kolab Challenge #52", "Joburg Golden Hour ends in 3 days — R10,000 prize pool"),
        listOf("MESSAGE", "New message", "Cape Town Apparel: \"Sending the brief over now...\""),
        listOf("FOLLOW", "New follower", "Naledi Khumalo started following you"),
        listOf("SYSTEM", "Wallet top-up", "R15,000.00 payout from Nike SA cleared"),
        listOf("LIKE", "Creator milestone", "Your portfolio hit 50,000 Frame views this week"),
        listOf("COLLAB", "Escrow funded", "R9,600.00 secured for Woolworths Beauty"),
        listOf("VIEW", "Nearby opportunity", "3 brands are searching for creators in Johannesburg"),
        listOf("COMMENT", "New comment", "Thandiwe Mokoena: \"This lighting is unreal ✨\""),
        listOf("FOLLOW", "New follower", "Sipho Ndlovu started following you"),
        listOf("PAYMENT", "Withdrawal processed", "R2,500.00 sent to FNB •••• 4821"),
        listOf("SYSTEM", "Profile boost", "Your profile appeared in 1,240 discovery searches today"),
        listOf("CHALLENGE", "Leaderboard update", "You're #4 in Gauteng for #JoburgGoldenHour"),
        listOf("MESSAGE", "New message", "Soweto Fashion Week: \"Call time is 15:00 Friday\""),
    )

    private val VIEWER_SEEDS: List<List<String>> = listOf(
        listOf("Bongani Nkosi", "19", "CREATOR", "Johannesburg", "2h ago"),
        listOf("Cape Town Apparel", "14", "BRAND", "Cape Town", "3h ago"),
        listOf("Kagiso Radebe", "11", "PHOTOGRAPHER", "Johannesburg", "4h ago"),
        listOf("Sipho Ndlovu", "9", "CREATOR", "Cape Town", "5h ago"),
        listOf("Kgomotso Studio", "8", "BRAND", "Johannesburg", "6h ago"),
        listOf("Lerato Dlamini", "7", "MODEL", "Durban", "7h ago"),
        listOf("Zanele Mbatha", "6", "STYLIST", "Johannesburg", "8h ago"),
        listOf("Riclone Petersen", "5", "CREATOR", "Cape Town", "10h ago"),
        listOf("Palesa Molefe", "5", "MAKEUP ARTIST", "Johannesburg", "11h ago"),
        listOf("Aiden Botha", "4", "MODEL", "Cape Town", "12h ago"),
        listOf("Tebogo Maseko", "4", "CREATOR", "Soweto", "14h ago"),
        listOf("Amara Okafor", "3", "MODEL", "Johannesburg", "16h ago"),
        listOf("Refilwe Tsotetsi", "3", "CREATOR", "Johannesburg", "18h ago"),
        listOf("Mzansi Brew Co.", "3", "BRAND", "Johannesburg", "20h ago"),
        listOf("Anika van der Merwe", "2", "MODEL", "Stellenbosch", "1d ago"),
        listOf("Dylan Adams", "2", "VIDEOGRAPHER", "Cape Town", "1d ago"),
        listOf("Sanele Mthembu", "2", "CREATOR", "Johannesburg", "1d ago"),
        listOf("Naledi Khumalo", "1", "CREATOR", "Pretoria", "1d ago"),
    )

    val TX_SEEDS: List<List<String>> = listOf(
        listOf("Summer '27 Lookbook", "Cape Town Apparel", "+R6,500.00", "0xFF22C55E", "Completed", "Today, 11:24"),
        listOf("Platform fee (10%)", "Kolab service fee", "-R650.00", "0xFFF59E0B", "Completed", "Today, 11:24"),
        listOf("Amplify Sessions", "Mzansi Brew Co. (escrow release)", "+R8,400.00", "0xFF22C55E", "Completed", "Yesterday"),
        listOf("Withdrawal to FNB •••• 4821", "Bank transfer", "-R2,500.00", "0xFF94A3B8", "Completed", "Yesterday"),
        listOf("Run Club Campaign", "Nike SA", "+R15,000.00", "0xFF22C55E", "Completed", "2 days ago"),
        listOf("Glow Ritual Launch", "Aroma Skincare (escrow)", "+R4,200.00", "0xFF22C55E", "Completed", "3 days ago"),
        listOf("Withdrawal to FNB •••• 4821", "Bank transfer", "-R5,000.00", "0xFF94A3B8", "Completed", "4 days ago"),
        listOf("Creator Spotlight", "Vodacom Mzansi", "+R18,000.00", "0xFF22C55E", "Completed", "5 days ago"),
        listOf("Platform fee (10%)", "Kolab service fee", "-R1,800.00", "0xFFF59E0B", "Completed", "5 days ago"),
        listOf("Winelands Morning Reel", "Table Mountain Coffee", "+R2,900.00", "0xFF22C55E", "Completed", "1 week ago"),
        listOf("Pending — Soweto Fashion Week", "Escrow held", "+R7,500.00", "0xFF38BDF8", "In Escrow", "1 week ago"),
        listOf("Backstage Content", "Local is Lekka", "+R5,200.00", "0xFF22C55E", "Completed", "1 week ago"),
        listOf("Withdrawal to FNB •••• 4821", "Bank transfer", "-R3,200.00", "0xFF94A3B8", "Completed", "2 weeks ago"),
        listOf("Beauty Edit Deposit", "Woolworths Beauty", "+R9,600.00", "0xFF22C55E", "Completed", "2 weeks ago"),
    )

    private val LIVE_TOASTS: List<String> = listOf(
        "🔥 2,847 creators are online right now",
        "✨ Thandiwe M. just booked a Joburg editorial shoot",
        "📸 142 new Frames posted in the last 10 minutes",
        "💸 R18,000 in collab payouts released today",
        "🎵 #JoburgGoldenHour is trending with 4.2K views",
        "🤝 Cape Town Apparel just matched with 6 creators",
        "⭐ Sipho N. hit 5.0★ across 189 reviews",
        "📍 Maboneng Precinct is buzzing — 38 check-ins today",
        "🚀 312 new creators joined Kolab this week",
        "💜 18,420 verified Mzansi creators on Kolab",
        "🎬 1.2M Frames shared across South Africa",
        "🏆 Challenge #52 closes in 3 days — R10K prize pool",
    )
}

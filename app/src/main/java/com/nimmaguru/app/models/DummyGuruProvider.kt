package com.nimmaguru.app.models

/**
 * Static dummy mentors until Firestore integration is wired.
 */
object DummyGuruProvider {

    val gurus: List<Guru> = listOf(
        Guru(
            id = "g1",
            name = "Lakshmi Devi",
            imageUrl = "https://picsum.photos/seed/nguru1/400/400",
            skills = listOf("Mathematics", "Kannada", "Science"),
            village = "Hunsur",
            availability = "Weekdays 4–7 PM",
            experienceYears = 32,
            languages = listOf("Kannada", "English"),
            bio = "Retired high-school mathematics teacher. Passionate about helping village students excel in SSLC exams.",
            rating = 4.9f
        ),
        Guru(
            id = "g2",
            name = "Raghavendra Rao",
            imageUrl = "https://picsum.photos/seed/nguru2/400/400",
            skills = listOf("Agriculture", "Science", "English"),
            village = "Mandya",
            availability = "Sat & Sun mornings",
            experienceYears = 28,
            languages = listOf("Kannada", "English", "Hindi"),
            bio = "Former agricultural extension officer. Teaches sustainable farming and basic science.",
            rating = 4.7f
        ),
        Guru(
            id = "g3",
            name = "Shanthamma",
            imageUrl = "https://picsum.photos/seed/nguru3/400/400",
            skills = listOf("Carpentry", "Computer Basics"),
            village = "Srirangapatna",
            availability = "Evenings by appointment",
            experienceYears = 40,
            languages = listOf("Kannada"),
            bio = "Skilled carpenter and patient mentor for vocational and digital literacy workshops.",
            rating = 4.8f
        ),
        Guru(
            id = "g4",
            name = "Dr. Venkatesh Murthy",
            imageUrl = "https://picsum.photos/seed/nguru4/400/400",
            skills = listOf("Mathematics", "Computer Basics", "English"),
            village = "Mysuru",
            availability = "Online + weekends",
            experienceYears = 22,
            languages = listOf("English", "Kannada"),
            bio = "Retired engineer; mentors students in STEM and spoken English.",
            rating = 4.6f
        ),
        Guru(
            id = "g5",
            name = "Basavaraj Patil",
            imageUrl = "https://picsum.photos/seed/nguru5/400/400",
            skills = listOf("Science", "Agriculture"),
            village = "Raichur",
            availability = "Mon–Thu 5–8 PM",
            experienceYears = 35,
            languages = listOf("Kannada", "Marathi"),
            bio = "Former irrigation department engineer; focuses on environmental science and water literacy.",
            rating = 4.5f
        ),
        Guru(
            id = "g6",
            name = "Mary Joseph",
            imageUrl = "https://picsum.photos/seed/nguru6/400/400",
            skills = listOf("English", "Mathematics"),
            village = "Kodagu",
            availability = "School holidays only",
            experienceYears = 18,
            languages = listOf("English", "Kannada", "Malayalam"),
            bio = "Retired primary educator; gentle approach for younger learners.",
            rating = 4.9f
        )
    )
}

package com.nurrels.game.data

import androidx.compose.ui.graphics.Color

data class GameCategory(
    val id: String,
    val name: String,
    val emoji: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val phrasesByWordCount: Map<Int, List<String>>
)

object WordBank {
    val categories: List<GameCategory> = listOf(
        GameCategory(
            id = "sports",
            name = "Sports Teams",
            emoji = "⚽",
            accentColor = Color(0xFF00F5D4),
            secondaryColor = Color(0xFF00B4D8),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Arsenal", "Liverpool", "Chelsea", "Barcelona", "Juventus",
                    "Everton", "Celtic", "Rangers", "Fulham", "Brentford",
                    "Bournemouth", "Sunderland", "Benfica", "Dortmund"
                ),
                2 to listOf(
                    "Aston Villa", "Manchester United", "Real Madrid", "West Ham",
                    "Crystal Palace", "Newcastle United", "Leeds United", "Bayern Munich",
                    "Inter Milan", "Boston Celtics", "Chicago Bulls", "Miami Heat",
                    "Dallas Cowboys", "Toronto Raptors", "Tottenham Hotspur", "Leicester City"
                ),
                3 to listOf(
                    "Los Angeles Lakers", "New York Yankees", "Paris Saint Germain",
                    "Golden State Warriors", "Green Bay Packers", "San Francisco Giants",
                    "West Bromwich Albion", "Sheffield Wednesday Club", "Kansas City Chiefs",
                    "New England Patriots", "New York Knicks", "Tampa Bay Buccaneers"
                ),
                4 to listOf(
                    "New York Red Bulls", "Los Angeles Football Club", "Brighton and Hove Albion",
                    "Manchester City Football Club", "Aston Villa Football Club",
                    "Real Madrid Football Club", "New York City FC", "Inter Miami Football Club"
                )
            )
        ),
        GameCategory(
            id = "movies",
            name = "Movies & TV",
            emoji = "🎬",
            accentColor = Color(0xFFFF3CAC),
            secondaryColor = Color(0xFF784BA0),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Inception", "Gladiator", "Frozen", "Titanic", "Avatar",
                    "Shrek", "Jaws", "Friends", "Seinfeld", "Godfather",
                    "Interstellar", "Beetlejuice", "Matrix", "Ratatouille"
                ),
                2 to listOf(
                    "Jurassic Park", "Breaking Bad", "Stranger Things", "Pulp Fiction",
                    "Toy Story", "Squid Game", "Fight Club", "Peaky Blinders",
                    "Star Wars", "Finding Nemo", "Harry Potter", "Top Gun",
                    "Home Alone", "Forrest Gump", "Doctor Who", "Black Mirror"
                ),
                3 to listOf(
                    "The Dark Knight", "Game of Thrones", "The Lion King", "Men in Black",
                    "The Great Gatsby", "Good Will Hunting", "The Truman Show",
                    "The Walking Dead", "The Office UK", "How Met Mother",
                    "The Wizard Oz", "Monsters at Work", "The Big Lebowski"
                ),
                4 to listOf(
                    "Lord of the Rings", "Back to the Future", "Silence of the Lambs",
                    "Pirates of the Caribbean", "Fast and the Furious", "Raiders of the Ark",
                    "Guardians of the Galaxy", "The Wolf Wall Street", "No Country Old Men",
                    "Once Upon a Time"
                )
            )
        ),
        GameCategory(
            id = "celebs",
            name = "Celebrities",
            emoji = "🌟",
            accentColor = Color(0xFFFFD166),
            secondaryColor = Color(0xFFF77F00),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Beyonce", "Adele", "Madonna", "Rihanna", "Eminem",
                    "Shakira", "Zendaya", "Elvis", "Oprah", "Drake",
                    "Prince", "Bono", "Cher", "Banksy"
                ),
                2 to listOf(
                    "Taylor Swift", "David Beckham", "Gordon Ramsay", "Elon Musk",
                    "Dolly Parton", "Morgan Freeman", "Keanu Reeves", "Harry Styles",
                    "Tom Hanks", "Bruno Mars", "Ed Sheeran", "Billie Eilish",
                    "Lionel Messi", "Cristiano Ronaldo", "Usain Bolt", "Lewis Hamilton"
                ),
                3 to listOf(
                    "Robert Downey Junior", "Samuel L Jackson", "Martin Luther King",
                    "Sir David Attenborough", "Sir Elton John", "Sir Paul McCartney",
                    "Sir Alex Ferguson", "Neil Patrick Harris", "Millie Bobby Brown",
                    "Sarah Jessica Parker", "Sacha Baron Cohen", "Helena Bonham Carter"
                ),
                4 to listOf(
                    "Dwayne The Rock Johnson", "Martin Luther King Junior",
                    "Queen Elizabeth the Second", "King Charles the Third",
                    "Snoop Dogg West Coast", "David Beckham Golden Balls",
                    "Gordon Ramsay Hell Kitchen", "Will Smith Fresh Prince"
                )
            )
        ),
        GameCategory(
            id = "food",
            name = "Food & Drink",
            emoji = "🍕",
            accentColor = Color(0xFFFF6B6B),
            secondaryColor = Color(0xFFFF9F1C),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Avocado", "Croissant", "Espresso", "Lasagna", "Burrito",
                    "Tiramisu", "Guacamole", "Cappuccino", "Pancakes", "Sourdough",
                    "Pepperoni", "Spaghetti", "Cheesecake", "Lemonade"
                ),
                2 to listOf(
                    "Pepperoni Pizza", "Garlic Bread", "Chicken Tikka", "Bacon Sandwich",
                    "Chocolate Milkshake", "Peanut Butter", "Sparkling Water", "Sunday Roast",
                    "Ice Cream", "Sticky Toffee", "Apple Crumble", "Jacket Potato",
                    "Cheese Burger", "Yorkshire Pudding", "Sausage Roll", "Hot Chocolate"
                ),
                3 to listOf(
                    "Fish and Chips", "Full English Breakfast", "Mac and Cheese",
                    "Salt and Vinegar", "Strawberries and Cream", "Bangers and Mash",
                    "Chips and Gravy", "Chicken Tikka Masala", "Cookies and Cream",
                    "Gin and Tonic", "Toad in Hole", "Cheese on Toast"
                ),
                4 to listOf(
                    "Peanut Butter and Jelly", "Bacon Lettuce and Tomato",
                    "Tea with Two Sugars", "Sausage Egg and Chips",
                    "Cheese and Onion Crisps", "Sticky Toffee Pudding Bowl",
                    "Pigs in a Blanket", "Ham and Cheese Toastie"
                )
            )
        ),
        GameCategory(
            id = "music",
            name = "Music & Bands",
            emoji = "🎸",
            accentColor = Color(0xFF9B5DE5),
            secondaryColor = Color(0xFFF15BB5),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Coldplay", "Nirvana", "Metallica", "Radiohead", "Oasis",
                    "Queen", "Beatles", "Blur", "Gorillaz", "Slipknot",
                    "Paramore", "ABBA", "Stromae", "Disclosure"
                ),
                2 to listOf(
                    "Arctic Monkeys", "Spice Girls", "Rolling Stones", "Fleetwood Mac",
                    "Pink Floyd", "Daft Punk", "Foo Fighters", "Bohemian Rhapsody",
                    "Purple Rain", "Green Day", "Led Zeppelin", "Black Sabbath",
                    "Iron Maiden", "Linkin Park", "Imagine Dragons", "Bruno Mars"
                ),
                3 to listOf(
                    "The Beach Boys", "Guns N Roses", "Sweet Home Alabama",
                    "Walking on Sunshine", "We Will Rock", "The Rolling Stones",
                    "The Spice Girls", "Earth Wind Fire", "Rage Against Machine",
                    "Dont Stop Believing", "Dancing Queen Song", "Take on Me"
                ),
                4 to listOf(
                    "Red Hot Chili Peppers", "Smells Like Teen Spirit",
                    "We Are the Champions", "Sweet Child O Mine",
                    "Living on a Prayer", "Stairway to the Heaven",
                    "Another One Bites Dust", "All You Need Love"
                )
            )
        ),
        GameCategory(
            id = "places",
            name = "Famous Places",
            emoji = "🌍",
            accentColor = Color(0xFF4CC9F0),
            secondaryColor = Color(0xFF4361EE),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Stonehenge", "Colosseum", "Antarctica", "Hollywood", "Kilimanjaro",
                    "Disneyland", "Barcelona", "Machu", "Alcatraz", "Sahara",
                    "Everest", "Venice", "Santorini", "Reykjavik"
                ),
                2 to listOf(
                    "Eiffel Tower", "Big Ben", "Taj Mahal", "Grand Canyon",
                    "Mount Everest", "Buckingham Palace", "Loch Ness", "Times Square",
                    "Tower Bridge", "Machu Picchu", "Bondi Beach", "Central Park",
                    "Niagara Falls", "Las Vegas", "Trafalgar Square", "Stonehenge Circle"
                ),
                3 to listOf(
                    "Statue of Liberty", "Golden Gate Bridge", "Great Barrier Reef",
                    "Empire State Building", "Tower of London", "Sydney Opera House",
                    "Sagrada Familia Church", "London Eye Wheel", "Mount Rushmore Peak",
                    "Edinburgh Castle Hill", "White Cliffs Dover", "Vatican City Rome"
                ),
                4 to listOf(
                    "Great Wall of China", "Leaning Tower of Pisa",
                    "Christ the Redeemer Statue", "Pyramids of Giza Egypt",
                    "Big Ben in London", "Eiffel Tower in Paris",
                    "Grand Canyon National Park", "Hollywood Sign in California"
                )
            )
        ),
        GameCategory(
            id = "phrases",
            name = "Everyday Phrases",
            emoji = "💬",
            accentColor = Color(0xFF38B000),
            secondaryColor = Color(0xFF70E000),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Bamboozled", "Shenanigans", "Flabbergasted", "Kerfuffle",
                    "Gobsmacked", "Hullabaloo", "Serendipity", "Catastrophe",
                    "Discombobulated", "Brouhaha", "Hodgepodge", "Lollygagging"
                ),
                2 to listOf(
                    "Good Morning", "Happy Birthday", "Sweet Dreams", "No Worries",
                    "Fair Enough", "Game Over", "High Five", "Plot Twist",
                    "Cheers Mate", "Hang Tight", "Nice Try", "Mind Blown",
                    "Long Shot", "Wild Guess", "Full Send", "Good Vibes"
                ),
                3 to listOf(
                    "Break a Leg", "Piece of Cake", "Hit the Road", "Bite the Bullet",
                    "Spill the Beans", "Call it Quits", "Under the Weather",
                    "Cost a Fortune", "Cut Some Slack", "Time Will Tell",
                    "Pull Yourself Together", "Speak Your Mind"
                ),
                4 to listOf(
                    "Better Late Than Never", "Speak of the Devil", "Best of Both Worlds",
                    "Beat Around the Bush", "Easy Come Easy Go", "Birds of a Feather",
                    "No Pain No Gain", "So Far So Good", "Out of the Blue",
                    "Back to Square One", "Once in a Lifetime", "Actions Speak Louder Words"
                )
            )
        )
    )

    fun pickPhrase(
        category: GameCategory,
        wordCount: Int,
        usedPhrases: Set<String>
    ): String {
        val pool = category.phrasesByWordCount[wordCount]
            ?: category.phrasesByWordCount.values.flatten()
        val unused = pool.filterNot { it.lowercase() in usedPhrases }
        val candidates = if (unused.isNotEmpty()) unused else pool
        return candidates.random()
    }
}

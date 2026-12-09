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
                    "Bournemouth", "Sunderland", "Benfica", "Dortmund", "Burnley", "Millwall"
                ),
                2 to listOf(
                    "Aston Villa", "Manchester United", "Real Madrid", "West Ham",
                    "Crystal Palace", "Newcastle United", "Leeds United", "Bayern Munich",
                    "Inter Milan", "Boston Celtics", "Chicago Bulls", "Miami Heat",
                    "Dallas Cowboys", "Tottenham Hotspur", "Leicester City", "Sheffield Wednesday",
                    "Nottingham Forest", "Wolverhampton Wanderers", "Birmingham City", "Coventry City"
                ),
                3 to listOf(
                    "Los Angeles Lakers", "New York Yankees", "Paris Saint Germain",
                    "Golden State Warriors", "Green Bay Packers", "San Francisco Giants",
                    "West Bromwich Albion", "Kansas City Chiefs", "New England Patriots",
                    "New York Knicks", "Tampa Bay Buccaneers", "West Ham United",
                    "Queens Park Rangers", "Milton Keynes Dons"
                ),
                4 to listOf(
                    "Brighton and Hove Albion", "New York Red Bulls", "Los Angeles Football Club",
                    "Aston Villa Football Club", "Manchester City Football Club",
                    "Real Madrid Football Club", "San Francisco Forty Niners",
                    "Newcastle United Football Club", "Tottenham Hotspur Football Club"
                ),
                5 to listOf(
                    "West Bromwich Albion Football Club", "Nottingham Forest Champions of Europe",
                    "Manchester United at Old Trafford", "Liverpool Singing Never Walk Alone",
                    "England Winning the World Cup", "Aston Villa at Villa Park",
                    "Chelsea Playing at Stamford Bridge"
                ),
                6 to listOf(
                    "Aston Villa Winning the Premier League",
                    "West Ham United Blowing Forever Bubbles",
                    "Brighton and Hove Albion Football Club",
                    "Manchester United Playing at Old Trafford",
                    "Los Angeles Lakers Winning Another Championship",
                    "England Losing on Penalties Once Again"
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
                    "Interstellar", "Beetlejuice", "Ratatouille", "EastEnders", "Sherlock"
                ),
                2 to listOf(
                    "Jurassic Park", "Breaking Bad", "Stranger Things", "Pulp Fiction",
                    "Toy Story", "Squid Game", "Fight Club", "Peaky Blinders",
                    "Star Wars", "Finding Nemo", "Harry Potter", "Top Gun",
                    "Home Alone", "Forrest Gump", "Doctor Who", "Black Mirror",
                    "Fawlty Towers", "Coronation Street", "Love Island", "Gavin Stacey"
                ),
                3 to listOf(
                    "The Dark Knight", "Game of Thrones", "The Lion King", "Men in Black",
                    "The Great Gatsby", "Good Will Hunting", "The Truman Show",
                    "The Walking Dead", "The Inbetweeners Movie", "Only Fools Horses",
                    "The Big Lebowski", "Gavin and Stacey", "Hot Fuzz Film"
                ),
                4 to listOf(
                    "Lord of the Rings", "Back to the Future", "Silence of the Lambs",
                    "Pirates of the Caribbean", "Fast and the Furious", "Raiders of the Ark",
                    "Guardians of the Galaxy", "Only Fools and Horses", "Once Upon a Time",
                    "Shaun of the Dead", "Great British Bake Off"
                ),
                5 to listOf(
                    "The Great British Bake Off", "The Lord of the Rings",
                    "The Wolf of Wall Street", "No Country for Old Men",
                    "Monty Python and Holy Grail", "How I Met Your Mother",
                    "Harry Potter and Goblet Fire"
                ),
                6 to listOf(
                    "The Pirates of the Caribbean Curse",
                    "Harry Potter and the Chamber Secrets",
                    "Monty Python and the Holy Grail",
                    "Wallace and Gromit Wrong Trousers Adventure",
                    "The Good the Bad the Ugly",
                    "Star Wars the Empire Strikes Back"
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
                    "Prince", "Bono", "Banksy", "Stormzy", "Skepta"
                ),
                2 to listOf(
                    "Taylor Swift", "David Beckham", "Gordon Ramsay", "Elon Musk",
                    "Dolly Parton", "Morgan Freeman", "Keanu Reeves", "Harry Styles",
                    "Tom Hanks", "Bruno Mars", "Ed Sheeran", "Billie Eilish",
                    "Lionel Messi", "Cristiano Ronaldo", "Usain Bolt", "Lewis Hamilton",
                    "Jeremy Clarkson", "Ricky Gervais", "Louis Theroux", "Danny Dyer"
                ),
                3 to listOf(
                    "Robert Downey Junior", "Samuel L Jackson", "Martin Luther King",
                    "Sir David Attenborough", "Sir Elton John", "Sir Paul McCartney",
                    "Sir Alex Ferguson", "Neil Patrick Harris", "Millie Bobby Brown",
                    "Sacha Baron Cohen", "Helena Bonham Carter", "Ant and Dec"
                ),
                4 to listOf(
                    "Dwayne The Rock Johnson", "Martin Luther King Junior",
                    "Queen Elizabeth the Second", "King Charles the Third",
                    "Gordon Ramsay Idiot Sandwich", "Sir David Attenborough Voice",
                    "Jeremy Clarkson Driving Fast", "David Beckham Free Kick"
                ),
                5 to listOf(
                    "Sir David Attenborough Whispering Softly",
                    "Gordon Ramsay Shouting About Lamb",
                    "Taylor Swift Writing Another Song",
                    "David Beckham Bending Free Kicks",
                    "Lewis Hamilton Winning Another Race",
                    "Elon Musk Launching Big Rockets"
                ),
                6 to listOf(
                    "Gordon Ramsay Calling You Idiot Sandwich",
                    "Sir David Attenborough Narrating Wild Penguins",
                    "Taylor Swift Playing at Wembley Stadium",
                    "Jeremy Clarkson Arguing With James May",
                    "Cristiano Ronaldo Doing His Famous Celebration",
                    "Ed Sheeran Busking With Acoustic Guitar"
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
                    "Pepperoni", "Spaghetti", "Cheesecake", "Crumpet", "Marmite", "Greggs"
                ),
                2 to listOf(
                    "Pepperoni Pizza", "Garlic Bread", "Chicken Tikka", "Bacon Sandwich",
                    "Chocolate Milkshake", "Peanut Butter", "Sparkling Water", "Sunday Roast",
                    "Ice Cream", "Sticky Toffee", "Apple Crumble", "Jacket Potato",
                    "Yorkshire Pudding", "Sausage Roll", "Hot Chocolate", "Cornish Pasty",
                    "Scotch Egg", "Mushy Peas", "Beans Toast", "Pork Scratchings"
                ),
                3 to listOf(
                    "Fish and Chips", "Full English Breakfast", "Mac and Cheese",
                    "Salt and Vinegar", "Strawberries and Cream", "Bangers and Mash",
                    "Chips and Gravy", "Chicken Tikka Masala", "Cookies and Cream",
                    "Gin and Tonic", "Cheese on Toast", "Toad in Hole", "Pigs in Blankets"
                ),
                4 to listOf(
                    "Peanut Butter and Jelly", "Bacon Lettuce and Tomato",
                    "Tea with Two Sugars", "Sausage Egg and Chips",
                    "Cheese and Onion Crisps", "Pigs in a Blanket",
                    "Ham and Cheese Toastie", "Pint of Cold Lager",
                    "Greggs Festive Bake Pie", "Cheeky Nandos Extra Hot"
                ),
                5 to listOf(
                    "Fish Chips and Mushy Peas",
                    "A Proper Cup of Tea",
                    "Full English With Black Pudding",
                    "Sunday Roast With Yorkshire Pudding",
                    "Greggs Sausage Roll Straight Oven",
                    "Extra Cheese Garlic Bread Slices"
                ),
                6 to listOf(
                    "Fish and Chips With Curry Sauce",
                    "Put the Kettle on Right Now",
                    "Two Sugars and a Splash Milk",
                    "Cheeky Nandos With Peri Peri Chips",
                    "Full English Breakfast With Hash Browns",
                    "Sticky Toffee Pudding With Hot Custard"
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
                    "Paramore", "ABBA", "Pulp", "Kasabian", "Biffy"
                ),
                2 to listOf(
                    "Arctic Monkeys", "Spice Girls", "Rolling Stones", "Fleetwood Mac",
                    "Pink Floyd", "Daft Punk", "Foo Fighters", "Bohemian Rhapsody",
                    "Purple Rain", "Green Day", "Led Zeppelin", "Black Sabbath",
                    "Iron Maiden", "Linkin Park", "Imagine Dragons", "Stone Roses",
                    "The Smiths", "The Clash", "The Killers", "Mister Brightside"
                ),
                3 to listOf(
                    "The Beach Boys", "Guns N Roses", "Sweet Home Alabama",
                    "Walking on Sunshine", "The Rolling Stones", "The Spice Girls",
                    "Rage Against Machine", "Dont Stop Believing", "Take on Me",
                    "The Stone Roses", "Champagne Supernova Song", "Parklife by Blur"
                ),
                4 to listOf(
                    "Red Hot Chili Peppers", "Smells Like Teen Spirit",
                    "We Are the Champions", "Sweet Child O Mine",
                    "Living on a Prayer", "Stairway to the Heaven",
                    "Another One Bites Dust", "Dont Look Back Anger",
                    "Coming Out My Cage"
                ),
                5 to listOf(
                    "Dont Look Back in Anger",
                    "Another One Bites the Dust",
                    "I Bet You Look Good",
                    "Hit Me Baby One Time",
                    "We Will Rock You Loudly",
                    "Sweet Caroline Good Times Never"
                ),
                6 to listOf(
                    "Coming Out of My Cage Doing",
                    "I Bet You Look Good Dancefloor",
                    "Is This the Real Life Fantasy",
                    "Maybe You Are Gonna Save Me",
                    "Tell Me What You Really Want",
                    "Never Gonna Give You Up Ever"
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
                    "Disneyland", "Barcelona", "Alcatraz", "Sahara", "Everest",
                    "Venice", "Santorini", "Reykjavik", "Blackpool", "Snowdonia"
                ),
                2 to listOf(
                    "Eiffel Tower", "Big Ben", "Taj Mahal", "Grand Canyon",
                    "Mount Everest", "Buckingham Palace", "Loch Ness", "Times Square",
                    "Tower Bridge", "Machu Picchu", "Bondi Beach", "Central Park",
                    "Niagara Falls", "Las Vegas", "Trafalgar Square", "Lake District",
                    "Blackpool Tower", "Edinburgh Castle", "Wembley Stadium"
                ),
                3 to listOf(
                    "Statue of Liberty", "Golden Gate Bridge", "Great Barrier Reef",
                    "Empire State Building", "Tower of London", "Sydney Opera House",
                    "London Eye Wheel", "White Cliffs Dover", "Piccadilly Circus London",
                    "Ben Nevis Scotland", "Giants Causeway Ireland"
                ),
                4 to listOf(
                    "Great Wall of China", "Leaning Tower of Pisa",
                    "Christ the Redeemer Statue", "Pyramids of Giza Egypt",
                    "Big Ben in London", "Eiffel Tower in Paris",
                    "White Cliffs of Dover", "Grand Canyon National Park"
                ),
                5 to listOf(
                    "The Great Wall of China",
                    "The Leaning Tower of Pisa",
                    "The White Cliffs of Dover",
                    "Stuck on the M25 Motorway",
                    "Rainy Weekend in Skegness Beach",
                    "Sunny Holiday in Costa Sol"
                ),
                6 to listOf(
                    "Queueing Forever at Heathrow Airport Terminal",
                    "Watching Fireworks Over the River Thames",
                    "Looking for the Loch Ness Monster",
                    "Riding the Donkey on Blackpool Beach",
                    "Climbing Up Mount Everest Without Oxygen",
                    "Getting Lost Inside the London Underground"
                )
            )
        ),
        GameCategory(
            id = "phrases",
            name = "Slang & Twisters",
            emoji = "💬",
            accentColor = Color(0xFF38B000),
            secondaryColor = Color(0xFF70E000),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Bamboozled", "Shenanigans", "Flabbergasted", "Kerfuffle",
                    "Gobsmacked", "Hullabaloo", "Serendipity", "Catastrophe",
                    "Discombobulated", "Brouhaha", "Lollygagging", "Codswallop",
                    "Poppycock", "Whippersnapper", "Skedaddle"
                ),
                2 to listOf(
                    "Good Morning", "Happy Birthday", "Sweet Dreams", "No Worries",
                    "Fair Enough", "Game Over", "High Five", "Plot Twist",
                    "Cheers Mate", "Hang Tight", "Mind Blown", "Full Send",
                    "Sorted Mate", "Proper Mint", "Absolute Scenes", "Lovely Jubbly"
                ),
                3 to listOf(
                    "Break a Leg", "Piece of Cake", "Hit the Road", "Bite the Bullet",
                    "Spill the Beans", "Call it Quits", "Under the Weather",
                    "Cost a Fortune", "Cut Some Slack", "Time Will Tell",
                    "Bob Your Uncle", "Cant Be Bothered", "Not My Cup"
                ),
                4 to listOf(
                    "Better Late Than Never", "Speak of the Devil", "Best of Both Worlds",
                    "Beat Around the Bush", "Easy Come Easy Go", "Birds of a Feather",
                    "No Pain No Gain", "Out of the Blue", "Bobs Your Uncle Mate",
                    "Red Lorry Yellow Lorry", "Unique New York City", "She Sells Sea Shells"
                ),
                5 to listOf(
                    "Red Lorry Yellow Lorry Fast",
                    "She Sells Sea Shells Shore",
                    "Peter Piper Picked Pickled Peppers",
                    "Not My Cup of Tea",
                    "Put Your Kettle on Mate",
                    "Absolute Nightmare on Elm Street"
                ),
                6 to listOf(
                    "She Sells Sea Shells by Seashore",
                    "How Much Wood Would Woodchuck Chuck",
                    "Peter Piper Picked Peck Pickled Peppers",
                    "Red Lorry Yellow Lorry Red Lorry",
                    "It Is Raining Cats and Dogs",
                    "You Cannot Park There Sir Mate"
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

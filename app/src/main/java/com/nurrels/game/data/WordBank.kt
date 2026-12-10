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
            id = "sports_teams",
            name = "Sports Teams",
            emoji = "⚽",
            accentColor = Color(0xFF00F5D4),
            secondaryColor = Color(0xFF00B4D8),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Arsenal", "Liverpool", "Chelsea", "Barcelona", "Juventus",
                    "Everton", "Celtic", "Rangers", "Fulham", "Brentford",
                    "Bournemouth", "Sunderland", "Benfica", "Dortmund", "Burnley",
                    "Millwall", "Watford", "Blackburn", "Middlesbrough", "Portsmouth",
                    "Southampton", "Napoli", "Ajax", "Feyenoord", "Galatasaray",
                    "Sevilla", "Valencia", "Villarreal", "Marseille", "Monaco"
                ),
                2 to listOf(
                    "Aston Villa", "Manchester United", "Manchester City", "Real Madrid", "Ipswich Town",
                    "Crystal Palace", "Newcastle United", "Leeds United", "Bayern Munich", "Inter Milan",
                    "AC Milan", "Atletico Madrid", "Tottenham Hotspur", "Leicester City", "Sheffield Wednesday",
                    "Sheffield United", "Nottingham Forest", "Wolverhampton Wanderers", "Birmingham City", "Coventry City",
                    "Cardiff City", "Swansea City", "Stoke City", "Derby County", "Norwich City",
                    "Boston Celtics", "Chicago Bulls", "Miami Heat", "Dallas Cowboys", "Houston Rockets",
                    "Detroit Pistons", "Chicago Cubs", "Boston Bruins", "Philadelphia Eagles", "Miami Dolphins",
                    "Denver Broncos", "Seattle Seahawks", "Bath Rugby", "Leicester Tigers", "Exeter Chiefs"
                ),
                3 to listOf(
                    "Los Angeles Lakers", "Los Angeles Clippers", "Los Angeles Dodgers", "Los Angeles Rams", "Los Angeles Chargers",
                    "New York Yankees", "New York Mets", "New York Knicks", "New York Giants", "New York Jets",
                    "New York Rangers", "Paris Saint Germain", "Golden State Warriors", "Green Bay Packers", "San Francisco Giants",
                    "West Bromwich Albion", "Kansas City Chiefs", "Kansas City Royals", "New England Patriots", "Tampa Bay Buccaneers",
                    "Tampa Bay Rays", "Tampa Bay Lightning", "West Ham United", "Queens Park Rangers", "Milton Keynes Dons",
                    "Preston North End", "Toronto Maple Leafs", "Boston Red Sox", "Chicago White Sox", "Detroit Red Wings",
                    "San Antonio Spurs", "Oklahoma City Thunder", "Portland Trail Blazers", "Vegas Golden Knights", "St Louis Cardinals"
                ),
                4 to listOf(
                    "Brighton and Hove Albion", "San Francisco Forty Niners", "British and Irish Lions", "New Zealand All Blacks", "New York Red Bulls",
                    "New York City FC", "Los Angeles Football Club", "Queen of the South", "Oracle Red Bull Racing", "McLaren Formula One Team",
                    "Ferrari Formula One Team", "Mercedes Formula One Team", "Williams Formula One Team", "Aston Martin Racing Team", "West Indies Cricket Team",
                    "England Womens Football Team", "Brazil National Football Team", "Argentina National Football Team", "South Africa Rugby Team", "Australia National Cricket Team",
                    "India National Cricket Team", "USA Mens Basketball Team", "Jamaica Bobsleigh Olympic Team", "Great Britain Cycling Team", "Ireland National Rugby Team"
                )
            )
        ),
        GameCategory(
            id = "sports_events",
            name = "Sports & Events",
            emoji = "🏅",
            accentColor = Color(0xFFFFB703),
            secondaryColor = Color(0xFFFB8500),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Wimbledon", "Football", "Basketball", "Baseball", "Tennis",
                    "Cricket", "Rugby", "Boxing", "Golf", "Bobsleigh",
                    "Taekwondo", "Badminton", "Gymnastics", "Snowboarding", "Skateboarding",
                    "Decathlon", "Triathlon", "Javelin", "Curling", "Fencing",
                    "Archery", "Rowing", "Surfing", "Snooker", "Darts",
                    "Wrestling", "Karate", "Judo", "Squash", "Netball"
                ),
                2 to listOf(
                    "Formula One", "NASCAR Racing", "Ice Hockey", "Ski Jump", "Triple Jump",
                    "High Jump", "Long Jump", "Pole Vault", "Shot Put", "Super Bowl",
                    "World Cup", "Six Nations", "Ryder Cup", "Stanley Cup", "The Ashes",
                    "The Masters", "Grand National", "Table Tennis", "Water Polo", "Horse Racing",
                    "Figure Skating", "Speed Skating", "Beach Volleyball", "Rock Climbing", "Show Jumping",
                    "Synchronized Swimming", "American Football", "Rugby League", "Rugby Union", "Arm Wrestling",
                    "Ice Skating", "Kick Boxing", "Motor Racing", "Power Lifting", "Olympic Games",
                    "World Series", "Freestyle Motocross", "Clay Shooting", "Alpine Skiing", "Mountain Biking"
                ),
                3 to listOf(
                    "Tour de France", "Monaco Grand Prix", "British Grand Prix", "Daytona Five Hundred", "Indianapolis Five Hundred",
                    "Rugby World Cup", "Cricket World Cup", "Womens World Cup", "Europa League Final", "The Premier League",
                    "The FA Cup", "The US Open", "The French Open", "The Australian Open", "The Winter Olympics",
                    "The Summer Olympics", "The Commonwealth Games", "Mixed Martial Arts", "Ten Pin Bowling", "Track and Field",
                    "Cross Country Skiing", "Cross Country Running", "The Boat Race", "The London Marathon", "The Kentucky Derby",
                    "World Snooker Championship", "World Darts Championship", "Tour of Britain", "European Cup Final", "World Athletics Championships"
                ),
                4 to listOf(
                    "FIFA Club World Cup", "UEFA Champions League Final", "Formula One World Championship", "One Hundred Metre Sprint", "Four Hundred Metre Hurdles",
                    "Four Hundred Metre Relay", "Two Hundred Metre Freestyle", "Ten Metre Platform Diving", "Three Metre Springboard Diving", "New York City Marathon",
                    "The Great North Run", "Isle of Man TT", "NBA Slam Dunk Contest", "NBA All Star Game", "MLB All Star Game",
                    "Cheltenham Festival Gold Cup", "Royal Ascot Horse Racing", "Red Bull Air Race", "Red Bull Cliff Diving", "World Strongest Man Competition",
                    "Wimbledon Mens Singles Final", "Indian Premier League Cricket", "World Table Tennis Championships", "Winter X Games Snowboarding", "UFC Heavyweight Title Fight"
                )
            )
        ),
        GameCategory(
            id = "celebrities",
            name = "Celebrities",
            emoji = "🌟",
            accentColor = Color(0xFFFFD166),
            secondaryColor = Color(0xFFF77F00),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Beyonce", "Adele", "Madonna", "Rihanna", "Eminem",
                    "Shakira", "Zendaya", "Elvis", "Oprah", "Drake",
                    "Prince", "Bono", "Banksy", "Stormzy", "Skepta",
                    "Cher", "Usher", "Lizzo", "Sia", "Sting",
                    "Pele", "Maradona", "Kanye", "Pharrell", "Pitbull",
                    "Bieber", "Kardashian", "Gaga", "Tupac", "Bowie"
                ),
                2 to listOf(
                    "Taylor Swift", "David Beckham", "Gordon Ramsay", "Elon Musk", "Dolly Parton",
                    "Morgan Freeman", "Keanu Reeves", "Harry Styles", "Tom Hanks", "Bruno Mars",
                    "Ed Sheeran", "Billie Eilish", "Lionel Messi", "Cristiano Ronaldo", "Usain Bolt",
                    "Lewis Hamilton", "Jeremy Clarkson", "Ricky Gervais", "Louis Theroux", "Danny Dyer",
                    "Snoop Dogg", "Will Smith", "Brad Pitt", "Tom Cruise", "Johnny Depp",
                    "Ryan Reynolds", "Hugh Jackman", "Margot Robbie", "Emma Watson", "Daniel Radcliffe",
                    "Jack Black", "Jim Carrey", "Eddie Murphy", "Adam Sandler", "Rowan Atkinson",
                    "Stephen Fry", "Graham Norton", "Simon Cowell", "Idris Elba", "Cillian Murphy"
                ),
                3 to listOf(
                    "Robert Downey Junior", "Samuel L Jackson", "Sir Isaac Newton", "Sir David Attenborough", "Sir Elton John",
                    "Sir Paul McCartney", "Sir Alex Ferguson", "Sir Ian McKellen", "Sir Patrick Stewart", "Sir Richard Branson",
                    "Neil Patrick Harris", "Millie Bobby Brown", "Sacha Baron Cohen", "Helena Bonham Carter", "Ant and Dec",
                    "Sarah Jessica Parker", "Jamie Lee Curtis", "Tommy Lee Jones", "Joseph Gordon Levitt", "Philip Seymour Hoffman",
                    "Leonardo da Vinci", "Vincent van Gogh", "John F Kennedy", "Billy Ray Cyrus", "Lana Del Rey",
                    "Jon Bon Jovi", "Olivia Newton John", "Sir Michael Caine", "Dame Judi Dench", "Catherine Zeta Jones"
                ),
                4 to listOf(
                    "Queen Elizabeth the Second", "King Charles the Third", "King Henry the Eighth", "King George the Sixth", "Mary Queen of Scots",
                    "Dwayne the Rock Johnson", "Jean Claude Van Damme", "Martin Luther King Junior", "J R R Tolkien", "George R R Martin",
                    "George H W Bush", "Sir Andrew Lloyd Webber", "Sir Daniel Day Lewis", "Sir Arthur Conan Doyle", "Sir Tim Berners Lee",
                    "Dame Jessica Ennis Hill", "Stone Cold Steve Austin", "Macho Man Randy Savage", "Oscar de la Hoya", "Edwin van der Sar",
                    "Phil the Power Taylor", "Luke the Nuke Littler", "Eddie the Eagle Edwards", "Mary Kate and Ashley", "Clarkson Hammond and May"
                )
            )
        ),
        GameCategory(
            id = "characters",
            name = "Fictional Characters",
            emoji = "🦸",
            accentColor = Color(0xFFFF006E),
            secondaryColor = Color(0xFF8338EC),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Shrek", "Pikachu", "Batman", "Superman", "Deadpool",
                    "Wolverine", "Gollum", "Gandalf", "Voldemort", "Dumbledore",
                    "Yoda", "Chewbacca", "SpongeBob", "Garfield", "Snoopy",
                    "Mario", "Luigi", "Bowser", "Hagrid", "Simba",
                    "Aladdin", "Pinocchio", "Cinderella", "Tarzan", "Dracula",
                    "Frankenstein", "Godzilla", "Thor", "Loki", "Elsa"
                ),
                2 to listOf(
                    "Darth Vader", "Luke Skywalker", "Han Solo", "Princess Leia", "Baby Yoda",
                    "Harry Potter", "Hermione Granger", "Ron Weasley", "Spider Man", "Iron Man",
                    "Captain America", "Black Widow", "Doctor Strange", "Wonder Woman", "Harley Quinn",
                    "Homer Simpson", "Bart Simpson", "Peter Griffin", "Stewie Griffin", "Rick Sanchez",
                    "Sherlock Holmes", "James Bond", "Indiana Jones", "Tony Stark", "Forrest Gump",
                    "Walter White", "Jesse Pinkman", "Tommy Shelby", "Mister Bean", "Paddington Bear",
                    "Mickey Mouse", "Donald Duck", "Bugs Bunny", "Scooby Doo", "Buzz Lightyear",
                    "Master Chief", "Lara Croft", "Willy Wonka", "King Kong", "Optimus Prime"
                ),
                3 to listOf(
                    "Winnie the Pooh", "Kermit the Frog", "Sonic the Hedgehog", "Puss in Boots", "Captain Jack Sparrow",
                    "The Mad Hatter", "The Pink Panther", "The Grim Reaper", "The Tooth Fairy", "The Easter Bunny",
                    "The Lone Ranger", "The Green Goblin", "The Winter Soldier", "The Silver Surfer", "The Scarlet Witch",
                    "The White Rabbit", "Wallace and Gromit", "Tom and Jerry", "Barbie and Ken", "Lilo and Stitch",
                    "Obi Wan Kenobi", "Professor Charles Xavier", "Cruella de Vil", "Jabba the Hutt", "Count von Count",
                    "Dora the Explorer", "Bob the Builder", "Wile E Coyote", "Dennis the Menace", "The Iron Giant"
                ),
                4 to listOf(
                    "Cat in the Hat", "Thomas the Tank Engine", "Popeye the Sailor Man", "Casper the Friendly Ghost", "Dobby the House Elf",
                    "Little Red Riding Hood", "The Big Bad Wolf", "The Queen of Hearts", "The Three Little Pigs", "The Three Blind Mice",
                    "The Very Hungry Caterpillar", "Stay Puft Marshmallow Man", "Pennywise the Dancing Clown", "The Bride of Frankenstein", "Phantom of the Opera",
                    "Alvin and the Chipmunks", "Huey Dewey and Louie", "Blossom Bubbles and Buttercup", "Beavis and Butt Head", "The Loch Ness Monster",
                    "The Boy Who Lived", "Doctor Victor Von Doom", "Captain Jean Luc Picard", "Captain James T Kirk", "The Dread Pirate Roberts"
                )
            )
        ),
        GameCategory(
            id = "movies",
            name = "Movies",
            emoji = "🎬",
            accentColor = Color(0xFFFF3CAC),
            secondaryColor = Color(0xFF784BA0),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Inception", "Gladiator", "Frozen", "Titanic", "Avatar",
                    "Jaws", "Interstellar", "Beetlejuice", "Ratatouille", "Oppenheimer",
                    "Barbie", "Dune", "Rocky", "Rambo", "Alien",
                    "Predator", "Terminator", "Ghostbusters", "Gremlins", "Scarface",
                    "Goodfellas", "Braveheart", "Mulan", "Tangled", "Trainspotting",
                    "Snatch", "Superbad", "Anchorman", "Zoolander", "Skyfall"
                ),
                2 to listOf(
                    "Jurassic Park", "Pulp Fiction", "Toy Story", "Fight Club", "Star Wars",
                    "Finding Nemo", "Top Gun", "Home Alone", "Hot Fuzz", "Die Hard",
                    "Mean Girls", "Legally Blonde", "Dirty Dancing", "Pretty Woman", "Notting Hill",
                    "Love Actually", "Bridget Jones", "Shutter Island", "The Matrix", "The Godfather",
                    "The Shining", "The Exorcist", "The Notebook", "Monsters Inc", "Mad Max",
                    "John Wick", "Black Panther", "Blade Runner", "American Pie", "Step Brothers",
                    "Casino Royale", "Inside Out", "Finding Dory", "Austin Powers", "The Prestige",
                    "The Departed", "The Incredibles", "The Hangover", "Ghost Rider", "Happy Gilmore"
                ),
                3 to listOf(
                    "The Dark Knight", "The Lion King", "Men in Black", "The Great Gatsby", "Good Will Hunting",
                    "The Truman Show", "The Big Lebowski", "Saving Private Ryan", "The Hunger Games", "The Jungle Book",
                    "The Breakfast Club", "The Addams Family", "The Princess Bride", "The Sixth Sense", "The Shawshank Redemption",
                    "The Green Mile", "The Social Network", "The Fifth Element", "The Kings Speech", "The Polar Express",
                    "School of Rock", "Meet the Parents", "Meet the Fockers", "About a Boy", "Kung Fu Panda",
                    "Dead Poets Society", "The Karate Kid", "The Blues Brothers", "A Quiet Place", "The Iron Lady"
                ),
                4 to listOf(
                    "Lord of the Rings", "Back to the Future", "Silence of the Lambs", "Pirates of the Caribbean", "Fast and the Furious",
                    "Guardians of the Galaxy", "Shaun of the Dead", "Nightmare on Elm Street", "Night at the Museum", "The Wizard of Oz",
                    "Planet of the Apes", "The Sound of Music", "The Empire Strikes Back", "Return of the Jedi", "Revenge of the Sith",
                    "Attack of the Clones", "The Da Vinci Code", "Snakes on a Plane", "Bend It Like Beckham", "The Day After Tomorrow",
                    "The Pursuit of Happyness", "Beauty and the Beast", "Lady and the Tramp", "There Will Be Blood", "Dude Wheres My Car",
                    "Ferris Buellers Day Off", "Dawn of the Dead", "Gone with the Wind", "The Blair Witch Project", "The Grand Budapest Hotel"
                )
            )
        ),
        GameCategory(
            id = "tv_shows",
            name = "TV Shows",
            emoji = "📺",
            accentColor = Color(0xFF3A86FF),
            secondaryColor = Color(0xFF8338EC),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Friends", "Seinfeld", "EastEnders", "Sherlock", "Bridgerton",
                    "Succession", "Euphoria", "Yellowstone", "Lost", "Dexter",
                    "Scrubs", "Frasier", "Cheers", "Futurama", "Bluey",
                    "Narcos", "Ozark", "Severance", "Chernobyl", "Fleabag",
                    "Luther", "Broadchurch", "Skins", "Misfits", "Spaced",
                    "Countdown", "Pointless", "Taskmaster", "MasterChef", "Gogglebox"
                ),
                2 to listOf(
                    "Breaking Bad", "Stranger Things", "Squid Game", "Peaky Blinders", "Doctor Who",
                    "Black Mirror", "Fawlty Towers", "Coronation Street", "Love Island", "The Office",
                    "The Simpsons", "Family Guy", "South Park", "The Crown", "The Bear",
                    "The Sopranos", "The Wire", "The Boys", "The Mandalorian", "The Witcher",
                    "Twin Peaks", "Ted Lasso", "Modern Family", "Schitts Creek", "Top Gear",
                    "Dragons Den", "Red Dwarf", "Peep Show", "Killing Eve", "Derry Girls",
                    "Father Ted", "Greys Anatomy", "Arrested Development", "Desperate Housewives", "The Apprentice",
                    "The Traitors", "The Chase", "The Inbetweeners", "Downton Abbey", "Black Books"
                ),
                3 to listOf(
                    "Game of Thrones", "The Walking Dead", "Gavin and Stacey", "Better Call Saul", "Parks and Recreation",
                    "RuPauls Drag Race", "Saturday Night Live", "The X Factor", "Britains Got Talent", "Line of Duty",
                    "The IT Crowd", "Friday Night Dinner", "Mock the Week", "Brooklyn Nine Nine", "Strictly Come Dancing",
                    "Curb Your Enthusiasm", "Made in Chelsea", "The Grand Tour", "The Good Place", "The West Wing",
                    "The Twilight Zone", "The X Files", "The Muppet Show", "The Golden Girls", "One Tree Hill",
                    "Sons of Anarchy", "Band of Brothers", "The White Lotus", "American Horror Story", "Rick and Morty"
                ),
                4 to listOf(
                    "Only Fools and Horses", "Great British Bake Off", "Once Upon a Time", "The Big Bang Theory", "House of the Dragon",
                    "Avatar the Last Airbender", "Buffy the Vampire Slayer", "Deal or No Deal", "Match of the Day", "Sex and the City",
                    "The Great British Menu", "The Wheel of Time", "Law and Order SVU", "Married at First Sight", "Come Dine With Me",
                    "Four in a Bed", "I May Destroy You", "Escape to the Country", "Homes Under the Hammer", "Cash in the Attic",
                    "Live at the Apollo", "The Graham Norton Show", "The Jonathan Ross Show", "The Late Late Show", "Malcolm in the Middle",
                    "Sabrina the Teenage Witch", "Teenage Mutant Ninja Turtles", "Courage the Cowardly Dog", "The Fairly Odd Parents", "Pinky and the Brain"
                )
            )
        ),
        GameCategory(
            id = "music",
            name = "Hit Songs & Bands",
            emoji = "🎵",
            accentColor = Color(0xFF9B5DE5),
            secondaryColor = Color(0xFFF15BB5),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Coldplay", "Nirvana", "Metallica", "Radiohead", "Oasis",
                    "Queen", "Blur", "Gorillaz", "Slipknot", "Paramore",
                    "ABBA", "Pulp", "Kasabian", "Aerosmith", "Wonderwall",
                    "Thriller", "Respect", "Imagine", "Believe", "Superstition",
                    "Toxic", "Umbrella", "Shallow", "Firework", "Jolene",
                    "Creep", "Africa", "Zombie", "Levitating", "Despacito"
                ),
                2 to listOf(
                    "Arctic Monkeys", "Spice Girls", "Rolling Stones", "Fleetwood Mac", "Pink Floyd",
                    "Daft Punk", "Foo Fighters", "Green Day", "Led Zeppelin", "Black Sabbath",
                    "Iron Maiden", "Linkin Park", "Imagine Dragons", "The Beatles", "The Smiths",
                    "The Killers", "The Clash", "Biffy Clyro", "Bohemian Rhapsody", "Purple Rain",
                    "Hotel California", "Hey Jude", "Yellow Submarine", "Uptown Funk", "Poker Face",
                    "Bad Guy", "Single Ladies", "Sweet Caroline", "Dancing Queen", "Mister Brightside",
                    "Blinding Lights", "Careless Whisper", "Space Oddity", "Teenage Dirtbag", "Smooth Criminal",
                    "Billie Jean", "Beat It", "Purple Haze", "Champagne Supernova", "Chasing Cars"
                ),
                3 to listOf(
                    "The Beach Boys", "Guns N Roses", "The Stone Roses", "My Chemical Romance", "Simon and Garfunkel",
                    "Sweet Home Alabama", "Walking on Sunshine", "Dont Stop Believing", "Take on Me", "Stairway to Heaven",
                    "Call Me Maybe", "Shake It Off", "Back in Black", "Highway to Hell", "I Will Survive",
                    "Ring of Fire", "Stand by Me", "Born This Way", "Paint It Black", "Born to Run",
                    "Let It Be", "We Are Family", "Nothing Else Matters", "Like a Prayer", "Come on Eileen",
                    "Killing Me Softly", "Wake Me Up", "Seven Nation Army", "Viva la Vida", "Bitter Sweet Symphony"
                ),
                4 to listOf(
                    "Red Hot Chili Peppers", "Smells Like Teen Spirit", "We Are the Champions", "Sweet Child O Mine", "Living on a Prayer",
                    "Rage Against the Machine", "We Will Rock You", "Eye of the Tiger", "Every Breath You Take", "Rolling in the Deep",
                    "Welcome to the Jungle", "Dancing in the Moonlight", "No Woman No Cry", "Here Comes the Sun", "What Makes You Beautiful",
                    "I Want It All", "Sympathy for the Devil", "Love Is All Around", "Take Me to Church", "All Along the Watchtower",
                    "Walk Like an Egyptian", "Wake Me Up Inside", "Nothing Compares to You", "What a Wonderful World", "Put Your Records On",
                    "I Kissed a Girl", "Party in the USA", "Boulevard of Broken Dreams", "Summer of Sixty Nine", "Dont Stop Me Now",
                    "Wish You Were Here", "Riders on the Storm", "Fight for Your Right", "Can I Kick It", "Since U Been Gone"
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
                    "Pepperoni", "Spaghetti", "Cheesecake", "Crumpet", "Marmite",
                    "Prosecco", "Champagne", "Mojito", "Margarita", "Tequila",
                    "Waffles", "Doughnut", "Brownie", "Pretzel", "Bagel",
                    "Quesadilla", "Falafel", "Hummus", "Tzatziki", "Ramen"
                ),
                2 to listOf(
                    "Pepperoni Pizza", "Garlic Bread", "Bacon Sandwich", "Chocolate Milkshake", "Peanut Butter",
                    "Sparkling Water", "Sunday Roast", "Ice Cream", "Apple Crumble", "Jacket Potato",
                    "Yorkshire Pudding", "Sausage Roll", "Hot Chocolate", "Cornish Pasty", "Scotch Egg",
                    "Mushy Peas", "Pork Scratchings", "Bubble Tea", "Espresso Martini", "French Toast",
                    "Scrambled Eggs", "Poached Eggs", "Hash Browns", "Onion Rings", "Chicken Wings",
                    "Buffalo Wings", "Spring Rolls", "Pad Thai", "Beef Burger", "Shepherds Pie",
                    "Cottage Pie", "Pulled Pork", "Beef Wellington", "Iced Coffee", "Cinnamon Roll",
                    "Ginger Beer", "Pina Colada", "Bloody Mary", "Aperol Spritz", "Banoffee Pie"
                ),
                3 to listOf(
                    "Fish and Chips", "Full English Breakfast", "Mac and Cheese", "Salt and Vinegar", "Strawberries and Cream",
                    "Bangers and Mash", "Chips and Gravy", "Chicken Tikka Masala", "Cookies and Cream", "Gin and Tonic",
                    "Cheese on Toast", "Pigs in Blankets", "Beans on Toast", "Sticky Toffee Pudding", "Salted Caramel Latte",
                    "Spaghetti and Meatballs", "Chicken Fried Rice", "Egg Fried Rice", "Garlic Butter Naan", "Lamb Rogan Josh",
                    "Beef Chow Mein", "Sweet Chilli Chicken", "Crispy Duck Pancakes", "Prawn Cocktail Crisps", "Rum and Coke",
                    "Vodka and Lemonade", "Bacon and Eggs", "Chocolate Fudge Cake", "Rhubarb and Custard", "Steak and Chips"
                ),
                4 to listOf(
                    "Peanut Butter and Jelly", "Bacon Lettuce and Tomato", "Tea with Two Sugars", "Sausage Egg and Chips", "Cheese and Onion Crisps",
                    "Toad in the Hole", "Ham and Cheese Toastie", "Pint of Cold Lager", "Double Bacon Cheese Burger", "Long Island Iced Tea",
                    "Spotted Dick and Custard", "Apple Pie and Custard", "Chicken and Mushroom Pie", "Steak and Kidney Pie", "Egg and Cress Sandwich",
                    "Ham Egg and Chips", "Beef and Ale Pie", "Jam Roly Poly Pudding", "Salt and Pepper Chips", "Sweet and Sour Chicken",
                    "Chocolate Chip Cookie Dough", "Roast Beef and Gravy", "Whisky on the Rocks", "Cup of Builders Tea", "Treacle Tart and Custard"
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
                    "Disneyland", "Timbuktu", "Alcatraz", "Sahara", "Everest",
                    "Venice", "Santorini", "Reykjavik", "Blackpool", "Snowdonia",
                    "Atlantis", "Pompeii", "Ibiza", "Dubai", "Tokyo",
                    "Manhattan", "Brooklyn", "Vatican", "Acropolis", "Petra",
                    "Serengeti", "Patagonia", "Himalayas", "Amazon", "Bermuda"
                ),
                2 to listOf(
                    "Eiffel Tower", "Big Ben", "Taj Mahal", "Grand Canyon", "Mount Everest",
                    "Buckingham Palace", "Loch Ness", "Times Square", "Tower Bridge", "Machu Picchu",
                    "Bondi Beach", "Central Park", "Niagara Falls", "Las Vegas", "Trafalgar Square",
                    "Lake District", "Blackpool Tower", "Edinburgh Castle", "Wembley Stadium", "Abbey Road",
                    "Mount Fuji", "Mount Rushmore", "Red Square", "Burj Khalifa", "Sistine Chapel",
                    "Trevi Fountain", "Brandenburg Gate", "Angkor Wat", "Victoria Falls", "Table Mountain",
                    "Copacabana Beach", "Waikiki Beach", "Coney Island", "Oxford Street", "Piccadilly Circus",
                    "Covent Garden", "Windsor Castle", "Cornwall Coast", "Peak District", "Ben Nevis"
                ),
                3 to listOf(
                    "Statue of Liberty", "Golden Gate Bridge", "Great Barrier Reef", "Empire State Building", "Tower of London",
                    "Sydney Opera House", "The London Eye", "Sydney Harbour Bridge", "The Bermuda Triangle", "Area Fifty One",
                    "The North Pole", "The South Pole", "Route Sixty Six", "The Louvre Museum", "The Forbidden City",
                    "The Panama Canal", "The Suez Canal", "Las Vegas Strip", "Yellowstone National Park", "Yosemite National Park",
                    "The British Museum", "The White House", "The Space Needle", "The Hollywood Sign", "The Great Sphinx",
                    "The Dead Sea", "The Nile River", "The River Thames", "The Scottish Highlands", "The Giant Causeway"
                ),
                4 to listOf(
                    "Great Wall of China", "Leaning Tower of Pisa", "White Cliffs of Dover", "Cape of Good Hope", "Hollywood Walk of Fame",
                    "The Isle of Wight", "Great Pyramid of Giza", "The Palace of Versailles", "The Isle of Skye", "The Gulf of Mexico",
                    "The Bay of Pigs", "The Horn of Africa", "The Valley of Kings", "The Great Rift Valley", "The Great Salt Lake",
                    "The Clifton Suspension Bridge", "The Forth Rail Bridge", "The Kennedy Space Center", "The Large Hadron Collider", "The Arc de Triomphe",
                    "The Royal Albert Hall", "The Natural History Museum", "The Houses of Parliament", "Angel of the North", "The Bridge of Sighs",
                    "The Cliffs of Moher", "The Rock of Gibraltar", "The Sea of Galilee", "The Bay of Naples", "The Strait of Gibraltar"
                )
            )
        ),
        GameCategory(
            id = "games",
            name = "Video Games",
            emoji = "🎮",
            accentColor = Color(0xFF06D6A0),
            secondaryColor = Color(0xFF118AB2),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Minecraft", "Fortnite", "Tetris", "Pokemon", "Roblox",
                    "Zelda", "Halo", "Doom", "Overwatch", "Valorant",
                    "Fallout", "Skyrim", "PacMan", "Pong", "FIFA",
                    "Portal", "Terraria", "Subnautica", "Cuphead", "Hades",
                    "Splatoon", "Kirby", "Metroid", "Spyro", "Tekken",
                    "Rayman", "Limbo", "RuneScape", "Bioshock", "Dishonored"
                ),
                2 to listOf(
                    "Mario Kart", "Donkey Kong", "Mortal Kombat", "Street Fighter", "Candy Crush",
                    "Angry Birds", "Rocket League", "Elden Ring", "Final Fantasy", "Space Invaders",
                    "Among Us", "Animal Crossing", "Clash Royale", "Subway Surfers", "Temple Run",
                    "Fruit Ninja", "Flappy Bird", "Fall Guys", "Apex Legends", "Dead Space",
                    "Resident Evil", "Silent Hill", "Tomb Raider", "Crash Bandicoot", "Guitar Hero",
                    "Rock Band", "Wii Sports", "Just Dance", "Club Penguin", "Stardew Valley",
                    "Hollow Knight", "Mass Effect", "Half Life", "Team Fortress", "Counter Strike",
                    "Super Mario", "Sim City", "Rollercoaster Tycoon", "Sonic Mania", "Pokemon Go"
                ),
                3 to listOf(
                    "Grand Theft Auto", "Call of Duty", "Super Mario Bros", "Dead by Daylight", "World of Warcraft",
                    "Red Dead Redemption", "League of Legends", "Super Smash Bros", "Metal Gear Solid", "God of War",
                    "Age of Empires", "Clash of Clans", "Need for Speed", "Plants vs Zombies", "Final Fantasy Seven",
                    "Super Mario World", "Super Mario Odyssey", "Super Mario Galaxy", "Super Mario Sunshine", "Donkey Kong Country",
                    "Rainbow Six Siege", "Sea of Thieves", "No Mans Sky", "It Takes Two", "Ghost of Tsushima",
                    "Horizon Zero Dawn", "Gears of War", "Prince of Persia", "Fallout New Vegas", "Left Four Dead"
                ),
                4 to listOf(
                    "Grand Theft Auto Five", "Grand Theft Auto Online", "Call of Duty Warzone", "Call of Duty Ghosts", "The Legend of Zelda",
                    "The Last of Us", "Mario Kart Double Dash", "Mario Kart Eight Deluxe", "Super Smash Bros Ultimate", "Super Mario All Stars",
                    "Super Mario Maker Two", "Need for Speed Underground", "Red Dead Redemption Two", "The Elder Scrolls Skyrim", "Left Four Dead Two",
                    "God of War Ragnarok", "World of Warcraft Classic", "Counter Strike Global Offensive", "Star Wars Battlefront Two", "Tony Hawks Pro Skater",
                    "Age of Empires Two", "The Binding of Isaac", "Shadow of the Colossus", "Breath of the Wild", "Tears of the Kingdom",
                    "Five Nights at Freddys", "Doki Doki Literature Club", "Super Mario Party Jamboree", "Spider Man Miles Morales", "The Wolf Among Us"
                )
            )
        ),
        GameCategory(
            id = "slang",
            name = "Slang & Catchphrases",
            emoji = "💬",
            accentColor = Color(0xFF38B000),
            secondaryColor = Color(0xFF70E000),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Bamboozled", "Shenanigans", "Flabbergasted", "Kerfuffle", "Gobsmacked",
                    "Hullabaloo", "Serendipity", "Catastrophe", "Discombobulated", "Brouhaha",
                    "Lollygagging", "Codswallop", "Poppycock", "Whippersnapper", "Skedaddle",
                    "Rizzler", "Gobbledygook", "Snollygoster", "Bumfuzzle", "Malarkey",
                    "Tomfoolery", "Gibberish", "Balderdash", "Hogwash", "Fiddlesticks",
                    "Nincompoop", "Scallywag", "Riffraff", "Chuffed", "Knackered"
                ),
                2 to listOf(
                    "Good Morning", "Happy Birthday", "Sweet Dreams", "No Worries", "Fair Enough",
                    "Game Over", "High Five", "Plot Twist", "Cheers Mate", "Hang Tight",
                    "Mind Blown", "Full Send", "Sorted Mate", "Proper Mint", "Absolute Scenes",
                    "Lovely Jubbly", "Cheeky Pint", "Main Character", "Vibe Check", "No Cap",
                    "Touch Wood", "Time Flies", "Sit Tight", "Money Talks", "No Brainer",
                    "Silver Lining", "Think Twice", "Kill Time", "You Bet", "From Scratch",
                    "Half Baked", "Under Wraps", "All Ears", "Stick Around", "Drop Dead"
                ),
                3 to listOf(
                    "Break a Leg", "Piece of Cake", "Hit the Road", "Bite the Bullet", "Spill the Beans",
                    "Call it Quits", "Under the Weather", "Cost a Fortune", "Cut Some Slack", "Time Will Tell",
                    "Cant Be Bothered", "Bobs Your Uncle", "Hold My Beer", "Mic Drop Moment", "Not My Circus",
                    "Living Rent Free", "Long Story Short", "Off the Hook", "On the Fence", "Out of Hand",
                    "Over the Moon", "Up in Arms", "Worth a Shot", "Against All Odds", "Back to Basics",
                    "By the Book", "Down to Earth", "Every Little Helps", "Give or Take", "Good as Gold",
                    "In a Nutshell", "Jump the Gun", "Like a Boss", "Make Ends Meet", "Miss the Boat"
                ),
                4 to listOf(
                    "Better Late Than Never", "Speak of the Devil", "Best of Both Worlds", "Beat Around the Bush", "Easy Come Easy Go",
                    "A Blessing in Disguise", "No Pain No Gain", "Out of the Blue", "Red Lorry Yellow Lorry", "She Sells Sea Shells",
                    "You Cannot Park There", "Not My First Rodeo", "All in Good Time", "Back to Square One", "Burn the Midnight Oil",
                    "Calm Before the Storm", "Cry Over Spilt Milk", "Curiosity Killed the Cat", "Cut to the Chase", "All Bark No Bite",
                    "Fit as a Fiddle", "Throw in the Towel", "Give Me a Break", "Go the Extra Mile", "Jump on the Bandwagon",
                    "Keep Your Fingers Crossed", "Let Sleeping Dogs Lie", "Off the Beaten Track", "On the Same Page", "Over My Dead Body",
                    "Penny for Your Thoughts", "Play by the Rules", "Rain on Your Parade", "Read Between the Lines", "Saved by the Bell"
                )
            )
        ),
        GameCategory(
            id = "animals_creatures",
            name = "Animals & Creatures",
            emoji = "🐾",
            accentColor = Color(0xFF4ADE80),
            secondaryColor = Color(0xFF00F5D4),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Hippopotamus", "Capybara", "Platypus", "Chameleon", "Flamingo",
                    "Kangaroo", "Hedgehog", "Orangutan", "Chimpanzee", "Rhinoceros",
                    "Crocodile", "Alligator", "Squirrel", "Octopus", "Tarantula",
                    "Meerkat", "Porcupine", "Armadillo", "Salamander", "Axolotl",
                    "Pelican", "Albatross", "Jellyfish", "Piranha", "Barracuda"
                ),
                2 to listOf(
                    "Sausage Dog", "Komodo Dragon", "Emperor Penguin", "Honey Badger", "Electric Eel",
                    "Polar Bear", "Grizzly Bear", "Killer Whale", "Hammerhead Shark", "Blue Whale",
                    "Snow Leopard", "Bengal Tiger", "Golden Retriever", "French Bulldog", "Guinea Pig",
                    "Spider Monkey", "Howler Monkey", "King Cobra", "Rattle Snake", "Bald Eagle",
                    "Barn Owl", "Puffer Fish", "Clown Fish", "Praying Mantis", "Giant Panda"
                ),
                3 to listOf(
                    "Great White Shark", "Duck Billed Platypus", "Three Toed Sloth", "Red Eyed Frog", "African Bush Elephant",
                    "Siberian Husky Dog", "Giant Pacific Octopus", "Blue Ringed Octopus", "Golden Poison Frog", "Flying Fox Bat",
                    "Tasmanian Devil Marsupial", "American Bald Eagle", "King Charles Spaniel", "Jack Russell Terrier", "West Highland Terrier",
                    "Green Sea Turtle", "Giant Galapagos Tortoise", "Bottlenose Dolphin Pod", "Spotted Hyena Pack", "Silverback Mountain Gorilla"
                ),
                4 to listOf(
                    "Giant Green Sea Turtle", "Big Bad Wolf Pack", "Blue Footed Booby Bird", "Three Blind Mice Running", "Black And White Panda",
                    "Giant Squid Deep Sea", "African Lion King Pride", "Australian Red Back Spider", "South American Poison Frog", "North American Grizzly Bear",
                    "Arctic Polar Bear Cub", "Giant African Land Snail", "Long Necked Spotted Giraffe", "Fastest Cheetah On Earth", "Baby Emperor Penguin Chick",
                    "Pink Flamingo One Leg", "Angry Honey Badger Attack", "Sleepy Koala Bear Tree"
                )
            )
        ),
        GameCategory(
            id = "famous_brands",
            name = "Famous Brands",
            emoji = "🏷️",
            accentColor = Color(0xFF38BDF8),
            secondaryColor = Color(0xFFFFD166),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "McDonalds", "Starbucks", "PlayStation", "Nintendo", "IKEA",
                    "Haribo", "Cadbury", "Adidas", "Ferrari", "Lamborghini",
                    "Spotify", "Netflix", "Rolex", "Samsung", "Pepsi",
                    "Pringles", "Doritos", "Nutella", "Toblerone", "Lego",
                    "Tesco", "Sainsburys", "Greggs", "Nandos", "Primark"
                ),
                2 to listOf(
                    "Coca Cola", "Burger King", "Red Bull", "Louis Vuitton", "Dominos Pizza",
                    "Pizza Hut", "Taco Bell", "Krispy Kreme", "Dunkin Donuts", "Calvin Klein",
                    "Ralph Lauren", "Tommy Hilfiger", "Aston Martin", "Rolls Royce", "Land Rover",
                    "Harley Davidson", "Dr Pepper", "Mountain Dew", "Monster Energy", "Apple iPhone",
                    "Xbox Live", "Disney Plus", "British Airways", "Virgin Atlantic", "John Lewis"
                ),
                3 to listOf(
                    "Kentucky Fried Chicken", "Marks and Spencer", "Ben and Jerrys", "Toys R Us", "Victorias Secret Pink",
                    "Haagen Dazs Ice", "Walkers Ready Salted", "Heinz Tomato Ketchup", "Kelloggs Corn Flakes", "Cadbury Dairy Milk",
                    "Maltesers Milk Chocolate", "Kinder Bueno Bar", "Mercedes Benz AMG", "Bavarian Motor Works", "Royal Mail Post",
                    "BBC Radio One", "Sky Sports News", "National Geographic Channel", "Warner Bros Pictures", "Universal Studios Park"
                ),
                4 to listOf(
                    "The Walt Disney Company", "Waitrose and Partners Food", "Five Guys Burgers Fries", "Pret a Manger Coffee", "Harrods of London Store",
                    "Fortnum and Mason Tea", "Burberry London Fashion House", "Apple Watch Ultra Two", "Sony PlayStation Five Console", "Nintendo Switch Mario Kart",
                    "McDonalds Big Mac Meal", "Burger King Whopper Meal", "Dominos Pepperoni Passion Pizza", "KFC Zinger Tower Burger", "Greggs Steak Bake Pastry",
                    "Starbucks Pumpkin Spice Latte", "Coca Cola Zero Sugar", "Red Bull Gives Wings"
                )
            )
        ),
        GameCategory(
            id = "movie_quotes",
            name = "Iconic Movie Quotes",
            emoji = "🎬",
            accentColor = Color(0xFFF472B6),
            secondaryColor = Color(0xFFFFD166),
            phrasesByWordCount = mapOf(
                1 to listOf(
                    "Inconceivable", "Precious", "Rosebud", "Wakanda", "Bazinga",
                    "Shazam", "Hakuna", "Sparta", "Avengers", "Cowabunga",
                    "Geronimo", "Supercalifragilistic", "Kachow", "Bangarang", "Alohomora",
                    "Expecto", "Expelliarmus", "Jumanji", "Multipass", "Yippee"
                ),
                2 to listOf(
                    "Why Serious", "Phone Home", "Run Forrest", "Avengers Assemble", "Just Swimming",
                    "To Infinity", "Let Go", "Here Johnny", "Show Money", "Wax On",
                    "Wax Off", "Keep Walking", "Stay Golden", "Ohana Means", "Great Scott",
                    "Live Long", "My Precious", "I Groot", "Winter Coming", "Say When"
                ),
                3 to listOf(
                    "Ill Be Back", "Hasta La Vista", "Why So Serious", "I See People", "Show The Money",
                    "Make My Day", "You Talkin Me", "This Is Sparta", "Keep The Change", "Life Finds Way",
                    "Nobody Puts Baby", "Look At Me", "We Need Boat", "Say My Name", "Roads Need Roads",
                    "Houston Got Problem", "Feel The Need", "Greed Is Good", "Just Keep Swimming", "Follow White Rabbit"
                ),
                4 to listOf(
                    "You Shall Not Pass", "May The Force Be", "I See Dead People", "Here Is Looking Kid", "Show Me The Money",
                    "To Infinity And Beyond", "I Am Your Father", "You Cant Handle Truth", "Say Hello Little Friend", "I Feel The Need",
                    "There Is No Spoon", "Go Ahead Make Day", "Keep The Change Filthy", "Luke I Am Father", "Frankly Dear Give Damn",
                    "We Are Gonna Need", "Bond James Bond Martini", "ET Phone Home Tonight"
                )
            )
        )
    )

    val afterDarkCategory: GameCategory = GameCategory(
        id = "after_dark",
        name = "After Dark",
        emoji = "🌶️",
        accentColor = Color(0xFFFF2A54),
        secondaryColor = Color(0xFFFF9F1C),
        phrasesByWordCount = mapOf(
            1 to listOf(
                "Hangover", "Sambuca", "Skinnydipping", "Bootycall", "Ghosted",
                "Situationship", "Catfished", "Cuffed", "Thirsty", "Feral",
                "Wasted", "Saucy", "Naughty", "Flirting", "Twerking",
                "Smooching", "Hickey", "Lingerie", "Whipped", "Unfiltered"
            ),
            2 to listOf(
                "Walk Shame", "Drunk Text", "Swipe Right", "Tequila Shots", "Beer Goggles",
                "Strip Poker", "Truth Dare", "Dirty Mind", "One Night", "Bad Decisions",
                "Spicy Groupchat", "Secret Crush", "Red Flag", "Green Flag", "Ick Alert",
                "Late Night", "Party Foul", "Hair Dog", "Blackout Drunk", "Cheeky Kiss"
            ),
            3 to listOf(
                "Walk of Shame", "Never Have Ever", "Spin The Bottle", "Text Your Ex", "Friends With Benefits",
                "Hold My Tequila", "Morning After Regret", "Kiss Marry Avoid", "Drunk Dialing Exes", "No Regrets Tonight",
                "Two Truths Lie", "Shots Shots Shots", "What Happens Vegas", "Sneaky Link Up", "Big Red Flag",
                "Slide Into DMs", "Too Much Wine", "Dance On Tables"
            ),
            4 to listOf(
                "Do Not Text Ex", "One More Tequila Shot", "Bad Decisions Make Stories", "I Swear Im Sober", "Who Invited This Guy",
                "Never Drinking Again Tomorrow", "What Happened Last Night", "Delete My Browser History", "Kiss Me Im Drunk", "Take Another Shot Mate",
                "Not Calling In Sick", "Lost My Keys Again", "Uber Surge Pricing Pain", "Midnight Kebab Shop Run", "We Are Definitely Trouble",
                "Keep The Party Going"
            )
        )
    )

    fun activeCategories(includeAfterDark: Boolean): List<GameCategory> =
        if (includeAfterDark) categories + afterDarkCategory else categories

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

    fun pickQuickBlitzPhrase(
        includeAfterDark: Boolean,
        usedPhrases: Set<String>
    ): Pair<GameCategory, String> {
        val cats = activeCategories(includeAfterDark)
        val cat = cats.random()
        val wc = listOf(1, 2).random()
        return cat to pickPhrase(cat, wc, usedPhrases)
    }
}

data class KaraokeSong(
    val title: String,
    val artist: String,
    val lyric: String
)

data class KaraokeGenre(
    val id: String,
    val name: String,
    val emoji: String,
    val accentColor: Color,
    val songs: List<KaraokeSong>
)

object KaraokeSongbook {
    val genres: List<KaraokeGenre> = listOf(
        KaraokeGenre(
            id = "pop_bangers",
            name = "90s & 00s Pop",
            emoji = "💿",
            accentColor = Color(0xFFFF3CAC),
            songs = listOf(
                KaraokeSong("Wannabe", "Spice Girls", "If you wanna be my lover, you gotta get with my friends"),
                KaraokeSong("Baby One More Time", "Britney Spears", "Hit me baby one more time"),
                KaraokeSong("I Want It That Way", "Backstreet Boys", "Tell me why, ain't nothin' but a heartache"),
                KaraokeSong("Toxic", "Britney Spears", "With a taste of your lips, I'm on a ride"),
                KaraokeSong("Crazy in Love", "Beyoncé", "Got me looking so crazy right now, your love's got me looking so crazy right now"),
                KaraokeSong("Since U Been Gone", "Kelly Clarkson", "Since you been gone, I can breathe for the first time"),
                KaraokeSong("Umbrella", "Rihanna", "You can stand under my umbrella, ella, ella, eh, eh, eh"),
                KaraokeSong("Party in the USA", "Miley Cyrus", "So I put my hands up, they're playing my song, the butterflies fly away")
            )
        ),
        KaraokeGenre(
            id = "rock_anthems",
            name = "Rock Anthems",
            emoji = "🎸",
            accentColor = Color(0xFF00F5D4),
            songs = listOf(
                KaraokeSong("Bohemian Rhapsody", "Queen", "Mama, just killed a man, put a gun against his head"),
                KaraokeSong("Mr. Brightside", "The Killers", "Coming out of my cage and I've been doing just fine"),
                KaraokeSong("Livin' on a Prayer", "Bon Jovi", "Whoa, we're half way there, whoa-oh, livin' on a prayer"),
                KaraokeSong("Don't Stop Believin'", "Journey", "Just a small town girl, livin' in a lonely world"),
                KaraokeSong("Wonderwall", "Oasis", "I said maybe, you're gonna be the one that saves me"),
                KaraokeSong("Sweet Child o' Mine", "Guns N' Roses", "Whoa, oh, oh, sweet child o' mine"),
                KaraokeSong("We Will Rock You", "Queen", "We will, we will rock you!"),
                KaraokeSong("Smells Like Teen Spirit", "Nirvana", "With the lights out, it's less dangerous, here we are now, entertain us")
            )
        ),
        KaraokeGenre(
            id = "pub_singalongs",
            name = "Pub Singalongs",
            emoji = "🍻",
            accentColor = Color(0xFFFFD166),
            songs = listOf(
                KaraokeSong("Sweet Caroline", "Neil Diamond", "Sweet Caroline, bum bum bum, good times never seemed so good"),
                KaraokeSong("Angels", "Robbie Williams", "And through it all she offers me protection, a lot of love and affection"),
                KaraokeSong("Come On Eileen", "Dexys Midnight Runners", "Come on Eileen, oh I swear what he means"),
                KaraokeSong("500 Miles", "The Proclaimers", "But I would walk five hundred miles and I would walk five hundred more"),
                KaraokeSong("Valerie", "Amy Winehouse", "Why don't you come on over, Valerie?"),
                KaraokeSong("Hey Jude", "The Beatles", "Na na na nananana, nananana, hey Jude"),
                KaraokeSong("Country Roads", "John Denver", "Take me home, country roads, to the place I belong"),
                KaraokeSong("Dancing Queen", "ABBA", "You can dance, you can jive, having the time of your life")
            )
        ),
        KaraokeGenre(
            id = "disney_musicals",
            name = "Disney & Musicals",
            emoji = "✨",
            accentColor = Color(0xFF38BDF8),
            songs = listOf(
                KaraokeSong("Let It Go", "Frozen", "Let it go, let it go, can't hold it back anymore"),
                KaraokeSong("A Whole New World", "Aladdin", "A whole new world, a new fantastic point of view"),
                KaraokeSong("Hakuna Matata", "The Lion King", "Hakuna Matata, what a wonderful phrase"),
                KaraokeSong("Under the Sea", "The Little Mermaid", "Under the sea, under the sea, darling it's better down where it's wetter"),
                KaraokeSong("How Far I'll Go", "Moana", "See the line where the sky meets the sea, it calls me"),
                KaraokeSong("You're the One That I Want", "Grease", "I got chills, they're multiplying, and I'm losing control"),
                KaraokeSong("Defying Gravity", "Wicked", "It's time to try defying gravity"),
                KaraokeSong("This Is Me", "The Greatest Showman", "Look out 'cause here I come, and I'm marching on to the beat I drum")
            )
        ),
        KaraokeGenre(
            id = "eighties_classics",
            name = "80s Classics",
            emoji = "📼",
            accentColor = Color(0xFF9B5DE5),
            songs = listOf(
                KaraokeSong("Never Gonna Give You Up", "Rick Astley", "Never gonna give you up, never gonna let you down"),
                KaraokeSong("Take On Me", "a-ha", "Take on me, take me on, I'll be gone in a day or two"),
                KaraokeSong("Africa", "Toto", "I bless the rains down in Africa"),
                KaraokeSong("Girls Just Want to Have Fun", "Cyndi Lauper", "Oh girls, they wanna have fun, oh girls just wanna have"),
                KaraokeSong("I Wanna Dance with Somebody", "Whitney Houston", "Oh, I wanna dance with somebody, I wanna feel the heat with somebody"),
                KaraokeSong("Total Eclipse of the Heart", "Bonnie Tyler", "Turn around, every now and then I get a little bit lonely"),
                KaraokeSong("Billie Jean", "Michael Jackson", "Billie Jean is not my lover, she's just a girl who claims that I am the one"),
                KaraokeSong("Eye of the Tiger", "Survivor", "It's the eye of the tiger, it's the thrill of the fight")
            )
        ),
        KaraokeGenre(
            id = "hiphop_rnb",
            name = "Hip-Hop & R&B",
            emoji = "🎤",
            accentColor = Color(0xFF4ADE80),
            songs = listOf(
                KaraokeSong("Lose Yourself", "Eminem", "His palms are sweaty, knees weak, arms are heavy, there's vomit on his sweater already"),
                KaraokeSong("In Da Club", "50 Cent", "Go shawty, it's your birthday, we gon' party like it's your birthday"),
                KaraokeSong("Hey Ya!", "OutKast", "Shake it like a Polaroid picture!"),
                KaraokeSong("No Scrubs", "TLC", "I don't want no scrub, a scrub is a guy that can't get no love from me"),
                KaraokeSong("Gold Digger", "Kanye West", "Now I ain't sayin' she a gold digger"),
                KaraokeSong("Yeah!", "Usher", "Peace up, A-Town down, yeah, yeah, yeah!"),
                KaraokeSong("Hotline Bling", "Drake", "You used to call me on my cell phone, late night when you need my love"),
                KaraokeSong("Ice Ice Baby", "Vanilla Ice", "All right stop, collaborate and listen, Ice is back with my brand new invention")
            )
        ),
        KaraokeGenre(
            id = "guilty_pleasures",
            name = "Guilty Pleasures",
            emoji = "🪩",
            accentColor = Color(0xFFFF5D73),
            songs = listOf(
                KaraokeSong("Barbie Girl", "Aqua", "I'm a Barbie girl, in the Barbie world, life in plastic, it's fantastic"),
                KaraokeSong("All Star", "Smash Mouth", "Somebody once told me the world is gonna roll me"),
                KaraokeSong("Call Me Maybe", "Carly Rae Jepsen", "Hey, I just met you, and this is crazy, but here's my number, so call me maybe"),
                KaraokeSong("Mamma Mia", "ABBA", "Mamma mia, here I go again, my my, how can I resist you?"),
                KaraokeSong("Cotton Eye Joe", "Rednex", "Where did you come from, where did you go, where did you come from Cotton Eye Joe?"),
                KaraokeSong("Macarena", "Los del Río", "Dale a tu cuerpo alegría Macarena, hey Macarena!"),
                KaraokeSong("YMCA", "Village People", "It's fun to stay at the Y-M-C-A!"),
                KaraokeSong("Shake It Off", "Taylor Swift", "Cause the players gonna play, play, play, play, play")
            )
        ),
        KaraokeGenre(
            id = "boybands_girlbands",
            name = "Boy & Girl Bands",
            emoji = "🌟",
            accentColor = Color(0xFFFF9F1C),
            songs = listOf(
                KaraokeSong("What Makes You Beautiful", "One Direction", "You don't know you're beautiful, oh oh, that's what makes you beautiful"),
                KaraokeSong("Bye Bye Bye", "NSYNC", "I don't wanna be a fool for you, just another player in your game for two"),
                KaraokeSong("Back for Good", "Take That", "Whatever I said, whatever I did, I didn't mean it, I just want you back for good"),
                KaraokeSong("Shout Out to My Ex", "Little Mix", "Here's to my ex, hey look at me now"),
                KaraokeSong("Say My Name", "Destiny's Child", "Say my name, say my name, if no one is around you, say baby I love you"),
                KaraokeSong("Everybody", "Backstreet Boys", "Everybody, rock your body, Backstreet's back, alright!"),
                KaraokeSong("Love Machine", "Girls Aloud", "I'm just a love machine and I won't work for nobody but you"),
                KaraokeSong("Flying Without Wings", "Westlife", "Well, for me it's waking up beside you, to watch the sunrise on your face")
            )
        )
    )
}

#### Used tools

- Android Studio Agent - Front end
- ChatGPT - Backend
- Claude Code - Backend, code optimization



#### Usage

- Debugging the connection of the backend (postgreSQL - Incorrect setings)
- Asked if it was viable to add a backend in a 7 day code challenge, working 8 hours a day :) and an overview of the project
- Unit Test - Generation or overview help
- Generating Previews



#### Rejected AI - Prompts

- When asking for some unit tests for the backend Services, it offered me some code using Mockito. I counter offered Mockk, since it was the one I used for a previous kotlin project.

-- AI: "Create UserServiceTest.kt
We'll use JUnit 5 and Mockito. Spring Boot's test starter normally provides these dependencies."

-- DEV: "why mockito? isn't mokk more appropriate for kotlin?"

-- AI: "Yes. MockK is generally a better fit for Kotlin projects, and I'd recommend using it for this project.

Mockito works with Kotlin, but it was originally designed for Java. MockK was designed specifically for Kotlin and handles Kotlin features more naturally."

##############################################

- One test needed improvements
-- AI CODE: 
fun `findById should return the note when it exists`() {
    // Arrange
    val noteId = UUID.randomUUID()
    val userId = UUID.randomUUID()
    val user = User(username = "marco", password = "password123")

-- DEV: "Should I put the noteId in the Note() creation?"

-- AI: "Yes. As written, note.id is a random UUID that has nothing to do with noteId. The test still passes because the mock returns note whatever the id is, but the data is inconsistent: you ask for noteId and get back a note with a different id. If the service ever starts checking or mapping the id, the test would fail for the wrong reason, or pass when it shouldn't."

############################
- Rejected Ai 
when I asked for base navigation for the app. Introduced me Nav2 when I had experience in the newer nav3. I asked if it wasn't a better choice for the code challenge

############################
- App architecture
-- DEV: "I want to keep an organization similar to ridetrack. Home being in a new module in feature. Home route should be included in there as well. What's your opinion"
-- AI: "I think having feature modules (such as :feature:home / :feature:notes and :feature:auth) is an excellent architectural choice, and copying that pattern from RideTrack is a great decision for several reasons:..." (RideTrack is my personal project)
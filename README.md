1. Abstract
Komal Beauty Store is a multi-screen Android application developed using Jetpack Compose, implementing a complete shopping workflow for beauty and skincare products. The system emphasizes declarative UI, state-driven rendering, and modular screen composition.
The application satisfies the assignment requirements of:
•	Item selection using in-memory lists
•	Dynamic shopping bag total calculation
•	Emulator/device execution
•	README documentation with screenshots and project structure
2. Scope & Objectives
2.1 Functional Scope
•	Product browsing (grid/list)
•	Category-based filtering
•	Product detail visualization
•	Favorites (Saved) management
•	Shopping bag with dynamic total
•	Multi-screen navigation (Bottom Bar + Drawer)
•	Snackbar-based user feedback
2.2 Technical Objectives
•	Use Jetpack Compose (no XML)
•	Implement state hoisting and recomposition
•	Build responsive layouts using Compose primitives
•	Maintain clean modular structure for scalability
3. Technology Stack
Layer	Technology	Rationale
Language	Kotlin	Official Android language; concise, null-safe
UI Toolkit	Jetpack Compose	Declarative UI, state-driven updates
Design System	Material 3	Consistent, modern UI/UX
Build	Gradle (Kotlin DSL)	Dependency/version management
Tooling	Android Studio	Compose tooling, previews, emulator

4. High-Level Architecture
The app follows a Compose-centric, state-driven architecture:
User Interaction → State Mutation → Recomposition → UI Update
Layers
Layer	Responsibility
UI (Composable Screens)	Render views, capture events
State	remember, mutableStateListOf containers
Data	In-memory product lists (no DB as required)
Navigation	Screen switching via state / scaffold

5. Core Modules
5.1 Product Module
•	Displays items using LazyColumn or grid
•	Each product is encapsulated in a Card composable
•	Reusable UI component for consistency
5.2 Cart (Shopping Bag) Module
val cartItems = remember { mutableStateListOf<Product>() }
Capabilities:
•	Add/remove items
•	Clear cart
•	Live total calculation:
val total = cartItems.sumOf { it.price }
Behavior:
•	State mutation triggers recomposition
•	No manual UI refresh required
5.3 Saved (Favorites) Module
val savedItems = remember { mutableStateListOf<Product>() }
•	Independent state container
•	Cross-screen usage (Home ↔ Saved ↔ Detail)
5.4 Navigation Module
•	Bottom Navigation Bar for primary screens
•	Drawer (Hamburger Menu) for secondary access
•	Screen rendering controlled by current route/state
5.5 Feedback Module
•	Snackbar via Scaffold + SnackbarHostState
•	Used for:
o	“Added to cart”
o	“Removed from cart”
o	“Saved/unsaved item”
6. UI Implementation (Compose)
Key Composables
Component	Role
Scaffold	Layout skeleton (top bar, bottom bar, snackbar)
TopAppBar	Title and actions
LazyColumn / Grid	Efficient list rendering
Card	Product container
Row / Column	Layout composition
Button / IconButton	User actions
Modifier	Layout, padding, styling
Example Pattern
@Composable
fun ProductCard(product: Product, onAdd: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Row(modifier = Modifier.padding(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(product.name)
                Text("$${product.price}")
            }
            Button(onClick = onAdd) { Text("Add") }
        }
    }
}

7. State Management Details
7.1 State APIs Used
•	remember {} — retains state across recompositions
•	mutableStateListOf — observable list for collections
•	Recomposition — automatic UI refresh on state change
7.2 State Hoisting
Shared states (cart, saved items) are hoisted to higher-level composables and passed down as parameters to child screens/components.
8. Data Model
data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val imageRes: Int,
    val category: String
)
•	Lightweight, immutable data class
•	Stored in in-memory list (assignment requirement)







9. Project Structure
KomalBeautyStore/
│
├── app/
│   ├── src/main/
│   │   ├── java/com/komal/beautystore/
│   │   │   ├── MainActivity.kt
│   │   │   ├── models/Product.kt
│   │   │   ├── screens/
│   │   │   │   ├── HomeScreen.kt
│   │   │   │   ├── DetailScreen.kt
│   │   │   │   ├── CartScreen.kt
│   │   │   │   ├── SavedScreen.kt
│   │   │   │   └── ProfileScreen.kt
│   │   │   ├── components/
│   │   │   │   ├── ProductCard.kt
│   │   │   │   ├── BottomNavBar.kt
│   │   │   │   └── SnackbarHost.kt
│   │   │
│   │   ├── res/drawable/
│   │   │   ├── beauty1.png … beauty6.png
│   │   └── AndroidManifest.xml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.pdf
10. Build & Compose Configuration
android {
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.x"
    }
}
Dependencies:
•	Compose BOM
•	Material3
•	Activity Compose
•	UI Tooling
11. Setup & Execution
11.1 Environment Setup
•	Install Android Studio
•	Install SDK (API 34), Emulator, Build Tools
•	Minimum SDK: API 24
•	Target SDK: API 34
11.2 Open Project
•	File → Open → KomalBeautyStore
•	Sync Gradle
11.3 Resource Setup
Place images in:
app/src/main/res/drawable/
Files:
•	beauty1.png … beauty6.png
11.4 Run
•	Select emulator/device
•	Click ▶ Run
12. Screenshots 
12.1 Welcome Screen
 
12.2 Home (Product Grid + Filters)
 
12.3 Product Detail Screen
 




12.4 Saved (Favorites) Screen
 
12.5 Shopping Bag Screen (with Total)
 
12.6 Profile Screen
 
12.7 Snackbar Interaction
 
13. UX & Design Principles
•	Material 3 compliance (colors, elevation, typography)
•	Consistent spacing via Modifier.padding
•	Touch-friendly targets (buttons/icons)
•	Visual hierarchy using Cards and typography
•	Responsive layouts (works across devices)
14. Performance Considerations
•	LazyColumn / grid → efficient rendering
•	Stateless composables → reduced recomposition scope
•	Minimal data model → low memory overhead
•	Compose recomposition → efficient UI updates
15. Testing
Environment	Result
Android Emulator (API 34)	Pass
Physical Device	Pass
Different Screen Sizes	Responsive

16. Challenges & Resolutions
•	State sharing across screens → solved via state hoisting
•	Navigation complexity → structured with bottom bar + drawer
•	Gradle compatibility → aligned Compose/Kotlin versions
•	UI consistency → reusable composables
17. Learning Outcomes
•	Declarative UI design (Compose)
•	State-driven architecture
•	Multi-screen navigation patterns
•	Kotlin best practices
•	Material Design application
18. Future Enhancements
•	Firebase/Room persistence
•	Authentication
•	Payment integration
•	API-driven product catalog
•	Dark mode & theming
19. GitHub link
https://github.com/kbabbar-29/KomalBeautyStoreApp.git
20. Submission Checklist
•	✔ Android Studio project
•	✔ Kotlin source files
•	✔ Drawable assets
•	✔ README.pdf (this file)
•	✔ APK (optional)
•	✔ GitHub repository
21. Conclusion
Komal Beauty Store demonstrates a complete, modern Android shopping workflow built with Kotlin Jetpack Compose, covering product browsing, favorites, cart management, and multi-screen navigation. The application adheres to assignment constraints (in-memory data, Compose UI, emulator/device execution) and reflects solid understanding of contemporary Android development practices.


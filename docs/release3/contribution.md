# Contributions

## Are Nikolai Pedersen

avsnitt (maks 200 ord)

## Asgeir Jacobsen

Asgeir has contributed to both backend and frontend development, as well as testing and documentation. His work has focused on making the application more stable, maintainable, and easier to extend.

Asgeir implemented core functionality for settling pools and managing participants. He refactored central classes such as Pool, Transaction, and Expense to improve validation and internal consistency. As part of this work, he introduced clearer method responsibilities and added updated documentation comments. He also created the updatePool method for modifying existing data and integrated the Settler class so that settlement logic could run consistently across different pool states.

On the React client, Asgeir developed several main pages. He also created reusable components such as MainCard, BackButton, and Header.  He configured ESLint with the Airbnb style guide to support consistent code formatting.

Asgeir contributed unit tests for backend logic and frontend components, and resolved numerous Checkstyle and SpotBugs warnings. He also wrote and revised documentation, including persistence notes, architecture explanations, and project challenges.


## Philip Ørnlund Godager

avsnitt (maks 200 ord)

## Thor Tveito

avsnitt (maks 200 ord)

## Vilde Erdal Kørner

avsnitt (maks 200 ord)

## Joel Tom Erlandsson

Joel developed and documented the REST endpoints in the Spring Boot backend, ensuring clear structure and consistent error handling across all routes. On the client side, he created the RestPoolClient class, which handles all HTTP communication with the server using Java’s HttpClient API.

Joel refactored multiple UI controllers (NewPoolController, ActivePoolsController, PoolHistoryController, and PoolDetailsController) to replace local file-based persistence with real-time communication through the REST API. This allowed for dynamic data loading, creation, and updates of pools and participants directly from the backend. He also updated the NavigationService to handle dependency injection for the REST client, ensuring smooth transitions between views and consistent backend connectivity.

In addition to integrating the REST communication layer, Joel configured and tested the Spring Boot server, resolving serialization and access issues between the client and backend modules. He verified endpoints using both manual testing and UI validation to ensure end-to-end functionality. Joel also created and maintained automated UI tests to verify critical workflows and detect integration issues early in development.

Through these contributions, Joel ensured that the Payback application transitioned from local storage to a fully networked client–server architecture with robust communication, automated testing, and clear API documentation.

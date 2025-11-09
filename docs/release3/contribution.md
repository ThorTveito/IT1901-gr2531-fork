# Contributions

The contributions are sorted in alphabetical order.

## Are Nikolai Pedersen

Are's contributions have been focused on the continuous development of the application, its quality and test coverage through contributions in persistence, UI, react and documentation.

In terms of persistence, Are prototyped and revised FileHandler to create and improve upon a robust persistence layer, using the Jackson dependency as requested in the second submission. In terms of UI Are has prototyped the application, both controller and fxml, and has further improved upon and finalized the UI layer with the help of other team members.

Are contributed to the development and testing of the persistence and UI layers, coordinating with team members to maintain steady progress. Furthermore, he developed the React test suite. All of the project's test suites were created with the help of AI. As such, most of the testing work involved moderating and quality-checking the generated tests, ensuring high-quality coverage by validating and refining AI-generated tests.

Finally, Are helped create and revise documentation like the user stories, team coordination and planning, and some parts of the root READMEs. He has improved the overall integrity of the documentation, adding key information and reflections.

## Asgeir Jacobsen

Asgeir has contributed to both backend and frontend development, as well as testing and documentation. His work has focused on making the application more stable, maintainable, and easier to extend.

Asgeir implemented core functionality for settling pools and managing participants. He refactored central classes such as Pool, Transaction, and Expense to improve validation and internal consistency. As part of this work, he introduced clearer method responsibilities and added updated documentation comments. He also created the updatePool method for modifying existing data and integrated the Settler class so that settlement logic could run consistently across different pool states.

On the React client, Asgeir developed several main pages. He also created reusable components such as MainCard, BackButton, and Header. He configured ESLint with the Airbnb style guide to support consistent code formatting.

Asgeir contributed unit tests for backend logic and frontend components, and resolved numerous Checkstyle and SpotBugs warnings. He also wrote and revised documentation, including persistence notes, architecture explanations, and project challenges.

## Philip Ørnlund Godager

Philip’s contributions focused on improving documentation quality, and clarifying the team’s workflow and use of AI tools. He revised and expanded several key documents, ensuring accuracy, consistency, and clear communication of the project’s design and functionality. His work helped align written documentation with the implemented system and improved overall readability.

Philip also conducted identifying issues, and updating the documents and things that needed to be updated between every release. The main focus was readability through both eassy to read documentation and code. Philip also looked at solving challenges the group had throughout the work, such as checkstyle errors and tests.

In addition, Philip authored detailed descriptions of the team’s workflow and development practices, as well as the project’s approach to AI-assisted work. He created diagrams illustrating architecture, which helped the team develop a shared understanding of system structure and decision-making.

Overall, Philip strengthened the project’s clarity, consistency, and maintainability through thoughtful documentation, review, and process refinement.

## Thor Tveito

Thor Tveito has contributed extensively to the project, supporting infrastructure setup, full-stack development, documentation, and code quality improvements. His work covered multiple phases, demonstrating careful attention to detail and a practical approach to technical challenges.

He was responsible for configuring the development environment using devfile.yaml and establishing a testing infrastructure that included JavaFX headless testing with VNC server support. He coordinated the migration from legacy Java templates to the renamed "Payback" structure, ensuring all references and dependencies remained consistent.

On the frontend, he integrated the React application with the Spring Boot REST API, defining TypeScript interfaces, implementing custom hooks such as usePoolData, and managing CORS configuration. He contributed features including the expense management UI with validation, pool retrieval endpoints (GET/PUT), and the full PoolDetailsPage with participant management capabilities. Throughout the project, his efforts focused on building robust and maintainable solutions while supporting team collaboration.


## Vilde Erdal Kørner

Vilde has contributed in both independent and collaborative work throughout the PayBack project, contributing significantly to documentation, architecture, testing, and frontend development. During the project, Vilde enhanced the README with comprehensive app descriptions and user stories, and developed core entity classes (User, Pool, Expense) that became the architectural foundation of the expense tracking system.

During the project, Vilde's contributions expanded into collaborative frontend development. She co-authored the architecture documentation, adding detailed MVC pattern explanations and UML class diagrams. She helped implement the pool creation service with API integration, establishing communication between the web-client and backend server. A major contribution was the pool details UX improvement, which added participant validation, auto-save functionality, improved expense management, and replaced emoji icons with professional Lucide React icons. 

She also authored the teamwork reflection document and collaborated on refining user stories. In addition, Vilde created the class diagram and the sequence diagram, documenting the pool creation flow and updated TransactionTest to properly handle exception scenarios. Overall, Vilde’s contributions demonstrate a balanced focus on technical quality, documentation, and user experience.

## Joel Tom Erlandsson

Joel developed and documented the REST endpoints in the Spring Boot backend, ensuring clear structure and consistent error handling across all routes. On the client side, he created the RestPoolClient class, which handles all HTTP communication with the server using Java’s HttpClient API.

Joel refactored multiple UI controllers (NewPoolController, ActivePoolsController, PoolHistoryController, and PoolDetailsController) to replace local file-based persistence with real-time communication through the REST API. This allowed for dynamic data loading, creation, and updates of pools and participants directly from the backend. He also updated the NavigationService to handle dependency injection for the REST client, ensuring smooth transitions between views and consistent backend connectivity.

In addition to integrating the REST communication layer, Joel configured and tested the Spring Boot server, resolving serialization and access issues between the client and backend modules. He verified endpoints using both manual testing and UI validation to ensure end-to-end functionality. Joel also created and maintained automated UI tests to verify critical workflows and detect integration issues early in development.

Through these contributions, Joel ensured that the Payback application transitioned from local storage to a fully networked client–server architecture with robust communication, automated testing, and clear API documentation.

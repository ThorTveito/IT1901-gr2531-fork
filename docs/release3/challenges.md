# Challenges Encountered

## Challenge 1: Eclipse Che Environment Configuration and API Integration

One of our biggest technical challenges was getting the REST API to work in the Eclipse Che environment, even though it ran perfectly locally. The React client connected fine to the Spring Boot server on localhost, but on che.stud.ntnu.no, the frontend couldn’t reach the backend. We faced unclear connection errors that could stem from routing, CORS, or port configuration issues, making debugging frustrating.

To fix this, we added environment detection in the client to automatically switch API URLs depending on where the app was running. We configured CORS in the backend to allow Che URLs, added a .env file for environment-specific settings, and updated the devfile.yaml to properly expose ports 3000 and 8080. We also implemented better error logging and fallback mechanisms to prevent crashes if the backend was unreachable.

This experience taught us that "works on my machine" is a real problem in software development,
and that testing in production-like environments early is crucial. It showed us how different cloud environments behave compared to localhost. We learned not to hardcode URLs and to rely on clear logging.

## Challenge 2: Managing Workload Distribution and Communication

Throughout the project, we struggled with evenly distributing work across team members and maintaining clear communication about task progress and workload.
While we used a issue-based workflow with GitHub, we found that the actual time required for tasks often was not accurate to our initial estimation.
Some would complete their assigned features (like expense calculation logic) much faster than expected, while others encountered unexpected complexity (such as implementing JSON persistence with proper file handling). This imbalance created situations where some team members were left waiting for dependencies, while others were overwhelmed with interconnected tasks.

We implemented several measures to improve workload management. The team held regular check-in meetings throughout each sprint, instead of limiting them to the start, to discuss progress and identify bottlenecks early. Tasks were prioritized using an "importance" label system in GitHub, with critical dependencies marked as "High Importance" to ensure other team members could continue their work.
We improved our use of the issue board by ensuring everyone updates task status promptly when starting or completing work, making it easier to see who has capacity for new tasks. Pair programming was also introduced for complex features or significant changes, such as the checkstyle fix, which helped distribute the workload.

We learned that effective software development requires continuous communication, not just initial planning. Regular status updates and to offer help are essential when working in teams. We also discovered that breaking large features into smaller, independent tasks helps prevent blocking situations and allows for a better workflow. The experience taught us to be more realistic about task estimation and to build buffer time into schedules for unexpected complexity.

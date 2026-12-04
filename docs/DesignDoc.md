---
geometry: margin=1in
---

# PROJECT Design Documentation

> _The following template provides the headings for your Design
> Documentation. As you edit each section make sure you remove these
> commentary 'blockquotes'; the lines that start with a > character
> and appear in the generated PDF in italics but do so only **after** all team members agree that the requirements for that section and current Sprint have been met. **Do not** delete future Sprint expectations._

## Team Information

- Team name: Flora & Fauna Friends
- Team members
  - Ricardo Charles
  - Anonymized
  - Anonymized
  - Anonymized
  - Anonymized

## Executive Summary

This is a summary of the project.

### Purpose

> _**[Sprint 2 & 4]** Provide a very brief statement about the project and the most
> important user group and user goals._
> \
> Sprint 2 - \

B.E.S.T. (Balancing Ecosystems, Saving Territories) is a website where a conservation organization lists the things it needs to protect ecosystems and territories, and donors fund them. Donors want to find causes and give easily. The manager wants to keep the list of needs up to date.

### Glossary and Acronyms

> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._
> \
> Sprint 2 - \
> | Term | Definition |
> |------|------------|
> | SPA | Single Page |
> | MVP | Minimum VIable Product|
> | Need | A item asking to be funded |
> | Cupboard | The list of all needs |
> | Helper | A donor |
> | Manager | The admin who edits needs |

## Requirements

This section describes the features of the application.

> _In this section you do not need to be exhaustive and list every
> story. Focus on top-level features from the Vision document and
> maybe Epics and critical Stories._

### Definition of MVP

> _**[Sprint 2 & 4]** Provide a simple description of the Minimum Viable Product._

\
Sprint 2 - \

The MVP lets users log in, where admin is the manager and anyone else is a helper. The manager can create, edit, and delete needs. Helpers can view and search needs, add them to a funding basket, and check out. Everything is saved between sessions.

Current Status (Sprint 2)
Frontend not done yet: edit, delete, basket, checkout.

### MVP Features

> _**[Sprint 4]** Provide a list of top-level Epics and/or Stories of the MVP._

### Enhancements

> _**[Sprint 4]** Describe what enhancements you have implemented for the project._

## Application Domain

This section describes the application domain.

![Domain Model](domain-model.png)

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._
> \
> Sprint 2 - \

The Manager manages the Cupboard, which holds Needs. A Need is either a Physical Need (items) or a Volunteer Need (volunteer time). Managers and Helpers are both Accounts. A Helper adds Needs to a Funding Basket, then checks out to fund them.

![Domain Model](sprint-4-domain-model.drawio.png)
\
Sprint 4 - \

The Manager manages the Cupboard, which holds Needs. A Need is a Physical Need (items), a Monetary Need (a funding amount), or a Volunteer Need (volunteer time). Managers and Helpers are both Accounts. A Helper can propose new Needs, which become Proposed Needs until they're approved. A Helper adds Needs to a Funding Basket, then checks out to fund them.

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers diagram shows a high-level view of the webapp's architecture.
**NOTE**: detailed diagrams are required in later sections of this document.

> _**[Sprint 1]** (Augment this diagram with your **own** rendition and representations of sample system classes, placing them into the appropriate Component box (blue rectangle) inside the corresponding Layer. Focus on what is currently required to support **Sprint 1 - Demo requirements**. Make sure to describe your design choices in the corresponding _**Tier Section**_ and also in the _**OO Design Principles**_ section below.)_

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application is built using the **Presentation**(frontend), **Application**(backend), **Data** tiered architecture.

The Presentation (frontend) is a client‑side SPA built with Angular, using HTML, CSS, and TypeScript to deliver the user interface and handle all user interactions.

The Application (backend) tier exposes RESTful APIs, implements business logic, and uses repositories/DAOs to interact with the underlying Data tier for persistence.

The Data contains the mechanisms responsible for storing, retrieving, and managing the application’s data using low‑level storage systems.

Both the Application and Data tiers are implemented using Java and the Spring Framework, with details of their internal components provided below.

### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.

> _For the reference below, provide an initial draft image/sketch of possible layout of a mayor page of your User Interface and a brief description of the elements it contains **[Sprint 1]**_

![First concept of a layout for a mayor page in the User Interface](draft-layout-ui.jpg)

###

> _Provide a summary of the application's user interface. Describe, from the user's perspective, the flow of the pages/navigation in the web application.
> (Add low-fidelity mockups prior to initiating your **[Sprint 2]** work so you have a good idea of the user interactions.) Eventually replace with representative screenshots of your high-fidelity results as these become available and finally include future recommendations improvement recommendations for your **[Sprint 4]** )_

### Presentation Tier

> _**[Sprint 4]** Provide a summary of the Presentation Tier UI of your architecture.
> Describe the types of components in the tier and describe their
> responsibilities. This should be a narrative description, i.e. it has
> a flow or "story line" that the reader can follow._

> _**[Sprint 4]** You must provide at least **2 sequence diagrams** as is relevant to a particular aspects
> of the design that you are describing. (**For example**, in a shopping experience application you might create a
> sequence diagram of a customer searching for an item and adding to their cart.)
> As these can span multiple tiers, be sure to include the round-trip, starting at an HTTP request from the client-side (frontend), covering steps through the server-side (backend) and reaching data storage
> to help illustrate the end-to-end flow._

> _**[Sprint 4]** To effectively illustrate the system, you should include static **class diagrams** where they are relevant to your design. Some additional guidance is provided below:_
>
> - _Class diagrams apply to the **Application** tier and more specifically within its relevant **Layers**._
> - _A single class diagram of the entire system will not be effective. You may start with one, but will need to break it down into smaller sections to account for requirements of each of the Layer's static models below._
> - _Correct labeling of relationships with proper notation for the relationship type, multiplicities, and navigation information will be important._
> - _Include other details such as attributes and method signatures that you think are needed to support the level of detail in your discussion._

### Application Tier

> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the Presentation
> Tier above._

#### API Layer

> _**[Sprint 1, 4]** Provide a summary of this architectural layer._
> \
> Sprint 1 -\
> Summary : Receives HTTP requests from the frontend, checks that they are valid, and passes them to the business layer. Also tracks what happens as requests are handled.\
> Classes :\
> Controller - Handles HTTP requests and checks that they are valid before passing them to the Service.\
> LogInterceptor - Tracking service that writes log information based on what happened during a request.

Sprint 3 -\
Summary : Adds endpoints for donating, voting on proposals, and saving per-need basket amounts.\
Classes :\
UfundController - Adds POST /ufund/{id}/donate?amount= and POST /ufund/{id}/vote?username=.\
UserController - Handles login, register, and basket requests. Adds PUT /users/{username}/basket/{needId}?amount= to save an amount and GET /users/{username}/basket/amounts to load saved amounts.\
LogInterceptor - Unchanged.

> _**[Sprint 1, 2, 3]** List the classes supporting this layer and provide a brief description of their purpose._
>
> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
>
> ![API Layer class diagram 1](api-layer.png)

#### Business Layer

> _**[Sprint 1, 4]** Provide a summary of this architectural layer._
> _**[Sprint 1, 2, 3]** List the classes supporting this layer and provide a brief description of their purpose._
> \
> Sprint 1 -\
> Summary : Holds the core logic of the application. Receives commands from the API layer and uses the persistence layer to carry them out.\
> Classes :\
> Service - Gets commands from the Controller and gives the needed commands to the repository. This is where the real work is done.\
> Needs - Entity that represents a need and provides the need information.\

Sprint 3 -\
Summary : Applies the donation and voting rules.\
Classes :\
UfundService - Adds donate (rejects amounts <= 0 and hidden or proposed needs; surplus beyond the goal is allowed) and vote (proposals only, one vote per user).\
UserService - Handles login, registration, and basket updates.\
Need - Entity for a need. Now tracks votes, voters, hidden, and proposal status.\
User - Entity for an account. The basket is stored as a Set so adding or removing one need does not reset the saved amounts.

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
>
> ![Business Layer class diagram 1, etc.](business-layer.png)

#### Persistence Layer

> _**[Sprint 1, 4]** Provide a summary of this architectural layer._
>
> _**[Sprint 1, 2, 3]** List the classes supporting this layer and provide a brief description of their purpose._
> \
> Sprint 1 -\
> Summary : Handles storage and retrieval of data. Uses an interface and a file repository to protect and hide the data.\
> Classes :\
> UfundRepository - Determines how data is allowed to be accessed by the business layer.\
> UfundFileRepository - Retrieves or changes data based on commands sent through the UfundRepository.

Sprint 3 -\
Summary : Storage moved from a JSON file to PostgreSQL using Spring Data JPA. The business layer still depends only on repository interfaces.\
Classes :\
UfundRepository / UserRepository - Interfaces that define how the business layer may access data.\
UfundDatabaseRepository / UserDatabaseRepository - Implement those interfaces by wrapping the Spring Data repositories. Deleting a need also deletes its basket entries.\
SpringDataNeedRepository / SpringDataUserRepository - Spring Data interfaces for the needs and app_user tables. SpringDataUserRepository also holds the queries that update and read basket amounts.

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
>
> ![Persistence Layer class diagram 1, etc.](persistence-layer.png)

### Data Tier

> _**[Sprint 1, 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the Presentation
> Tier above._

Sprint 1 -\
Summary : Stores the application's data in a JSON file that only the persistence layer reads from and writes to.\

## OO Design Principles

> _**[Sprint 1]** Name and describe the initial OO Principles that your team has considered in support of your design (and implementation) for this first Sprint._

Single Responsibility - All the classes have one responsibility and reason to change.
-Presentation: Angular components show the page, and Angular services call the backend.
-Application: UfundController only handles HTTP requests, and UfundService only applies business logic and logging.
-Data: UfundFileRepository is the only class that reads and writes the JSON file.

Low Coupling - The classes rely on eachother as little as possible.
-UfundService depends on the UfundRepository interface, not the file class.
-UfundController depends on UfundService, not on the repository.
-The frontend only talks to the backend through REST endpoints.

> _**[Sprint 2, 3 & 4]** Will eventually address up to **4 key OO Principles** in your final design. Follow guidance in augmenting those completed in previous Sprints as indicated to you by instructor. Be sure to include any diagrams (or clearly refer to ones elsewhere in your Tier sections above) to support your claims._

Dependency Inversion - High-level code depends on abstractions.
-Moving from the JSON file to PostgreSQL only required a new UfundRepository implementation. UfundService did not change.

Encapsulation / Information Expert - The class that owns the data enforces its rules.
-User.setBasket updates the basket in place and removes duplicates.
-Need validates itself (isInvalid / getError) before the controller accepts it.
-UfundService.vote is the only place that enforces one vote per user.

> _**[Sprint 3 & 4]** OO Design Principles should span across **all tiers.**_

## Static Code Analysis/Future Design Improvements

> _**[Sprint 4]** With the results from the Static Code Analysis exercise,
> **Identify 3-4** areas within your code that have been flagged by the Static Code
> Analysis Tool (SonarQube) and provide your analysis and recommendations.  
> Include any relevant screenshot(s) with each area._

> _**[Sprint 4]** Discuss **future** refactoring and other design improvements your team would explore if the team had additional time._

## Testing

> _This section will provide information about the testing performed
> and the results of the testing._

### Acceptance Testing

> _**[Sprint 2 & 4]** Report on the number of user stories that have passed all their
> acceptance criteria tests, the number that have some acceptance
> criteria tests failing, and the number of user stories that
> have not had any testing yet. Highlight the issues found during
> acceptance testing and if there are any concerns._

Sprint 2: 7 user stories have passed all of their acceptance criteria.

### Unit Testing and Code Coverage

> _**[Sprint 4]** Discuss your unit testing strategy. Report on the code coverage
> achieved from unit testing of the code base. Discuss the team's
> coverage targets, why you selected those values, and how well your
> code coverage met your targets._

> _**[Sprint 2, 3 & 4]** **Include images of your code coverage report.** If there are any anomalies, discuss
> those._
> ![Sprint 2 Code Coverage](Code_Coverage.png)
> The interceptor package is at 30% because we did not write tests for the logger at first. We plan to add tests for it.

![Sprint 3 Code Coverage](Code_Coverage2.png.png)

## Ongoing Rationale

> _**[Sprint 1, 2, 3 & 4]** Throughout the project, provide a time stamp **(yyyy/mm/dd): Sprint # and description** of any _**mayor**_ team decisions or design milestones/changes and corresponding justification._

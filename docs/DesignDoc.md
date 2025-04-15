---
geometry: margin=1in
---
# Help for Homeless Computer Science Students and Graduates Design Documentation

> _The following template provides the headings for your Design
> Documentation.  As you edit each section make sure you remove these
> commentary 'blockquotes'; the lines that start with a > character
> and appear in the generated PDF in italics but do so only **after** all team members agree that the requirements for that section and current Sprint have been met. **Do not** delete future Sprint expectations._

## Team Information
* Team name: 2b_or_not_2b
* Team members
  * Aidan Mayes Poduslo
  * Maximillian K. Beale
  * Spencer Griebel
  * Marvynn Talusan
  * Gurshaan Bassi

## Executive Summary

This is a summary of the project.

### Purpose
>  _**[Sprint 2 & 4]** Provide a very brief statement about the project and the most
> important user group and user goals._

The U-Fund application is a donation platform designed to support homeless CS students by allowing helpers to contribute in various ways. The system facilitates need-based donations through a structured cupboard system managed by U-Fund Managers, while helpers can search for needs and add them to their funding baskets. In these funding baskets, a helper can purchase a given quantity of need, as long as they have sufficient funds to do so. Furthermore, a user can subscribe to two types of subscriptions which reduces the user balance at a particular time interval without any user input necessary. This ensures efficient resource distribution and direct support for CS students in need.

### Glossary and Acronyms
> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._

| Term | Definition |
|------|------------|
| SPA | Single Page |
| CS    | Computer Science |
| MVP   | Minimum Viable Product |
| UI    | User Interface |
| HTML  | HyperText Markup Language |
| CSS   | Cascading Style Sheets |
| API   | Application Programming Interface |
| HTTP  | Hypertext Transfer Protocol |
| CRUD  | Create, Read, Update, Delete |
| DAO   | Data Access Object |
| OO    | Object-Oriented |
| MVVM  | Model-View-ViewModel |
| REST  | Representational State Transfer |
| OS  | Operating System |

## Requirements

This section describes the features of the application.

> _In this section you do not need to be exhaustive and list every
> story.  Focus on top-level features from the Vision document and
> maybe Epics and critical Stories._

### Definition of MVP
> _**[Sprint 2 & 4]** Provide a simple description of the Minimum Viable Product._

The U-Fund application provides basic authentication and initial functionality for helpers and U-Fund Managers.

#### **Improved Authentication and Persisting of U-Fund Info**
- A user (helper or U-Fund Manager) can log in or out to the application.  
- An U-Fund Manager logs in using the reserved username **admin**.  
- Any other username can be assumed to be for a helper.  
- **Usernames cannot be duplicated.**  
- Persisting state of **funding baskets** and **cupboard**.  

#### **Helper Functionality**
- A helper should be able to see list of needs in cupboard.  
- A helper should be able to search/filter for a needs.  
- A helper should be able to add and remove needs from their funding basket.  
- A helper should have the ability to **"checkout"** and commit to all the needs in their funding basket, which results in corresponding updates including to the cupboard.

#### **U-Fund Manager Functionality**
- An U-Fund Manager can add and remove the need data in the cupboard.  
- An U-Fund Manager should not have access to a funding basket.

#### **Team's 10% Feature Enhancement**
- Team must implement a unique feature enhancement that extends the MVP by approximately 10%.  
- This enhancement should provide additional value and be approved by the Product Owner.  

This MVP represents the completed foundation of the U-Fund system, integrating a functional front-end UI, reliable backend services, and smooth interaction between both layers.

### MVP Features
>  _**[Sprint 4]** Provide a list of top-level Epics and/or Stories of the MVP._
The U-Fund MVP consists of the following top-level Epics and associated User Stories:

#### **Epic 1: Funding Basket**
- Add Needs to Funding Basket (2)  
- Remove Needs from Funding Basket (2)  
- See Basket Contents (5)  
- See Purchase History (2)  
- Purchase Basket Contents (5)  

#### **Epic 2: Computer Lab Enhancement**
- Specialized Donation Process (8)  
- Funding Education (3)  
- Funding Computers (3)  
- Funding Upkeep (3)  

#### **Epic 3: Managing Needs**
- See Needs in Cupboard [M] (2)  
- Add Needs to Cupboard (2)  
- Remove Needs in Cupboard (2)  
- Edit Needs in Cupboard (3)  
- Searching Needs in Cupboard [M] (5)  

#### **Epic 4: Core System Functionality**
- Register Account [H] (3)
- Login [H] (8)
- Logout [H] (5)
- Login [M] (8)
- Logout [M] (5)

#### **Miscellaneous Stories**
- See Basket Contents (5)
- See Needs in Cupboard [M] (2)


### Enhancements
> _**[Sprint 4]** Describe what enhancements you have implemented for the project._

As part of our 10% enhancement requirement, we implemented two major feature additions: the **Computer Lab** and the **User Balance system**. These enhancements extend the functionality of the MVP and integrate seamlessly into the core U-Fund experience.

#### **Computer Lab**
The Computer Lab feature allows helpers to subscribe to one or both of the following options:
- **Funding Programming Lessons**
- **Upkeep of Computers**

These subscriptions automatically deduct funds over time from the user's balance and include built-in checks to ensure users have sufficient funds before processing. This feature introduces a more dynamic donation experience. 

#### **User Balance System**
Each helper has their own balance, which is used for:
- Purchasing needs from the funding basket
- Subscribing to Computer Lab services

The system supports:
- Checking a helper’s current balance
- Adding funds to the balance
- Deducting funds during transactions

Before any purchase or subscription, the system validates whether the helper has enough funds. If so, the transaction is processed and the balance is updated accordingly.

## Application Domain

This section describes the application domain.

![Domain Model](DomainModelSprint2.png)

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._

The main domain entities are the Cupboard and the Funding Basket. 

The domain model priortizes business oriented logic that differs from our actual application.
There is only one cupboard, that is managed by one manager. The helper can only see the cupboard, and cannot edit any need inside it.

The funding basket references the needs from the cupboard. Helpers can add needs to their funding basket through the cupboard. The helper can also see the status of each need in their funding basket.

Needs are the objects the cupboard and funding basket display. They have several attributes, such as name, quantity, price, status, and catagory.

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers model shows a high-level view of the webapp's architecture. 
**NOTE**: detailed diagrams are required in later sections of this document.

![The Tiers & Layers of the Architecture](Architecture_Tiers_and_Layers_Sprint3.png)

The web application, is built using the Model–View–ViewModel (MVVM) architecture pattern. 

The Model stores the application data objects including any functionality to provide persistance. 

The View is the client-side SPA built with Angular utilizing HTML, CSS and TypeScript. The ViewModel provides RESTful APIs to the client (View) as well as any logic required to manipulate the data objects from the Model.

Both the ViewModel and Model are built using Java and Spring Framework. Details of the components within these tiers are supplied below.


### Overview of User Interface

This section describes the web interface flow; this is how the user views and interacts with the web application.

> _Provide a summary of the application's user interface.  Describe, from the user's perspective, the flow of the pages/navigation in the web application.

There should exist pages for each section of our application. The Login, Cupboard, and Basket are all controllers in our backend, and these should be seperate pages in our UI. Generally, users should have buttons for each action they may be able to do. If their role allows them to do an action, but they currently cannot, these buttons should be disabled. If the role itself forbids an action, the User shouldn't be able to see the button/link. 

![Login Page Low-Fidelity Mockup](login.png)

The login should have a input field and a login button only if the User is eligible to login (is not already logged in). On the other hand, if they are logged in, the user should see just a logout button, with potentially a profile too. 

![Dashboard Low-Fidelity Mockup](dashboard.png)

The dashboard should have links to the basket, cupboard, and login page. 

![Basket Low-Fidelity Mockup](basket.png)

The basket has a list of needs displayed with ability to search and remove needs from the basket. Clicking on any need will take you to their need-details page, which is a seperate link. 

![Cupboard Low-Fidelity Mockup](cupboard.png)

The cupboard page should have a sequence of needs displayed by name only. Clicking on any of these will take you to a need-details page.

![Need-details page Low-Fidelity Mockup](need-details.png)

Since there are multiple access points for a need, the need-details page should be able to return to the previous address. 

>  (Add low-fidelity mockups prior to initiating your **[Sprint 2]**  work so you have a good idea of the user interactions.) Eventually replace with representative screen shots of your high-fidelity results as these become available and finally include future recommendations improvement recommendations for your **[Sprint 4]** )_


### View Tier
> _**[Sprint 4]** Provide a summary of the View Tier UI of your architecture.
> Describe the types of components in the tier and describe their
> responsibilities.  This should be a narrative description, i.e. it has
> a flow or "story line" that the reader can follow._

> _**[Sprint 4]** You must  provide at least **2 sequence diagrams** as is relevant to a particular aspects 
> of the design that you are describing.  (**For example**, in a shopping experience application you might create a 
> sequence diagram of a customer searching for an item and adding to their cart.)
> As these can span multiple tiers, be sure to include an relevant HTTP requests from the client-side to the server-side 
> to help illustrate the end-to-end flow._

> _**[Sprint 4]** To adequately show your system, you will need to present the **class diagrams** where relevant in your design. Some additional tips:_
 >* _Class diagrams only apply to the **ViewModel** and **Model** Tier_
>* _A single class diagram of the entire system will not be effective. You may start with one, but will be need to break it down into smaller sections to account for requirements of each of the Tier static models below._
 >* _Correct labeling of relationships with proper notation for the relationship type, multiplicities, and navigation information will be important._
 >* _Include other details such as attributes and method signatures that you think are needed to support the level of detail in your discussion._

### ViewModel Tier
- NeedController.java: This class is a RestController class responsible for accepting and processing API requests from users. It will accept data, prepare it for use, and send it to the correct function elsewhere. The result of this function is then transformed and sent back to the user.
- BasketController.java: This class is a RestController class that handles the operations on the Funding Basket.
- UserController.java: This class is a RestController class that handles the operations on the Users, being to login and logout. It also hndles operations from the SubscriptionService, which involve subscribing and unsubscribing from the two subscriptions avaliable.
- UserService.java: This class works with the UserController to store the User information into the session.
- SubscriptionService.java: This class works with the UserController to check and set User's subscription status. It also handles the deduction of User balance, as well as the scheduled deduction based on a set time frame.
> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the View
> Tier above._

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
>

### Model Tier
- Need.java: This is the class representation of a need object. We use it to store and pass a need between different classes.
- Receiver.java: This is the class representation of a receiver object. In future sprints, we will use it to store and pass a receiver between different classes.
- Cupboard.java: This is the class representation of a Cupboard object. It is mainly used to store the full list of needs and will be used more heavily in future sprints.
- Basket.java: This is the class representation of our Funding Basket. It stores a special grouping of needs from the Cupboard chosen by a Helper.
- User.java: This is the class representation of our User object. This stores the user's id, username, and role.
- NeedDAO.java: This class handles interactions with our file storage system. It is responsible for simple CRUD operations and is used in our NeedController class on the Needs.txt file.
- BasketDAO.java: This class handles interactions with our file storage system. It writes and reads from the Baskets.txt file to carry out operations given by the BasketController.
- UserDAO.java: This class handles interactions with our file storage system. It writes and reads from the Users.txt file to carry out operations given by the UserController.

> _**[Sprint 2, 3 & 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the View
> Tier above._

Our Need is the fundamental of our project. Note that the Basket and Cupboard can exist without having any needs. Nonetheless, both the Basket and Cupboard hold a list of needs in some way. The cupboard directly holds the needs, while the basket holds needIds that direct to a specific need. This used to keep updates easy when a need in a funding basket is updated by a manager, as the id stays the same always. All of these can exist without the other. Therefore, we only use simple associations.

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
>

![Replace with your Model Tier class diagram 1, etc.](ClassModelDiagramS3.png)

## OO Design Principles

Our group is considering several OO Principles in our design and implementation of Sprint 1.
Firstly, Single Responsibility, where each class has a single responsibility so we can easily understand what each class does. This is implemented in our Models the most, where each Model (Need.java, Cupboard.java, etc.) focuses on the properties/methods of each only. Also, our NeedController is just for processing API requests and responses. Similarly, the NeedDAO class handles processing the request details through file operations. Because of this, we can tests both ends of our API individually.

Secondly, we are considering inplementing further Pure Fabrication during our Sprint 2. This allows for setting a Pure Fabrication class that carries no data and only methods, while another class holds solely the data. This could be injected into the Fabrication class. Currently, for ease of use, our Model classes hold both the data and the functions used on them. In Sprint 2, we want to split this up into the Model classes holding the data, then Service classes for each that hold their respective functionalities. To prepare for this design, we have been careful in our handling of the Sprint 1 Model Classes, allowing room for this split by not keeping as few dependencies as possible on the current structure of these classes. 

This would also support use of Dependency Injection, where high and low level modules depend on abstractions. Our Service calls on the Needs, for instance, could inject using a parameter object holding the need data. Currently, our NeedDAO and NeedController do not hold the Need or Cupboard data, allowing us to have some Pure Fabrication still. 

Finally, our Controller is another important principle have worked to implement. It sets coordination between UI the Model to a controller. Here, our NeedController class handles this role. This allows us to have smaller, and easier to understand files. It also gives our system a easy to follow architecture.  

> _**[Sprint 2, 3 & 4]** Will eventually address upto **4 key OO Principles** in your final design. Follow guidance in augmenting those completed in previous Sprints as indicated to you by instructor. Be sure to include any diagrams (or clearly refer to ones elsewhere in your Tier sections above) to support your claims._

**Single Responsibility**

Single responsibility is one of the fundamental principles of Object-Oriented Design that says each class should have only one distinct purpose. The focus on the single responsibility ensures that each class should encapsulate a distinct functionality, and thus the code becomes more readable, maintainable, and extensible. In our project, this principle is first demonstrated in our Models, where each class, such as Need.java or Cupboard.java, is concerned with handling its own behaviors and attributes without being intermingled with unrelated concerns.

The design of our NeedController also demonstrates the Single Responsibility Principle. By confining its responsibility to handling API requests and organizing responses, the controller avoids the problems of mixed responsibilities. This tight boundary guarantees that the NeedController doesn't mix business logic or data persistence, leaving them to dedicated service or DAO classes. Not only does the separation of duties make testing easier by allowing us to test controllers independently, but it also makes our API interactions straightforward and simple to maintain.

Similarly, our Data Access Object (DAO) classes also adhere to this principle rigidly. For instance, the NeedDAO solely handles file operations for persisting need data. With file input/output logic encapsulated in a separate DAO of its own, we can replace or modify our persistence mechanism without the need to alter the logic within our Models or Controllers. This decoupling minimizes side effects during modification and enhances overall system robustness by preventing unexpected interactions among the various parts of our application.

The Angular framework also promotes the separation of concerns, dividing the application into definitive, manageable segments. The user interface in Angular consists of components that handle presentation and view logic, while services wrap business rules and data interactions. Angular modules provide organized structures, grouping related components, services, and other features together. This pattern not only encourages developers to separate concerns, echoing the Single Responsibility Principle, but also aids in maintaining a maintainable and scalable codebase as the application grows.

**Controller:**

A controller class is a key part of the Model View Controller (MVC) architecture. The three parts of this architecture all serve distinct functions in the application. The model classes serve to store information and maintain persistence so that changes are stored between sessions. The view classes are used to display prepared information to users. They provide the front end view of the application. The Controller classes are used to handle backend logic for the application. This involves things like processing information, complex backend functions, and preparing data to be displayed by the view classes.

Controller classes are used extensively in our api backend and serve as the layer between the front end and the backend model layer. In sprint 1 we implemented just the NeedController, but with sprint 2 we had to add more controllers to reflect the more complicated nature of the application. We added the UserController and BasketController classes which control functions related to user authentication/authorization and funding basket management respectively. We also used the controller principle somewhat when designing the front end for the application. 

In our API backend, the controllers we have created exist between the model and view tier. Our front end Angular application sends requests to the controller, and the controller calls other functions based on the input to interact with the models. For example, for our entire login process, we use the controller principle heavily. When a user submits their login credentials through the Angular front end, the request is sent to the UserController in our backend. The UserController acts as an intermediary, validating the incoming request and forwarding the information to the appropriate service class. This separation of concerns allows the controller to focus solely on managing incoming requests and responses while offloading business logic to the service layer.

Once the service layer completes the authentication process, it returns the result to the UserController. Depending on the outcome, the controller prepares an appropriate HTTP response to send back to the Angular front end. If authentication is successful, the UserController will handle session storage and return a success message. This structured flow ensures that each layer (controller, service, and DAO) performs a distinct role, enhancing the clarity and scalability of the codebase.

The use of the controller principle in our login process exemplifies the broader application of the Model-View-Controller (MVC) architecture throughout our system. It allows us to manage complexity by dividing responsibilities across clearly defined layers. This approach not only makes the code easier to understand and maintain but also facilitates future enhancements such as multi-factor authentication or improved logging and monitoring. Each component—controller, service, and DAO—works together to deliver a robust and modular user authentication system.


**Pure Fabrication:**

Pure Fabrication is setting responsibilities to an entity outside of the business domain. This is achieved in all tiers of our application through the service classes in the UI and the DAO classes in the API. 

In our User Interface, we have classes purely dedicated to the details of a singular object, similar to the object classes in our backend. These would be the interfaces basket.ts, login.ts, and need.ts. All three of these files tell the attributes of what an “object” of that type would have – they repeat the attributes given in the .java class files. These ‘data’ classes are used when communicating with our backend. If our backend returns a Need object, we can use our Need interface to keep that object consistent. Also in our User Interface, we have dedicated Service classes that exclusively handle the communication between the UI’s requests to the backend. These files in our front-end are not a concept in our problem domain. The responsibilities of these services are strongly related to themselves, being calls to their respective controller (login.service has UserController, etc). This allows the components to have the sole responsibility of displaying the data from service calls. This was all added in our Sprint 2. This is because Sprint 1 did not have an UI. 

Another example of Pure Fabrication being used would be in our NeedDAO, BasketDAO, and UserDAO classes. These are all Pure Fabrication classes, where they carry no data at all. They instead have the purpose of saving their respective objects to files within our system. This allows our data classes, Need, Basket, User, all be data storing objects. This keeps almost all of the logic out of these data classes. The BasketDAO, Basket, UserDAO, and User were all added in Sprint 2 to help develop this Object Oriented Principle. Finally, the UserService class also serves as Pure Fabrication, as it is not a concept in our problem domain that enables the rest of the User suite to act easier. 	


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

In Sprint 2: 14 stories from Sprint 2 and 6 user stories from sprint 2 had all their acceptance criteria passed.
So far, all User stories that were tested had all of their acceptance criteria pass at the time of the test. 
This is likely because our development team had done basic testing (not by the acceptance criteria) during development
For Sprint 2, 4 user stories had no testing yet. 
Some concerns with acceptance testing would be not testing enough; Potentially also during development for Sprint 3 instead of
all at once for Sprint 2. In addition, testing after a new merge would be helpful in case a new merge breaks the old feature. 

### Unit Testing and Code Coverage
> _**[Sprint 4]** Discuss your unit testing strategy. Report on the code coverage
> achieved from unit testing of the code base. Discuss the team's
> coverage targets, why you selected those values, and how well your
> code coverage met your targets._

>_**[Sprint 2, 3 & 4]** **Include images of your code coverage report.** If there are any anomalies, discuss
> those._

![Overview Of All Tests](Ufund-API-Tests.PNG)
![DAO Tests](Ufund-DAO-Tests.PNG)
![API Tests](Ufund-Controller-Tests.PNG)
![Service Tests](Ufund-Service-Tests.PNG)
![Model Tests](Ufund-Models-Tests.PNG)

## Ongoing Rationale
>_**[Sprint 1, 2, 3 & 4]** Throughout the project, provide a time stamp **(yyyy/mm/dd): Sprint # and description** of any _**major**_ team decisions or design milestones/changes and corresponding justification._

**(2025/02/14): Sprint 1: Delay of Service Classes.** This first big decision would be to delay the implementaion of any Service type classes that hold functionality for our Model Classes until Sprint 2's development. This was done to make the Sprint 1 architecture easier to understand and easier to implement.

**(2025/02/18): Sprint 1: Completion of Sprint 1.** This first milestone marks the end of Sprint 1. This is a major milestone: Our architecture is mostly complete, our Controller and DAO are in forms working for Sprint 1 Requirements and easily scalable for Sprint 2, and we produced a demo showcasing the features at this point. 

**(2025/03/15): Sprint 2: Addition of IDs to Need Class.** This decision was to add IDs to the Need model.This made it easier to store just an array of Need IDs in a user's funding basket. It also made it easier to check for duplicate and deleted needs when modifying or deleting needs. This change involved changes to the Need DAO, Controller, and Model classes.

**(2025/03/18): Sprint 2: Completion of MVP Features and Backend Development.**  
Sprint 2 focused on implementing key functionalities from the MVP. The **Funding Basket feature** was completed, including its **Controller, Model, and DAO**. Additionally, the **UI and login functionality** were developed to allow user authentication and interaction with the system. These features ensure that helpers can search for needs and manage their funding baskets, while U-Fund Managers can add new needs to the cupboard.

**(2025/03/31): Sprint 3: Completion of Purchasing Functionality**
The backend and UI were completed on this date. The website now contains the ability to purchase a need from the basket, along with all the necessary checks. The purchases of needs are also recorded and displayed in the "purchase history" section. We decided to limit the display to the most recent 10 purchases.    

**(2025/04/07): Sprint 3: Completion of Subscription Functionality** 
The backend and UI of the subscription functionality were connected on this day. We had to change the controller function returns from a body to booleans due to issues incorperating it into UI. Correspondigly, unit test for those controller functions had to be changed. 

**(2025/04/07): Sprint 3: Completion of User Interface**  
The user interface of the project was completed on this date. The website now has functionality to further optimize user interaction. There is CSS present on all pages of the website, and some user run-paths have been optimized, such as when you login you are redirected to the dashboard. 

**(2025/04/08): Sprint 3: Completion of Sprint 3**

In Sprint 3, we finished implementation of login/logout features with unique usernames and role-based access (admin for U-Fund Managers, others as helpers). We completed persistence for Funding Basket and Cupboard data. Helpers can now view, search, and manage needs, and checkout to fund them. U-Fund Managers can add, edit, and remove needs from the cupboard.

Finally, Sprint 3 involved the completion of our 10% feature enhancements:
- Computer Lab
- User Balance


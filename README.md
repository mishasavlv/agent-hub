# Agent Hub
*Skills Used:* **Docker, DevOps/Cloud Deployment, Java Spring Boot, API, Docker, PostgreSQL, Configuration Management (Linux), Shell Scripts, Cron, API Integration, Technical Ticketing**

<u>Pain Points:</u> 
* Home service contractors want automated customer interactions as they do not much time to respond to homeowner chats.
* Home service contractors want new channels besides web chat to interact with homeowners, on an innovative platform.

<u>Solution:</u> 

A next generation customer interaction platform called **Agent Hub**. Contractors will be able to interact with homeowners using human or AI agents on Web, SMS, and Phone channels.

Agent Hub will be implemented using the self-hosted multi-tenant chat platform Chatwoot.

### <u>Folder Directory:</u>

* **Docker Container Modifications**  
    *Skills Used:* **Docker, DevOps/Cloud Deployment**  
    * Self hosted Chatwoot, a multi container Docker application, on a server node.
    * Overrode and added config, media, and code files into containers to implement source code mods into Chatwoot 
    * Source code mods included custom branding, custom email templates, limiting tenant functionality, chat widget behavior, and more.
    * Added Docker container for Java Spring Boot middleware.  

* **Middleware + Dockerfile**  
    *Skills Used:* **Java Spring Boot, API, Docker, PostgreSQL**  
    * Created Java Spring Boot middleware to work with Agent Hub. Middleware features:
    * Onboarding endpoint which takes contractor info and onboards to Agent Hub via API calls to Chatwoot.
    * Connection to Postgres database. For every new contractor onboarded or conversation started in Agent Hub, data is recorded in the DB and cached in the middleware.
    * Webhook adapter which receives Webhook calls from Chatwoot, reformats/pulls extra data from the DB, and then sends that data in an API call to ServiceWhale's core system.
    * Getter endpoints for data in the Postgres database (e.g. GET contractor's current Agent Hub setup).
    * Dockerfile to compile middleware into a Docker image.  

* **Postgres Database**  
    *Skills Used:* **PostgreSQL**  
    * Modified Chatwoot's Postgres database by creating a new schema and role for Agent Hub.
    * Created new tables and constraints to hold data about each contractor using Agent Hub and each conversation started using Agent Hub.  
    * Information held in tables includes contractor contact info, contractor ID, datetime of onboarding or conversation, homeowner contact info, channel of origin, etc.  

* **System Migration Instructions**  
    *Skills Used:* **Configuration Management (Linux), Docker, DevOps/Cloud Deployment**  
    * Created detailed instructions for migrating Agent Hub from Development Node to Staging or Production Node.
    * Instructions include installing and running shell scripts, setting environment variables, creating a cron job, and more.  

* **Shell Scripts**  
    *Skills Used:* **Shell Scripts, Cron, DevOps/Cloud Deployment**  
    * Created a shell script which installs all other scripts into PATH after setting Bash environment variables based on command-line arguments.
    * Created shell scripts to migrate Agent Hub from Development node to Staging or Production node via either a fresh install or update (preserving important data like Chatwoot version and configurations while disregarding test-specific data).
    * Created a script to backup Agent Hub's postgres database to Bitbucket, using reading environment variables to use the correct branch.
    * Created a script to dump roles and configurations from Agent Hub's postgres database on demand.  

* **Technical PowerPoints**  
    *Skills Used:* **API Integration**  
    * Created a deeply technical presentation about project scope for all current and future milestones of Agent Hub.
    * Engineered complex, functional integrations between LLMs, two server nodes, and multiple external systems and produced technical diagrams showcasing the integrations.
    * Planned a complex integration between Agent Hub and a core system using API and front-end tools.
    * Made a presentation about this integration with field-level coverage of every API call for other team members.  

* **YouTrack Tickets**  
    *Skills Used:* **Technical Ticketing**  
    * Wrote tickets detailing technical changes required for integration between Agent Hub and the company's core system.
    * Delegated technical tasks to other team members.  

Student Affairs Management System (CTSV)
A web application supporting the Office of Student Affairs in managing student records, accounts, and academic/administrative workflows.
II. Tech Stack
- Backend: Java, Spring Boot 3, Spring Security 6, Hibernate/JPA, JWT
- Frontend: Vue 3, PrimeVue, Axios
- Database: MySQL
III. Key Features
- Login and role-based access control (RBAC) using JWT
- Student profile management (create, edit, search, upload photos/supporting documents)
- Account locking/unlocking according to business workflows
- Intuitive admin dashboard
Personal Role (Full-stack Developer)
In this team project, I directly designed and implemented end-to-end (**Frontend – Backend – Database**) solutions for 5 core business modules:
1. Owned Modules
- Announcement Management: Create, edit, delete, categorize, and publish announcements to students or target groups
- Event Management: CRUD operations for events, tracking schedules, locations, participation counts, and event statuses
- Student Management: Manage student records, search, filter by criteria, update information, and manage account/profile statuses
- Administrative Procedure Management: Receive requests, track processing workflows, update approval/rejection statuses, and add review notes
- Excel List Export Management: Export filtered lists (students, events, administrative procedures, etc.) to `.xlsx` files based on active filters
2. Technical Scope
- Frontend (Vue 3):
  - Built admin interfaces (data tables, create/edit forms, detail modals, filters, search, pagination) using Vue 3 (Composition API) and PrimeVue
  - Integrated asynchronous APIs via Axios, handled client-side input validation, error/success notifications, and file downloads from blob responses
- Backend (Spring Boot 3):
  - Designed RESTful APIs for all 5 modules following a layered architecture (`Controller -> Service -> Repository`)
  - Implemented business logic, data validation, pagination/dynamic filtering, and `.xlsx` export streams
  - Enforced role-based authorization and endpoint security
- Database (MySQL):
  - Designed tables, primary/foreign keys, relationships, and integrity constraints for announcements, events, students, and administrative procedures
  - Optimized multi-criteria search, filtering, and aggregation queries for UI display and Excel reporting
Local Setup Guide
1. Clone the repository: `git clone https://github.com/nguyenvantam27012004-rgb/ctsv_management_systems.git`
2. Import the sample SQL database (if available) and update database connection settings in the configuration file
3. Run the Backend (Spring Boot) and Frontend (Vue 3)

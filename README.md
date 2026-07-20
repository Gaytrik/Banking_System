# Loan Origination System (LOS)

An enterprise-style BFSI web application demonstrating JSP/Servlets, Bootstrap +
jQuery frontend, EJB business logic, JDBC with connection pooling, and
multi-server deployment (Tomcat, JBoss/WildFly, WebLogic).

## 1. Project Structure

```
LoanOriginationSystem/
├── pom.xml                          # Parent Maven POM (aggregator)
├── los-common/                      # DTOs + shared utilities (JAR)
│   └── src/main/java/com/los/common/
│       ├── dto/                     # CustomerDTO, LoanApplicationDTO, LoanProductDTO, UserDTO
│       └── util/PasswordUtil.java   # BCrypt hashing
├── los-dao/                         # JDBC Data Access Layer (JAR)
│   └── src/main/java/com/los/dao/
│       ├── DBConnectionUtil.java    # JNDI pooled DataSource lookup
│       ├── DevConnectionFallback.java
│       ├── UserDAO.java
│       ├── CustomerDAO.java
│       ├── LoanProductDAO.java
│       └── LoanApplicationDAO.java
├── los-ejb/                         # EJB Business Logic Layer (EJB-JAR)
│   └── src/main/java/com/los/ejb/
│       ├── InterestCalculatorBean.java / Local.java   # EMI formula
│       ├── LoanEligibilityBean.java / Local.java      # Eligibility rules
│       └── ApprovalWorkflowBean.java / Local.java     # Status workflow (transactional)
├── los-web/                         # Servlets + JSP (WAR)
│   └── src/main/
│       ├── java/com/los/servlet/    # Login, Register, LoanApplication, Dashboard, Admin*, Search
│       ├── java/com/los/filter/AuthFilter.java
│       ├── resources/log4j2.xml
│       └── webapp/
│           ├── WEB-INF/web.xml
│           ├── META-INF/context.xml # Tomcat pool config
│           ├── login.jsp, register.jsp, customerDashboard.jsp, loanApplicationForm.jsp, error.jsp
│           └── admin/dashboard.jsp, applications.jsp, products.jsp
└── database/schema.sql              # Full DDL + seed data
```

## 2. Prerequisites

- JDK 11+
- Maven 3.8+
- MySQL 8.x
- One or more of: Apache Tomcat 9/10, JBoss/WildFly 26+, Oracle WebLogic 14c

## 3. Database Setup

```bash
mysql -u root -p < database/schema.sql
```

Then create the app's DB user (adjust password):
```sql
CREATE USER 'los_user'@'%' IDENTIFIED BY 'los_password';
GRANT ALL PRIVILEGES ON los_db.* TO 'los_user'@'%';
FLUSH PRIVILEGES;
```

**Important:** the seeded `admin` row in `schema.sql` has a placeholder password
hash. Generate a real one before first login:
```java
System.out.println(PasswordUtil.hash("Admin@123"));
```
Then `UPDATE users SET password_hash='<generated-hash>' WHERE username='admin';`

## 4. Build

From the project root:
```bash
mvn clean install
```
This builds all four modules in order (common → dao → ejb → web) and produces:
- `los-ejb/target/los-ejb.jar`
- `los-web/target/los-web.war`

## 5. Deployment

### A. Apache Tomcat (WAR only — no native EJB container)

Tomcat doesn't run EJB containers, so `@EJB` injection is skipped; the
servlets fall back to `new XxxBean()` (see `init()` methods in
`LoanApplicationServlet` / `AdminApplicationServlet`) — the beans are plain
POJOs underneath, so this works identically.

1. Edit `los-web/src/main/webapp/META-INF/context.xml` with your DB credentials
   (already bundled with the WAR — Tomcat auto-loads it).
2. Deploy:
   ```bash
   cp los-web/target/los-web.war $CATALINA_HOME/webapps/
   $CATALINA_HOME/bin/startup.sh
   ```
3. Visit `http://localhost:8080/los-web/login.jsp`

### B. JBoss / WildFly (full EAR — real EJB container)

1. Create a datasource in `standalone.xml` (or via CLI):
   ```
   /subsystem=datasources/data-source=LosDS:add(
     jndi-name=java:/LosDS,
     driver-name=mysql,
     connection-url=jdbc:mysql://localhost:3306/los_db,
     user-name=los_user, password=los_password,
     min-pool-size=5, max-pool-size=30)
   ```
2. Update `DBConnectionUtil.JNDI_NAME` to `java:/LosDS` (or add a
   `resource-env-ref` mapping in `web.xml` — see comments in that file).
3. Package an EAR (add a `los-ear` module with `application.xml` referencing
   `los-web.war` + `los-ejb.jar`), or deploy `los-ejb.jar` and `los-web.war`
   separately to `$JBOSS_HOME/standalone/deployments/`.
4. `@EJB` injection now resolves to real managed beans automatically.

### C. Oracle WebLogic

1. Admin Console → Services → Data Sources → New → Generic Data Source.
   JNDI name: `jdbc/LosDB`, matching `res-ref-name` in `web.xml`.
2. Set connection pool min/max/initial capacity in the same wizard
   (this **is** WebLogic's connection pooling — no extra code needed).
3. Package the EAR (`los-ejb.jar` + `los-web.war` + `application.xml`) and
   deploy via Console → Deployments → Install, targeting your managed server.

## 6. Key Design Notes

- **MVC + layered architecture**: Servlet (controller) → EJB (business rules)
  → DAO (persistence) → JDBC pooled DataSource. JSPs use JSTL only — no
  scriptlets in business logic.
- **Connection pooling**: never opened via raw `DriverManager` in production
  paths; `DBConnectionUtil` always resolves a JNDI `DataSource` first.
- **Transactions**: `ApprovalWorkflowBean` is annotated
  `@TransactionAttribute(REQUIRED)` so an approve/reject status update is
  atomic under a real EJB container.
- **Security**: BCrypt password hashing, `PreparedStatement` everywhere (no
  SQL injection surface), `AuthFilter` for session + role enforcement,
  30-minute session timeout.
- **Logging**: Log4j2, rolling file appender under `logs/los-application.log`.
- **Portability**: the same `los-web.war` (+ optional `los-ejb.jar`) deploys
  unmodified across all three servers — only the datasource JNDI binding
  changes per environment, which is exactly the "showcase portability"
  objective of this project.

## 8. Newly Completed Features

- **Customer CRUD (Admin)**: `AdminCustomerServlet` + `admin/customers.jsp` — search,
  paginate, edit, and delete customer records (income/credit score editable here,
  which is what loan eligibility checks against).
- **Repayment Schedule**: `RepaymentScheduleDAO.generateSchedule()` is called
  automatically inside `ApprovalWorkflowBean.approve()` — the moment a loan
  flips to `APPROVED`, one row per month is inserted into `repayment_schedule`.
  Customers view it via `/loan/schedule?applicationId=<id>` (a "View Schedule"
  button appears on the dashboard for approved loans).
- **los-ear module**: packages `los-web.war` + `los-ejb.jar` into a single
  `los-ear.ear` for JBoss/WildFly or WebLogic (see Section 5B/5C above). Not
  needed for a Tomcat-only deployment — Tomcat keeps using `los-web.war` directly.

## 9. Quick Test Flow (end-to-end)

1. Register a customer, then update their `annual_income` / `credit_score` via
   Admin → Manage Customers (needed for eligibility — defaults are 0 / 700).
2. Log in as that customer, apply for a loan (e.g. Personal Loan, ₹300000, 36 months).
3. Log in as admin, go to Manage Applications, click "Move to Review", then "Approve".
4. Log back in as the customer — the dashboard now shows a "View Schedule" button
   with the full month-by-month EMI breakdown.


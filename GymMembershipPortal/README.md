# 🏋️ Gym Membership Portal

A Spring Boot REST API for managing gym memberships with full **subscription lifecycle** management and automated **expiry alerts**.

---

## 📦 Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Data JPA
- H2 In-Memory Database (swap with MySQL/PostgreSQL for production)
- Spring Mail (SMTP for expiry alerts)
- Lombok
- Maven

---

## 🚀 Features

### 👤 Member Management
- Register, update, delete gym members
- Filter by status (ACTIVE, EXPIRED, INACTIVE, SUSPENDED)

### 📋 Membership Plans
- Create plans: Monthly, Quarterly, Half-Yearly, Annual
- Configure price, duration, and included features (PT, pool, group classes)

### 🔄 Subscription Lifecycle
- Assign plans to members
- Track subscription start/end dates
- Renew subscriptions
- Auto-expire subscriptions on end date

### 🔔 Expiry Alerts (Scheduled)
- Automatic email alerts sent at:
  - 7 days before expiry
  - 3 days before expiry
  - 1 day before expiry
  - On expiry date
- Manual trigger endpoint for testing

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/gym/
│   │   ├── GymMembershipPortalApplication.java
│   │   ├── model/
│   │   │   ├── Member.java
│   │   │   ├── MembershipPlan.java
│   │   │   ├── Subscription.java
│   │   │   └── ExpiryAlert.java
│   │   ├── repository/
│   │   │   ├── MemberRepository.java
│   │   │   ├── MembershipPlanRepository.java
│   │   │   ├── SubscriptionRepository.java
│   │   │   └── ExpiryAlertRepository.java
│   │   ├── service/
│   │   │   ├── MemberService.java
│   │   │   ├── MembershipPlanService.java
│   │   │   └── ExpiryAlertService.java
│   │   ├── controller/
│   │   │   ├── MemberController.java
│   │   │   ├── MembershipPlanController.java
│   │   │   └── AlertController.java
│   │   └── util/
│   │       ├── GlobalExceptionHandler.java
│   │       └── DataInitializer.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/gym/
        └── GymMembershipPortalApplicationTests.java
```

---

## ⚙️ Setup & Run

### 1. Prerequisites
- Java 17+
- Maven 3.8+

### 2. Clone the repo
```bash
git clone https://github.com/YOUR_USERNAME/GymMembershipPortal.git
cd GymMembershipPortal
```

### 3. Configure Email (optional for alerts)
Edit `src/main/resources/application.properties`:
```properties
spring.mail.username=your_email@gmail.com
spring.mail.password=your_app_password
```

### 4. Run the application
```bash
mvn spring-boot:run
```

The app will start at **http://localhost:8080**

### 5. Access H2 Console
Visit: http://localhost:8080/h2-console  
JDBC URL: `jdbc:h2:mem:gymdb`

---

## 🔗 API Endpoints

### Members
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/members` | Register member |
| GET | `/api/members` | Get all members |
| GET | `/api/members/{id}` | Get by ID |
| PUT | `/api/members/{id}` | Update member |
| DELETE | `/api/members/{id}` | Delete member |
| POST | `/api/members/{id}/assign-plan/{planId}` | Assign plan |
| POST | `/api/members/{id}/renew` | Renew subscription |
| GET | `/api/members/expiring?days=7` | Expiring soon |
| GET | `/api/members/expired` | All expired |

### Plans
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/plans` | Create plan |
| GET | `/api/plans` | Get all plans |
| PUT | `/api/plans/{id}` | Update plan |
| DELETE | `/api/plans/{id}` | Delete plan |

### Alerts
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/alerts` | All alerts |
| GET | `/api/alerts/member/{id}` | Member alerts |
| POST | `/api/alerts/trigger` | Trigger alert check |

---

## 🧪 Sample API Calls

**Create a Member:**
```json
POST /api/members
{
  "name": "Amit Kumar",
  "email": "amit@example.com",
  "phone": "9876543210"
}
```

**Assign a Plan:**
```
POST /api/members/1/assign-plan/2
```

**Trigger Expiry Alerts:**
```
POST /api/alerts/trigger
```

---

## 📄 License
MIT

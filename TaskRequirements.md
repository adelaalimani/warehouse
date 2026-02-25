
## Application Overview

The Warehouse Management System supports inventory and order management with role-based access control.

The system includes three user roles:

- **CLIENT**
- **WAREHOUSE_MANAGER**
- **SYSTEM_ADMIN**

Authentication is implemented using JWT-based security.


## Functional Requirements

### CLIENT Capabilities

- Create new orders.
- Modify orders when status is **CREATED** or **DECLINED**:
  - Add items
  - Remove items
  - Update item quantities
- Submit orders (status becomes **AWAITING_APPROVAL**).
- Cancel orders (if not **FULFILLED**, **UNDER_DELIVERY**, or **CANCELED**).
- View and filter personal orders by status.

#### Order Status Lifecycle

An order may have the following statuses:

- CREATED
- AWAITING_APPROVAL
- APPROVED
- DECLINED
- UNDER_DELIVERY
- FULFILLED
- CANCELED

---

### WAREHOUSE_MANAGER Capabilities

- View all orders (sorted by submission date, newest first).
- Filter orders by status.
- View detailed order information.
- Approve or decline orders awaiting approval.
  - A decline reason may be provided.
- Manage inventory items (CRUD operations).
- Manage trucks (CRUD operations).

#### Delivery Scheduling Rules

- Deliveries are completed within one day.
- Manager selects:
  - Delivery date
  - One or more trucks
- Constraints:
  - A truck can complete only one delivery per day.
  - Each truck has limited container volume.
  - Deliveries cannot be scheduled on weekends.
  - Scheduling period is defined by the admin (maximum 30 days).
- When delivery is scheduled:
  - Status changes to **UNDER_DELIVERY**
  - Inventory quantities are updated.
- A daily cron job updates orders to **FULFILLED** when the delivery date is reached.

---

### SYSTEM_ADMIN Capabilities

- Manage users (CRUD operations).

---

## Domain Models

### Order

- Order Number (auto-generated)
- Submitted Date
- Status
- Items:
  - Item
  - Requested Quantity
- Deadline Date

### Truck

- Chassis Number (unique)
- License Plate (unique)
- Container Volume

### Inventory Item

- Item Name
- Quantity
- Unit Price
- Package Volume

---

## Additional Notes

- Layered architecture (Controller → Service → Repository).
- Role-based endpoint authorization.
- If no UI is implemented, Postman collections are provided for testing.
- Bonus feature: Password reset functionality.
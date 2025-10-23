# 🗄️ Database Setup Instructions

## Option 1: Automatic Creation (Hibernate)

The Spring Boot application will automatically create tables when it starts if you have the correct Supabase connection configured.

**Requirements:**
1. Valid Supabase connection in `application.properties`
2. Set `spring.jpa.hibernate.ddl-auto=create` or `update`
3. Start the application: `mvn spring-boot:run`

---

## Option 2: Manual Creation (Supabase SQL Editor)

If automatic creation doesn't work or you prefer manual setup:

### Step 1: Go to Supabase SQL Editor

1. Login to [Supabase Dashboard](https://supabase.com/dashboard)
2. Select your project: `ujxwaisatoycvroccghw`
3. Click on **SQL Editor** in the left sidebar
4. Click **New Query**

### Step 2: Run the SQL Script

1. Open the file: `database/create_tables.sql`
2. Copy ALL the SQL code
3. Paste it into the Supabase SQL Editor
4. Click **Run** or press `Ctrl + Enter`

### Step 3: Verify Tables Created

Run this query to check:
```sql
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_type = 'BASE TABLE'
ORDER BY table_name;
```

You should see:
- ✅ feedback
- ✅ parking_areas
- ✅ parking_slots
- ✅ reservations

### Step 4: Check Initial Data

```sql
-- Check parking areas
SELECT * FROM parking_areas;

-- Check parking slots count
SELECT area_code, COUNT(*) as total_slots, status
FROM parking_slots
GROUP BY area_code, status
ORDER BY area_code;
```

Expected results:
- **Car Zone Alpha (A)**: 80 available slots
- **Bike Zone Beta (B)**: 70 available slots
- **Mixed Zone Gamma (C)**: 50 available slots

---

## 🔧 Troubleshooting

### Issue: Tables not created automatically

**Solution 1:** Check `application.properties`
```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

**Solution 2:** Use manual SQL script (Option 2 above)

### Issue: Permission denied

**Solution:** Ensure you're using the correct Supabase credentials with proper permissions.

### Issue: Connection timeout

**Solution:** 
1. Check your internet connection
2. Verify Supabase project is active
3. Update the connection URL with correct host

---

## 📊 Database Schema Overview

### Tables Created:

1. **parking_areas**
   - Stores parking zone information
   - Fields: id, area_code, name, capacity, type, available_slots, active

2. **parking_slots**
   - Individual parking spots
   - Fields: id, area_code, slot_number, status, current_reservation_id

3. **reservations**
   - Booking records
   - Fields: id, user_id, area_code, slot_number, vehicle_reg, vehicle_type, start_at, end_at, qr_id, status, entered_at, exited_at, fine_amount, created_at

4. **feedback**
   - User ratings and comments
   - Fields: id, user_id, rating, comment, created_at

### Indexes for Performance:
- Indexes on frequently queried columns
- Ensures fast lookups for reservations, slots, and feedback

---

## 🚀 Next Steps

After tables are created:

1. **Start the backend:**
   ```bash
   mvn spring-boot:run
   ```

2. **Initialize areas (if using Java):**
   ```bash
   curl -X POST http://localhost:8080/api/parking/init
   ```

3. **Test the API:**
   ```bash
   curl http://localhost:8080/api/parking/areas
   ```

---

## 📝 Notes

- The SQL script uses `IF NOT EXISTS` clauses, so it's safe to run multiple times
- Initial data includes 3 parking zones with 200 total slots
- All timestamps use PostgreSQL's TIMESTAMP type
- Constraints ensure data integrity (valid statuses, ratings, etc.)

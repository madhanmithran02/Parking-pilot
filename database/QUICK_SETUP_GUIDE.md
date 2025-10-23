# 🎯 Quick Guide: Create Tables in Supabase

## Step-by-Step Instructions

### 1. Open Supabase SQL Editor

1. Go to: **https://supabase.com/dashboard**
2. Login with your account
3. Click on your project: **ujxwaisatoycvroccghw**
4. In the left sidebar, click **SQL Editor**
5. Click **"+ New query"** button

### 2. Copy the SQL Script

1. Open the file: `database/SUPABASE_COMPLETE_SETUP.sql`
2. Press `Ctrl + A` to select all
3. Press `Ctrl + C` to copy

### 3. Paste and Run

1. In the Supabase SQL Editor, paste the script (`Ctrl + V`)
2. Click the **"Run"** button (or press `Ctrl + Enter`)
3. Wait for execution to complete

### 4. Verify Success

You should see output showing:
```
✅ Database setup complete!
Total Areas: 3
Total Slots: 200
```

### 5. Visual Verification

In Supabase:
1. Click **"Table Editor"** in left sidebar
2. You should see 4 tables:
   - ✅ `parking_areas` (3 rows)
   - ✅ `parking_slots` (200 rows)
   - ✅ `reservations` (0 rows - empty initially)
   - ✅ `feedback` (0 rows - empty initially)

## 🔍 Quick Check Query

After running the script, run this to verify:

```sql
-- Check all tables
SELECT table_name 
FROM information_schema.tables 
WHERE table_schema = 'public' 
AND table_type = 'BASE TABLE'
ORDER BY table_name;

-- Check data
SELECT * FROM parking_areas;
SELECT COUNT(*) FROM parking_slots;
```

## 🚨 Common Issues

### Issue 1: "Permission Denied"
**Solution:** You need to be the project owner or have admin rights

### Issue 2: "Relation already exists"
**Solution:** The script handles this - it drops existing tables first

### Issue 3: Script runs but no data appears
**Solution:** 
1. Refresh the Table Editor page
2. Click on each table to see the data
3. Check the Database → Logs for any errors

## 📸 What You Should See

After successful execution:

**parking_areas table:**
| area_code | name | capacity | type | available_slots |
|-----------|------|----------|------|----------------|
| A | 🚗 Car Zone Alpha | 80 | car | 80 |
| B | 🏍️ Bike Zone Beta | 70 | bike | 70 |
| C | 🚙 Mixed Zone Gamma | 50 | mixed | 50 |

**parking_slots table:**
- Total: 200 rows
- All with status: 'available'
- 80 slots for zone A
- 70 slots for zone B
- 50 slots for zone C

## ✅ Next Step

Once tables are created:

1. Update `application.properties` with correct connection URL
2. Change `ddl-auto` back to `update`:
   ```properties
   spring.jpa.hibernate.ddl-auto=update
   ```
3. Start your Spring Boot app:
   ```bash
   mvn spring-boot:run
   ```

---

**Need Help?** If you encounter any issues, share the error message from Supabase SQL Editor.
